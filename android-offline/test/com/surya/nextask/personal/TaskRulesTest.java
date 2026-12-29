package com.surya.nextask.personal;
public class TaskRulesTest {
 public static void main(String[] args){
  check(TaskRules.valid("Test","", "medium","todo",""));
  check(TaskRules.valid("Test","", "critical","completed","2028-02-29"));
  check(!TaskRules.valid("ab","", "medium","todo",""));
  check(!TaskRules.valid("Test","", "medium","todo","2027-02-29"));
  check(!TaskRules.valid("Test","", "urgent","todo",""));
  check(!TaskRules.valid("Test","", "medium","done",""));
  System.out.println("6 TaskRules checks passed");
 }
 static void check(boolean value){if(!value)throw new AssertionError("validation failed");}
}