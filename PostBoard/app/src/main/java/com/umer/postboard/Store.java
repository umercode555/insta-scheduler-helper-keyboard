package com.umer.postboard;
import android.content.*; import android.graphics.*; import android.net.Uri;
import org.json.*; import java.io.*; import java.nio.file.*;
class Store {
  static String fmt(String f,long t){ return new java.text.SimpleDateFormat(f,java.util.Locale.US).format(new java.util.Date(t)); }
  static void log(Context c,String m){ String old=p(c).getString("log",""); if(old.endsWith(m+"\n")) return; String s=old+fmt("HH:mm:ss",System.currentTimeMillis())+" "+m+"\n";
    if(s.length()>6000) s=s.substring(s.length()-6000); p(c).edit().putString("log",s).apply(); }
  static long worked(Context c){ return fmt("yyyyMMdd",System.currentTimeMillis()).equals(p(c).getString("day",""))?p(c).getLong("work",0):0; }
  static void tick(Context c){ long now=System.currentTimeMillis(), gap=now-p(c).getLong("last",0), w=worked(c); if(gap<300000) w+=gap;
    p(c).edit().putString("day",fmt("yyyyMMdd",now)).putLong("work",w).putLong("last",now).apply(); }
  static int complete(Context c){ int d=0; for(int i=0;i<count(c);i++) if(done(c,i)) d++; return d; }
  static String stats(Context c){ long m=worked(c)/60000; int d=complete(c); return "Today "+m/60+"h "+m%60+"m  ·  "+d+" done  ·  "+(count(c)-d)+" left"; }
  static String date(Context c,int n){ java.util.Calendar k=java.util.Calendar.getInstance(); k.setTimeInMillis(p(c).getLong("start",0)); k.add(java.util.Calendar.DATE,n/p(c).getInt("per",3)); return fmt("d MMM",k.getTimeInMillis()); }
  static int planned(Context c){ return Math.max(0,complete(c)-p(c).getInt("base",0)); }
  static String plan(Context c){ if(p(c).getLong("start",0)==0) return "No schedule set.";
    int n=planned(c),per=p(c).getInt("per",3); String s="Next: post for "+date(c,n)+" ("+(n%per+1)+" of "+per+")";
    return n==0?s:((n-1)%per+1)+" of "+per+" completed for "+date(c,n-1)+".\n"+s; }
  static SharedPreferences p(Context c){ return c.getSharedPreferences("s",0); }
  static JSONArray posts(Context c){ try { return new JSONArray(p(c).getString("posts","[]")); } catch(Exception e){ return new JSONArray(); } }
  static int count(Context c){ return posts(c).length(); }
  static int at(Context c){ return Math.max(0, Math.min(p(c).getInt("at",0), count(c)-1)); }
  static void go(Context c,int i){ p(c).edit().putInt("at",Math.max(0,Math.min(i,count(c)-1))).apply(); }
  static boolean done(Context c,int i){ return p(c).getBoolean("d"+i,false); }
  static void mark(Context c,int i,boolean v){ SharedPreferences.Editor e=p(c).edit().putBoolean("d"+i,v).remove("k"+i); if(!v) e.remove("w"+i); e.commit(); }
  static void next(Context c){ for(int i=at(c)+1;i<count(c);i++) if(!done(c,i)){ go(c,i); return; } 
    for(int i=0;i<count(c);i++) if(!done(c,i)){ go(c,i); return; } }
  static File img(Context c,int i){ return new File(c.getFilesDir(),(i+1)+".jpg"); }
  static boolean started(Context c,int i){ return p(c).getBoolean("w"+i,false); }
  static String state(Context c,int i){ return done(c,i)?p(c).getString("k"+i,"Posted"):started(c,i)?"In progress":"Selected"; }
  static void finish(Context c,int i,String kind){ tick(c); log(c,"Post "+(i+1)+" "+kind); p(c).edit().putBoolean("d"+i,true).putString("k"+i,kind).commit(); next(c); }
  static String status(Context c){ int n=count(c),d=0; for(int i=0;i<n;i++) if(done(c,i)) d++;
    return n==0?"No posts. Sync first.":"Post "+(at(c)+1)+"/"+n+"  ·  "+state(c,at(c))+"  ·  "+d+" complete"; }
  static Bitmap thumb(Context c,int i){ BitmapFactory.Options o=new BitmapFactory.Options(); o.inSampleSize=4;
    return BitmapFactory.decodeFile(img(c,i).getPath(),o); }
  static void share(Context c){
    if(count(c)==0 || !img(c,at(c)).exists()) return;
    Uri u=Uri.parse("content://com.umer.postboard.img/"+(at(c)+1)+".jpg");
    Intent s=new Intent(Intent.ACTION_SEND).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM,u)
      .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK).setPackage("com.instagram.android");
    s.setClipData(ClipData.newRawUri("",u));
    tick(c); p(c).edit().putInt("rs",0).apply();
    try { c.startActivity(s); p(c).edit().putBoolean("w"+at(c),true).commit(); } catch(Exception e){ log(c,"Share failed: "+e); android.widget.Toast.makeText(c,"Instagram not opened",1).show(); }
  }
}
