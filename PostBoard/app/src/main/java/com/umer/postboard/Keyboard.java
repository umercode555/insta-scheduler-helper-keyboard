package com.umer.postboard;
import android.inputmethodservice.InputMethodService; import android.view.*; import android.view.inputmethod.*; import android.widget.*; import android.os.*; import android.text.InputType;
public class Keyboard extends InputMethodService {
  TextView status; ImageView pic; LinearLayout keys; boolean shift,symbols; Handler h=new Handler(Looper.getMainLooper()); Runnable repeat;
  public View onCreateInputView(){
    LinearLayout v=new LinearLayout(this); v.setOrientation(1); v.setBackgroundColor(Ui.BG); v.setPadding(Ui.dp(this,3),Ui.dp(this,4),Ui.dp(this,3),Ui.dp(this,8));
    LinearLayout top=row(v); top.setGravity(Gravity.CENTER_VERTICAL);
    pic=new ImageView(this); pic.setScaleType(ImageView.ScaleType.CENTER_CROP); top.addView(pic,Ui.dp(this,36),Ui.dp(this,48));
    status=Ui.text(this,"",12,Ui.MUTED); Ui.gap(status,top,0,-2,1);
    LinearLayout a=row(v);
    action(a,"Previous",1,false,()->Store.go(this,Store.at(this)-1));
    action(a,"Paste caption",2.4f,true,()->{ InputConnection c=getCurrentInputConnection(); if(c!=null&&Store.count(this)>0) c.commitText(Store.posts(this).optString(Store.at(this)),1); });
    action(a,"Next",1,false,()->Store.go(this,Store.at(this)+1));
    LinearLayout b=row(v);
    action(b,"Undo",1,false,()->{ int i=Store.at(this); if(!Store.done(this,i)&&i>0&&Store.done(this,i-1)) i--; Store.go(this,i); Store.mark(this,i,false); });
    action(b,"Share post",1,false,()->{ if(Store.done(this,Store.at(this))) Toast.makeText(this,"Already complete. Use app.",1).show(); else Store.share(this); });
    keys=new LinearLayout(this); keys.setOrientation(1); v.addView(keys); build(); show(); return v;
  }
  LinearLayout row(LinearLayout v){ LinearLayout r=new LinearLayout(this); v.addView(r); return r; }
  void action(LinearLayout r,String t,float w,boolean main,Runnable x){ Button k=Ui.button(this,t,main); if(main){ k.setTextSize(16); k.setElevation(Ui.dp(this,6)); }
    k.setOnClickListener(z->{ x.run(); show(); }); Ui.gap(k,r,0,Ui.dp(this,main?52:40),w); }
  Button key(LinearLayout r,String t,float w,Runnable x){ Button k=Ui.button(this,t,false); k.setMinWidth(0); k.setMinimumWidth(0); k.setPadding(0,0,0,0); k.setTextSize(t.length()>1?13:20);
    k.setOnClickListener(z->{ k.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); x.run(); });
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,Ui.dp(this,48),w); int m=Ui.dp(this,2); p.setMargins(m,m,m,m); r.addView(k,p); return k; }
  void type(String s){ InputConnection c=getCurrentInputConnection(); if(c!=null) c.commitText(s,1); if(shift&&!symbols){ shift=false; build(); } }
  void build(){ keys.removeAllViews();
    String[] rows=symbols?new String[]{"1234567890","@#$_&-+()/","*\"':;!?%="}:new String[]{"qwertyuiop","asdfghjkl","zxcvbnm"};
    for(int n=0;n<3;n++){ LinearLayout r=row(keys);
      if(n==2&&!symbols) key(r,shift?"SHIFT":"Shift",1.5f,()->{ shift=!shift; build(); });
      for(char ch:rows[n].toCharArray()){ String s=String.valueOf(shift&&!symbols?Character.toUpperCase(ch):ch); key(r,s,1,()->type(s)); }
      if(n==2){ Button d=key(r,"Del",1.5f,this::delete);
        d.setOnLongClickListener(z->{ repeat=new Runnable(){ public void run(){ if(d.isPressed()){ delete(); h.postDelayed(this,60); } } }; h.post(repeat); return true; }); } }
    LinearLayout r=row(keys);
    key(r,symbols?"ABC":"?123",1.5f,()->{ symbols=!symbols; build(); });
    key(r,",",1,()->type(","));
    key(r,"Switch",1.3f,()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
    key(r,"space",3.7f,()->type(" "));
    key(r,".",1,()->type("."));
    key(r,"Enter",1.5f,this::enter);
  }
  void delete(){ sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL); }
  void enter(){ EditorInfo e=getCurrentInputEditorInfo(); InputConnection c=getCurrentInputConnection(); if(c==null) return;
    int act=e.imeOptions&EditorInfo.IME_MASK_ACTION;
    if((e.inputType&InputType.TYPE_TEXT_FLAG_MULTI_LINE)==0 && act!=EditorInfo.IME_ACTION_NONE && act!=EditorInfo.IME_ACTION_UNSPECIFIED) c.performEditorAction(act); else sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER); }
  void show(){ status.setText(Store.status(this)); pic.setImageBitmap(Store.count(this)>0?Store.thumb(this,Store.at(this)):null); }
  public void onStartInputView(EditorInfo i,boolean r){ show(); }
}
