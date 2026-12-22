package com.umer.postboard;
import android.accessibilityservice.AccessibilityService; import android.view.*; import android.view.accessibility.*; import android.widget.*; import android.os.*; import android.graphics.PixelFormat;
public class Helper extends AccessibilityService {
  Button bubble; long composer;
  public void onAccessibilityEvent(AccessibilityEvent e){
    AccessibilityNodeInfo root=getRootInActiveWindow(); String pkg=String.valueOf(e.getPackageName());
    boolean insta=pkg.equals("com.instagram.android");
    if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && root!=null){
      if("com.instagram.android".contentEquals(String.valueOf(root.getPackageName()))) show(); else hide(); }
    if(!insta || Store.count(this)==0) return;
    int i=Store.at(this);
    if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_CLICKED){
      String t=(e.getText().isEmpty()?String.valueOf(e.getContentDescription()):String.valueOf(e.getText().get(0))).trim();
      if(Store.started(this,i) && !Store.done(this,i) && SystemClock.elapsedRealtime()-composer<4000 && (t.equals("Share")||t.equals("Schedule"))){
        String kind=t.equals("Share")?"Published":"Scheduled";
        Store.finish(this,i,kind); composer=0; Toast.makeText(this,"Post "+(i+1)+": "+kind,1).show(); label(); }
      return; }
    if(root==null) return;
    if(!root.findAccessibilityNodeInfosByText("New post").isEmpty()) composer=SystemClock.elapsedRealtime();
    if(bubble!=null) label();
    if(!Store.started(this,i)||Store.done(this,i)) return;
    for(AccessibilityNodeInfo n:root.findAccessibilityNodeInfosByText("Add a caption")){
      if(!n.isEditable()) continue;
      Bundle b=new Bundle(); b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,Store.posts(this).optString(i));
      if(n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b))new Handler(Looper.getMainLooper()).postDelayed(this::ok,700);
      break; }
  }
  void ok(){ AccessibilityNodeInfo r=getRootInActiveWindow(); if(r==null) return;
    for(AccessibilityNodeInfo n:r.findAccessibilityNodeInfosByText("OK")) if("OK".contentEquals(String.valueOf(n.getText()))){
      while(n!=null&&!n.isClickable()) n=n.getParent(); if(n!=null) n.performAction(AccessibilityNodeInfo.ACTION_CLICK); return; } }
  void label(){ if(bubble!=null) bubble.setText((Store.at(this)+1)+"/"+Store.count(this)+"\n"+(Store.started(this,Store.at(this))&&!Store.done(this,Store.at(this))?"Finish":"Share")); }
  void show(){ if(bubble!=null||Store.count(this)==0) return;
    bubble=Ui.button(this,"",true); bubble.setTextSize(12); label();
    bubble.setOnClickListener(v->{ if(Store.done(this,Store.at(this))) Store.next(this);
      if(Store.done(this,Store.at(this))) Toast.makeText(this,"All posts complete",1).show(); else Store.share(this); label(); });
    WindowManager.LayoutParams p=new WindowManager.LayoutParams(Ui.dp(this,64),Ui.dp(this,64),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
    p.gravity=Gravity.END|Gravity.CENTER_VERTICAL;
    ((WindowManager)getSystemService(WINDOW_SERVICE)).addView(bubble,p); }
  void hide(){ if(bubble!=null){ ((WindowManager)getSystemService(WINDOW_SERVICE)).removeView(bubble); bubble=null; } }
  public void onInterrupt(){}
  public void onDestroy(){ hide(); super.onDestroy(); }
}
