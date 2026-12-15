package in.shieldai.app;
public class LinkTests {
    static int n;
    static void test(String url,boolean valid,boolean warn){
        for(boolean hi:new boolean[]{false,true}){
            LinkCheck l=new LinkCheck(url,hi);
            if(l.allowed!=valid||l.warnings.isEmpty()==warn)throw new AssertionError(url+" "+l.warnings);
            n++;
        }
    }
    public static void main(String[] args){
        test("https://example.org",true,false);
        test("HTTPS://EXAMPLE.org:443/a?q=1",true,false);
        test("https://example.org/path?name=a@b.example",true,false);
        test("http://example.org",true,true);
        test("https://bit.ly/test",true,true);
        test("https://t.co./test",true,true);
        test("https://192.0.2.1/",true,true);
        test("https://[2001:db8::1]",true,true);
        test("https://verify-bank.example",true,true);
        test("https://example.org/file.%61pk?x",true,true);
        test("https://xn--example.example",true,true);
        test("https://example.org:8443",true,true);
        test("https://bank.example@other.example/",false,true);
        test("javascript:void(0)",false,true);
        test("file:///tmp/test",false,true);
        test("https://example.org:65536",false,true);
        test("https://",false,true);
        test("https://example.org/\u202ehello",false,true);
        test("https://exa\\mple.org",false,true);
        test("https://example.org/"+"x".repeat(12000),false,true);
        if(LinkCheck.extract("check https://example.org and http://example.org",false).size()!=2)throw new AssertionError();
        System.out.println((n+1)+" URL checks passed");
    }
}
