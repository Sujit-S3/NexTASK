package com.surya.nextask.personal;
import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.time.LocalDate;

public class MainActivity extends Activity {
 static final int BG=Color.rgb(242,245,250), NAVY=Color.rgb(24,38,68), MINT=Color.rgb(25,115,91);
 Store store; LinearLayout root,list; TextView summary; Spinner filter; String chosen="all";
 int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5);}
 TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 LinearLayout vertical(){LinearLayout v=new LinearLayout(this);v.setOrientation(LinearLayout.VERTICAL);return v;}
 void pad(View v,int n){v.setPadding(dp(n),dp(n),dp(n),dp(n));}
 TextView heading(String label){return text(label,22,NAVY,true);}
 Button button(String label){Button b=new Button(this);b.setText(label);b.setAllCaps(false);return b;}
 void add(LinearLayout box, View v){box.addView(v,new LinearLayout.LayoutParams(-1,-2));}
 Spinner spinner(String[] values){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);s.setAdapter(a);return s;}
 @Override public void onCreate(Bundle b){super.onCreate(b);store=new Store(this);root=vertical();root.setBackgroundColor(BG);root.setPadding(dp(20),dp(16),dp(20),dp(16));
 root.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(dp(20)+in.left,dp(16)+in.top,dp(20)+in.right,dp(16)+in.bottom);return i;}); if(android.os.Build.VERSION.SDK_INT<30) root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(dp(20),dp(16)+i.getSystemWindowInsetTop(),dp(20),dp(16)+i.getSystemWindowInsetBottom());return i;});
 setContentView(root); add(root,text("NexTASK  /  PERSONAL",14,MINT,true));add(root,heading("Your task workspace"));add(root,text("Offline companion · private to this device\nNo team sync, account or AI service.",14,NAVY,false));
 Button create=button("+  New task");add(root,create);create.setOnClickListener(v->edit(null));
 summary=text("",15,NAVY,true);add(root,summary);filter=spinner(new String[]{"all","todo","in-progress","review","completed"});add(root,filter);
 filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int p,long id){chosen=(String)a.getItemAtPosition(p);refresh();}public void onNothingSelected(AdapterView<?> a){}});
 ScrollView sc=new ScrollView(this);list=vertical();sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));refresh();
 }
 void refresh(){if(list==null)return;list.removeAllViews();ArrayList<Task> tasks=store.tasks();long done=0;for(Task t:tasks)if(t.status.equals("completed"))done++;
 summary.setText(tasks.size()+" tasks  ·  "+done+" completed"); int shown=0;
 for(Task task:tasks){if(!chosen.equals("all")&&!chosen.equals(task.status))continue;shown++;LinearLayout card=vertical();pad(card,14);
 GradientDrawable bg=new GradientDrawable();bg.setColor(Color.WHITE);bg.setCornerRadius(dp(12));card.setBackground(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(10);list.addView(card,p);
 add(card,text(task.title,19,NAVY,true));add(card,text(task.status+"  •  "+task.priority.toUpperCase(Locale.ROOT),14,MINT,true)); if(!task.description.isEmpty())add(card,text(task.description,15,NAVY,false)); if(!task.due.isEmpty()){boolean overdue=!task.status.equals("completed")&&LocalDate.parse(task.due).isBefore(LocalDate.now());add(card,text("Due "+task.due+(overdue?" — overdue":""),14,overdue?Color.RED:NAVY,false));}
 LinearLayout row=new LinearLayout(this);for(String label:new String[]{"Edit","Next status","Delete"}){Button b=button(label);row.addView(b,new LinearLayout.LayoutParams(0,-2,1));b.setOnClickListener(v->{if(label.equals("Edit"))edit(task);else if(label.equals("Next status")){String[] s=TaskRules.STATUSES;store.status(task.id,s[(Arrays.asList(s).indexOf(task.status)+1)%s.length]);refresh();}else new AlertDialog.Builder(this).setTitle("Delete task?").setMessage(task.title).setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{store.delete(task.id);refresh();}).show();});}add(card,row);
 }if(shown==0){TextView empty=text("No tasks here. Create a task or choose another status.",16,NAVY,false);pad(empty,16);add(list,empty);}
 }
 void edit(Task existing){LinearLayout box=vertical();pad(box,16);EditText title=new EditText(this);title.setHint("Title");title.setSingleLine();EditText desc=new EditText(this);desc.setHint("Description (optional)");desc.setMinLines(2);Spinner pr=spinner(TaskRules.PRIORITIES),st=spinner(TaskRules.STATUSES);
 add(box,title);add(box,desc);add(box,text("Priority",14,NAVY,true));add(box,pr);add(box,text("Status",14,NAVY,true));add(box,st);String[] due={existing==null?"":existing.due};Button date=button(due[0].isEmpty()?"Set optional due date":due[0]);add(box,date);date.setOnClickListener(v->{LocalDate a=due[0].isEmpty()?LocalDate.now():LocalDate.parse(due[0]);DatePickerDialog dialog=new DatePickerDialog(this,(picker,y,m,d)->{due[0]=LocalDate.of(y,m+1,d).toString();date.setText(due[0]);},a.getYear(),a.getMonthValue()-1,a.getDayOfMonth());dialog.show();});Button clear=button("Clear due date");add(box,clear);clear.setOnClickListener(v->{due[0]="";date.setText("Set optional due date");});
 if(existing!=null){title.setText(existing.title);desc.setText(existing.description);pr.setSelection(Arrays.asList(TaskRules.PRIORITIES).indexOf(existing.priority));st.setSelection(Arrays.asList(TaskRules.STATUSES).indexOf(existing.status));}else pr.setSelection(1);
 ScrollView scroll=new ScrollView(this);scroll.addView(box);AlertDialog dialog=new AlertDialog.Builder(this).setTitle(existing==null?"New task":"Edit task").setView(scroll).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();dialog.show();
 dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String t=title.getText().toString().trim(),d=desc.getText().toString().trim(),p=pr.getSelectedItem().toString(),s=st.getSelectedItem().toString();if(!TaskRules.valid(t,d,p,s,due[0])){title.setError("Title 3–120 characters; description up to 2,000");return;}store.save(existing==null?-1:existing.id,t,d,p,s,due[0]);dialog.dismiss();refresh();});}
 @Override public void onDestroy(){if(store!=null)store.close();super.onDestroy();}
 static class Task{long id;String title, description, priority,status,due;Task(Cursor c){id=c.getLong(0);title=c.getString(1);description=c.getString(2);priority=c.getString(3);status=c.getString(4);due=c.getString(5);}}
 static class Store extends SQLiteOpenHelper{
 Store(Context c){super(c,"nextask_personal.db",null,1);} public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,description TEXT NOT NULL,priority TEXT NOT NULL,status TEXT NOT NULL,due TEXT NOT NULL)");}
 public void onUpgrade(SQLiteDatabase d,int a,int b){throw new IllegalStateException("Unknown migration");}
 ArrayList<Task> tasks(){ArrayList<Task> a=new ArrayList<>();try(Cursor c=getReadableDatabase().query("tasks",new String[]{"id","title","description","priority","status","due"},null,null,null,null,"id DESC")){while(c.moveToNext())a.add(new Task(c));}return a;}
 void save(long id,String t,String desc,String p,String s,String due){ContentValues v=new ContentValues();v.put("title",t);v.put("description",desc);v.put("priority",p);v.put("status",s);v.put("due",due);if(id<0)getWritableDatabase().insertOrThrow("tasks",null,v);else getWritableDatabase().update("tasks",v,"id=?",new String[]{String.valueOf(id)});}
 void status(long id,String s){ContentValues v=new ContentValues();v.put("status",s);getWritableDatabase().update("tasks",v,"id=?",new String[]{String.valueOf(id)});}
 void delete(long id){getWritableDatabase().delete("tasks","id=?",new String[]{String.valueOf(id)});}
 }
}