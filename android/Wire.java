package net.paperdot;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import javax.crypto.*;
import javax.crypto.spec.*;
import java.util.Arrays;

public class Wire {
 static byte[] bytes(String s){return s.getBytes(StandardCharsets.UTF_8);}
 static String post(String host,String hex,String msg)throws Exception{
    if(!host.matches("[0-9.]{7,15}")||!hex.matches("[a-fA-F0-9]{32}")) throw new IOException();
    InetAddress adr=InetAddress.getByName(host);
    if(!adr.isSiteLocalAddress()&&!adr.isLoopbackAddress())throw new IOException();
    byte[] k=new byte[16], iv=new byte[12];
    for(int i=0;i<16;i++)k[i]=(byte)Integer.parseInt(hex.substring(2*i,2*i+2),16);
    SecretKeySpec key=new SecretKeySpec(k,"AES");
    new SecureRandom().nextBytes(iv);
    Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
    c.init(Cipher.ENCRYPT_MODE,key,new GCMParameterSpec(128,iv));
    c.updateAAD(bytes("pd1:note"));
    byte[] data=c.doFinal(bytes(msg));
    HttpURLConnection h=(HttpURLConnection)new URL("http://"+host+":43817/v1/note").openConnection(Proxy.NO_PROXY);
    try{
        h.setConnectTimeout(3000);h.setReadTimeout(5000);h.setInstanceFollowRedirects(false);
        h.setRequestMethod("POST");h.setDoOutput(true);
        h.setRequestProperty("Content-Type","application/octet-stream");
        h.setFixedLengthStreamingMode(12+data.length);
        try(OutputStream o=h.getOutputStream()){o.write(iv);o.write(data);}
        int len=h.getContentLength();
        if(h.getResponseCode()!=200||len<40||len>250)throw new IOException();
        byte[] buf=new byte[len];
        try(DataInputStream in=new DataInputStream(h.getInputStream())){in.readFully(buf);}
        c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,buf,0,12));
        c.updateAAD(bytes("pd1:ack"));
        byte[] result=c.doFinal(buf,12,len-12);
        if(result.length<12||!Arrays.equals(iv,Arrays.copyOf(result,12)))throw new IOException();
        return new String(result,12,result.length-12,StandardCharsets.UTF_8);
    }finally{h.disconnect();}
 }
}
