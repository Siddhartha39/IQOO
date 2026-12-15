package in.shieldai.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.role.RoleManager;
import android.content.pm.*;
import android.provider.Settings;
import java.util.ArrayList;
import android.os.*;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import android.net.Uri;
import android.text.*;
import java.util.Locale;

public class MainActivity extends Activity {
    static final int INK=0xff102f2b, GREEN=0xff006b55, MUTED=0xff506962, WHITE=Color.WHITE, LIME=0xffc2f78c;
    boolean hi;
    LinearLayout root, result;
    EditText input;
    ScrollView scroll;
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    GradientDrawable bg(int color,int radius){
        GradientDrawable shape=new GradientDrawable();shape.setColor(color);shape.setCornerRadius(dp(radius));return shape;
    }
    String tr(String en,String hin){return hi?hin:en;}
    <T extends View> T add(LinearLayout p,T v,int gap){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.topMargin=dp(gap);
        if(p.getOrientation()==LinearLayout.HORIZONTAL){lp.width=0;lp.weight=1;lp.setMarginEnd(dp(5));}
        p.addView(v,lp);return v;
    }
    LinearLayout box(LinearLayout p,int gap,boolean row){
        LinearLayout l=new LinearLayout(this);l.setOrientation(row?0:1);return add(p,l,gap);
    }
    TextView label(LinearLayout p,String s,int size,int color,boolean bold,int gap){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        v.setTypeface(Typeface.create("sans-serif",bold?1:0));v.setLineSpacing(0,1.08f);return add(p,v,gap);
    }
    TextView action(LinearLayout p,String s,int c,int fg,int gap,Runnable fn){
        TextView v=label(p,s,15,fg,true,gap);v.setBackground(bg(c,15));v.setGravity(Gravity.CENTER);
        v.setMinHeight(dp(50));v.setPadding(dp(6),dp(8),dp(6),dp(8));v.setFocusable(true);
        v.setOnClickListener(w->fn.run());return v;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        hi=getPreferences(0).getBoolean("hi",false);
        render("");
        Intent i=getIntent();
        if(Intent.ACTION_VIEW.equals(i.getAction()) && i.getDataString()!=null){
            String raw=i.getDataString();
            LinkCheck link=new LinkCheck(raw,hi);
            if(raw.length()<=12000)input.setText(raw);
            review(link,true,false);
        }else if(Intent.ACTION_SEND.equals(i.getAction())){
            if(i.getType()!=null&&i.getType().startsWith("image/")){
                Object stream=i.getParcelableExtra(Intent.EXTRA_STREAM);
                if(stream instanceof Uri)read((Uri)stream);
            }else{
                CharSequence s=i.getCharSequenceExtra(Intent.EXTRA_TEXT);
                if(s!=null){
                    input.setText(s.toString());
                    if(LinkCheck.URL.matcher(input.getText()).find())scan();
                }
            }
        }
    }
    void render(String content){
        scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);
        scroll.addView(root);setContentView(scroll);
        root.setPadding(dp(20),dp(18),dp(20),dp(32));
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
        });
        LinearLayout bar=box(root,0,true);bar.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo=label(bar,"ShieldAI",22,INK,true,0);
        android.graphics.drawable.Drawable d=getDrawable(R.drawable.shield);
        d.setBounds(0,0,dp(32),dp(32));logo.setCompoundDrawables(d,null,null,null);logo.setCompoundDrawablePadding(dp(9));
        action(bar,tr("हिन्दी","English"),WHITE,GREEN,0,()->{
            hi=!hi;getPreferences(0).edit().putBoolean("hi",hi).apply();
            boolean show=result.getChildCount()>0;render(input.getText().toString());if(show)scan();
        });
        LinearLayout hero=box(root,20,false);hero.setBackground(bg(INK,24));hero.setPadding(dp(20),dp(21),dp(20),dp(22));
        label(hero,tr("●   ON DEVICE   /   OFFLINE","●   फ़ोन पर   /   ऑफ़लाइन"),12,LIME,true,0);
        label(hero,tr("Check a message","संदेश जाँचें"),28,WHITE,true,12);
        label(hero,tr("Look for scam signals before you reply.","जवाब देने से पहले धोखाधड़ी के संकेत देखें।"),15,0xffd6e9df,false,5);
        input=new EditText(this);input.setHint(tr("Paste a message or UPI link…","संदेश या UPI लिंक पेस्ट करें…"));
        input.setTextSize(16);input.setTextColor(INK);input.setHintTextColor(MUTED);input.setBackground(bg(WHITE,16));
        input.setGravity(Gravity.TOP);input.setMinLines(4);input.setMaxLines(9);input.setPadding(dp(16),dp(15),dp(16),dp(15));
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12000)});input.setSaveEnabled(false);
        input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        add(root,input,16);input.setText(content);
        if(Vision.enabled)action(root,tr("Import screenshot or QR image","स्क्रीनशॉट या QR फ़ोटो चुनें"),WHITE,GREEN,9,()->{
            startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),42);
        });
        action(root,tr("Analyze message  →","संदेश जाँचें  →"),GREEN,WHITE,12,this::scan);
        result=box(root,0,false);
        input.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){result.removeAllViews();}
            public void afterTextChanged(Editable e){}
        });
        LinearLayout row=box(root,10,true);
        action(row,tr("Try example","उदाहरण"),0xffdfeae4,INK,0,()->{
            input.setText(tr("KYC update abhi karo! Your bank account will be blocked. Share OTP immediately.","आपका खाता बंद हो जाएगा। तुरंत केवाईसी करें और ओटीपी भेजें।"));scan();
        });
        action(row,tr("Clear","हटाएँ"),WHITE,GREEN,0,()->{input.setText("");scroll.smoothScrollTo(0,0);});
        action(root,tr("Set up automatic link checks","लिंक की स्वचालित जाँच"),WHITE,GREEN,12,this::setup);
        label(root,tr("No scan history  •  No internet access","कोई इतिहास नहीं  •  बिना इंटरनेट"),13,MUTED,true,20);
        label(root,tr("Experimental screening only. A missed warning is possible. Checks the first 12,000 characters.","यह परीक्षण है। धोखाधड़ी छूट सकती है। पहले 12,000 अक्षर जाँचे जाते हैं।"),13,MUTED,false,6);
    }
    void scan(){
        String s=input.getText().toString().trim();
        if(s.isEmpty()){input.setError(tr("Add a message first","पहले संदेश डालें"));return;}
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
        long start=System.nanoTime();Engine.Report r=Engine.analyze(s,hi);
        double ms=(System.nanoTime()-start)/1e6;
        Runtime rt=Runtime.getRuntime();long heap=(rt.totalMemory()-rt.freeMemory())/1048576;
        result.removeAllViews();LinearLayout card=box(result,14,false);
        card.setBackground(bg(WHITE,20));card.setPadding(dp(18),dp(18),dp(18),dp(18));
        String title=r.level==2?tr("High concern","गंभीर संकेत"):r.level==1?tr("Check carefully","सावधानी बरतें"):tr("No clear signals","स्पष्ट संकेत नहीं मिले");
        label(card,title,23,r.level==2?0xffa33226:r.level==1?0xff865500:GREEN,true,0);
        for(String reason:r.reasons)label(card,"•  "+reason,15,INK,false,9);
        label(card,tr("Verify independently through an official channel. Never share a PIN or OTP.","आधिकारिक माध्यम से अलग से पुष्टि करें। पिन या ओटीपी कभी साझा न करें।"),15,GREEN,true,13);
        label(card,String.format(Locale.ROOT,tr("Text analysis %.1f ms   ·   Java heap %d MB","विश्लेषण %.1f ms   ·   जावा मेमोरी %d MB"),ms,heap),12,MUTED,false,13);
        if(s.length()>=12000){
            label(card,tr("Long input. Share a complete link separately.","पूरा लिंक अलग से साझा करें।"),15,INK,true,8);
        }else{
            boolean alert=false;
            for(LinkCheck link:LinkCheck.extract(s,hi)){
                boolean risk=!link.warnings.isEmpty()||r.level==2;
                String name=link.host.isEmpty()?tr("Unknown address","अज्ञात पता"):link.host;
                action(card,(risk?"⚠  ":"↗  ")+name,risk?0xffffe9df:0xffdfeae4,INK,10,()->review(link,false,r.level==2));
                if(risk&&!alert){alert=true;review(link,false,r.level==2);}
            }
        }
        scroll.post(()->scroll.smoothScrollTo(0,result.getTop()-dp(60)));
    }
    protected void onActivityResult(int code,int status,Intent data){
        super.onActivityResult(code,status,data);
        if(code==42&&status==RESULT_OK&&data!=null)read(data.getData());
    }
    void read(Uri uri){
        if(uri==null||!"content".equals(uri.getScheme()))return;
        input.setText("");input.setEnabled(false);input.setHint(tr("Reading image…","फ़ोटो पढ़ रहे हैं…"));
        root.setVisibility(View.INVISIBLE);
        android.app.ProgressDialog dialog=android.app.ProgressDialog.show(this,"ShieldAI",input.getHint(),true,false);
        Vision.read(this,uri,s->{
            if(isFinishing()||isDestroyed())return;
            dialog.dismiss();root.setVisibility(View.VISIBLE);render(s);
            if(s.trim().isEmpty())input.setError(tr("No readable text or QR. Try a clearer image.","साफ़ फ़ोटो चुनें।"));
            else scan();
        });
    }
    void setup(){
        new AlertDialog.Builder(this)
            .setTitle(tr("Automatic link checks","स्वचालित लिंक जाँच"))
            .setMessage(tr("Choose ShieldAI as your default browser. Links Android sends here are checked offline before you choose a browser to continue. In-app browsers and verified app links can bypass this check. Change back anytime in Settings → Default apps → Browser app.",
            "ShieldAI को डिफ़ॉल्ट ब्राउज़र चुनें। यहाँ आए लिंक की ऑफ़लाइन जाँच होगी। दूसरे ऐप के अंदर खुलने वाले लिंक छूट सकते हैं। सेटिंग में डिफ़ॉल्ट ब्राउज़र कभी भी बदलें।"))
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(tr("Choose browser","ब्राउज़र चुनें"),(d,w)->{
                try{
                    if(Build.VERSION.SDK_INT>=29){
                        RoleManager rm=getSystemService(RoleManager.class);
                        if(rm!=null&&rm.isRoleAvailable(RoleManager.ROLE_BROWSER)&&!rm.isRoleHeld(RoleManager.ROLE_BROWSER)){
                            startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_BROWSER),81);return;
                        }
                    }
                    startActivity(new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
                }catch(RuntimeException ex){
                    Toast.makeText(this,tr("Open Settings → Default apps → Browser app","सेटिंग में डिफ़ॉल्ट ब्राउज़र चुनें"),Toast.LENGTH_LONG).show();
                }
            }).show();
    }
    void review(LinkCheck link,boolean external,boolean riskyMessage){
        boolean risk=riskyMessage||!link.warnings.isEmpty();
        StringBuilder msg=new StringBuilder();
        if(!link.host.isEmpty())msg.append(link.host).append("\n\n");
        if(riskyMessage)msg.append(tr("• The surrounding message has warning signs.","• संदेश में धोखाधड़ी के संकेत हैं।")).append("\n");
        for(String reason:link.warnings)msg.append("• ").append(reason).append("\n");
        if(link.allowed)msg.append(tr("\nOffline check only. The site and redirects are unverified.\n\n","\nकेवल ऑफ़लाइन जाँच। साइट और रीडायरेक्ट की पुष्टि नहीं हुई है।\n\n")).append(link.url);
        AlertDialog.Builder b=new AlertDialog.Builder(this)
            .setTitle(risk?tr("Suspicious link","संदिग्ध लिंक"):tr("Review destination","लिंक जाँचें"))
            .setMessage(msg)
            .setOnCancelListener(d->{if(external)finish();})
            .setNegativeButton(tr("Go back","वापस जाएँ"),(d,w)->{if(external)finish();});
        if(link.allowed)b.setPositiveButton(risk?tr("Open anyway","फिर भी खोलें"):tr("Continue","आगे बढ़ें"),(d,w)->chooseBrowser(link,external));
        b.show();
    }
    void chooseBrowser(LinkCheck link,boolean external){
        PackageManager pm=getPackageManager();
        Intent view=new Intent(Intent.ACTION_VIEW,Uri.parse(link.url).normalizeScheme()).addCategory(Intent.CATEGORY_BROWSABLE);
        ArrayList<String> names=new ArrayList<>(),packages=new ArrayList<>();
        for(ResolveInfo ri:pm.queryIntentActivities(view,PackageManager.MATCH_DEFAULT_ONLY | PackageManager.GET_RESOLVED_FILTER)){
            String pkg=ri.activityInfo.packageName;
            if(ri.filter==null||ri.filter.countDataAuthorities()!=0||ri.filter.countDataPaths()!=0||ri.filter.countDataSchemeSpecificParts()!=0||getPackageName().equals(pkg)||pkg.startsWith("in.shieldai.app")||packages.contains(pkg))continue;
            packages.add(pkg);names.add(ri.loadLabel(pm)+"\n"+pkg);
        }
        if(packages.isEmpty()){
            Toast.makeText(this,tr("No other browser found. Link kept closed.","दूसरा ब्राउज़र नहीं मिला। लिंक नहीं खुला।"),Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle(tr("Open with","ब्राउज़र चुनें"))
            .setItems(names.toArray(new String[0]),(d,index)->{
                try{startActivity(view.setPackage(packages.get(index)));if(external)finish();}
                catch(RuntimeException ex){Toast.makeText(this,tr("Unable to open link","लिंक नहीं खुला"),Toast.LENGTH_SHORT).show();}
            }).setNegativeButton(android.R.string.cancel,null).show();
    }
}
