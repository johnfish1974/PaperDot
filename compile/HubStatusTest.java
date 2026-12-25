package net.paperdot;
import java.util.*;
public class HubStatusTest {
 public static void main(String[] args){
  Map<String,Object> m=new HashMap<>();
  m.put("n.p","synthetic");m.put("s.p","pending");
  m.put("n.o","synthetic");m.put("s.o","ok");
  m.put("n.c","synthetic");m.put("s.c","conflict");
  m.put("n.l","synthetic");m.put("n.l2","synthetic");m.put("s.l2","local");
  m.put("s.orphan","ok");m.put("draft0","ignored");
  if(!Arrays.equals(HubStatus.count(m),new int[]{1,1,1,2}))throw new Error("counts");
  if(!HubStatus.inQueue("pending")||!HubStatus.inQueue("conflict")||HubStatus.inQueue("local")||HubStatus.inQueue("ok"))throw new Error("queue");
  System.out.println("HubStatus synthetic tests passed.");
 }
}
