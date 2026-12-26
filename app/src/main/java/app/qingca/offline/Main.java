package app.qingca.offline;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.*;
import android.widget.*;
import java.io.*;

public class Main extends Activity {
 WebView web;
 ValueCallback<Uri[]> picker;
 volatile boolean writing;
 final File tmp(){return new File(getCacheDir(),"export.png");}
 public void onCreate(Bundle b){
  super.onCreate(b);
  web=new WebView(this);
  FrameLayout root=new FrameLayout(this);
  root.addView(web);
  setContentView(root);
  if(Build.VERSION.SDK_INT>=30){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,i)->{
    android.graphics.Insets a=i.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());
    v.setPadding(a.left,a.top,a.right,a.bottom);return i;
   });
   getWindow().getInsetsController().setSystemBarsAppearance(24,24);
  }
  WebSettings s=web.getSettings();
  s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}
  });
  web.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> result,FileChooserParams params){
    if(picker!=null)picker.onReceiveValue(null);
    picker=result;
    Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*");
    i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/png","image/jpeg","image/webp"});
    try{startActivityForResult(i,1);}catch(Exception ex){picker=null;return false;}
    return true;
   }
  });
  web.addJavascriptInterface(new Export(),"Qingca");
  try(InputStream in=getAssets().open("index.html");ByteArrayOutputStream buf=new ByteArrayOutputStream()){
   byte[] data=new byte[8192];int n;
   while((n=in.read(data))!=-1)buf.write(data,0,n);
   web.loadDataWithBaseURL("https://local.invalid/",buf.toString("UTF-8"),"text/html","UTF-8",null);
  }catch(Exception ex){toast("编辑器加载失败");}
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 String name(){return "Qingca_"+System.currentTimeMillis()+".png";}
 void done(String text){
  tmp().delete();writing=false;
  runOnUiThread(()->{if(!isDestroyed()){toast(text);web.evaluateJavascript("finishExport()",null);}});
 }
 public class Export {
  @JavascriptInterface public boolean chunk(String data,boolean first){
   if(writing||data.length()>262144)return false;
   try(FileOutputStream out=new FileOutputStream(tmp(),!first)){
    out.write(Base64.decode(data,Base64.DEFAULT));return true;
   }catch(Exception ex){tmp().delete();return false;}
  }
  @JavascriptInterface public void save(){
   if(writing)return;
   writing=true;
   if(Build.VERSION.SDK_INT>=29)write(null);
   else runOnUiThread(()->{
    try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/png").putExtra(Intent.EXTRA_TITLE,name()),2);}
    catch(Exception e){done("无法打开保存窗口");}
   });
  }
 }
 void write(Uri dest){
  ContentResolver cr=getContentResolver();Uri uri=dest;
  try{
   if(uri==null){
    ContentValues v=new ContentValues();
    v.put("_display_name",name());v.put("mime_type","image/png");v.put("relative_path","Pictures/Qingca");v.put("is_pending",1);
    uri=cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
   }
   if(uri==null)throw new IOException();
   try(InputStream in=new FileInputStream(tmp());OutputStream out=cr.openOutputStream(uri)){
    byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
   }
   if(dest==null){ContentValues v=new ContentValues();v.put("is_pending",0);if(cr.update(uri,v,null,null)<1)throw new IOException();}
   done(dest==null?"已保存到相册 Qingca":"已保存图片");
  }catch(Exception ex){
   if(dest==null&&uri!=null)try{cr.delete(uri,null,null);}catch(Exception ignored){}
   done("保存失败，请检查可用空间");
  }
 }
 protected void onActivityResult(int code,int status,Intent data){
  super.onActivityResult(code,status,data);
  Uri uri=status==RESULT_OK&&data!=null?data.getData():null;
  if(uri!=null&&!"content".equals(uri.getScheme()))uri=null;
  if(code==1&&picker!=null){picker.onReceiveValue(uri==null?null:new Uri[]{uri});picker=null;}
  if(code==2){final Uri target=uri;if(target==null)done("已取消保存");else new Thread(()->write(target)).start();}
 }
 public void onBackPressed(){web.evaluateJavascript("backKey()",r->{if(!"true".equals(r))moveTaskToBack(true);});}
 protected void onDestroy(){web.destroy();super.onDestroy();}
}
