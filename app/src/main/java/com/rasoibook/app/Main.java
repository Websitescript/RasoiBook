package com.rasoibook.app;
import android.app.Activity;import android.content.Intent;import android.net.Uri;import android.os.Bundle;import android.util.Base64;import android.webkit.*;
import java.io.*;import org.json.JSONObject;
public class Main extends Activity{
 WebView w;ValueCallback<Uri[]> cb;boolean ready;
 protected void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);w.addJavascriptInterface(this,"Android");
  w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);
  w.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
   if(cb!=null)cb.onReceiveValue(null);cb=c;shot=null;Intent in=p.createIntent().setType("*/*");in.removeExtra(Intent.EXTRA_MIME_TYPES);
   if(p.isCaptureEnabled()&&android.os.Build.VERSION.SDK_INT>=29){shot=getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,new android.content.ContentValues());in=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).putExtra(android.provider.MediaStore.EXTRA_OUTPUT,shot);}
   try{startActivityForResult(in,1);}catch(Exception e){cb.onReceiveValue(null);cb=null;}return true;}
   public void onShowCustomView(android.view.View v,CustomViewCallback c){full=v;setContentView(v);}
   public void onHideCustomView(){full=null;setContentView(w);}});
  w.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception e){}return true;}
   public void onPageFinished(WebView v,String u){ready=true;share(getIntent());}});
  try{InputStream in=getAssets().open("index.html");w.loadDataWithBaseURL("https://rasoibook.local/",read(in,"UTF-8"),"text/html","UTF-8",null);}catch(Exception e){}}
 byte[] bytes(InputStream in)throws IOException{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] x=new byte[8192];int n;while((n=in.read(x))>0)o.write(x,0,n);in.close();return o.toByteArray();}
 String read(InputStream in,String c)throws IOException{return new String(bytes(in),c);}
 void share(Intent i){if(!Intent.ACTION_SEND.equals(i.getAction()))return;
  try{Uri u=i.getParcelableExtra(Intent.EXTRA_STREAM);String js;
   if(u!=null)js="addImage('data:"+getContentResolver().getType(u)+";base64,"+Base64.encodeToString(bytes(getContentResolver().openInputStream(u)),Base64.NO_WRAP)+"')";
   else js="addLink("+JSONObject.quote(i.getStringExtra(Intent.EXTRA_TEXT))+")";
   w.evaluateJavascript(js,null);i.setAction(null);}catch(Exception e){}}
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if(ready)share(i);}
 protected void onActivityResult(int q,int r,Intent d){if(cb!=null){Uri[] x=shot==null?WebChromeClient.FileChooserParams.parseResult(r,d):r==RESULT_OK?new Uri[]{shot}:null;
  if(shot!=null&&r!=RESULT_OK)getContentResolver().delete(shot,null,null);cb.onReceiveValue(x);cb=null;}}
@JavascriptInterface public boolean backup(String json){if(android.os.Build.VERSION.SDK_INT<29)return false;
  android.content.SharedPreferences pr=getPreferences(0);
  for(int t=0;t<2;t++)try{String k=pr.getString("b",null);Uri u;if(k==null){android.content.ContentValues v=new android.content.ContentValues();v.put("_display_name","RasoiBook-backup.json");v.put("mime_type","application/json");
    u=getContentResolver().insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);pr.edit().putString("b",u.toString()).apply();}else u=Uri.parse(k);
   try(OutputStream o=getContentResolver().openOutputStream(u,"wt")){o.write(json.getBytes("UTF-8"));}return true;}catch(Exception e){pr.edit().remove("b").apply();}
  return false;}
 public void onBackPressed(){w.evaluateJavascript("back()",v->{if(!"true".equals(v))finish();});}
}
