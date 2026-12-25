package net.paperdot;
import java.util.Map;
public final class HubStatus {
 private HubStatus(){}
 public static boolean inQueue(String state){return "pending".equals(state)||"conflict".equals(state);}
 public static int[] count(Map<String,?> p){
  int[] result=new int[4]; // pending, confirmed, conflict, local
  for(String name:p.keySet()){
   if(!name.startsWith("n."))continue;
   Object v=p.get("s."+name.substring(2));
   if("pending".equals(v))result[0]++;
   else if("ok".equals(v))result[1]++;
   else if("conflict".equals(v))result[2]++;
   else result[3]++;
  }
  return result;
 }
}
