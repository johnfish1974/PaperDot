package net.paperdot;
import android.app.*;
import android.os.Bundle;
import android.widget.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.media.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.io.*;
public class Main extends Activity {
 SharedPreferences p;
 LinearLayout body;
 TextView status;
 EditText entry;
 CheckBox privateOnly,task;
 int mode=0;
 boolean active=false;
 MediaRecorder recorder;
 MediaPlayer player;
 String clip;
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5);}
 TextView txt(String s,int size){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(Color.BLACK);
  v.setPadding(0,dp(7),0,dp(7));body.addView(v);return v;
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 LinearLayout row(){LinearLayout r=new LinearLayout(this);body.addView(r);return r;}
 Button btn(LinearLayout r,String s,Runnable action){
    Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextSize(17);
    b.setMinHeight(dp(52));b.setTextColor(Color.BLACK);b.setBackgroundColor(0xffebebeb);
    LinearLayout.LayoutParams lp=r==body?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1);
    lp.setMargins(dp(2),dp(3),dp(2),dp(3));r.addView(b,lp);b.setOnClickListener(v->action.run());return b;
 }
 EditText box(String hint){EditText e=new EditText(this);e.setTextSize(19);e.setHint(hint);e.setTextColor(Color.BLACK);e.setHintTextColor(0xff606060);body.addView(e);return e;}
 String stamp(){String z=new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ",Locale.US).format(new Date());return z.substring(0,22)+":"+z.substring(22);}
 String label(String k){return k.equals("office")?"办公收件":k.equals("diary")?"语音日记":k.equals("white")?"White Note":k.equals("task")?"待办":"想法";}
 boolean isEntry(int m){return m==0||m==1||m==4||m==6;}
 boolean taskMode(int m){return m==1||m==6;}
 String state(String id){
  String s=p.getString("s."+id,"local");
  return s.equals("ok")?"已写入电脑":s.equals("pending")?"等待同步":s.equals("conflict")?"冲突 · 电脑原文保留":"仅本机";
 }
 void sync(){runSync(false);}
 void runSync(boolean manual){
  if(!manual&&!p.getBoolean("autoSync",true))return;
  if(!p.contains("host")){if(manual)toast("尚未配对，请先设置");return;}
  Context app=getApplicationContext();
  Sync.schedule(app);
  if(status!=null)status.setText("正在检查电脑连接和待传队列…");
  new Thread(()->{String s=Sync.send(app);runOnUiThread(()->{
   if(active&&status!=null){
    if(mode==5||mode==7||mode==2)show(mode);
    status.setText(peerLine()+" · "+s);
   }
  });}).start();
 }
 String peerLine(){return !p.contains("host")?"尚未配对 · 仅存本机":"电脑 "+p.getString("host","")+" · "+(p.getBoolean("autoSync",true)?"自动同步":"手动同步");}
 String readableTime(String name){long t=p.getLong(name,0L);return t==0L?"尚无记录":new SimpleDateFormat("MM-dd HH:mm",Locale.US).format(new Date(t));}
 protected void onCreate(Bundle b){super.onCreate(b);p=Sync.db(this);show(5);}
 protected void onResume(){super.onResume();active=true;sync();}
 void draft(){
  if(entry!=null&&isEntry(mode)){SharedPreferences.Editor e=p.edit().putString("draft"+mode,entry.getText().toString()).putBoolean("priv"+mode,privateOnly.isChecked()); if(taskMode(mode)&&task!=null)e.putBoolean("task"+mode,task.isChecked()); e.commit();}
 }
 protected void onPause(){active=false;draft();super.onPause();}
 protected void onStop(){if(recorder!=null)stopAudio();stopPlay();super.onStop();}
 void stopPlay(){if(player!=null){player.release();player=null;}}
 void show(int next){
  if(recorder!=null){toast("请先停止录音");return;}
  stopPlay();draft();entry=null;task=null;mode=next;
  if(isEntry(next))p.edit().putInt("last",next).apply();
  ScrollView sc=new ScrollView(this);sc.setBackgroundColor(Color.WHITE);
  body=new LinearLayout(this);body.setOrientation(1);
  body.setPadding(dp(20),dp(15),dp(20),dp(30));sc.addView(body);setContentView(sc);
  LinearLayout nav=row();navButton(nav,"首页",5,next);navButton(nav,"待办",1,next);navButton(nav,"办公收件",6,next);
  LinearLayout nav2=row();navButton(nav2,"White Note",0,next);navButton(nav2,"语音日记",4,next);navButton(nav2,"历史",2,next);navButton(nav2,"配对",3,next);
  status=txt(peerLine()+" · "+p.getString("sync.status","未验证接收端"),14);
  if(next==5){home();return;}
  if(next==3){settings();return;}
  if(next==2||next==7){history(next==7);return;}
  String date=stamp().substring(0,10);int count=0;
  for(String k:p.getAll().keySet())if(k.startsWith("n.")&&p.getString(k,"").startsWith("white\n"+date))count++;
  txt(next==0?date+"    /    今天已记 "+count+" 件":next==4?date+"    /    今日语音日记":next==6?date+"    /    办公收件":date+"    /    先说下来，明天再整理",18);
  if(next==0){
    String[] qs={"发生了什么？","我当时有什么感受？","我的什么需求得到了满足？","身体哪里感受到了这种满足？"};
    for(int i=0;i<4;i++)txt("0"+(i+1)+"    "+qs[i],23);
  }else if(next==4)txt("今天发生了什么？有什么想记录的？",23);else if(next==6)txt("会议、阅读摘录与办公灵感",23);else txt("有哪些待办或想法，想先放在这里？",23);
  entry=box("点击这里，也可使用文石输入法的麦克风");
  entry.setMinLines(next==4||next==6?6:3);entry.setMaxLines(next==4||next==6?12:6);entry.setGravity(48);
  entry.setText(p.getString("draft"+next,""));
  if(taskMode(next)){task=new CheckBox(this);task.setText(next==6?"另存为待办（默认办公收件）":"作为待办保存，默认是想法");task.setChecked(p.getBoolean("task"+next,false));body.addView(task); }
  privateOnly=new CheckBox(this);privateOnly.setText("这条只留在文石");
  privateOnly.setChecked(p.getBoolean("priv"+next,false));body.addView(privateOnly);
  LinearLayout controls=row();
  btn(controls,next==4?"开始语音输入":"语音转文字",()->dictate());
  Button save=btn(controls,next==4?"完成并保存日记":"保存文字",()->save());
  save.setBackgroundColor(Color.BLACK);save.setTextColor(Color.WHITE);
  if(taskMode(next)){btn(body,"保存待办并发给 Dot",()->sendCurrentToDot());txt("将当前文字作为待办保存，并打开预填的邮件。你需在邮件 App 核对后点击发送。仅本机记录及日记不会被发送。",14);}
  btn(body,"只录音 · 保存在本机",()->record());
  if(next==0)txt("像放一段小电影一样，回想刚才的画面。",17);
  txt("语音识别取决于设备服务，输入法或语音服务可使用网络。只录音模式不调用识别服务。",14);
 }
 void dictate(){
  try{
   Intent i=new Intent("android.speech.action.RECOGNIZE_SPEECH");
   i.putExtra("android.speech.extra.LANGUAGE_MODEL","free_form");
   i.putExtra("android.speech.extra.LANGUAGE","zh-CN");
   i.putExtra("android.speech.extra.PREFER_OFFLINE",true);
   startActivityForResult(i,6);
  }catch(Exception e){entry.requestFocus();toast("请点输入框，使用文石输入法的麦克风");}
 }
 protected void onActivityResult(int req,int result,Intent data){
   super.onActivityResult(req,result,data);
   if(req==6&&result==-1&&entry!=null&&data!=null){
    ArrayList<String> a=data.getStringArrayListExtra("android.speech.extra.RESULTS");
    if(a!=null&&!a.isEmpty()){entry.append(a.get(0));draft();}
   }
 }
 void save(){saveEntry(false,false);}
 void sendCurrentToDot(){
  if(!taskMode(mode)||entry==null||privateOnly.isChecked()){toast("仅本机记录不能发给 Dot");return;}
  String text=entry.getText().toString().trim();
  if(!DotMail.validText(text)){toast("请填写 1 到 4000 字的待办");return;}
  saveEntry(true,true);
 }
 void saveEntry(boolean forceTask,boolean openEmail){
  String text=entry.getText().toString().trim();
  if(text.isEmpty()||text.length()>30000){toast("请填写 1 到 30000 字");return;}
  String id=UUID.randomUUID().toString().replace("-","");
  String kind=mode==0?"white":mode==4?"diary":(forceTask||task.isChecked())?"task":mode==6?"office":"thought";
  boolean priv=privateOnly.isChecked();
  boolean up=!priv&&p.getBoolean(kind,false)&&p.contains("host");
  if(!p.edit().putString("n."+id,kind+"\n"+stamp()+"\n"+text).putString("s."+id,up?"pending":"local").putBoolean("dotEligible."+id,kind.equals("task")&&!priv).commit()){toast("未写入，请检查存储");return;}
  entry.setText("");privateOnly.setChecked(false);if(task!=null)task.setChecked(false);
  show(mode);toast(up?"已存本机 · 等待同步":"已存本机");if(up)sync();
  if(openEmail)openDotMail(id);
 }
 boolean maySendToDot(String id,String kind){
  // Older local-only records could have been explicitly private. Do not offer their contents.
  boolean eligible=p.contains("dotEligible."+id)?p.getBoolean("dotEligible."+id,false):!p.getString("s."+id,"local").equals("local");
  return DotMail.eligible(kind,eligible);
 }
 void openDotMail(String id){
  String[] n=p.getString("n."+id,"").split("\\n",3);
  if(n.length!=3||!maySendToDot(id,n[0])||!DotMail.validText(n[2])){toast("这条记录不能发送，请新建非私密待办（最多 4000 字）");return;}
  String recipient=p.getString("dotRecipient","");
  if(!DotMail.validRecipient(recipient)){toast("请在配对设置中填写你自己的 Dot 邮箱");return;}
  String subject=DotMail.subject(id),bodyText=DotMail.body(id,n[1],n[2]);
  try{
   android.net.Uri uri=android.net.Uri.parse("mailto:"+recipient+"?subject="+android.net.Uri.encode(subject)+"&body="+android.net.Uri.encode(bodyText));
   Intent intent=new Intent(Intent.ACTION_SENDTO,uri);
   intent.putExtra(Intent.EXTRA_SUBJECT,subject);
   intent.putExtra(Intent.EXTRA_TEXT,bodyText);
   startActivity(intent);
   p.edit().putBoolean("dotOpened."+id,true).apply();
   toast("已打开邮件；发送尚未确认");
  }catch(Exception e){toast("找不到邮件 App。待办已保存在本机，可稍后在历史重试。");}
 }
 void navButton(LinearLayout r,String name,int target,int current){
  Button b=btn(r,name,()->show(target));if(target==current){b.setBackgroundColor(Color.BLACK);b.setTextColor(Color.WHITE);}
 }
 String available(boolean yes){return yes?"已检测":"暂未检测";}
 boolean hasHandler(Intent i){try{return i.resolveActivity(getPackageManager())!=null;}catch(Exception e){return false;}}
 void home(){
  txt("PaperDot · 工作与个人管理",26);
  txt("今日快速记录",20);
  btn(body,"＋ 新待办 / 想法",()->show(1));
  btn(body,"＋ 会议 / 阅读 / 办公收件",()->show(6));
  btn(body,"＋ White Note",()->show(0));
  btn(body,"＋ 自由语音日记",()->show(4));
  txt("Windows 同步",21);
  int[] c=HubStatus.count(p.getAll());
  txt("待传 "+c[0]+"     已核验 "+c[1]+"     冲突 "+c[2]+"     仅本机 "+c[3],18);
  txt("上次检查："+readableTime("sync.lastAttempt")+"    最近验证电脑："+readableTime("sync.lastPeer")+"\n最近写入核验："+readableTime("sync.lastAck"),14);
  btn(body,"立即验证连接并同步待传",()->runSync(true));
  LinearLayout r=row();btn(r,"待传 / 冲突",()->show(7));btn(r,"全部历史",()->show(2));btn(r,"配对设置",()->show(3));
  txt("设备能力（仅系统检测，非实机功能测试）",17);
  txt("麦克风 "+available(getPackageManager().hasSystemFeature("android.hardware.microphone"))+" · 当前 Wi-Fi "+available(Sync.wifi(this))+"\n语音处理 App "+available(hasHandler(new Intent("android.speech.action.RECOGNIZE_SPEECH")))+" · 邮件 App "+available(hasHandler(new Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:"))))+"\n未检测到语音服务时使用输入法麦克风。",14);
  txt("GPT、文件收件、本地 OCR 和 USB/蓝牙集成：规划中，未启用。",14);
 }
 void history(boolean pendingOnly){
  btn(body,"立即重试同步并刷新列表",()->runSync(true));
  btn(body,pendingOnly?"查看全部历史":"查看待传 / 冲突",()->show(pendingOnly?2:7));
  if(pendingOnly)txt("这里只显示待传与冲突；冲突保留电脑原文，不自动覆盖。",16);
  ArrayList<String> ids=new ArrayList<>();
  for(String k:p.getAll().keySet())if(k.startsWith("n.")&&p.getString(k,"").split("\\n",3).length==3&&(!pendingOnly||HubStatus.inQueue(p.getString("s."+k.substring(2),"local"))))ids.add(k.substring(2));
  Collections.sort(ids,(a,b)->p.getString("n."+b,"").split("\n",3)[1].compareTo(p.getString("n."+a,"").split("\n",3)[1]));
  for(String id:ids){
   String[] n=p.getString("n."+id,"").split("\n",3);
   txt(n[1].substring(0,16).replace("T"," ")+"  ·  "+label(n[0])+"  ·  "+state(id),15);
   txt(n[2],19).setTextIsSelectable(true);
   if(maySendToDot(id,n[0])&&DotMail.validText(n[2])){
    btn(body,p.getBoolean("dotOpened."+id,false)?"编辑／重开 Dot 邮件（同一待办 ID）":"发给 Dot · 打开邮件",()->openDotMail(id));
    if(p.getBoolean("dotOpened."+id,false))txt("已打开邮件 · 发送未确认",13);
   }
  }
  if(pendingOnly)return;
  txt("本机录音",21);
  for(File f:getFilesDir().listFiles())if(f.getName().endsWith(".m4a")){
   btn(body,"播放 / 停止    "+f.getName(),()->{
    if(player!=null){stopPlay();return;}
    try{player=new MediaPlayer();player.setDataSource(f.getPath());player.prepare();player.setOnCompletionListener(mp->stopPlay());player.start();}
    catch(Exception e){stopPlay();toast("无法播放");}
   });
  }
 }
 void settings(){
  txt("同一家庭 Wi-Fi · 仅上传所选类别的新文字",20);
  EditText ip=box("电脑局域网 IPv4 地址");ip.setSingleLine();ip.setText(p.getString("host",""));
  EditText key=box("电脑显示的 32 位密钥");key.setInputType(129);key.setText(p.getString("key",""));
  EditText recipient=box("你的 Dot 邮箱（可选）");recipient.setSingleLine();recipient.setText(p.getString("dotRecipient",""));
  btn(body,"保存邮件接收地址",()->{
   String addr=recipient.getText().toString().trim();
   if(!addr.isEmpty()&&!DotMail.validRecipient(addr)){toast("请输入有效地址");return;}
   p.edit().putString("dotRecipient",addr).commit();toast("邮件接收地址已保存");
  });
  CheckBox w=new CheckBox(this),o=new CheckBox(this),d=new CheckBox(this),f=new CheckBox(this),aSync=new CheckBox(this);
  w.setText("同步 White Note 到 日记 / Whitebook");w.setChecked(p.getBoolean("white",false));body.addView(w);
  o.setText("同步想法和待办到 00 Inbox / PaperDot");o.setChecked(p.getBoolean("thought",false));body.addView(o);
  d.setText("同步语音日记到 日记 / PaperDot");d.setChecked(p.getBoolean("diary",false));body.addView(d);
  f.setText("同步办公收件到 00 Inbox / PaperDot / 办公收件");f.setChecked(p.getBoolean("office",false));body.addView(f);
  aSync.setText("自动同步（关闭后仅可手动重试）");aSync.setChecked(p.getBoolean("autoSync",true));body.addView(aSync);
  btn(body,"应用自动 / 手动模式",()->{p.edit().putBoolean("autoSync",aSync.isChecked()).commit();Sync.schedule(this);status.setText(peerLine());toast("同步模式已保存");});
  txt("类别设置仅影响新记录；现有待传记录不取消。更换接收电脑前请清空待传队列。",15);
  btn(body,"验证连接并保存",()->{
    String h=ip.getText().toString().trim(),k=key.getText().toString().replaceAll("\\s","");
    boolean a=w.isChecked(),b=o.isChecked(),c=d.isChecked(),office=f.isChecked(),auto=aSync.isChecked();
    if(p.contains("key")&&!p.getString("key","").equalsIgnoreCase(k)){toast("此设备已经绑定其他密钥");return;}
    status.setText("正在验证…");
    new Thread(()->{
      try{
       if(!Sync.wifi(this)||!Wire.post(h,k,"ping").equals("pong"))throw new IOException();
       p.edit().putString("key",k).putString("host",h).putBoolean("white",a).putBoolean("thought",b).putBoolean("task",b).putBoolean("diary",c).putBoolean("office",office).putBoolean("autoSync",auto).putLong("sync.lastPeer",System.currentTimeMillis()).putString("sync.status","配对已验证").commit();
       runOnUiThread(()->{toast("已配对");Sync.schedule(this);status.setText(peerLine()+" · 配对已验证");sync();});
      }catch(Exception e){runOnUiThread(()->toast("连接失败，请核对 Wi-Fi、地址、密钥和防火墙"));}
    }).start();
  });
 }
 void record(){
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0){requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);toast("授权后再点一次录音");return;}
  try{
   clip=new File(getFilesDir(),new SimpleDateFormat("yyyyMMdd-HHmmss-SSS",Locale.US).format(new Date())+".m4a").getPath();
   recorder=new MediaRecorder();recorder.setAudioSource(1);recorder.setOutputFormat(2);
   recorder.setAudioEncoder(3);recorder.setOutputFile(clip);recorder.prepare();recorder.start();
   new AlertDialog.Builder(this).setTitle("正在录音 · 只存本机").setMessage("可以在历史页回听").setCancelable(false).setPositiveButton("停止并保存",(d,v)->stopAudio()).show();
  }catch(Exception e){if(recorder!=null)recorder.release();recorder=null;toast("录音失败");}
 }
 void stopAudio(){
   if(recorder==null)return;
   try{recorder.stop();toast("录音已存本机");}
   catch(Exception e){new File(clip).delete();toast("录音过短或中断");}
   finally{recorder.release();recorder=null;}
 }
}