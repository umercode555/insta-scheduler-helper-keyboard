package com.umer.postboard;
import android.accessibilityservice.AccessibilityService; import android.view.*; import android.view.accessibility.*; import android.widget.*; import android.os.*; import android.graphics.PixelFormat; import android.graphics.drawable.GradientDrawable;
public class Helper extends AccessibilityService {
  TextView bubble; long composer,acted; Handler h=new Handler(Looper.getMainLooper()); Runnable again=this::work;
  public void onServiceConnected(){ Store.log(this,"Helper connected"); }
  public void onAccessibilityEvent(AccessibilityEvent e){
    try {
      AccessibilityNodeInfo root=getRootInActiveWindow();
      if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&root!=null){ if("com.instagram.android".contentEquals(String.valueOf(root.getPackageName()))) show(); else hide(); }
      if(!"com.instagram.android".contentEquals(String.valueOf(e.getPackageName()))||Store.count(this)==0) return;
      int i=Store.at(this);
      if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_CLICKED){
        String t=(e.getText().isEmpty()?String.valueOf(e.getContentDescription()):String.valueOf(e.getText().get(0))).trim();
        if(Store.started(this,i)&&!Store.done(this,i)&&SystemClock.elapsedRealtime()-composer<4000&&(t.equals("Share")||t.equals("Schedule"))){
          Store.finish(this,i,t.equals("Share")?"Published":"Scheduled"); composer=0; Toast.makeText(this,Store.plan(this),1).show(); label(); }
        return; }
      work(); h.removeCallbacks(again); h.postDelayed(again,800);
    } catch(Exception x){ Store.log(this,"Helper error: "+x); }
  }
  AccessibilityNodeInfo find(AccessibilityNodeInfo r,String s){ for(AccessibilityNodeInfo n:r.findAccessibilityNodeInfosByText(s))
    if(s.equalsIgnoreCase(String.valueOf(n.getText()))||s.equalsIgnoreCase(String.valueOf(n.getContentDescription()))) return n; return null; }
  boolean click(AccessibilityNodeInfo n){ while(n!=null&&!n.isClickable()) n=n.getParent(); return n!=null&&n.performAction(AccessibilityNodeInfo.ACTION_CLICK); }
  AccessibilityNodeInfo field(AccessibilityNodeInfo n,int depth){ if(n==null||depth>40) return null; String c=String.valueOf(n.getClassName());
    if(n.isEditable()||c.contains("EditText")||c.contains("AutoComplete")) return n;
    for(int k=0;k<n.getChildCount();k++){ AccessibilityNodeInfo f=field(n.getChild(k),depth+1); if(f!=null) return f; } return null; }
  void work(){
    AccessibilityNodeInfo r=getRootInActiveWindow(); if(r==null||!"com.instagram.android".contentEquals(String.valueOf(r.getPackageName()))) return;
    label(); int i=Store.at(this); if(!Store.started(this,i)||Store.done(this,i)) return;
    Store.tick(this);
    int step=Store.p(this).getInt("rs",0); long now=SystemClock.elapsedRealtime();
    if(step<3&&now-acted>700){
      AccessibilityNodeInfo n=step==0?(find(r,"Next")!=null?find(r,"Ratio"):null):find(r,step==1?"Portrait":"Done");
      if(n!=null&&click(n)){ acted=now; Store.p(this).edit().putInt("rs",step+1).apply(); Store.log(this,"Ratio step "+(step+1)+" ok"); h.postDelayed(again,900); return; } }
    if(r.findAccessibilityNodeInfosByText("New post").isEmpty()) return;
    composer=now;
    AccessibilityNodeInfo f=field(r,0);
    if(f==null){ Store.log(this,"Caption: no text field visible. Tap caption box."); return; }
    String t=f.getText()==null?"":f.getText().toString();
    if(!t.isEmpty()&&!t.startsWith("Add a caption")) return;
    Bundle b=new Bundle(); b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,Store.posts(this).optString(i));
    boolean ok=f.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);
    Store.log(this,"Caption set="+ok+" class="+f.getClassName()+" id="+f.getViewIdResourceName()+" editable="+f.isEditable());
    if(ok) h.postDelayed(()->{ AccessibilityNodeInfo w=getRootInActiveWindow(); if(w!=null){ AccessibilityNodeInfo o=find(w,"OK"); if(o!=null) click(o); } },700);
  }
  void label(){ if(bubble==null) return; int n=Store.planned(this); bubble.setText((Store.at(this)+1)+"/"+Store.count(this)+(Store.p(this).getLong("start",0)==0?"":"\n"+Store.date(this,n))); }
  void show(){ if(bubble!=null||Store.count(this)==0) return;
    bubble=Ui.text(this,"",12,Ui.TEXT); bubble.setGravity(Gravity.CENTER);
    GradientDrawable g=new GradientDrawable(); g.setShape(GradientDrawable.OVAL); g.setColor(Ui.CARD); g.setStroke(Ui.dp(this,3),Ui.ACCENT); bubble.setBackground(g); bubble.setElevation(Ui.dp(this,8));
    final WindowManager w=(WindowManager)getSystemService(WINDOW_SERVICE);
    final WindowManager.LayoutParams p=new WindowManager.LayoutParams(Ui.dp(this,68),Ui.dp(this,68),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
    p.gravity=Gravity.TOP|Gravity.LEFT; p.x=Store.p(this).getInt("bx",getResources().getDisplayMetrics().widthPixels-Ui.dp(this,72)); p.y=Store.p(this).getInt("by",Ui.dp(this,320));
    bubble.setOnTouchListener(new View.OnTouchListener(){ float dx,dy; int x,y; boolean moved;
      public boolean onTouch(View v,MotionEvent m){
        if(m.getAction()==0){ dx=m.getRawX(); dy=m.getRawY(); x=p.x; y=p.y; moved=false; }
        else if(m.getAction()==2){ float a=m.getRawX()-dx,c=m.getRawY()-dy; if(Math.abs(a)+Math.abs(c)>Ui.dp(Helper.this,8)) moved=true; if(moved){ p.x=x+(int)a; p.y=y+(int)c; w.updateViewLayout(v,p); } }
        else if(m.getAction()==1){ if(moved){ int sw=getResources().getDisplayMetrics().widthPixels; p.x=p.x+v.getWidth()/2<sw/2?0:sw-v.getWidth(); w.updateViewLayout(v,p); Store.p(Helper.this).edit().putInt("bx",p.x).putInt("by",p.y).apply(); }
          else { if(Store.done(Helper.this,Store.at(Helper.this))) Store.next(Helper.this); if(!Store.done(Helper.this,Store.at(Helper.this))) Store.share(Helper.this); label(); } }
        return true; } });
    w.addView(bubble,p); label(); }
  void hide(){ if(bubble!=null){ ((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(bubble); bubble=null; } }
  public void onInterrupt(){}
  public void onDestroy(){ hide(); super.onDestroy(); }
}
