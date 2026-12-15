package in.shieldai.app;

import android.content.Context;
import android.net.Uri;
import android.os.*;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions;
import com.google.mlkit.vision.barcode.*;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.android.gms.tasks.Tasks;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

final class Vision {
    static final boolean enabled=true;
    static void read(Context context,Uri uri,Consumer<String> done){
        new Thread(()->{
            StringBuilder out=new StringBuilder();
            try {
                InputImage image=InputImage.fromFilePath(context,uri);
                try(BarcodeScanner codes=BarcodeScanning.getClient()){
                    for(Barcode b:Tasks.await(codes.process(image),10,TimeUnit.SECONDS))
                        if(b.getFormat()==Barcode.FORMAT_QR_CODE&&b.getRawValue()!=null)
                            out.append(b.getRawValue()).append("\n");
                }catch(Exception ignored){}
                String latin="",deva="";
                try(TextRecognizer en=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)){
                    latin=Tasks.await(en.process(image),15,TimeUnit.SECONDS).getText();
                }catch(Exception ignored){}
                try(TextRecognizer hi=TextRecognition.getClient(new DevanagariTextRecognizerOptions.Builder().build())){
                    deva=Tasks.await(hi.process(image),15,TimeUnit.SECONDS).getText();
                }catch(Exception ignored){}
                out.append(java.util.regex.Pattern.compile("[ऀ-ॿ]").matcher(deva).find()?deva:latin);
            }catch(Exception ignored){}
            new Handler(Looper.getMainLooper()).post(()->done.accept(out.toString()));
        }).start();
    }
}
