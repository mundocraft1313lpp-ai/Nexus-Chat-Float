package br.com.nexus.chatfloat;
public final class LogicTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        check(UrlPolicy.inWindow("https://chatgpt.com/c/example"));
        check(UrlPolicy.inWindow("https://auth.openai.com/"));
        check(!UrlPolicy.inWindow("https://chatgpt.com.evil.test"));
        check(!UrlPolicy.inWindow("https://evil.test/chatgpt.com"));
        check(!UrlPolicy.inWindow("https://evil@chatgpt.com"));
        check(!UrlPolicy.inWindow("http://chatgpt.com"));
        check(!UrlPolicy.inWindow("file:///sdcard/x"));
        check(!UrlPolicy.inWindow("https://chatgpt.com:444/"));
        Geometry g=Geometry.fit(100,500,900,900,810,1755,250,220);
        check(g.x==0&&g.y==500&&g.width==810&&g.height==900);
        g=Geometry.fit(-40,9999,10,10,810,1755,250,220);
        check(g.x==0&&g.y==1535&&g.width==250&&g.height==220);
        g=Geometry.fit(80,50,900,900,200,100,250,220);
        check(g.x==0&&g.y==0&&g.width==200&&g.height==100);
        System.out.println("Logic tests: OK (11 checks)");
    }
}
