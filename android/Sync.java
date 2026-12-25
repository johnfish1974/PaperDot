package net.paperdot;
import android.content.*;
import android.app.job.*;
import android.net.*;
public class Sync extends JobService {
 static SharedPreferences db(Context c){return c.getSharedPreferences("paperdot",0);}
 static boolean wifi(Context c){
  try{ConnectivityManager m=(ConnectivityManager)c.getSystemService("connectivity");
   NetworkCapabilities n=m==null?null:m.getNetworkCapabilities(m.getActiveNetwork());
   return n!=null&&n.hasTransport(1);
  }catch(Exception e){return false;}
 }
 static void schedule(Context c){
  try{
   JobScheduler j=(JobScheduler)c.getSystemService("jobscheduler");
   if(!db(c).getBoolean("autoSync",true)){j.cancel(17);j.cancel(18);return;}
   if(!db(c).contains("host"))return;
   if(j.getPendingJob(17)==null)j.schedule(new JobInfo.Builder(17,new ComponentName(c,Sync.class)).setRequiredNetworkType(1).setPersisted(true).setPeriodic(900000L).build());
   j.schedule(new JobInfo.Builder(18,new ComponentName(c,Sync.class)).setRequiredNetworkType(1).setMinimumLatency(20000L).setPersisted(true).build());
  }catch(Exception e){}
 }
 static String result(SharedPreferences p,String status){p.edit().putString("sync.status",status).commit();return status;}
 static synchronized String send(Context c){
  SharedPreferences p=db(c);
  p.edit().putLong("sync.lastAttempt",System.currentTimeMillis()).commit();
  String host=p.getString("host",""),key=p.getString("key","");
  if(host.isEmpty())return result(p,"仅本机 · 尚未配对");
  if(!wifi(c))return result(p,"等待 Wi-Fi");
  try{
   if(!Wire.post(host,key,"ping").equals("pong"))throw new Exception();
   p.edit().putLong("sync.lastPeer",System.currentTimeMillis()).commit();
  }catch(Exception e){return result(p,"接收端未验证 · 请检查电脑、地址、密钥和防火墙");}
  int total=0,conflicts=0;
  for(String k:p.getAll().keySet()){
   if(!k.startsWith("n."))continue;
   String id=k.substring(2);
   if(!p.getString("s."+id,"local").equals("pending"))continue;
   try{
    String r=Wire.post(host,key,id+"\n"+p.getString(k,""));
    if(r.equals("ok:"+id)){
     if(!p.edit().putString("s."+id,"ok").putLong("sync.lastAck",System.currentTimeMillis()).commit())throw new Exception();
     total++;
    }else if(r.equals("conflict:"+id)){p.edit().putString("s."+id,"conflict").commit();conflicts++;}
    else throw new Exception();
   }catch(Exception e){return result(p,"已核验 "+total+" 条 · 剩余待重试");}
  }
  return result(p,total>0||conflicts>0?"已核验 "+total+" 条 · 冲突 "+conflicts+" 条":"连接已验证 · 没有待传记录");
 }
 public boolean onStartJob(final JobParameters params){
  new Thread(()->{try{if(db(this).getBoolean("autoSync",true))send(this);}finally{jobFinished(params,false);}}).start();
  return true;
 }
 public boolean onStopJob(JobParameters p){return true;}
}
