package br.com.nexus.chatfloat;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

/** One-shot, fixed commands. No arbitrary command or package input. */
public final class NativeLauncher extends ILauncher.Stub {
    public NativeLauncher() {}
    @Override public String launch(boolean restart) {
        try {
            Result a=run("/system/bin/settings","put","global","enable_freeform_support","1");
            if(a.code!=0)return "ERRO: "+a.text;
            Result b=run("/system/bin/settings","put","global","force_resizable_activities","1");
            if(b.code!=0)return "ERRO: "+b.text;
            Result c=restart
                ?run("/system/bin/am","start","-S","-W","--windowingMode","5","-n","com.openai.chatgpt/.MainActivity")
                :run("/system/bin/am","start","-W","--windowingMode","5","-n","com.openai.chatgpt/.MainActivity");
            if(c.code!=0||c.text.contains("Error")||c.text.contains("Exception"))return "ERRO: "+c.text;
            return "OK: "+c.text;
        } catch(Exception e){return "ERRO: "+e.getMessage();}
    }
    private static final class Result {
        final int code; final String text;
        Result(int code,String text){this.code=code;this.text=text;}
    }
    private Result run(String... command)throws Exception {
        Process p=new ProcessBuilder(command).redirectErrorStream(true).start();
        try {
            if(!p.waitFor(20,TimeUnit.SECONDS)){p.destroyForcibly();return new Result(124,"Tempo limite do comando");}
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            try(InputStream in=p.getInputStream()){byte[] buf=new byte[2048];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}
            return new Result(p.exitValue(),out.toString("UTF-8"));
        } finally {p.destroy();}
    }
    @Override public void destroy(){System.exit(0);}
}
