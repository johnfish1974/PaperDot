"""PaperDot 0.5. Single-device inbox for a trusted private LAN."""
import datetime, ipaddress, os, re, secrets, socket, sys, tempfile, json
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.exceptions import InvalidTag

PORT = 43817
FOLDERS = {'white':'日记/Whitebook','diary':'日记/PaperDot','thought':'00 Inbox/PaperDot/想法','task':'00 Inbox/PaperDot/待办','office':'00 Inbox/PaperDot/办公收件'}
TITLES = {'white':'White Note','diary':'语音日记','task':'待办','thought':'想法','office':'办公收件'}
LAN = [ipaddress.ip_network(n) for n in ['192.168.0.0/16','172.16.0.0/12','10.0.0.0/8']]

def private(host):
    ip = ipaddress.ip_address(host)
    return ip.is_loopback or any(ip in n for n in LAN)

def seal(key, data, purpose):
    nonce = secrets.token_bytes(12)
    return nonce + AESGCM(key).encrypt(nonce, data, purpose)

def open_packet(key, data, purpose):
    if len(data) < 28: raise ValueError()
    return AESGCM(key).decrypt(data[:12], data[12:], purpose)

def safe_text(s):
    return re.sub(r'([\\\x60*_{}\[\]()<>#+!|~^=$%])',r'\\\1',s)

def receive(root, plaintext):
    ident, kind, stamp, text = plaintext.decode('utf8').split('\n',3)
    if not re.fullmatch('[a-f0-9]{32}',ident) or kind not in FOLDERS: raise ValueError()
    if not re.fullmatch(r'\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d[+-]\d\d:\d\d',stamp):raise ValueError()
    dt = datetime.datetime.fromisoformat(stamp)
    if not text.strip() or '\0' in text or len(text)>30000:raise ValueError()
    root = Path(root).resolve(strict=True)
    folder = root/FOLDERS[kind]
    if not folder.resolve().is_relative_to(root):raise ValueError()
    folder.mkdir(parents=True,exist_ok=True)
    if not folder.resolve().is_relative_to(root):raise ValueError()
    file = folder/(dt.strftime('%Y-%m-%d_%H%M%S_')+ident+'.md')
    if file.is_symlink():raise ValueError()
    lines=[safe_text(line.strip()) for line in text.splitlines()]
    body='- [ ] '+' '.join(lines) if kind=='task' else '\n\n'.join(lines)
    raw=(f'---\npaperdot_id: "{ident}"\ncreated: "{stamp}"\ntype: {kind}\n---\n\n'
        f'# {TITLES[kind]} · {dt:%Y-%m-%d %H:%M}\n\n{body}\n').encode('utf8')
    if not file.exists():
        with tempfile.NamedTemporaryFile(dir=folder,prefix='.paperdot-',delete=False) as tmp:
            temp=Path(tmp.name)
            tmp.write(raw);tmp.flush();os.fsync(tmp.fileno())
        try:
            try:
                if os.name=='nt':os.rename(temp,file)
                else:os.link(temp,file)
            except FileExistsError:pass
        finally:temp.unlink(missing_ok=True)
    return ('ok:' if file.read_bytes()==raw else 'conflict:')+ident

class Handler(BaseHTTPRequestHandler):
    def log_message(self,*args):pass
    def setup(self):
        super().setup()
        self.connection.settimeout(5)
    def do_POST(self):
        if self.path!='/v1/note' or not private(self.client_address[0]):
            return self.send_error(404)
        try:
            n=int(self.headers.get('Content-Length','0'))
            if n<28 or n>150000:raise ValueError()
            packet=self.rfile.read(n)
            if n!=len(packet): raise ValueError()
            data=open_packet(self.server.key,packet,b'pd1:note')
            status='pong' if data==b'ping' else receive(self.server.root,data)
            out=seal(self.server.key,packet[:12]+status.encode(),b'pd1:ack')
        except (InvalidTag,ValueError,OverflowError):return self.send_error(400)
        except OSError:return self.send_error(503)
        self.send_response(200)
        self.send_header('Content-Type','application/octet-stream')
        self.send_header('Content-Length',str(len(out)))
        self.end_headers();self.wfile.write(out)
        print(datetime.datetime.now().strftime('%H:%M'),{'pong':'配对成功','ok':'已写入并核验','conflict':'冲突，保留电脑原文'}[status.split(':')[0]])

def server(ip,root,key,port=PORT):
    if not private(ip):raise ValueError('请选择家庭局域网地址')
    srv=HTTPServer((ip,port),Handler)
    srv.root=root;srv.key=key
    return srv

def main():
    import tkinter as tk
    from tkinter import filedialog
    home=Path(os.environ.get('LOCALAPPDATA',str(Path.home())))/'PaperDot'
    home.mkdir(exist_ok=True)
    path=home/'settings.json'
    prefs=json.loads(path.read_text('utf8')) if path.exists() else {}
    if 'key' not in prefs:prefs['key']=secrets.token_hex(16)
    ips=sorted({a for a in socket.gethostbyname_ex(socket.gethostname())[2] if private(a) and not a.startswith('127.')})
    auto='--auto' in sys.argv and prefs.get('ip') in ips
    print('PaperDot  /  Windows 接收端   ·   仅在可信家庭网络运行')
    if not ips:raise SystemExit('请先连接家庭 Wi-Fi，再重试。')
    root=Path(prefs.get('vault',str(Path.home())))
    if not auto:
        print('Obsidian 库目录',root)
        if not (root/'.obsidian').is_dir() or input('回车使用此库，输入 c 改选目录 > ').lower()=='c':
            window=tk.Tk();window.withdraw()
            folder=filedialog.askdirectory(title='选择包含 .obsidian 的库根目录')
            if not folder:return
            root=Path(folder);window.destroy()
        for i,a in enumerate(ips):print(i+1,a)
        ip=ips[int(input('选择电脑的 Wi-Fi 地址编号，默认 1 > ') or '1')-1]
    else:ip=prefs['ip']
    if not (root/'.obsidian').is_dir():raise SystemExit('请选择含 .obsidian 的库根目录')
    srv=server(ip,root,bytes.fromhex(prefs['key']))
    prefs.update(ip=ip,vault=str(root))
    path.write_text(json.dumps(prefs),encoding='utf8')
    print('正在接收   ',ip,'  TCP 43817   ',root)
    if not auto:
        print('只在文石上输入此配对密钥，请勿转发')
        print(' '.join(prefs['key'][i:i+4] for i in range(0,32,4)))
    print('最小化后继续接收。关闭窗口停止。')
    try:srv.serve_forever()
    except KeyboardInterrupt:pass
    finally:srv.server_close()
if __name__=='__main__':main()

