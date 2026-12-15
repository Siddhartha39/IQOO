package in.shieldai.app;

import java.util.*;
import java.util.regex.*;
import java.text.Normalizer;

public final class Engine {
    public static class Report {
        public final List<String> reasons = new ArrayList<>();
        public int level;
        public double similarity;
        void flag(int severity,String reason){level=Math.max(level,severity); reasons.add(reason);}
    }

    // Small nearest-neighbour classifier over character trigrams. Synthetic examples only.
    private static final String[] suspicious = {
        "pay processing fee to claim your cash prize", "send registration amount for work from home job",
        "your electricity connection will be disconnected tonight call immediately",
        "bank account suspended update kyc now", "share otp for refund",
        "lottery winner send deposit to collect reward", "install remote support and share screen",
        "पैसे प्राप्त करने के लिए पिन डालें", "खाता बंद हो जाएगा केवाईसी करें",
        "aapka account band ho jayega kyc update karo", "inaam lene ke liye paise bhejo",
        "complete tasks earn daily guaranteed returns", "pay advance to unlock withdrawal"
    };
    private static final String[] normal = {
        "your order has been delivered", "never share your otp with anyone",
        "payment received successfully", "meeting starts in ten minutes", "your verification code is",
        "your electricity bill is ready", "i will call you tonight", "kal milte hain",
        "अपना ओटीपी किसी को न बताएं", "आपका भुगतान सफल हुआ", "your refund has been processed",
        "your registration is confirmed", "thank you for your payment"
    };
    static Set<String> grams(String text){
        Set<String> out=new HashSet<>();
        for(int i=0;i+3<=text.length();i++)out.add(text.substring(i,i+3));
        return out;
    }
    static double best(Set<String> sample,String[] corpus){
        double score=0;
        for(String line:corpus){
            Set<String> ref=grams(line);
            int matches=0;
            for(String g:ref)if(sample.contains(g))matches++;
            score=Math.max(score,matches/Math.sqrt(ref.size()*Math.max(1,sample.size())));
        }
        return score;
    }
    static boolean has(String s,String pattern){return Pattern.compile(pattern).matcher(s).find();}
    public static Report analyze(String raw,boolean hi){
        String s=Normalizer.normalize(raw,Normalizer.Form.NFKC).toLowerCase(Locale.ROOT)
            .replaceAll("\\p{Cf}","").replaceAll("\\s+"," ").trim();
        Report r=new Report();
        Set<String> sample=grams(s);
        r.similarity=best(sample,suspicious);
        boolean link=has(s,"https?://|www\\.|bit\\.ly/|tinyurl\\.com/");
        boolean urgent=has(s,"urgent|immediate|within \\d+|today only|तुरंत|जल्दी|abhi|turant|tonight");
        boolean block=has(s,"suspend|block|disconnect|deactivat|kyc|केवाईसी|बंद हो|band ho");
        boolean payment=has(s,"upi://pay|\\bpay\\b|deposit|processing fee|registration fee|भुगतान|पैसे भेज|paise bhej");
        boolean reward=has(s,"claim|prize|lottery|refund|cashback|receive|इनाम|रिफंड|प्राप्त|inaam|paise lene");
        boolean pin=has(s,"\\bpin\\b|पिन");
        String requests=s.replaceAll("(never|do not|don't|dont) (ever )?(share|send|tell|disclose)"," ")
            .replaceAll("(न बताएं|मत बताओ|न दें|न करें|mat batana|mat karo)"," ");
        if(has(requests,"(share|send|tell|provide|confirm|enter|batao|bhejo|बताएं|भेजें|दें|डालें).{0,36}(\\b(otp|pin|cvv|password)\\b|ओटीपी|पिन|पासवर्ड)|(otp|pin|cvv|password|ओटीपी|पिन|पासवर्ड).{0,22}(share|bhejo|batao|बताएं|भेजें|दें|डालें)"))
            r.flag(2,hi?"गोपनीय कोड या पासवर्ड माँगा गया है।":"The message appears to ask for a private code or password.");
        if(reward&&(payment||pin))r.flag(2,hi?"पैसे पाने के लिए भुगतान या पिन माँगा गया है।":"A payment or PIN is paired with a promised payout.");
        if(block&&(link||urgent))r.flag(2,hi?"खाता बंद होने या KYC का दबाव है।":"An account or service warning comes with a link or time pressure.");
        if(has(s,"share (your )?screen|screen shar|remote access|anydesk|स्क्रीन शेयर"))
            r.flag(1,hi?"स्क्रीन साझा करने का ज़िक्र है।":"Screen sharing or remote access is mentioned.");
        if(has(s,"upi://pay"))r.flag(1,hi?"UPI भुगतान लिंक मिला। प्राप्तकर्ता और राशि जाँचें।":"UPI payment link detected. Check the recipient and amount.");
        if(urgent&&link)r.flag(1,hi?"लिंक पर तुरंत कार्रवाई का दबाव है।":"A link is paired with time pressure.");
        if(r.similarity>.43&&r.similarity>best(sample,normal)+.12)
            r.flag(1,hi?"भाषा धोखाधड़ी के उदाहरण से मिलती है।":"Wording resembles a sample scam in the local model.");
        if(r.reasons.isEmpty()&&link)r.flag(1,hi?"लिंक की पुष्टि नहीं हुई है।":"The destination of this link has not been verified.");
        return r;
    }
}
