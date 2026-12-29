package com.surya.nextask.personal;
import java.time.LocalDate;
import java.util.Arrays;
final class TaskRules {
 static final String[] PRIORITIES={"low","medium","high","critical"};
 static final String[] STATUSES={"todo","in-progress","review","completed"};
 static boolean valid(String t,String d,String p,String s,String due){
  if(t==null||d==null||t.trim().length()<3||t.trim().length()>120||d.trim().length()>2000||!Arrays.asList(PRIORITIES).contains(p)||!Arrays.asList(STATUSES).contains(s))return false;
  if(due==null||due.isEmpty())return true;
  try{return LocalDate.parse(due).toString().equals(due);}catch(Exception e){return false;}
 }
}