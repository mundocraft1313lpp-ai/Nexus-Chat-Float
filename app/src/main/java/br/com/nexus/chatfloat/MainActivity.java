package br.com.nexus.chatfloat;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private static final int BG=0xFF101116, FG=0xFFF5F3FA, MUTED=0xFFB8B4C5, PURPLE=0xFFA78BFA;
    private TextView status;
    private Button open;
    private int dp(float n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true);
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(24),dp(36),dp(24),dp(24)); page.setBackgroundColor(BG);
        scroll.addView(page); setContentView(scroll);
        add(page,"NEXUS  /  UTILITIES",12,PURPLE,true,0);
        add(page,"Chat Float",34,FG,true,10);
        add(page,"Seu chat, sobre seus apps.",18,FG,false,6);
        add(page,"Uma janela contínua, móvel e ajustável. Sem bolha, sem launcher novo e sem serviço de acessibilidade.",14,MUTED,false,16);
        status=add(page,"",14,PURPLE,true,28);
        open=button(page,"Abrir janela flutuante",true,12);
        open.setOnClickListener(v -> {
            if(!Settings.canDrawOverlays(this)) { permission(); return; }
            if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED && !getPreferences(0).getBoolean("notificationAsked",false)) {
                getPreferences(0).edit().putBoolean("notificationAsked",true).apply();
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);
                return;
            }
            launch();
        });
        button(page,"Encerrar janela",false,8).setOnClickListener(v -> { stopService(new Intent(this,FloatService.class)); Toast.makeText(this,"Janela encerrada",Toast.LENGTH_SHORT).show(); });
        add(page,"CONTROLES",12,PURPLE,true,30);
        add(page,"Arraste a barra superior para mover. Arraste o canto inferior para redimensionar. Toque no chat para digitar; toque fora ou em Apps para usar outro aplicativo.",15,MUTED,false,10);
        add(page,"PRIVACIDADE",12,PURPLE,true,24);
        add(page,"Cliente independente. Abre chatgpt.com, sem API própria, sem coleta de credenciais, sem anúncios e sem injeção de código na página. Login incorporado pode ser recusado pelo provedor.",14,MUTED,false,8);
        add(page,"NEXUS CHAT FLOAT  •  1.0.0",11,MUTED,true,26);
    }
    @Override protected void onResume() { super.onResume(); if(status!=null) { boolean allowed=Settings.canDrawOverlays(this); status.setText(allowed?"●  Permissão de sobreposição ativa":"○  Sobreposição precisa ser autorizada"); open.setText(allowed?"Abrir janela flutuante":"Autorizar janela flutuante"); } }
    private void permission() {
        try { startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))); }
        catch(Exception e) { Toast.makeText(this,"Autorize Exibir sobre outros apps nas configurações",Toast.LENGTH_LONG).show(); }
    }
    private void launch() {
        if(!Settings.canDrawOverlays(this)) { permission(); return; }
        try { startForegroundService(new Intent(this,FloatService.class)); moveTaskToBack(true); }
        catch(RuntimeException e) { Toast.makeText(this,"Não foi possível iniciar a janela",Toast.LENGTH_LONG).show(); }
    }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g) { super.onRequestPermissionsResult(r,p,g); if(r==7) launch(); }
    private TextView add(LinearLayout p,String s,int size,int c,boolean bold,int top) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(c); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); t.setLineSpacing(dp(3),1f);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(top); p.addView(t,lp); return t;
    }
    private Button button(LinearLayout p,String text,boolean primary,int top) {
        Button b=new Button(this); b.setText(text); b.setAllCaps(false); b.setTextColor(primary?0xFF15101E:Color.WHITE); b.setTextSize(15); b.setGravity(Gravity.CENTER); b.setMinHeight(dp(48));
        GradientDrawable d=new GradientDrawable(); d.setColor(primary?PURPLE:0xFF242532); d.setCornerRadius(dp(12)); b.setBackground(d);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(50)); lp.topMargin=dp(top); p.addView(b,lp); return b;
    }
}
