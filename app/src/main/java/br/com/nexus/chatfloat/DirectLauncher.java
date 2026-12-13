package br.com.nexus.chatfloat;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import rikka.shizuku.Shizuku;

/** Fixed one-shot commands, via Shizuku 13.x legacy process bridge. */
final class DirectLauncher {
    private volatile Process active;
    private volatile boolean cancelled;

    String launch(boolean restart) {
        Process p=null;
        try {
            if(cancelled)return "ERRO: operação cancelada";
            if(!Shizuku.pingBinder()||Shizuku.getUid()!=2000)
                return "ERRO: inicie o Shizuku via ADB.";
            String script="exec 2>&1; "
                +"settings put global enable_freeform_support 1 && "
                +"settings put global force_resizable_activities 1 && "
                +"am start "+(restart?"-S ":"")+"-W --windowingMode 5 -n com.openai.chatgpt/.MainActivity; "
                +"rc=$?; if [ \"$rc\" -ne 0 ]; then exit \"$rc\"; fi; "
                +"sleep 1; echo NEXUS_TASK_STATE; "
                +"dumpsys activity activities | grep -F 'com.openai.chatgpt' | grep -F 'mode='; exit 0";
            Method method=Shizuku.class.getDeclaredMethod("newProcess",String[].class,String[].class,String.class);
            method.setAccessible(true);
            if(cancelled)return "ERRO: operação cancelada";
            p=(Process)method.invoke(null,new String[]{"/system/bin/sh","-c",script},null,null);
            active=p;
            if(cancelled)return "ERRO: operação cancelada";
            ByteArrayOutputStream buffer=new ByteArrayOutputStream();
            try(InputStream in=p.getInputStream()){
                byte[] bytes=new byte[2048];int n;
                while((n=in.read(bytes))!=-1){if(buffer.size()<32768)buffer.write(bytes,0,n);}
            }
            int code=p.waitFor();
            String output=new String(buffer.toByteArray(),StandardCharsets.UTF_8).trim();
            if(cancelled)return "ERRO: operação cancelada";
            if(code!=0||output.contains("Error:")||output.contains("Exception"))
                return "ERRO ("+code+"): "+output;
            int marker=output.indexOf("NEXUS_TASK_STATE");
            if(marker>=0&&output.substring(marker).contains("mode=freeform"))
                return "OK: janela livre confirmada.\n"+output;
            return "AVISO: comando executado, mas janela livre não confirmada. Tente Reabrir.\n"+output;
        }catch(Exception e){
            Throwable cause=e instanceof InvocationTargetException&&e.getCause()!=null?e.getCause():e;
            return "ERRO: "+cause.getClass().getSimpleName()+": "+cause.getMessage();
        }finally{
            active=null;
            if(p!=null)try{p.destroy();}catch(Exception ignored){}
        }
    }
    void cancel(){
        cancelled=true;
        Process p=active;
        if(p!=null)new Thread(()->{try{p.destroy();}catch(Exception ignored){}},"nexus-cancel").start();
    }
}
