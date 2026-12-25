import secrets, threading, subprocess, unittest, tempfile, shutil
from receiver import *
class Test(unittest.TestCase):
 def setUp(self):
    tmp=tempfile.TemporaryDirectory()
    self.addCleanup(tmp.cleanup)
    self.root=Path(tmp.name)
    self.key=secrets.token_bytes(16)
    self.msg=('a'*32+'\nwhite\n2026-12-25T23:32:02+08:00\n家人陪伴，很开心。').encode()
 def test_duplicate(self):
    for i in range(3):self.assertTrue(receive(self.root,self.msg).startswith('ok:'))
    files=list(self.root.rglob('*.md'))
    self.assertEqual(len(files),1)
    self.assertIn('家人陪伴',files[0].read_text('utf8'))
    files[0].write_text('manual','utf8')
    self.assertTrue(receive(self.root,self.msg).startswith('conflict:'))
    self.assertEqual(files[0].read_text(),'manual')
 def test_no_invalid(self):
    for part in [b'../',b'unknown',b'../white']:
        with self.assertRaises(ValueError):receive(self.root,self.msg.replace(b'white',part))
    self.assertFalse(list(self.root.rglob('*.md')))
 def test_edited(self):
    a=seal(self.key,self.msg,b'pd1:note')
    with self.assertRaises(InvalidTag):open_packet(self.key,a[:-1]+bytes([a[-1]^1]),b'pd1:note')
 @unittest.skipUnless(shutil.which("javac") and shutil.which("java"),"Requires JDK")
 def test_android_transport(self):
    srv=server('127.0.0.1',self.root,self.key)
    th=threading.Thread(target=srv.serve_forever,daemon=True);th.start()
    try:
        subprocess.run(['javac','-encoding','UTF-8','-d',str(self.root),'android/Wire.java','compile/BridgeTest.java'],check=True)
        subprocess.run(['java','-cp',str(self.root),'net.paperdot.BridgeTest',self.key.hex()],check=True,timeout=20)
        self.assertEqual(len(list(self.root.rglob('*.md'))),5)
        for k in FOLDERS:
            txt=next((self.root/FOLDERS[k]).glob('*.md')).read_text('utf8')
            self.assertIn('你好',txt)
            self.assertEqual('- [ ]' in txt,k=='task')
    finally:srv.shutdown();srv.server_close()
if __name__=='__main__':unittest.main(verbosity=2)
