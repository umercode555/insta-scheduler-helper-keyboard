package com.umer.postboard;
import android.content.Context; import android.graphics.drawable.*; import android.content.res.ColorStateList; import android.widget.*; import android.view.*;
class Ui {
  static final int BG=0xff0e0f12, CARD=0xff17191e, LINE=0xff2a2d35, TEXT=0xffeceef2, MUTED=0xff9298a5, ACCENT=0xff8ab4f8;
  static int dp(Context c,int v){ return Math.round(v*c.getResources().getDisplayMetrics().density); }
  static Drawable box(Context c,int fill,int line){ GradientDrawable g=new GradientDrawable(); g.setColor(fill); g.setCornerRadius(dp(c,12)); g.setStroke(dp(c,1),line);
    return new RippleDrawable(ColorStateList.valueOf(0x33ffffff),g,null); }
  static Button button(Context c,String t,boolean primary){ Button b=new Button(c); b.setText(t); b.setAllCaps(false); b.setTextSize(14); b.setStateListAnimator(null);
    b.setTextColor(primary?BG:TEXT); b.setBackground(box(c,primary?ACCENT:CARD,primary?ACCENT:LINE)); b.setMinHeight(dp(c,48)); b.setMinimumHeight(dp(c,48)); b.setPadding(dp(c,8),0,dp(c,8),0); return b; }
  static TextView text(Context c,String t,int size,int color){ TextView v=new TextView(c); v.setText(t); v.setTextSize(size); v.setTextColor(color); v.setPadding(0,dp(c,6),0,dp(c,6)); return v; }
  static void gap(View v,LinearLayout parent,int w,int h,float weight){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h,weight); int m=dp(v.getContext(),4); p.setMargins(m,m,m,m); parent.addView(v,p); }
}
