package com.umer.postboard;
import android.inputmethodservice.InputMethodService; import android.view.*; import android.view.inputmethod.*; import android.widget.*; import android.os.*; import android.text.InputType;
public class Keyboard extends InputMethodService {
  TextView stats,chip; ImageView pic; LinearLayout keys,pill; boolean shift,symbols; Handler h=new Handler(Looper.getMainLooper()); Runnable repeat;
  public View onCreateInputView(){
    LinearLayout v=new LinearLayout(this); v.setOrientation(1); v.setBackgroundColor(0xff1f2021); v.setPadding(Ui.dp(this,3),Ui.dp(this,4),Ui.dp(this,3),Ui.dp(this,8));
    stats=Ui.text(this,"",11,Ui.MUTED); stats.setGravity(Gravity.CENTER); v.addView(stats);
    pill=new LinearLayout(this); pill.setGravity(Gravity.CENTER_VERTICAL); pill.setBackground(Ui.box(this,0xff37383a,0xff37383a)); pill.setPadding(Ui.dp(this,10),Ui.dp(this,4),Ui.dp(this,14),Ui.dp(this,4));
    pic=new ImageView(this); pic.setScaleType(ImageView.ScaleType.CENTER_CROP); pill.addView(pic,Ui.dp(this,33),Ui.dp(this,44));
    chip=Ui.text(this,"",14,Ui.TEXT); chip.setSingleLine(); chip.setEllipsize(android.text.TextUtils.TruncateAt.END); chip.setMaxWidth(Ui.dp(this,230)); chip.setPadding(Ui.dp(this,10),0,0,0); pill.addView(chip);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,Ui.dp(this,52)); p.gravity=Gravity.CENTER_HORIZONTAL; p.bottomMargin=Ui.dp(this,6); v.addView(pill,p);
    pill.setOnClickListener(z->{ if(Store.count(this)==0) return; if(captionMode()) paste(); else { if(Store.done(this,Store.at(this))) Store.next(this); if(!Store.done(this,Store.at(this))) Store.share(this); } show(); });
    pill.setOnLongClickListener(z->{ Store.next(this); show(); return true; });
    keys=new LinearLayout(this); keys.setOrientation(1); v.addView(keys); build(); show(); return v;
  }
  boolean captionMode(){ EditorInfo e=getCurrentInputEditorInfo(); int i=Store.at(this); return e!=null&&"com.instagram.android".equals(e.packageName)&&Store.started(this,i)&&!Store.done(this,i); }
  void paste(){ InputConnection c=getCurrentInputConnection(); if(c!=null) c.commitText(Store.posts(this).optString(Store.at(this)),1); }
  LinearLayout row(LinearLayout v){ LinearLayout r=new LinearLayout(this); v.addView(r); return r; }
  Button key(LinearLayout r,String t,float w,Runnable x){ Button k=Ui.button(this,t,t.equals("\u21b5")); if(!t.equals("\u21b5")) k.setBackground(Ui.box(this,0xff37383a,0xff37383a)); k.setMinWidth(0); k.setMinimumWidth(0); k.setPadding(0,0,0,0); k.setTextSize(t.length()>1?13:20);
    k.setOnClickListener(z->{ k.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); x.run(); });
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,Ui.dp(this,48),w); int m=Ui.dp(this,2); p.setMargins(m,m,m,m); r.addView(k,p); return k; }
  void type(String s){ InputConnection c=getCurrentInputConnection(); if(c!=null) c.commitText(s,1); if(shift&&!symbols){ shift=false; build(); } }
  void build(){ keys.removeAllViews();
    String[] rows=symbols?new String[]{"1234567890","@#$_&-+()/","*\"':;!?%="}:new String[]{"qwertyuiop","asdfghjkl","zxcvbnm"};
    for(int n=0;n<3;n++){ LinearLayout r=row(keys);
      if(n==2&&!symbols) key(r,shift?"\u2b06":"\u21e7",1.5f,()->{ shift=!shift; build(); });
      for(char ch:rows[n].toCharArray()){ String s=String.valueOf(shift&&!symbols?Character.toUpperCase(ch):ch); key(r,s,1,()->type(s)); }
      if(n==2){ Button d=key(r,"\u232b",1.5f,this::delete);
        d.setOnLongClickListener(z->{ repeat=new Runnable(){ public void run(){ if(d.isPressed()){ delete(); h.postDelayed(this,60); } } }; h.post(repeat); return true; }); } }
    LinearLayout r=row(keys);
    key(r,symbols?"ABC":"?123",1.5f,()->{ symbols=!symbols; build(); });
    key(r,",",1,()->type(","));
    key(r,"Switch",1.3f,()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
    key(r,"space",3.7f,()->type(" "));
    key(r,".",1,()->type("."));
    key(r,"\u21b5",1.5f,this::enter);
  }
  void delete(){ sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL); }
  void enter(){ EditorInfo e=getCurrentInputEditorInfo(); InputConnection c=getCurrentInputConnection(); if(c==null) return;
    int act=e.imeOptions&EditorInfo.IME_MASK_ACTION;
    if((e.inputType&InputType.TYPE_TEXT_FLAG_MULTI_LINE)==0 && act!=EditorInfo.IME_ACTION_NONE && act!=EditorInfo.IME_ACTION_UNSPECIFIED) c.performEditorAction(act); else sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER); }
  void show(){ if(stats==null) return; stats.setText(Store.stats(this));
    if(Store.count(this)==0){ chip.setText("Sync in PostBoard app"); pic.setVisibility(View.GONE); return; }
    if(Store.done(this,Store.at(this))) Store.next(this);
    int i=Store.at(this); boolean c=captionMode(); pic.setVisibility(c?View.GONE:View.VISIBLE); pic.setImageBitmap(Store.thumb(this,i));
    chip.setText(c?Store.posts(this).optString(i):Store.done(this,i)?"All posts complete":"Post "+(i+1)); }
  public void onStartInputView(EditorInfo e,boolean r){ Store.tick(this); show(); InputConnection c=getCurrentInputConnection();
    if(c==null||!captionMode()) return;
    String hint=String.valueOf(e.hintText); CharSequence before=c.getTextBeforeCursor(1,0),after=c.getTextAfterCursor(1,0);
    Store.log(this,"Keyboard in Instagram, hint="+hint);
    if(hint.toLowerCase().contains("caption")&&android.text.TextUtils.isEmpty(before)&&android.text.TextUtils.isEmpty(after)){ paste(); Store.log(this,"Keyboard pasted caption"); } }
}
