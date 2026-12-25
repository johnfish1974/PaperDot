package net.paperdot;
public class BridgeTest {
 public static void main(String[] args)throws Exception{
  String a="127.0.0.1",key=args[0];
  if(!"pong".equals(Wire.post(a,key,"ping")))throw new Exception("pair");
  for(String k:new String[]{"white","task","thought","diary","office"}){
    String id=java.util.UUID.randomUUID().toString().replace("-","");
    String msg=id+"\n"+k+"\n2026-12-25T22:30:11+08:00\n你好 PaperDot";
    for(int i=0;i<2;i++)if(!Wire.post(a,key,msg).equals("ok:"+id))throw new Exception("receipt");
    try{Wire.post(a,"00000000000000000000000000000000",msg);throw new Error("invalid key accepted");}
    catch(java.io.IOException expected){}
  }
 }
}