package com.srmzz3.jarvismobile;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.FrameLayout;
import android.graphics.Typeface;
import android.view.Gravity;
import android.content.Intent;
import android.net.Uri;
public class MainActivity extends Activity {
 private static final String HOME="https://jarvis-command-center-htlc.onrender.com/login";
 private static final String HOST="jarvis-command-center-htlc.onrender.com";
 private WebView web; private TextView status; private FrameLayout root; private LinearLayout offline; private boolean pageFailed=false;
 @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(Color.rgb(7,17,31));getWindow().setNavigationBarColor(Color.rgb(7,17,31));buildLayout();configureWebView();if(state==null)web.loadUrl(HOME);else web.restoreState(state);updateNetworkStatus();}
 private void buildLayout(){
  root=new FrameLayout(this);root.setBackgroundColor(Color.rgb(7,17,31));
  LinearLayout shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);
  LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(dp(18),dp(10),dp(14),dp(10));top.setBackgroundColor(Color.rgb(8,20,36));
  TextView brand=new TextView(this);brand.setText("J A R V I S");brand.setTextColor(Color.rgb(111,224,248));brand.setTextSize(15);brand.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));top.addView(brand,new LinearLayout.LayoutParams(0,dp(42),1));
  status=new TextView(this);status.setText("CONECTANDO");status.setTextColor(Color.rgb(133,164,187));status.setTextSize(9);top.addView(status);
  Button refresh=new Button(this);refresh.setText("↻");refresh.setTextColor(Color.rgb(111,224,248));refresh.setBackgroundColor(Color.TRANSPARENT);refresh.setOnClickListener(v->{showWeb();web.reload();});top.addView(refresh,new LinearLayout.LayoutParams(dp(46),dp(42)));
  shell.addView(top);View line=new View(this);line.setBackgroundColor(Color.rgb(28,68,91));shell.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
  web=new WebView(this);shell.addView(web,new LinearLayout.LayoutParams(-1,0,1));root.addView(shell);createOfflineView();setContentView(root);
 }
 private void createOfflineView(){
  offline=new LinearLayout(this);offline.setOrientation(LinearLayout.VERTICAL);offline.setGravity(Gravity.CENTER);offline.setPadding(dp(30),dp(30),dp(30),dp(30));offline.setBackgroundColor(Color.rgb(7,17,31));
  TextView title=new TextView(this);title.setText("JARVIS");title.setTextColor(Color.rgb(111,224,248));title.setTextSize(28);title.setTypeface(Typeface.DEFAULT_BOLD);title.setGravity(Gravity.CENTER);offline.addView(title);
  TextView message=new TextView(this);message.setText("Não foi possível conectar ao núcleo online. Verifique sua internet e tente novamente.");message.setTextColor(Color.rgb(166,185,204));message.setTextSize(14);message.setGravity(Gravity.CENTER);message.setPadding(0,dp(18),0,dp(22));offline.addView(message);
  Button retry=new Button(this);retry.setText("TENTAR NOVAMENTE");retry.setOnClickListener(v->{showWeb();web.loadUrl(HOME);});offline.addView(retry);offline.setVisibility(View.GONE);root.addView(offline,new FrameLayout.LayoutParams(-1,-1));
 }
 private void configureWebView(){
  CookieManager cookies=CookieManager.getInstance();cookies.setAcceptCookie(true);cookies.setAcceptThirdPartyCookies(web,false);
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMediaPlaybackRequiresUserGesture(true);s.setUserAgentString(s.getUserAgentString()+" JARVISAndroid/1.0");
  web.setBackgroundColor(Color.rgb(7,17,31));web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){Uri uri=request.getUrl();if("https".equals(uri.getScheme())&&(HOST.equals(uri.getHost())||uri.getHost().endsWith(".onrender.com")))return false;if("https".equals(uri.getScheme())){startActivity(new Intent(Intent.ACTION_VIEW,uri));return true;}return true;}
   @Override public void onPageStarted(WebView view,String url,Bitmap icon){pageFailed=false;status.setText("CONECTANDO");}
   @Override public void onPageFinished(WebView view,String url){CookieManager.getInstance().flush();if(!pageFailed){showWeb();status.setText(isOnline()?"ONLINE":"OFFLINE");}}
   @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){if(request.isForMainFrame()){pageFailed=true;status.setText("SEM CONEXÃO");showOffline();}}
  });
 }
 private boolean isOnline(){ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=cm.getActiveNetwork();NetworkCapabilities c=n==null?null:cm.getNetworkCapabilities(n);return c!=null&&c.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);}
 private void updateNetworkStatus(){if(status!=null)status.setText(isOnline()?"ONLINE":"OFFLINE");}
 private void showOffline(){web.setVisibility(View.GONE);offline.setVisibility(View.VISIBLE);}
 private void showWeb(){offline.setVisibility(View.GONE);web.setVisibility(View.VISIBLE);}
 private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);if(web!=null)web.saveState(out);}
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){if(web!=null){web.stopLoading();web.destroy();web=null;}super.onDestroy();}
}
