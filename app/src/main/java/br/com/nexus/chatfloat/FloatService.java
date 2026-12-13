package br.com.nexus.chatfloat;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.webkit.*;
import android.widget.*;

/** A single on-demand WebView in a foreground, user-visible overlay. */
public final class FloatService extends Service {
    private static final String CHANNEL="nexus_chat_window", STOP="br.com.nexus.chatfloat.STOP";
    private static final int NOTIFICATION_ID=41, PURPLE=0xFFA78BFA, BG=0xFF171820, FG=0xFFF5F3FA;
    private WindowManager wm;
    private WindowManager.LayoutParams lp;
    private FrameLayout root;
    private FrameLayout webSlot;
    private LinearLayout body;
    private WebView web;
    private ProgressBar progress;
    private TextView status, focusButton;
    private boolean attached, typing;
    private int screenW,screenH;
    private int dp(float n) {return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public int onStartCommand(Intent intent,int flags,int startId) {
        if(intent!=null && STOP.equals(intent.getAction())) {stopSelf(); return START_NOT_STICKY;}
        if(!Settings.canDrawOverlays(this)) {stopSelf(); return START_NOT_STICKY;}
        startForeground(NOTIFICATION_ID,notification());
        if(!attached) {
            try {createWindow();} catch(RuntimeException e) {Toast.makeText(this,"Falha ao abrir a janela. Verifique a permissão e o Android System WebView.",Toast.LENGTH_LONG).show(); stopSelf();}
        }
        return START_NOT_STICKY;
    }
    private Notification notification() {
        NotificationManager nm=getSystemService(NotificationManager.class);
        NotificationChannel ch=new NotificationChannel(CHANNEL,"Janela do Nexus",NotificationManager.IMPORTANCE_LOW);
        ch.setShowBadge(false); nm.createNotificationChannel(ch);
        PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,FloatService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent main=PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this,CHANNEL).setSmallIcon(br.com.nexus.chatfloat.R.drawable.ic_nexus).setContentTitle("Nexus Chat Float ativo").setContentText("Chat disponível sobre seus aplicativos").setContentIntent(main).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false).addAction(new Notification.Action.Builder(null,"Fechar janela",stop).build()).build();
    }
    private void screenBounds() {
        if(Build.VERSION.SDK_INT>=30) {
            WindowMetrics metrics=wm.getCurrentWindowMetrics(); Rect b=metrics.getBounds();
            Insets i=metrics.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            screenW=Math.max(1,b.width()-i.left-i.right); screenH=Math.max(1,b.height()-i.top-i.bottom);
        } else {
            Point p=new Point(); wm.getDefaultDisplay().getSize(p); screenW=p.x; screenH=p.y;
        }
    }
    private void createWindow() {
        wm=getSystemService(WindowManager.class); screenBounds();
        SharedPreferences pref=getSharedPreferences("window",MODE_PRIVATE);
        Geometry g=Geometry.fit(pref.getInt("x",dp(8)),pref.getInt("y",dp(60)),pref.getInt("w",Math.round(screenW*.90f)),pref.getInt("h",Math.round(screenH*.57f)),screenW,screenH,dp(250),dp(220));
        lp=new WindowManager.LayoutParams(g.width,g.height,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.LEFT; lp.x=g.x;lp.y=g.y;
        lp.softInputMode=WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
        root=new FrameLayout(this) {
            @Override public boolean dispatchTouchEvent(MotionEvent e) {
                if(e.getActionMasked()==MotionEvent.ACTION_OUTSIDE) {setTyping(false); return true;}
                return super.dispatchTouchEvent(e);
            }
            @Override public boolean dispatchKeyEvent(KeyEvent e) {
                if(e.getKeyCode()==KeyEvent.KEYCODE_BACK && e.getAction()==KeyEvent.ACTION_UP) {setTyping(false);return true;}
                return super.dispatchKeyEvent(e);
            }
        };
        root.setBackground(rounded(BG,14,0xFF514569)); root.setClipToOutline(true); root.setPadding(dp(1),dp(1),dp(1),dp(1));
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL); root.addView(body,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout bar=new LinearLayout(this);bar.setOrientation(LinearLayout.HORIZONTAL);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setBackgroundColor(0xFF242333);bar.setPadding(dp(8),0,dp(2),0);
        body.addView(bar,new LinearLayout.LayoutParams(-1,dp(44)));
        TextView title=text("NEXUS  /  CHAT",11,PURPLE,true);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);title.setGravity(Gravity.CENTER_VERTICAL);title.setContentDescription("Arraste para mover a janela");
        bar.addView(title,new LinearLayout.LayoutParams(0,-1,1));title.setOnTouchListener(new Drag(false));
        action(bar,"‹","Voltar na página",dp(34),v->{if(web!=null&&web.canGoBack())web.goBack();});
        focusButton=action(bar,"Digitar","Alternar foco entre chat e outros apps",dp(56),v->setTyping(!typing));
        action(bar,"↻","Recarregar página",dp(34),v->{if(web!=null)web.reload();});
        action(bar,"×","Fechar janela",dp(36),v->stopSelf());
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setMax(100);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(PURPLE));progress.setVisibility(View.GONE);body.addView(progress,new LinearLayout.LayoutParams(-1,dp(2)));
        webSlot=new FrameLayout(this);body.addView(webSlot,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout footer=new LinearLayout(this);footer.setGravity(Gravity.CENTER_VERTICAL);footer.setBackgroundColor(0xFF242333);footer.setPadding(dp(10),0,0,0);body.addView(footer,new LinearLayout.LayoutParams(-1,dp(32)));
        status=text("chatgpt.com  •  HTTPS",10,0xFFC2BDCE,false);status.setSingleLine(true);footer.addView(status,new LinearLayout.LayoutParams(0,-2,1));
        TextView resize=text("◢",23,PURPLE,true);resize.setGravity(Gravity.CENTER);resize.setContentDescription("Arraste para redimensionar");footer.addView(resize,new LinearLayout.LayoutParams(dp(48),-1));resize.setOnTouchListener(new Drag(true));
        buildWeb();
        wm.addView(root,lp);attached=true;web.loadUrl(UrlPolicy.HOME);
    }
    private void buildWeb() {
        web=new WebView(this);web.setBackgroundColor(0xFF171820);webSlot.addView(web,new FrameLayout.LayoutParams(-1,-1));
        WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req) {
                if(!req.isForMainFrame())return false;
                String url=req.getUrl().toString(); if(UrlPolicy.inWindow(url))return false;
                if(UrlPolicy.isHttps(url)&&req.hasGesture())openExternal(url);
                else showStatus("Redirecionamento externo bloqueado");
                return true;
            }
            @Override public void onPageFinished(WebView v,String url){if(UrlPolicy.inWindow(url)){showStatus(Uri.parse(url).getHost()+"  •  HTTPS");CookieManager.getInstance().flush();}}
            @Override public void onReceivedSslError(WebView v,SslErrorHandler h,SslError e){h.cancel();showStatus("Falha de segurança HTTPS");}
            @Override public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError e){if(req.isForMainFrame())showStatus("Falha de conexão • toque em ↻");}
            @Override public boolean onRenderProcessGone(WebView view,RenderProcessGoneDetail detail){
                webSlot.removeView(view);view.destroy();web=null;setTyping(false);showStatus("WebView encerrado pelo sistema");
                TextView recover=text("Memória insuficiente ou falha do navegador.\n\nToque para reabrir o chat.",14,FG,false);recover.setGravity(Gravity.CENTER);recover.setPadding(dp(16),dp(12),dp(16),dp(12));webSlot.addView(recover,new FrameLayout.LayoutParams(-1,-1));
                recover.setOnClickListener(v->{webSlot.removeAllViews();buildWeb();web.loadUrl(UrlPolicy.HOME);});return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView v,int p){progress.setProgress(p);progress.setVisibility(p>=100?View.GONE:View.VISIBLE);}
            @Override public void onPermissionRequest(PermissionRequest request){request.deny();}
        });
        web.setOnTouchListener((v,e)->{if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&!typing)setTyping(true);return false;});
    }
    private void openExternal(String url) {
        try {setTyping(false);Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(url));i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);showStatus("Link aberto no navegador externo");}
        catch(Exception e){showStatus("Nenhum navegador externo disponível");}
    }
    private void setTyping(boolean enabled) {
        if(!attached||lp==null||typing==enabled)return;
        if(!enabled && root!=null) {InputMethodManager imm=getSystemService(InputMethodManager.class);if(imm!=null)imm.hideSoftInputFromWindow(root.getWindowToken(),0);if(web!=null)web.clearFocus();}
        typing=enabled;
        if(enabled) lp.flags&=~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        else lp.flags|=WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        try {wm.updateViewLayout(root,lp);} catch(RuntimeException e){stopSelf();return;}
        focusButton.setText(typing?"Apps":"Digitar");
        if(enabled&&web!=null)web.requestFocus();
    }
    private final class Drag implements View.OnTouchListener {
        final boolean resize;float downX,downY;int startX,startY,startW,startH;
        Drag(boolean resize){this.resize=resize;}
        @Override public boolean onTouch(View v,MotionEvent e) {
            switch(e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: setTyping(false);downX=e.getRawX();downY=e.getRawY();startX=lp.x;startY=lp.y;startW=lp.width;startH=lp.height;return true;
                case MotionEvent.ACTION_MOVE:
                    int dx=Math.round(e.getRawX()-downX),dy=Math.round(e.getRawY()-downY);
                    int w=resize?Math.min(startW+dx,screenW-startX):startW;
                    int h=resize?Math.min(startH+dy,screenH-startY):startH;
                    apply(Geometry.fit(resize?startX:startX+dx,resize?startY:startY+dy,w,h,screenW,screenH,dp(250),dp(220)));return true;
                case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL: saveGeometry();return true;
                default:return true;
            }
        }
    }
    private void apply(Geometry g){if(!attached)return;lp.x=g.x;lp.y=g.y;lp.width=g.width;lp.height=g.height;try{wm.updateViewLayout(root,lp);}catch(RuntimeException e){stopSelf();}}
    private void saveGeometry(){if(lp!=null)getSharedPreferences("window",MODE_PRIVATE).edit().putInt("x",lp.x).putInt("y",lp.y).putInt("w",lp.width).putInt("h",lp.height).apply();}
    @Override public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);if(attached){screenBounds();apply(Geometry.fit(lp.x,lp.y,lp.width,lp.height,screenW,screenH,dp(250),dp(220)));}}
    private void showStatus(String s){if(status!=null)status.setText(s);}
    private TextView action(LinearLayout p,String label,String desc,int width,View.OnClickListener l){TextView t=text(label,label.length()>2?11:22,FG,true);t.setGravity(Gravity.CENTER);t.setContentDescription(desc);p.addView(t,new LinearLayout.LayoutParams(width,-1));t.setOnClickListener(l);return t;}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable rounded(int color,int radius,int border){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),border);return d;}
    @Override public void onDestroy(){
        saveGeometry();if(attached){setTyping(false);attached=false;try{wm.removeViewImmediate(root);}catch(RuntimeException ignored){}}
        if(web!=null){web.stopLoading();web.setWebChromeClient(null);web.setWebViewClient(new WebViewClient());if(webSlot!=null)webSlot.removeView(web);web.destroy();web=null;}
        CookieManager.getInstance().flush();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();
    }
}
