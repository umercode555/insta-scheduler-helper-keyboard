package com.umer.postboard;
import android.inputmethodservice.InputMethodService; import android.view.*; import android.view.inputmethod.*; import android.widget.*;
public class Keyboard extends InputMethodService {
  TextView status,caption; ImageView pic;
  public View onCreateInputView(){
    LinearLayout v=new LinearLayout(this); v.setOrientation(1); v.setBackgroundColor(0xff1f1f1f); v.setPadding(16,16,16,16);
    status=new TextView(this); status.setTextColor(-1); v.addView(status);
    LinearLayout r=new LinearLayout(this); pic=new ImageView(this); r.addView(pic,240,300);
    caption=new TextView(this); caption.setTextColor(-1); caption.setMaxLines(9); caption.setPadding(16,0,0,0); r.addView(caption); v.addView(r);
    LinearLayout a=row(v), b=row(v);
    key(a,"Paste caption",()->{ InputConnection ic=getCurrentInputConnection(); if(ic!=null && Store.count(this)>0) ic.commitText(Store.posts(this).optString(Store.at(this)),1); });
    key(a,"Done ✓",()->{ if(Store.count(this)>0){ Store.mark(this,Store.at(this),true); Store.next(this); } });
    key(a,"Share",()->{ if(Store.done(this,Store.at(this))) Toast.makeText(this,"Already done! Use app.",1).show(); else Store.share(this); });
    key(b,"◀",()->Store.go(this,Store.at(this)-1));
    key(b,"Undo ✓",()->Store.mark(this,Store.at(this),false));
    key(b,"▶",()->Store.go(this,Store.at(this)+1));
    key(b,"⌨",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
    show(); return v;
  }
  LinearLayout row(LinearLayout v){ LinearLayout r=new LinearLayout(this); v.addView(r); return r; }
  void key(LinearLayout r,String t,Runnable x){ Button k=new Button(this); k.setText(t); k.setOnClickListener(z->{ x.run(); show(); }); r.addView(k,new LinearLayout.LayoutParams(0,-2,1)); }
  void show(){ status.setText(Store.status(this)); boolean has=Store.count(this)>0;
    caption.setText(has?Store.posts(this).optString(Store.at(this)):""); pic.setImageBitmap(has?Store.thumb(this,Store.at(this)):null); }
  public void onStartInputView(EditorInfo i,boolean r){ show(); }
}
