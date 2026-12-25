package net.paperdot;
public class DotMailTest {
 public static void main(String[] args){
  String id="0123456789abcdef0123456789abcdef";
  if(!DotMail.eligible("task",true)||DotMail.eligible("task",false)||DotMail.eligible("white",true)||DotMail.eligible("diary",true)||DotMail.eligible("thought",true))throw new Error("privacy");
  String text="合成任务：检查本地笔记 & 时间";
  if(!DotMail.validText(text)||DotMail.validText(" ")||DotMail.validText(""))throw new Error("validation");
  String subject=DotMail.subject(id),body=DotMail.body(id,"2026-12-25T12:00:00+08:00",text);
  if(!DotMail.validRecipient("owner@example.org")||DotMail.validRecipient("owner@example.org?bcc=evil@example.org")||DotMail.validRecipient("")||!subject.contains(id)||!body.contains(id)||!body.contains(text)||!subject.equals(DotMail.subject(id)))throw new Error("payload");
  try{DotMail.subject("danger");throw new Error("accepted bad id");}catch(IllegalArgumentException expected){}
  System.out.println("DotMail synthetic tests passed (no network or send).");
 }
}
