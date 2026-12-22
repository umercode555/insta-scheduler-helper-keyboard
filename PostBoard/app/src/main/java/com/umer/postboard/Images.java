package com.umer.postboard;
import android.content.*; import android.database.*; import android.net.Uri; import android.os.ParcelFileDescriptor;
import java.io.*;
public class Images extends ContentProvider {
  File f(Uri u){ String n=u.getLastPathSegment(); if(n==null||!n.matches("\\d+\\.jpg")) throw new SecurityException(); return new File(getContext().getFilesDir(),n); }
  public boolean onCreate(){ return true; }
  public String getType(Uri u){ return "image/jpeg"; }
  public ParcelFileDescriptor openFile(Uri u,String m) throws FileNotFoundException { return ParcelFileDescriptor.open(f(u),ParcelFileDescriptor.MODE_READ_ONLY); }
  public Cursor query(Uri u,String[] a,String b,String[] c,String d){ MatrixCursor m=new MatrixCursor(new String[]{"_display_name","_size"}); m.addRow(new Object[]{f(u).getName(),f(u).length()}); return m; }
  public Uri insert(Uri u,ContentValues v){ return null; }
  public int delete(Uri u,String s,String[] a){ return 0; }
  public int update(Uri u,ContentValues v,String s,String[] a){ return 0; }
}
