package com.umer.postboard;
import android.app.*; import android.content.*; import android.os.Bundle; import android.view.*; import android.widget.*;
import org.json.*; import java.io.*; import java.net.*; import java.nio.file.*;
public class MainActivity extends Activity {
  TextView status; EditText link; BaseAdapter grid;
  public void onCreate(Bundle s){ super.onCreate(s);
    LinearLayout v=new LinearLayout(this); v.setOrientation(1); v.setPadding(Ui.dp(this,16),Ui.dp(this,36),Ui.dp(this,16),0); v.setBackgroundColor(Ui.BG); getWindow().setStatusBarColor(Ui.BG); getWindow().setNavigationBarColor(Ui.BG);
    v.addView(Ui.text(this,"PostBoard",26,Ui.TEXT));
    link=new EditText(this); link.setHint("Paste sync link"); link.setSingleLine(); link.setTextColor(Ui.TEXT); link.setHintTextColor(Ui.MUTED); link.setTextSize(14); link.setBackground(Ui.box(this,Ui.CARD,Ui.LINE)); link.setPadding(Ui.dp(this,12),Ui.dp(this,12),Ui.dp(this,12),Ui.dp(this,12)); link.setText(Store.p(this).getString("link","")); v.addView(link);
    btn(v,"Sync",this::sync);
    btn(v,"Keyboard settings",()->startActivity(new Intent("android.settings.INPUT_METHOD_SETTINGS")));
    btn(v,"Bubble and auto caption settings",()->startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS")));
    EditText per=new EditText(this); per.setInputType(2); per.setHint("Posts per day"); per.setText(String.valueOf(Store.p(this).getInt("per",3))); per.setTextColor(Ui.TEXT); v.addView(per);
    btn(v,"Set schedule start date",()->{ java.util.Calendar k=java.util.Calendar.getInstance();
      new DatePickerDialog(this,(d,y,mo,day)->{ java.util.Calendar x=java.util.Calendar.getInstance(); x.set(y,mo,day,12,0);
        int n=3; try { n=Math.max(1,Integer.parseInt(per.getText().toString())); } catch(Exception e){}
        Store.p(this).edit().putLong("start",x.getTimeInMillis()).putInt("per",n).putInt("base",Store.complete(this)).apply(); refresh(); },k.get(1),k.get(2),k.get(5)).show(); });
    btn(v,"Error log",()->{ String l=Store.p(this).getString("log","Empty");
      new AlertDialog.Builder(this).setTitle("Error log").setMessage(l).setPositiveButton("Copy",(d,w)->((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("log",l))).setNegativeButton("Close",null).show(); });
    status=Ui.text(this,"",16,Ui.TEXT); v.addView(status);
    btn(v,"Share current post to Instagram",()->{
      if(Store.done(this,Store.at(this))) new AlertDialog.Builder(this).setMessage("Already posted. Share again?").setPositiveButton("Yes",(d,w)->Store.share(this)).setNegativeButton("No",null).show();
      else Store.share(this); });
    btn(v,"Jump to next pending",()->{ Store.next(this); refresh(); });
    TextView h=Ui.text(this,"Grid preview, newest first. Tap to select, hold to mark.",12,Ui.MUTED); v.addView(h);
    GridView g=new GridView(this); g.setNumColumns(3); g.setHorizontalSpacing(3); g.setVerticalSpacing(3);
    int w=(getResources().getDisplayMetrics().widthPixels-Ui.dp(this,32)-6)/3;
    grid=new BaseAdapter(){
      public int getCount(){ return Store.count(MainActivity.this); }
      public Object getItem(int i){ return i; }
      public long getItemId(int i){ return i; }
      public View getView(int pos,View old,ViewGroup par){ int i=getCount()-1-pos;
        ImageView m=old==null?new ImageView(MainActivity.this):(ImageView)old;
        m.setLayoutParams(new AbsListView.LayoutParams(w,w*4/3)); m.setScaleType(ImageView.ScaleType.CENTER_CROP);
        m.setImageBitmap(Store.thumb(MainActivity.this,i)); m.setAlpha(Store.done(MainActivity.this,i)?0.35f:1f);
        m.setPadding(6,6,6,6); m.setBackgroundColor(i==Store.at(MainActivity.this)?Ui.ACCENT:0); return m; }
    };
    g.setAdapter(grid);
    g.setOnItemClickListener((a,x,pos,id)->{ Store.go(this,grid.getCount()-1-pos); refresh(); });
    g.setOnItemLongClickListener((a,x,pos,id)->{ int i=grid.getCount()-1-pos; Store.mark(this,i,!Store.done(this,i)); refresh(); return true; });
    v.addView(g); setContentView(v);
  }
  void btn(LinearLayout v,String t,Runnable r){ Button b=Ui.button(this,t,t.startsWith("Share")); b.setOnClickListener(x->r.run()); Ui.gap(b,v,-1,-2,0); }
  void refresh(){ status.setText(Store.status(this)+"\n"+Store.plan(this)); grid.notifyDataSetChanged(); }
  public void onResume(){ super.onResume(); refresh(); }
  byte[] get(String u) throws Exception { HttpURLConnection c=(HttpURLConnection)new URL(u).openConnection(); c.setConnectTimeout(20000); c.setReadTimeout(30000);
    if(c.getResponseCode()!=200) throw new IOException("HTTP "+c.getResponseCode());
    try(InputStream in=c.getInputStream()){ ByteArrayOutputStream o=new ByteArrayOutputStream(); byte[] b=new byte[8192]; int n; while((n=in.read(b))>0) o.write(b,0,n); return o.toByteArray(); } }
  void sync(){ String u=link.getText().toString().trim(); status.setText("Syncing…");
    new Thread(()->{ try {
      JSONObject m=new JSONObject(new String(get(u+"?t="+System.currentTimeMillis()),"UTF-8"));
      JSONArray a=m.getJSONArray("posts"); String id=m.getString("id");
      if(!id.equals(Store.p(this).getString("id",""))){
        Store.p(this).edit().clear().putString("id",id).putString("link",u).commit();
        File[] old=getFilesDir().listFiles(); if(old!=null) for(File f:old) f.delete(); }
      String base=u.substring(0,u.lastIndexOf('/')+1);
      for(int i=0;i<a.length();i++){ File f=Store.img(this,i);
        if(!f.exists()){ File t=new File(f.getPath()+".tmp"); Files.write(t.toPath(),get(base+(i+1)+".jpg")); if(!t.renameTo(f)) throw new IOException("Save failed"); }
        int k=i+1; runOnUiThread(()->status.setText("Downloaded "+k+"/"+a.length())); }
      Store.p(this).edit().putString("posts",a.toString()).putString("link",u).commit();
      runOnUiThread(this::refresh);
    } catch(Exception e){ runOnUiThread(()->status.setText("Error: "+e.getMessage()+". Tap Sync again.")); } }).start();
  }
}
