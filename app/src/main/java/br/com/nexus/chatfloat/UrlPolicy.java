package br.com.nexus.chatfloat;
import java.net.URI;
import java.util.Locale;
final class UrlPolicy {
    static final String HOME="https://chatgpt.com/";
    static boolean isHttps(String value) {
        try { URI u=new URI(value); return "https".equalsIgnoreCase(u.getScheme()) && u.getHost()!=null && u.getUserInfo()==null && (u.getPort()==-1 || u.getPort()==443); }
        catch(Exception e) { return false; }
    }
    static boolean inWindow(String value) {
        if(!isHttps(value)) return false;
        try {
            String h=new URI(value).getHost().toLowerCase(Locale.ROOT);
            return h.equals("chatgpt.com") || h.endsWith(".chatgpt.com") || h.equals("openai.com") || h.endsWith(".openai.com");
        } catch(Exception e) { return false; }
    }
}
