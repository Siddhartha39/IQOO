import in.shieldai.app.Engine;
class Checks {
    static int n;
    static void check(int expected,String sample){
        for(boolean hi:new boolean[]{false,true}){
            Engine.Report r=Engine.analyze(sample,hi);
            if(r.level!=expected)throw new AssertionError(sample+" "+r.reasons);
            n++;
        }
    }
    public static void main(String[] args){
        check(0,"Meeting at 5");
        check(0,"Never share your OTP with anyone.");
        check(0,"अपना ओटीपी किसी को न बताएं");
        check(0,"Your refund has been processed.");
        check(0,"कल मिलते हैं");
        check(0,"OTP mat batana");
        check(1,"upi://pay?pa=test@example&am=500");
        check(1,"https://example.org");
        check(1,"install remote support and share screen");
        check(1,"complete tasks earn daily guaranteed returns");
        check(2,"Share O\u200bTP immediately");
        check(2,"KYC update abhi karo! Your account will be blocked.");
        check(2,"अपना ओटीपी भेजें");
        check(2,"पैसे प्राप्त करने के लिए पिन डालें");
        check(2,"Pay processing fee to claim prize");
        check(2,"URGENT KYC https://example.org");
        check(2,"otp bhejo");
        check(2,"enter your PIN to receive money");
        check(0,"a".repeat(12000));
        System.out.println(n+" checks passed");
    }
}
