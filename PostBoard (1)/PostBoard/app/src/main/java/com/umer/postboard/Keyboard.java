package com.umer.postboard;
import android.inputmethodservice.InputMethodService; import android.view.*; import android.view.inputmethod.*; import android.widget.*;
public class Keyboard extends InputMethodService {
  TextView status,caption; ImageView pic;
  public View onCreateInputView(){
    LinearLayout v=new LinearLayout(this); v.setOrientation(1); v.setBackgroundColor(Ui.BG); v.setPadding(Ui.dp(this,8),Ui.dp(this,8),Ui.dp(this,8),Ui.dp(this,12));
    status=Ui.text(this,"",13,Ui.MUTED); v.addView(status);
    LinearLayout r=new LinearLayout(this); pic=new ImageView(this); r.addView(pic,Ui.dp(this,84),Ui.dp(this,112)); pic.setScaleType(ImageView.ScaleType.CENTER_CROP);
    caption=new TextView(this); caption.setTextColor(Ui.TEXT); caption.setMaxLines(6); caption.setPadding(Ui.dp(this,12),0,0,0); r.addView(caption); v.addView(r);
    LinearLayout a=row(v), b=row(v);
    key(a,"Paste caption",()->{ InputConnection ic=getCurrentInputConnection(); if(ic!=null && Store.count(this)>0) ic.commitText(Store.posts(this).optString(Store.at(this)),1); });
    key(a,"Mark posted",()->{ if(Store.count(this)>0){ Store.mark(this,Store.at(this),true); Store.next(this); } });
    key(a,"Share",()->{ if(Store.done(this,Store.at(this))) Toast.makeText(this,"Already posted. Use app.",1).show(); else Store.share(this); });
    key(b,"Previous",()->Store.go(this,Store.at(this)-1));
    key(b,"Undo",()->Store.mark(this,Store.at(this),false));
    key(b,"Next",()->Store.go(this,Store.at(this)+1));
    key(b,"Keyboard",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
    show(); return v;
  }
  LinearLayout row(LinearLayout v){ LinearLayout r=new LinearLayout(this); v.addView(r); return r; }
  void key(LinearLayout r,String t,Runnable x){ Button k=Ui.button(this,t,t.equals("Paste caption")); k.setOnClickListener(z->{ x.run(); show(); }); Ui.gap(k,r,0,-2,1); }
  void show(){ status.setText(Store.status(this)); boolean has=Store.count(this)>0;
    caption.setText(has?Store.posts(this).optString(Store.at(this)):""); pic.setImageBitmap(has?Store.thumb(this,Store.at(this)):null); pic.setAlpha(0.3f); pic.animate().alpha(1).setDuration(180); }
  public void onStartInputView(EditorInfo i,boolean r){ show(); }
}
