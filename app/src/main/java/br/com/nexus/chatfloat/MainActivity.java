package br.com.nexus.chatfloat;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import rikka.shizuku.Shizuku;

public final class MainActivity extends Activity {
    private static final int BG=0xFF101116, FG=0xFFF5F3FA, MUTED=0xFFB8B4C5, PURPLE=0xFFA78BFA;
    private TextView status, detail;
    private Button open, restart;
    private boolean pending, busy, binding, destroyed, requestedRestart;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Shizuku.OnBinderReceivedListener received=()->runOnUiThread(this::refresh);
    private final Shizuku.OnBinderDeadListener dead=()->runOnUiThread(()->{if(busy)fail("Shizuku foi desconectado.");refresh();});
    private final Shizuku.OnRequestPermissionResultListener permission=(code,result)->runOnUiThread(()->{
        if(code!=77||destroyed)return;
        boolean wasPending=pending;pending=false;
        if(result==PackageManager.PERMISSION_GRANTED&&wasPending)bind(requestedRestart);
        else refresh();
    });
    private Shizuku.UserServiceArgs args;
    private final Runnable timeout=()->fail("Tempo limite do Shizuku. Confira se está ativo e autorizado.");
    private final ServiceConnection connection=new ServiceConnection(){
        @Override public void onServiceConnected(ComponentName name,IBinder binder){
            if(destroyed||!busy)return;
            ILauncher service=ILauncher.Stub.asInterface(binder);
            boolean re=requestedRestart;
            new Thread(()->{
                String result;
                try{result=service.launch(re);}catch(Exception e){result="ERRO: "+e.getMessage();}
                final String message=result;
                runOnUiThread(()->complete(message));
            },"nexus-launch").start();
        }
        @Override public void onServiceDisconnected(ComponentName name){if(busy)fail("Serviço do Shizuku desconectado.");}
    };
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setPadding(dp(24),dp(32),dp(24),dp(24));p.setBackgroundColor(BG);scroll.addView(p);setContentView(scroll);
        text(p,"NEXUS  /  NATIVE UTILITIES",12,PURPLE,true,0);
        text(p,"Chat Float",36,FG,true,12);
        text(p,"Janela nativa. Zero navegador.",18,FG,false,5);
        text(p,"Abre o aplicativo oficial do ChatGPT em uma janela livre do Android. Use os controles de janela do sistema.",14,MUTED,false,14);
        status=text(p,"Verificando Shizuku…",14,PURPLE,true,24);
        open=button(p,"Abrir ChatGPT flutuante",true,12);open.setOnClickListener(v->request(false));
        restart=button(p,"Reabrir em modo flutuante",false,8);restart.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Reabrir ChatGPT?").setMessage("Encerra o ChatGPT antes de abrir a janela. Interrompe voz ou respostas em andamento, mas não apaga o histórico.").setNegativeButton("Cancelar",null).setPositiveButton("Reabrir",(d,w)->request(true)).show());
        button(p,"Abrir Shizuku",false,8).setOnClickListener(v->{Intent i=getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");if(i!=null)startActivity(i);else Toast.makeText(this,"Instale e inicie o Shizuku.",Toast.LENGTH_LONG).show();});
        detail=text(p,"",13,MUTED,false,16);
        text(p,"MODO DE JANELA",12,PURPLE,true,22);
        text(p,"Usa o suporte freeform e o redimensionamento do Android. Essas duas opções globais são ativadas ao abrir. A MIUI controla a posição, os gestos e a multitarefa. Nenhum serviço permanente do Nexus ou WebView.",14,MUTED,false,8);
        text(p,"NEXUS CHAT FLOAT  •  2.0.0",11,MUTED,true,26);
        args=new Shizuku.UserServiceArgs(new ComponentName(this,NativeLauncher.class)).processNameSuffix("launcher").daemon(false).version(2);
        Shizuku.addBinderReceivedListenerSticky(received);
        Shizuku.addBinderDeadListener(dead);
        Shizuku.addRequestPermissionResultListener(permission);
        refresh();
    }
    @Override protected void onResume(){super.onResume();refresh();}
    private void refresh(){
        if(destroyed||status==null)return;
        boolean alive=Shizuku.pingBinder(),granted=false;
        if(alive)try{granted=Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception ignored){}
        status.setText(!alive?"○  Shizuku inativo":granted?"●  Shizuku autorizado":"○  Autorize o Shizuku");
        open.setEnabled(!busy&&!pending);restart.setEnabled(!busy&&!pending);
        open.setText(alive&&!granted?"Autorizar e abrir ChatGPT":"Abrir ChatGPT flutuante");
    }
    private void request(boolean re){
        if(busy||pending)return;
        if(getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt")==null){detail.setText("Instale o aplicativo oficial do ChatGPT.");return;}
        if(!Shizuku.pingBinder()){detail.setText("Inicie o Shizuku primeiro.");return;}
        try{
            if(Shizuku.getUid()!=2000){detail.setText("Use o Shizuku iniciado via ADB (sem root).");return;}
            requestedRestart=re;
            if(Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED){bind(re);return;}
            if(Shizuku.shouldShowRequestPermissionRationale()){detail.setText("Autorize o Nexus na lista de aplicativos do Shizuku.");return;}
            pending=true;refresh();Shizuku.requestPermission(77);
        }catch(Exception e){pending=false;fail(e.toString());}
    }
    private void bind(boolean re){
        requestedRestart=re;busy=true;detail.setText("Solicitando janela nativa…");refresh();
        try{binding=true;Shizuku.bindUserService(args,connection);handler.postDelayed(timeout,70000);}
        catch(Exception e){fail(e.toString());}
    }
    private void release(){
        handler.removeCallbacks(timeout);busy=false;
        if(binding){binding=false;try{Shizuku.unbindUserService(args,connection,true);}catch(Exception ignored){}}
        refresh();
    }
    private void complete(String result){
        if(destroyed||!busy)return;
        release();detail.setText(result);
        if(result.startsWith("OK:")){
            Toast.makeText(this,"Janela solicitada. Se abrir em tela cheia, use Reabrir.",Toast.LENGTH_LONG).show();
            finish();
        }
    }
    private void fail(String error){if(destroyed)return;release();detail.setText(error);}
    @Override protected void onDestroy(){
        destroyed=true;release();
        Shizuku.removeBinderReceivedListener(received);Shizuku.removeBinderDeadListener(dead);Shizuku.removeRequestPermissionResultListener(permission);
        super.onDestroy();
    }
    private TextView text(LinearLayout p,String s,int size,int c,boolean bold,int top){
        TextView t=new TextView(this);t.setText(s);t.setTextColor(c);t.setTextSize(size);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setLineSpacing(dp(3),1f);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);p.addView(t,lp);return t;
    }
    private Button button(LinearLayout p,String s,boolean primary,int top){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(15);b.setTextColor(primary?0xFF15101E:FG);
        GradientDrawable d=new GradientDrawable();d.setColor(primary?PURPLE:0xFF242532);d.setCornerRadius(dp(12));b.setBackground(d);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.topMargin=dp(top);p.addView(b,lp);return b;
    }
}
