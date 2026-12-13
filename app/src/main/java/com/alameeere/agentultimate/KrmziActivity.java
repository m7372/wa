package com.alameeere.agentultimate;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/** مكتبة قرمزي للمسلسلات التركية: واجهة HTML محلية + جلب البيانات واستخراج البث من جهة Java. */
public class KrmziActivity extends Activity {
    private WebView web;
    private final ExecutorService pool=Executors.newFixedThreadPool(6);

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        int bg=Color.rgb(10,13,20);
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
        web=new WebView(this);web.setBackgroundColor(bg);
        setContentView(web);
        web.setOnApplyWindowInsetsListener((v,ins)->{
            int l,t,r,bt;
            if(Build.VERSION.SDK_INT>=30){android.graphics.Insets i=ins.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());l=i.left;t=i.top;r=i.right;bt=i.bottom;}
            else{l=ins.getSystemWindowInsetLeft();t=ins.getSystemWindowInsetTop();r=ins.getSystemWindowInsetRight();bt=ins.getSystemWindowInsetBottom();}
            v.setPadding(l,t,r,bt);return ins;
        });
        WebSettings ws=web.getSettings();
        ws.setJavaScriptEnabled(true);ws.setDomStorageEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        ws.setJavaScriptCanOpenWindowsAutomatically(false);ws.setSupportMultipleWindows(true);
        ws.setUserAgentString(ws.getUserAgentString().replace("; wv",""));
        web.addJavascriptInterface(new Bridge(),"K");
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
                // روابط داخل صفحات السيرفرات (إعلانات) لا تفتح خارج المكتبة
                return !r.getUrl().toString().startsWith("file:///android_asset/");
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onCreateWindow(WebView v,boolean d,boolean g,android.os.Message m){return false;}
        });
        web.loadUrl("file:///android_asset/krmzi.html");
    }

    private void callback(String id,boolean ok,String data){
        String js="window.__kcb&&window.__kcb("+JSONObject.quote(id)+","+ok+","+JSONObject.quote(data==null?"":data)+")";
        runOnUiThread(()->{if(web!=null)web.evaluateJavascript(js,null);});
    }

    private class Bridge{
        @JavascriptInterface public void get(String id,String url){
            pool.execute(()->{try{callback(id,true,KrmziResolver.get(url,null));}catch(Exception e){callback(id,false,String.valueOf(e.getMessage()));}});
        }
        @JavascriptInterface public void resolve(String id,String embed,String referer){
            pool.execute(()->{JSONObject r=KrmziResolver.resolve(embed,referer==null||referer.isEmpty()?null:referer);callback(id,true,r.toString());});
        }
        @JavascriptInterface public void play(String json){
            runOnUiThread(()->{Intent i=new Intent(KrmziActivity.this,KrmziPlayerActivity.class);i.putExtra("data",json);startActivity(i);});
        }
        @JavascriptInterface public void close(){runOnUiThread(KrmziActivity.this::finish);}
    }

    @Override public void onBackPressed(){
        if(web==null){super.onBackPressed();return;}
        web.evaluateJavascript("window.kBack?kBack():false",v->{if(!"true".equals(v))finish();});
    }
    @Override protected void onPause(){super.onPause();if(web!=null)web.onPause();}
    @Override protected void onResume(){super.onResume();if(web!=null){web.onResume();web.evaluateJavascript("window.kResume&&kResume()",null);}}
    @Override protected void onDestroy(){pool.shutdownNow();if(web!=null){web.destroy();web=null;}super.onDestroy();}
}
