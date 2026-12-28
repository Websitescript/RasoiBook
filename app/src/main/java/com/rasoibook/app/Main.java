package com.rasoibook.app;
import android.app.Activity;import android.content.Intent;import android.net.Uri;import android.os.Bundle;import android.util.Base64;import android.webkit.*;
import java.io.*;import org.json.JSONObject;
public class Main extends Activity{
 WebView w;ValueCallback<Uri[]> cb;boolean ready;
 protected void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
  w.getSettings().setJavaScriptEnabled(true);w.getSettings().setDomStorageEnabled(true);
  w.setWebChromeClient(new WebChromeClient(){public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> c,FileChooserParams p){
   if(cb!=null)cb.onReceiveValue(null);cb=c;startActivityForResult(p.createIntent(),1);return true;}});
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
 protected void onActivityResult(int q,int r,Intent d){if(cb!=null){cb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(r,d));cb=null;}}
 public void onBackPressed(){w.evaluateJavascript("back()",v->{if(!"true".equals(v))finish();});}
}
