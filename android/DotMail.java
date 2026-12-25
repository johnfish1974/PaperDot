package net.paperdot;
public final class DotMail {
 public static boolean validRecipient(String s){return s!=null&&s.matches("[A-Za-z0-9._+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,63}");}
 private DotMail(){}
 public static boolean eligible(String kind,boolean allowed){return "task".equals(kind)&&allowed;}
 public static boolean validText(String s){return s!=null&&!s.trim().isEmpty()&&s.length()<=4000;}
 private static void requireId(String id){if(id==null||!id.matches("[a-f0-9]{32}"))throw new IllegalArgumentException("invalid id");}
 public static String subject(String id){requireId(id);return "[PaperDot Todo] "+id;}
 public static String body(String id,String stamp,String text){
  requireId(id);
  if(!validText(text))throw new IllegalArgumentException("invalid task");
  return "Dot，请将下面的事项加入我的待办事项；若相同 PaperDot ID 已有记录，请勿重复建立。\n\nPaperDot ID: "+id+"\n创建时间: "+stamp+"\n\n待办正文：\n"+text.trim();
 }
}
