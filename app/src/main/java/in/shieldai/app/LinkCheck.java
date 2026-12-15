package in.shieldai.app;

import java.net.URI;
import java.util.*;
import java.util.regex.*;

final class LinkCheck {
    static final Pattern URL=Pattern.compile("(?i)https?://[^\\s<>\"]+");
    static final String[] SHORT={"bit.ly","t.co","tinyurl.com","is.gd","cutt.ly","shorturl.at","rb.gy","tiny.one","ow.ly","buff.ly"};
    final String url;
    String host="";
    boolean allowed=false;
    final List<String> warnings=new ArrayList<>();
    LinkCheck(String raw,boolean hi){
        url=raw;
        try {
            if(raw.length()>12000||raw.indexOf('\\')>=0||Pattern.compile("[\\p{Cf}\\p{Cc}]").matcher(raw).find())throw new Exception();
            URI uri=new URI(raw);
            String scheme=uri.getScheme();
            if(!"https".equalsIgnoreCase(scheme)&&!"http".equalsIgnoreCase(scheme))throw new Exception();
            if(uri.getRawUserInfo()!=null){
                warnings.add(hi?"लिंक में भ्रामक उपयोगकर्ता जानकारी है।":"Text before @ may disguise the real destination.");
                return;
            }
            if(uri.getHost()==null||uri.getPort()>65535||uri.getPort()==0)throw new Exception();
            host=uri.getHost().toLowerCase(Locale.ROOT).replaceFirst("\\.$","");
            if(host.isEmpty())throw new Exception();
            if("http".equalsIgnoreCase(scheme))warnings.add(hi?"कनेक्शन एन्क्रिप्टेड नहीं है।":"HTTP connection is unencrypted.");
            if(host.matches("([0-9]+|0x[0-9a-f]+)(\\.([0-9]+|0x[0-9a-f]+))*")||host.contains(":")||!host.contains("."))
                warnings.add(hi?"सीधा नेटवर्क पता है।":"Direct network address or local hostname.");
            if(host.startsWith("xn--")||host.contains(".xn--"))
                warnings.add(hi?"अंतरराष्ट्रीय डोमेन की वर्तनी जाँचें।":"Internationalized domain. Check for look-alike spelling.");
            for(String domain:SHORT)if(host.equals(domain)||host.endsWith("."+domain))
                warnings.add(hi?"छोटा लिंक असली पता छिपा सकता है।":"Shortened link hides the final destination.");
            if(host.split("\\.").length>5||host.matches(".*(kyc|verify|refund|secure|login|reward|otp)[-.].*")||host.matches(".*[-.](kyc|verify|refund|secure|login|reward|otp)[-.].*"))
                warnings.add(hi?"डोमेन में संदिग्ध शब्द या कई स्तर हैं।":"Domain contains a sensitive keyword or many subdomains.");
            if(uri.getPort()!=-1&&uri.getPort()!=("https".equalsIgnoreCase(scheme)?443:80))
                warnings.add(hi?"असामान्य पोर्ट है।":"Unusual network port.");
            if(uri.getPath()!=null&&uri.getPath().toLowerCase(Locale.ROOT).matches(".*\\.(apk|exe|scr|msi|bat|cmd|jar|apk/)$"))
                warnings.add(hi?"ऐप या प्रोग्राम डाउनलोड हो सकता है।":"Possible app or executable download.");
            allowed=true;
        }catch(Exception e){
            warnings.add(hi?"पता स्पष्ट नहीं है। लिंक नहीं खोला जाएगा।":"Unsupported or ambiguous address. Opening blocked.");
        }
    }
    static List<LinkCheck> extract(String text,boolean hi){
        List<LinkCheck> list=new ArrayList<>();
        Matcher m=URL.matcher(text);
        Set<String> seen=new HashSet<>();
        while(m.find()&&list.size()<10)if(seen.add(m.group()))list.add(new LinkCheck(m.group(),hi));
        return list;
    }
}
