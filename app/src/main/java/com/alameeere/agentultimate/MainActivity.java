package com.alameeere.agentultimate;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.*;
import android.net.wifi.WifiManager;
import android.provider.DocumentsContract;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.SafeBrowsingResponse;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebResourceError;
import android.util.TypedValue;
import android.app.usage.StorageStats;
import android.app.usage.StorageStatsManager;
import android.app.AppOpsManager;
import android.content.res.ColorStateList;
import android.net.TrafficStats;
import android.os.storage.StorageManager;
import android.os.UserHandle;
import android.Manifest;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.content.UriPermission;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.database.Cursor;
import android.util.Log;
import java.io.*;
import java.security.*;
import java.text.*;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;
import android.util.Base64;

public class MainActivity extends Activity {
    private final int bg=Color.rgb(10,13,20), panel=Color.rgb(18,25,38), gold=Color.rgb(234,179,8), white=Color.rgb(248,250,252), muted=Color.rgb(148,163,184);
    private LinearLayout page; private ScrollView scroll; private final ArrayList<String> audit=new ArrayList<>();
    private static final int PICK_TREE=701;
    private Uri selectedTree;
    private final java.text.DecimalFormat df=new java.text.DecimalFormat("#,##0.##");

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);String saved=getPreferences(MODE_PRIVATE).getString("audit","");if(!saved.isEmpty())audit.addAll(Arrays.asList(saved.split("\\n")));showHome();setupInsets();handleInstallIntent(getIntent());loadBlocklist(false);checkForUpdate(true);}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(4),0,dp(4));return t;}
    private void base(String title){destroyWeb();screen="page";scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(24),dp(18),dp(28));page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);scroll.addView(page);setContentView(scroll);TextView h=txt(title,24,gold,true);page.addView(h);button(page,"⌂  الرئيسية",this::showHome);}
    private void heading(String s){TextView t=txt(s,18,gold,true);t.setPadding(0,dp(18),0,dp(8));page.addView(t);}
    private void info(String title,String body){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(14),dp(12));c.setBackground(roundBg(panel,dp(12),Color.rgb(36,48,68)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);page.addView(c,lp);c.addView(txt(title,16,white,true));c.addView(txt(body,13,muted,false));}
    private TextView button(LinearLayout p,String label,Runnable action){TextView b=txt(label,16,white,true);b.setGravity(Gravity.CENTER);b.setBackground(buttonBackground());b.setPadding(dp(14),dp(14),dp(14),dp(14));b.setClickable(true);b.setFocusable(true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);p.addView(b,lp);b.setOnClickListener(v->action.run());return b;}
    private void showHome(){
        base("Alameeere Agent Ultimate");screen="home";
        page.addView(txt("ULTIMATE  •  مساعدك الذكي لإدارة الهاتف والمشاريع",13,gold,false));
        info("لوحة التحكم","اختر أحد الأقسام أدناه للمتابعة. بوسترات تفاعلية مصممة للمس وشاشات الرسيفر وأجهزة TV.");
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);page.addView(grid);

        addPosterRow(grid, R.drawable.poster_entertainment, this::showEntertainment, R.drawable.poster_apps, this::showApps);
        addPosterRow(grid, R.drawable.poster_files, this::showFiles, R.drawable.poster_permissions, this::showPermissions);
        addPosterRow(grid, R.drawable.poster_battery, this::showBattery, R.drawable.poster_network, this::showNetwork);
        addPosterRow(grid, R.drawable.poster_assistant, this::showAssistant, R.drawable.poster_cloud, this::showCloudSettings);
        addPosterRow(grid, R.drawable.poster_cleaner, this::showCleaner, R.drawable.poster_doctor, this::showDoctor);
        addPosterRow(grid, R.drawable.poster_box, this::showBox, R.drawable.poster_audit, this::showAudit);

        button(page,"🔄 التحقق من تحديث التطبيق",()->checkForUpdate(false));
        button(page,"⚙️ معلومات التطبيق • الإصدار "+myVersionName(),()->infoDialog("Alameeere Agent Ultimate "+myVersionName(),"رقم البناء: "+myVersionCode()+"\nإدارة الهاتف بواجهة عربية: تنظيف وترتيب الملفات، إصلاح الشبكة والأعطال، مشغل ترفيه بحجب الإعلانات، ووكيل ذكي. التحديثات تصل من داخل التطبيق."));
        info("ضوابط الأمان","لا يحذف التطبيق أي ملف إلا بعد أن تراجع القائمة وتؤكد. الإجراءات التي تتطلب صلاحية نظام تفتح صفحة Android الرسمية لتنفذها بنفسك.");
    }

    private void addPosterRow(LinearLayout parent, int res1, Runnable action1, int res2, Runnable action2){
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,-2);rowLp.bottomMargin=dp(12);parent.addView(row,rowLp);
        row.addView(poster(res1,action1),new LinearLayout.LayoutParams(0,-2,1));
        View gap=new View(this);row.addView(gap,new LinearLayout.LayoutParams(dp(12),1));
        row.addView(poster(res2,action2),new LinearLayout.LayoutParams(0,-2,1));
    }

    private View poster(int resId, Runnable action){
        FrameLayout card=new FrameLayout(this);
        card.setClickable(true);card.setFocusable(true);
        card.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        ImageView img=new ImageView(this);
        if(resId!=0){try{img.setImageResource(resId);}catch(Exception e){img.setBackgroundColor(panel);}}
        else img.setBackgroundColor(panel);
        img.setAdjustViewBounds(true);
        img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(img,new FrameLayout.LayoutParams(-1,-2));

        View focusOverlay=new View(this);
        focusOverlay.setBackground(cardFocusBorder());
        focusOverlay.setFocusable(false);
        card.addView(focusOverlay,new FrameLayout.LayoutParams(-1,-1));

        if(Build.VERSION.SDK_INT>=21){
            card.setClipToOutline(true);
            card.setOutlineProvider(new android.view.ViewOutlineProvider(){
                @Override public void getOutline(View view,android.graphics.Outline outline){
                    outline.setRoundRect(0,0,view.getWidth(),view.getHeight(),dp(16));
                }
            });
        }
        card.setOnClickListener(v->action.run());
        return card;
    }

    private android.graphics.drawable.Drawable cardFocusBorder(){
        android.graphics.drawable.StateListDrawable sld=new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable focused=new android.graphics.drawable.GradientDrawable();
        focused.setCornerRadius(dp(16));focused.setStroke(dp(3),gold);focused.setColor(Color.TRANSPARENT);
        android.graphics.drawable.GradientDrawable normal=new android.graphics.drawable.GradientDrawable();
        normal.setCornerRadius(dp(16));normal.setStroke(dp(1),Color.argb(70,255,255,255));normal.setColor(Color.TRANSPARENT);
        sld.addState(new int[]{android.R.attr.state_focused},focused);
        sld.addState(new int[]{android.R.attr.state_pressed},focused);
        sld.addState(new int[]{},normal);
        return sld;
    }
    private android.graphics.drawable.Drawable buttonBackground(){
        android.graphics.drawable.StateListDrawable sld=new android.graphics.drawable.StateListDrawable();
        android.graphics.drawable.GradientDrawable focused=new android.graphics.drawable.GradientDrawable();
        focused.setColor(Color.rgb(30,40,58));focused.setCornerRadius(dp(12));focused.setStroke(dp(2),gold);
        android.graphics.drawable.GradientDrawable normal=new android.graphics.drawable.GradientDrawable();
        normal.setColor(panel);normal.setCornerRadius(dp(12));normal.setStroke(dp(1),Color.rgb(36,48,68));
        sld.addState(new int[]{android.R.attr.state_focused},focused);
        sld.addState(new int[]{android.R.attr.state_pressed},focused);
        sld.addState(new int[]{},normal);
        return sld;
    }
    private void infoDialog(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("حسنًا",null).show();}


    // ======================= رسيفر بي أوت (DreamMax B9S2 • أندرويد) =======================
    private static final int PICK_BOX_APK=705, PICK_BOX_FILE=706;
    private BoxAdb box;
    private final java.util.concurrent.ExecutorService boxExec=java.util.concurrent.Executors.newSingleThreadExecutor();
    private String boxModel="";
    private boolean boxPreview=false;
    private ImageView boxScreen;

    private void boxRun(String busy,java.util.concurrent.Callable<String> job,java.util.function.Consumer<String> done){
        ProgressDialog pd=busy==null?null:ProgressDialog.show(this,null,busy,true,false);
        boxExec.execute(()->{String r;boolean ok=true;
            try{r=job.call();}catch(Throwable e){ok=false;r=e.getMessage()==null?e.toString():e.getMessage();
                if(box!=null&&(e instanceof IOException||String.valueOf(r).contains("closed")||String.valueOf(r).contains("Broken pipe"))){box.close();box=null;r="انقطع الاتصال بالرسيفر. أعد الاتصال.\n("+r+")";}}
            final String fr=r;final boolean fok=ok;
            runOnUiThread(()->{if(pd!=null)try{pd.dismiss();}catch(Exception ignored){}
                if(!fok){new AlertDialog.Builder(this).setTitle("⚠️ تعذر التنفيذ").setMessage(fr).setPositiveButton("حسنًا",null).show();if(box==null&&"box".equals(screen))showBox();return;}
                if(done!=null)done.accept(fr);});
        });
    }
    private boolean boxReady(){if(box!=null&&box.isConnected())return true;toast("اتصل بالرسيفر أولًا.");showBox();return false;}
    private String phoneIp(){
        try{WifiManager wm=(WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);int ip=wm.getConnectionInfo().getIpAddress();
            if(ip!=0)return (ip&0xff)+"."+((ip>>8)&0xff)+"."+((ip>>16)&0xff)+"."+((ip>>24)&0xff);}catch(Exception ignored){}
        try{for(java.net.NetworkInterface ni:Collections.list(java.net.NetworkInterface.getNetworkInterfaces()))for(java.net.InetAddress a:Collections.list(ni.getInetAddresses()))
            if(!a.isLoopbackAddress()&&a instanceof java.net.Inet4Address&&a.isSiteLocalAddress())return a.getHostAddress();}catch(Exception ignored){}
        return null;
    }

    private void showBox(){
        base("📡 رسيفر بي أوت");screen="box";
        ImageView img=new ImageView(this);img.setImageResource(R.drawable.box_device);img.setAdjustViewBounds(true);img.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(-1,-2);il.bottomMargin=dp(8);page.addView(img,il);
        page.addView(txt("DreamMax B9S2 • Amlogic S905D • Android TV",13,gold,false));
        if(box==null||!box.isConnected()){showBoxConnect();return;}
        info("✅ متصل بالرسيفر",(boxModel.isEmpty()?"":boxModel+"\n")+"العنوان: "+box.host+":"+box.port);
        button(page,"ℹ️ معلومات وحالة الرسيفر",this::boxInfo);
        heading("التحديث والتطبيقات");
        button(page,"⬆️ تثبيت أو تحديث تطبيق من الجوال (APK)",()->pickFor(PICK_BOX_APK,"application/vnd.android.package-archive",false));
        button(page,"🧩 التطبيقات المثبتة على الرسيفر",this::boxApps);
        info("تحديث نظام الرسيفر (Firmware)","التطبيق يحدّث التطبيقات على الرسيفر. أما فلاش نظام كامل (ملف img) فيتم فقط من كمبيوتر عبر USB Burning Tool وكابل USB، لأن أي خطأ فيه قد يعطّل الجهاز.");
        heading("التحكم");
        button(page,"🎮 الريموت من الجوال",this::showBoxRemote);
        button(page,"⚙️ فتح إعدادات الرسيفر",this::boxSettingsMenu);
        button(page,"🔵 البلوتوث في الرسيفر",this::boxBluetooth);
        button(page,"📷 لقطة من شاشة الرسيفر",()->boxScreenshot(null));
        heading("الملفات والصيانة");
        button(page,"📤 نقل ملفات من الجوال إلى الرسيفر",()->pickFor(PICK_BOX_FILE,"*/*",true));
        button(page,"📂 الملفات في مجلد Download بالرسيفر",this::boxListDownloads);
        button(page,"🧹 تنظيف وتسريع الرسيفر",this::boxClean);
        button(page,"🩺 فحص الأعطال وحل المشاكل",this::boxDoctor);
        button(page,"🔁 إعادة تشغيل الرسيفر",()->new AlertDialog.Builder(this).setTitle("إعادة التشغيل").setMessage("سيُعاد تشغيل الرسيفر وينقطع الاتصال. متابعة؟").setNegativeButton("إلغاء",null).setPositiveButton("إعادة تشغيل",(d,w)->boxRun("جارٍ الإرسال…",()->{try{box.shell("reboot");}catch(Exception ignored){}box.close();box=null;return "";},r->{toast("تم إرسال أمر إعادة التشغيل. انتظر دقيقة ثم أعد الاتصال.");log("إعادة تشغيل الرسيفر");showBox();})).show());
        button(page,"⛔ قطع الاتصال",()->{boxExec.execute(()->{if(box!=null)box.close();box=null;});boxModel="";showBox();});
    }
    private void showBoxConnect(){
        info("الاتصال بالرسيفر","يجب أن يكون الجوال والرسيفر على نفس شبكة الواي فاي (أو الرسيفر موصول بكابل على نفس الراوتر). ثم فعّل «تصحيح الأخطاء عبر الشبكة/ADB» في الرسيفر مرة واحدة.");
        page.addView(txt("عنوان IP للرسيفر",14,gold,true));
        EditText ip=new EditText(this);ip.setSingleLine(true);ip.setTextColor(white);ip.setHintTextColor(muted);ip.setHint("مثال: 192.168.1.50");ip.setText(prefs().getString("box_ip",""));ip.setInputType(InputType.TYPE_CLASS_TEXT);page.addView(ip);
        page.addView(txt("المنفذ",14,gold,true));
        EditText port=new EditText(this);port.setSingleLine(true);port.setTextColor(white);port.setText(String.valueOf(prefs().getInt("box_port",5555)));port.setInputType(InputType.TYPE_CLASS_NUMBER);page.addView(port);
        button(page,"🔌 اتصال",()->{String h=ip.getText().toString().trim();int p=5555;try{p=Integer.parseInt(port.getText().toString().trim());}catch(Exception ignored){}if(h.isEmpty()){toast("أدخل عنوان IP أو استخدم البحث التلقائي.");return;}boxConnect(h,p);});
        button(page,"🔎 بحث تلقائي عن الرسيفر في الشبكة",()->boxScan(ip));
        button(page,"🔗 فتح الاتصال عبر كابل USB (OTG)",()->boxUsb(ip));
        button(page,"📖 طريقة تفعيل الاتصال في الرسيفر",()->infoDialog("تفعيل الاتصال (مرة واحدة)",
            "1) في الرسيفر افتح: الإعدادات ← حول الجهاز (About / Device Preferences ← About).\n"+
            "2) اضغط على «رقم الإصدار / Build» 7 مرات حتى تظهر رسالة «أصبحت مطورًا».\n"+
            "3) ارجع للإعدادات ← خيارات المطور (Developer options).\n"+
            "4) فعّل «تصحيح أخطاء USB / USB debugging»، وإن وُجد «ADB عبر الشبكة / Network debugging» فعّله أيضًا.\n"+
            "5) اعرف عنوان IP من: الإعدادات ← الشبكة، أو استخدم «بحث تلقائي».\n"+
            "6) عند أول اتصال تظهر على التلفزيون رسالة «السماح بتصحيح الأخطاء؟» — اختر «السماح دائمًا من هذا الكمبيوتر» ثم موافق."));
        info("لا يتصل؟ (المنفذ 5555 مغلق)","• تأكد أن الرسيفر والجوال على نفس الراوتر.\n• كثير من الرسيفرات تفتح التصحيح عبر الكابل فقط. الحل مرة واحدة: وصّل الرسيفر بالجوال بوصلة OTG + كابل USB ذكر-ذكر، واضغط «🔗 فتح الاتصال عبر كابل USB». بعدها انزع الكابل واتصل بالواي فاي.\n• إذا أُعيد تشغيل الرسيفر قد يُغلق المنفذ وتعيد الخطوة.");
    }
    private void boxUsb(EditText ipField){
        android.hardware.usb.UsbManager um=(android.hardware.usb.UsbManager)getSystemService(USB_SERVICE);
        if(um==null){infoDialog("غير مدعوم","هذا الجوال لا يدعم توصيل أجهزة USB (OTG).");return;}
        android.hardware.usb.UsbDevice dev=null;int count=0;
        for(android.hardware.usb.UsbDevice d:um.getDeviceList().values()){count++;if(BoxAdb.findAdbInterface(d)!=null){dev=d;break;}}
        if(dev==null){infoDialog(count==0?"لم يُكتشف أي جهاز USB":"الجهاز الموصول ليس في وضع التصحيح",
            "1) فعّل «تصحيح أخطاء USB» في الرسيفر (خيارات المطور).\n"+
            "2) وصّل وصلة OTG بالجوال، ثم كابل USB ذكر-ذكر (Type-A من الطرفين) بين الوصلة والرسيفر.\n"+
            "3) جرّب منفذ USB الآخر في الرسيفر إذا لم يُكتشف، فمنفذ واحد فقط يدعم هذا الوضع غالبًا.\n"+
            "4) فعّل OTG في إعدادات الجوال إن وُجد الخيار.\n"+
            "5) اضغط الزر مرة أخرى."+(count>0?"\n\n(وُجد "+count+" جهاز USB بلا واجهة ADB)":""));return;}
        final android.hardware.usb.UsbDevice fd=dev;
        if(!um.hasPermission(fd)){
            int fl=Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0;
            PendingIntent pi=PendingIntent.getBroadcast(this,0,new Intent(getPackageName()+".USB_PERMISSION").setPackage(getPackageName()),fl);
            um.requestPermission(fd,pi);
        }
        ProgressDialog pd=ProgressDialog.show(this,"فتح الاتصال عبر الكابل…","1) وافق على إذن USB في الجوال.\n2) على التلفزيون اختر «السماح دائمًا من هذا الكمبيوتر» ثم موافق.",true,false);
        boxExec.execute(()->{String res=null,err=null;
            try{long t=System.currentTimeMillis();
                while(!um.hasPermission(fd)){if(System.currentTimeMillis()-t>45000)throw new IOException("لم تتم الموافقة على إذن USB في الجوال.");Thread.sleep(400);}
                res=BoxAdb.usbTcpip(this,um,fd,5555,60);}
            catch(Throwable e){err=e.getMessage()==null?e.toString():e.getMessage();}
            final String fr=res,fe=err;
            runOnUiThread(()->{try{pd.dismiss();}catch(Exception ignored){}
                if(fe!=null){new AlertDialog.Builder(this).setTitle("❌ تعذر فتح الاتصال عبر الكابل").setMessage(fe).setPositiveButton("حسنًا",null).show();return;}
                log("فتح ADB الشبكي عبر USB");
                String h=ipField.getText().toString().trim();if(h.isEmpty())h=prefs().getString("box_ip","");final String fh=h;
                new AlertDialog.Builder(this).setTitle("✅ تم فتح منفذ الواي فاي في الرسيفر").setMessage("رد الرسيفر: "+fr+"\n\nيمكنك الآن نزع الكابل. سيتصل التطبيق بالرسيفر عبر الواي فاي."+(fh.isEmpty()?"\nأدخل عنوان IP للرسيفر أو استخدم البحث التلقائي.":""))
                    .setPositiveButton(fh.isEmpty()?"بحث تلقائي":"اتصال الآن",(d,w)->{if(fh.isEmpty())boxScan(ipField);else{ProgressDialog wait=ProgressDialog.show(this,null,"انتظار إعادة تشغيل خدمة الاتصال في الرسيفر…",true,false);new Handler(getMainLooper()).postDelayed(()->{try{wait.dismiss();}catch(Exception ignored){}boxConnect(fh,5555);},3500);}})
                    .setNegativeButton("لاحقًا",null).show();});
        });
    }
    private void boxConnect(String h,int p){
        prefs().edit().putString("box_ip",h).putInt("box_port",p).apply();
        ProgressDialog pd=ProgressDialog.show(this,"جارٍ الاتصال بالرسيفر…","إذا ظهرت رسالة على شاشة التلفزيون اختر «السماح دائمًا» ثم موافق.",true,false);
        boxExec.execute(()->{String err=null;BoxAdb b=new BoxAdb(h,p);
            try{if(!BoxAdb.portOpen(h,p,3000))throw new IOException("المنفذ "+p+" مغلق على "+h+".\nفعّل تصحيح الأخطاء (ADB) في الرسيفر وتأكد من العنوان.");
                b.connect(this,60);
                String m=b.shell("getprop ro.product.manufacturer; getprop ro.product.model; getprop ro.build.version.release");
                String[] l=m.split("\n");boxModel=(l.length>1?l[0]+" "+l[1]:m)+(l.length>2?" • Android "+l[2]:"");box=b;}
            catch(Throwable e){b.close();err=e.getMessage()==null?e.toString():e.getMessage();}
            final String fe=err;
            runOnUiThread(()->{try{pd.dismiss();}catch(Exception ignored){}
                if(fe!=null)new AlertDialog.Builder(this).setTitle("❌ تعذر الاتصال").setMessage(fe).setPositiveButton("حسنًا",null).show();
                else{log("اتصال بالرسيفر "+h);toast("تم الاتصال بالرسيفر ✓");}
                showBox();});
        });
    }
    private void boxScan(EditText target){
        String me=phoneIp();if(me==null){toast("اتصل بشبكة الواي فاي أولًا.");return;}
        String prefix=me.substring(0,me.lastIndexOf('.')+1);
        ProgressDialog pd=ProgressDialog.show(this,null,"جارٍ البحث في الشبكة "+prefix+"x …",true,false);
        new Thread(()->{
            java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(40);
            final List<String> found=Collections.synchronizedList(new ArrayList<>());
            for(int i=1;i<255;i++){String h=prefix+i;if(h.equals(me))continue;pool.execute(()->{if(BoxAdb.portOpen(h,5555,700))found.add(h);});}
            pool.shutdown();try{pool.awaitTermination(30,java.util.concurrent.TimeUnit.SECONDS);}catch(Exception ignored){}
            runOnUiThread(()->{try{pd.dismiss();}catch(Exception ignored){}
                if(found.isEmpty()){new AlertDialog.Builder(this).setTitle("لم يُعثر على الرسيفر").setMessage("لا يوجد جهاز يفتح منفذ ADB (5555) في شبكتك.\nفعّل تصحيح الأخطاء في الرسيفر (اضغط «طريقة تفعيل الاتصال») ثم أعد البحث، أو أدخل العنوان يدويًا من إعدادات الشبكة في الرسيفر.").setPositiveButton("حسنًا",null).show();return;}
                String[] arr=found.toArray(new String[0]);
                new AlertDialog.Builder(this).setTitle("أجهزة وُجدت ("+arr.length+")").setItems(arr,(d,w)->{target.setText(arr[w]);boxConnect(arr[w],5555);}).show();});
        }).start();
    }
    private void pickFor(int code,String mime,boolean multi){
        if(!boxReady())return;
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType(mime);if(multi)i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
        if(code==PICK_BOX_APK)i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/vnd.android.package-archive","application/octet-stream"});
        try{startActivityForResult(i,code);}catch(Exception e){toast("لا يوجد منتقي ملفات على الجهاز.");}
    }
    private String[] uriNameSize(Uri u){String name="file";long size=-1;try(Cursor c=getContentResolver().query(u,new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE},null,null,null)){if(c!=null&&c.moveToFirst()){if(!c.isNull(0))name=c.getString(0);if(!c.isNull(1))size=c.getLong(1);}}catch(Exception ignored){}return new String[]{name,String.valueOf(size)};}
    private void boxPushUris(List<Uri> uris,boolean install){
        if(!boxReady())return;
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(1000);pb.setPadding(dp(24),dp(20),dp(24),dp(8));
        TextView st=txt("",13,Color.DKGRAY,false);st.setPadding(dp(24),0,dp(24),dp(16));
        LinearLayout v=new LinearLayout(this);v.setOrientation(1);v.addView(pb);v.addView(st);
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle(install?"تثبيت على الرسيفر…":"نقل الملفات إلى الرسيفر…").setView(v).setCancelable(false).show();
        boxExec.execute(()->{StringBuilder res=new StringBuilder();
            for(int k=0;k<uris.size();k++){Uri u=uris.get(k);String[] ns=uriNameSize(u);String name=ns[0].replaceAll("[\\\\/:*?\"<>|']","_");long size=Long.parseLong(ns[1]);final int idx=k;
                runOnUiThread(()->st.setText((idx+1)+"/"+uris.size()+" • "+name));
                String remote=install?"/data/local/tmp/alm_install.apk":"/sdcard/Download/"+name;
                try(InputStream in=getContentResolver().openInputStream(u)){
                    final long[] last={0};
                    box.push(in,size,remote,(d,t)->{long now=System.currentTimeMillis();if(now-last[0]>200){last[0]=now;runOnUiThread(()->{if(t>0)pb.setProgress((int)(d*1000/t));st.setText((idx+1)+"/"+uris.size()+" • "+name+"\n"+formatBytes(d)+(t>0?" / "+formatBytes(t):""));});}});
                    if(install){runOnUiThread(()->st.setText("جارٍ التثبيت على الرسيفر… قد يستغرق دقيقة"));
                        String out=box.shell("pm install -r \""+remote+"\" 2>&1; rm -f \""+remote+"\"");
                        res.append(out.contains("Success")?"✅ تم تثبيت/تحديث: "+name:"❌ "+name+"\n"+out).append("\n");}
                    else res.append("✅ ").append(name).append(" ← Download\n");
                }catch(Throwable e){res.append("❌ ").append(name).append(": ").append(e.getMessage()).append("\n");if(box!=null&&!box.isConnected()){box=null;break;}}
            }
            runOnUiThread(()->{try{dlg.dismiss();}catch(Exception ignored){}log((install?"تثبيت على الرسيفر: ":"نقل ملفات للرسيفر: ")+uris.size());
                new AlertDialog.Builder(this).setTitle("النتيجة").setMessage(res.toString().trim()+(install?"":"\n\nالملفات موجودة في مجلد Download داخل الرسيفر.")).setPositiveButton("حسنًا",null).show();});
        });
    }
    private void boxInfo(){
        if(!boxReady())return;
        boxRun("جارٍ قراءة معلومات الرسيفر…",()->{
            String m=box.shell("echo \"الطراز: $(getprop ro.product.manufacturer) $(getprop ro.product.model)\"; echo \"أندرويد: $(getprop ro.build.version.release) (API $(getprop ro.build.version.sdk))\"; echo \"إصدار النظام: $(getprop ro.build.display.id)\"; echo \"المعالج: $(getprop ro.board.platform) $(getprop ro.product.cpu.abi)\"; echo \"مدة التشغيل: $(cut -d. -f1 /proc/uptime) ثانية\"; echo; echo '--- الذاكرة ---'; grep -E 'MemTotal|MemAvailable|MemFree' /proc/meminfo; echo; echo '--- التخزين ---'; df /data /sdcard 2>/dev/null; echo; echo '--- الحرارة ---'; cat /sys/class/thermal/thermal_zone0/temp 2>/dev/null; echo; echo '--- الشبكة ---'; ip -4 addr show 2>/dev/null | grep inet");
            return m;},r->infoDialog("معلومات الرسيفر",r));
    }
    private void boxApps(){
        if(!boxReady())return;
        boxRun("جارٍ جلب التطبيقات…",()->box.shell("pm list packages -3 2>/dev/null | sed 's/package://' | sort"),r->{
            String[] pk=r.trim().isEmpty()?new String[0]:r.trim().split("\n");
            base("🧩 تطبيقات الرسيفر");screen="boxsub";
            button(page,"→ رجوع لقسم الرسيفر",this::showBox);
            info("التطبيقات المضافة",pk.length+" تطبيق. اختر تطبيقًا لفتحه على التلفزيون أو مسح الكاش أو حذفه. لتحديث تطبيق ثبّت نسخته الجديدة (APK) من زر التثبيت.");
            for(String p:pk){String pkg=p.trim();if(pkg.isEmpty())continue;button(page,pkg,()->new AlertDialog.Builder(this).setTitle(pkg).setItems(new String[]{"▶️ فتح على التلفزيون","⏹ إيقاف إجباري","🗑 حذف التطبيق من الرسيفر"},(d,w)->{
                if(w==0)boxRun(null,()->box.shell("monkey -p "+pkg+" -c android.intent.category.LEANBACK_LAUNCHER 1 2>/dev/null || monkey -p "+pkg+" -c android.intent.category.LAUNCHER 1"),x->toast("تم الفتح على التلفزيون"));
                else if(w==1)boxRun(null,()->box.shell("am force-stop "+pkg),x->toast("تم الإيقاف"));
                else new AlertDialog.Builder(this).setTitle("حذف "+pkg+"؟").setMessage("سيُحذف التطبيق وبياناته من الرسيفر.").setNegativeButton("إلغاء",null).setPositiveButton("حذف",(d2,w2)->boxRun("جارٍ الحذف…",()->box.shell("pm uninstall "+pkg),x->{toast(x.contains("Success")?"تم الحذف":x);log("حذف تطبيق من الرسيفر: "+pkg);boxApps();})).show();
            }).show());}
        });
    }
    private void boxKey(int code){if(box==null){toast("غير متصل بالرسيفر.");return;}boxRun(null,()->box.shell("input keyevent "+code),r->{if(boxPreview)boxScreenshot(boxScreen);});}
    private void showBoxRemote(){
        if(!boxReady())return;
        base("🎮 الريموت");screen="boxsub";
        button(page,"→ رجوع لقسم الرسيفر",this::showBox);
        boxScreen=new ImageView(this);boxScreen.setAdjustViewBounds(true);boxScreen.setBackgroundColor(Color.BLACK);boxScreen.setVisibility(View.GONE);page.addView(boxScreen,new LinearLayout.LayoutParams(-1,-2));
        TextView prev=button(page,boxPreview?"📺 معاينة الشاشة: تعمل":"📺 معاينة الشاشة: متوقفة",()->{});
        prev.setOnClickListener(v->{boxPreview=!boxPreview;((TextView)v).setText(boxPreview?"📺 معاينة الشاشة: تعمل":"📺 معاينة الشاشة: متوقفة");if(boxPreview)boxScreenshot(boxScreen);else boxScreen.setVisibility(View.GONE);});
        if(boxPreview)boxScreenshot(boxScreen);
        LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);rows.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);page.addView(rows);
        remoteRow(rows,new String[]{"⏻","🔇","⚙️","ℹ️"},new int[]{26,164,176,165});
        remoteRow(rows,new String[]{"","▲",""},new int[]{0,19,0});
        remoteRow(rows,new String[]{"◀","OK","▶"},new int[]{21,23,22});
        remoteRow(rows,new String[]{"","▼",""},new int[]{0,20,0});
        remoteRow(rows,new String[]{"↩ رجوع","⌂ الرئيسية","☰ القائمة"},new int[]{4,3,82});
        remoteRow(rows,new String[]{"🔉","🔊","CH−","CH+"},new int[]{25,24,167,166});
        remoteRow(rows,new String[]{"⏪","⏯","⏩","EPG"},new int[]{89,85,90,172});
        remoteRow(rows,new String[]{"🔴","🟢","🟡","🔵"},new int[]{183,184,185,186});
        remoteRow(rows,new String[]{"1","2","3"},new int[]{8,9,10});
        remoteRow(rows,new String[]{"4","5","6"},new int[]{11,12,13});
        remoteRow(rows,new String[]{"7","8","9"},new int[]{14,15,16});
        remoteRow(rows,new String[]{"⌫","0","⏎"},new int[]{67,7,66});
        page.addView(txt("الكتابة على الرسيفر (حروف إنجليزية وأرقام)",14,gold,true));
        EditText t=new EditText(this);t.setSingleLine(true);t.setTextColor(white);t.setHintTextColor(muted);t.setHint("اكتب ثم اضغط إرسال");page.addView(t);
        button(page,"⌨️ إرسال النص للرسيفر",()->{String s=t.getText().toString();if(s.isEmpty())return;String esc=s.replaceAll("([\\\\'\"`$&|;()<>*?#~!])","\\\\$1").replace(" ","%s");boxRun(null,()->box.shell("input text '"+esc.replace("'","")+"'"),r->{t.setText("");toast("تم الإرسال");});});
    }
    private void remoteRow(LinearLayout parent,String[] labels,int[] codes){
        LinearLayout row=new LinearLayout(this);row.setOrientation(0);
        for(int i=0;i<labels.length;i++){
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(56),1);lp.setMargins(dp(4),dp(4),dp(4),dp(4));
            if(labels[i].isEmpty()){row.addView(new View(this),lp);continue;}
            TextView b=txt(labels[i],labels[i].length()<=3?20:14,white,true);b.setGravity(Gravity.CENTER);b.setBackground(roundBg("OK".equals(labels[i])?Color.rgb(60,50,20):panel,dp(16),gold));
            final int code=codes[i];b.setOnClickListener(v->boxKey(code));
            if(code==26)b.setOnLongClickListener(v->{boxRun(null,()->box.shell("input keyevent --longpress 26"),r->{});return true;});
            row.addView(b,lp);
        }
        parent.addView(row,new LinearLayout.LayoutParams(-1,-2));
    }
    private void boxScreenshot(ImageView into){
        if(!boxReady())return;
        boxRun(into==null?"جارٍ التقاط الشاشة…":null,()->{byte[] png=box.exec("screencap -p");
                android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();o.inSampleSize=2;
                android.graphics.Bitmap bm=android.graphics.BitmapFactory.decodeByteArray(png,0,png.length,o);
                if(bm==null)throw new Exception("لم يرسل الرسيفر صورة صالحة للشاشة.");lastBoxShot=bm;return "ok";},
            r->{if(lastBoxShot==null)return;if(into!=null){into.setImageBitmap(lastBoxShot);into.setVisibility(View.VISIBLE);return;}
                ImageView iv=new ImageView(this);iv.setAdjustViewBounds(true);iv.setImageBitmap(lastBoxShot);
                new AlertDialog.Builder(this).setTitle("شاشة الرسيفر").setView(iv).setPositiveButton("إغلاق",null).setNeutralButton("تحديث",(d,w)->boxScreenshot(null)).show();});
    }
    private android.graphics.Bitmap lastBoxShot;
    private void boxSettingsMenu(){
        if(!boxReady())return;
        final String[][] items={{"⚙️ الإعدادات العامة","android.settings.SETTINGS"},{"📶 الواي فاي","android.settings.WIFI_SETTINGS"},{"🌐 الشبكة","android.settings.WIRELESS_SETTINGS"},{"🔵 البلوتوث","android.settings.BLUETOOTH_SETTINGS"},
            {"🖥️ الشاشة والدقة","android.settings.DISPLAY_SETTINGS"},{"🔊 الصوت","android.settings.SOUND_SETTINGS"},{"🌍 اللغة","android.settings.LOCALE_SETTINGS"},{"🕒 التاريخ والوقت","android.settings.DATE_SETTINGS"},
            {"🧩 التطبيقات","android.settings.MANAGE_APPLICATIONS_SETTINGS"},{"💾 التخزين","android.settings.INTERNAL_STORAGE_SETTINGS"},{"🛠️ خيارات المطور","android.settings.APPLICATION_DEVELOPMENT_SETTINGS"},{"ℹ️ حول الجهاز","android.settings.DEVICE_INFO_SETTINGS"},{"↺ إعادة ضبط المصنع (صفحة)","android.settings.PRIVACY_SETTINGS"}};
        String[] names=new String[items.length];for(int i=0;i<items.length;i++)names[i]=items[i][0];
        new AlertDialog.Builder(this).setTitle("فتح على شاشة الرسيفر").setItems(names,(d,w)->boxRun(null,()->box.shell("am start -a "+items[w][1]+" 2>&1"),r->{toast(r.toLowerCase(Locale.ROOT).contains("error")?"هذه الصفحة غير متاحة في نظام الرسيفر":"تم فتح "+items[w][0]+" على التلفزيون — تحكم بها من الريموت");log("فتح إعداد في الرسيفر: "+items[w][1]);})).setPositiveButton("فتح الريموت",(d,w)->showBoxRemote()).show();
    }
    private void boxBluetooth(){
        if(!boxReady())return;
        boxRun("جارٍ قراءة حالة البلوتوث…",()->box.shell("settings get global bluetooth_on; dumpsys bluetooth_manager 2>/dev/null | grep -iE 'enabled:|name:|address:' | head -6"),r->{
            String[] l=r.split("\n");boolean on=l.length>0&&l[0].trim().equals("1");
            new AlertDialog.Builder(this).setTitle("🔵 بلوتوث الرسيفر").setMessage("الحالة: "+(on?"يعمل":"متوقف")+"\n\n"+r.replaceFirst("^[01]\\s*","").trim()+"\n\nالاقتران بسماعة أو ريموت أو يد تحكم يتم من صفحة البلوتوث على التلفزيون، وتتحكم بها من ريموت الجوال.")
                .setPositiveButton(on?"فتح صفحة الاقتران":"تشغيل البلوتوث",(d,w)->boxRun(null,()->on?box.shell("am start -a android.settings.BLUETOOTH_SETTINGS"):box.shell("am start -a android.bluetooth.adapter.action.REQUEST_ENABLE"),x->{toast(on?"فُتحت صفحة البلوتوث على التلفزيون":"ظهر طلب التشغيل على التلفزيون — اختر «سماح» من الريموت");showBoxRemote();}))
                .setNeutralButton("إيقاف البلوتوث",(d,w)->boxRun(null,()->box.shell("service call bluetooth_manager 8 2>&1"),x->toast("تم إرسال أمر الإيقاف")))
                .setNegativeButton("إغلاق",null).show();});
    }
    private void boxListDownloads(){
        if(!boxReady())return;
        boxRun("جارٍ القراءة…",()->box.shell("ls -la /sdcard/Download 2>&1 | tail -n +2"),r->infoDialog("مجلد Download في الرسيفر",r.isEmpty()?"المجلد فارغ.":r));
    }
    private String boxStorage()throws Exception{return box.shell("df /data | tail -1");}
    private void boxClean(){
        if(!boxReady())return;
        new AlertDialog.Builder(this).setTitle("🧹 تنظيف وتسريع الرسيفر").setMessage("سيتم:\n• مسح ملفات الكاش المؤقتة لكل التطبيقات (لا تُحذف بياناتك أو حساباتك).\n• إغلاق التطبيقات العاملة في الخلفية.\n• حذف ملفات التثبيت المؤقتة وسجلات الأعطال القديمة.\n• تحسين ترتيب التطبيقات (قد يستغرق دقيقة).")
            .setNegativeButton("إلغاء",null).setPositiveButton("ابدأ",(d,w)->boxRun("جارٍ التنظيف والتسريع… قد يستغرق دقيقة",()->{
                String before=box.shell("cat /proc/meminfo | grep MemAvailable; df /data | tail -1");
                box.shell("pm trim-caches 999G; am kill-all; rm -rf /data/local/tmp/* /sdcard/Android/data/*/cache/* /sdcard/LOST.DIR/* 2>/dev/null; logcat -c");
                String after=box.shell("cat /proc/meminfo | grep MemAvailable; df /data | tail -1");
                return "قبل:\n"+before+"\n\nبعد:\n"+after;},r->{log("تنظيف الرسيفر");infoDialog("✅ تم التنظيف",r);})).show();
    }
    private void boxDoctor(){
        if(!boxReady())return;
        boxRun("جارٍ فحص الرسيفر…",()->{
            StringBuilder s=new StringBuilder();ArrayList<String> tips=new ArrayList<>();
            String df=box.shell("df /data | tail -1");String[] p=df.trim().split("\\s+");
            try{long size=parseDf(p[1]),used=parseDf(p[2]);int pct=(int)(used*100/Math.max(1,size));s.append("💾 التخزين الداخلي: ").append(pct).append("% مستخدم\n");if(pct>=85)tips.add("التخزين شبه ممتلئ — شغّل «تنظيف وتسريع» واحذف تطبيقات لا تحتاجها.");}catch(Exception e){s.append("💾 ").append(df).append("\n");}
            String mem=box.shell("grep -E 'MemTotal|MemAvailable' /proc/meminfo | awk '{print $2}'");String[] m=mem.split("\n");
            try{long tot=Long.parseLong(m[0].trim()),av=Long.parseLong(m[1].trim());s.append("🧠 الذاكرة المتاحة: ").append(av/1024).append(" MB من ").append(tot/1024).append(" MB\n");if(av<200*1024)tips.add("الذاكرة قليلة — أغلق التطبيقات الخلفية من «تنظيف وتسريع» أو أعد تشغيل الرسيفر.");}catch(Exception ignored){}
            String t=box.shell("cat /sys/class/thermal/thermal_zone0/temp 2>/dev/null");
            try{int c=Integer.parseInt(t.trim());if(c>1000)c/=1000;s.append("🌡️ حرارة المعالج: ").append(c).append("°C\n");if(c>=75)tips.add("الرسيفر حار جدًا — ضعه في مكان مفتوح بعيدًا عن الأجهزة الأخرى، فالحرارة تسبب التقطيع وإعادة التشغيل.");}catch(Exception ignored){}
            String up=box.shell("cut -d. -f1 /proc/uptime");try{long sec=Long.parseLong(up.trim());s.append("⏱️ يعمل منذ: ").append(sec/3600).append(" ساعة\n");if(sec>3*24*3600)tips.add("الرسيفر يعمل منذ أكثر من 3 أيام — إعادة التشغيل تحل كثيرًا من البطء والتعليق.");}catch(Exception ignored){}
            String ping=box.shell("ping -c 2 -W 2 8.8.8.8 2>&1 | tail -2");boolean net=ping.contains(" 0% packet loss")||ping.matches("(?s).*\\b[12] received.*");s.append("🌐 الإنترنت: ").append(net?"يعمل":"لا يعمل").append("\n");
            if(!net)tips.add("الرسيفر لا يصل للإنترنت — افتح إعدادات الشبكة في الرسيفر وأعد الاتصال بالواي فاي أو تحقق من الكابل.");
            else{String dns=box.shell("ping -c 1 -W 3 google.com 2>&1 | head -1");boolean ok=dns.toLowerCase(Locale.ROOT).contains("ping google");s.append("🔤 DNS: ").append(ok?"يعمل":"مشكلة").append("\n");if(!ok)tips.add("مشكلة DNS — أعد تشغيل الراوتر أو اضبط DNS يدويًا (8.8.8.8) من إعدادات الشبكة في الرسيفر.");}
            String time=box.shell("date +%Y");try{if(Integer.parseInt(time.trim())<2024)tips.add("تاريخ الرسيفر غير صحيح — هذا يمنع فتح المواقع والتطبيقات. اضبط التاريخ والوقت من الإعدادات.");}catch(Exception ignored){}
            String crash=box.shell("dumpsys dropbox 2>/dev/null | grep -cE 'data_app_crash|data_app_anr|system_app_crash'");try{int n=Integer.parseInt(crash.trim());s.append("💥 أعطال تطبيقات مسجلة: ").append(n).append("\n");if(n>20)tips.add("توجد أعطال متكررة لتطبيقات — احذف التطبيق المسبب أو ثبّت نسخة أحدث منه.");}catch(Exception ignored){}
            s.append("\n").append(tips.isEmpty()?"✅ لا توجد مشاكل واضحة.":"🛠️ الحلول المقترحة:\n• "+String.join("\n• ",tips));
            return s.toString();},r->new AlertDialog.Builder(this).setTitle("🩺 نتيجة فحص الرسيفر").setMessage(r).setPositiveButton("حسنًا",null).setNeutralButton("🧹 تنظيف",(d,w)->boxClean()).setNegativeButton("⚙️ الإعدادات",(d,w)->boxSettingsMenu()).show());
    }
    private long parseDf(String v){v=v.trim().toUpperCase(Locale.ROOT);double mult=1;if(v.endsWith("G")){mult=1024*1024;v=v.substring(0,v.length()-1);}else if(v.endsWith("M")){mult=1024;v=v.substring(0,v.length()-1);}else if(v.endsWith("K")){v=v.substring(0,v.length()-1);}return (long)(Double.parseDouble(v)*mult);}

    // ======================= الترفيه =======================
    private static final String[][] DEFAULT_SOURCES={
        {"AloyTV","https://aloytv.me/"},
        {"شوف لايف","https://shooflive.watch/"},
        {"سيما وبس","https://cimawbas.sbs/"},
        {"شوف فري","https://shoffree.cc/"},
        {"We Sima","https://wecima.bar/"},
        {"MySeed","https://m.myseed.tv/"},
        {"Akwam","https://akwams.org/"},
        {"AlbashaTV (سيرفر الباشا)","https://albashatv.site/news.html"}
    };
    private static final String[] AD_HOSTS={"doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.com","popads.net","popcash.net","propellerads.com","propellerclick.com","adsterra.com","exoclick.com","exosrv.com","juicyads.com","onclickads.net","onclkds.com","hilltopads.net","trafficjunky.net","adcash.com","clickadu.com","mgid.com","taboola.com","outbrain.com","a-ads.com","yllix.com","monetag.com","highperformanceformat.com","profitablecpmrate.com","profitabledisplaynetwork.com","effectivegatecpm.com","realsrv.com","bidgear.com","adskeeper.com","pushame.com","richpartners.co","popunder.net","clickaine.com","galaksion.com","admaven.com","ad-maven.com","pushwhy.com","notifpush.com","adf.ly","shorte.st","popmyads.com","adnxs.com","adsrvr.org","zeropark.com","clickadilla.com","tsyndicate.com","trafficstars.com","trafficfactory.biz","ero-advertising.com","plugrush.com","adspyglass.com","acint.net","bngpt.com","dtscout.com","onclicka.com","onclickalgo.com","onclickperformance.com","pushnest.com","pushengage.com","adsco.re","cpmstar.com","revcontent.com","vidoomy.com","aclib.net","toprevenuegate.com","displayvertising.com","whitepoppy.com","stripchat.com","chaturbate.com","livejasmin.com","bongacams.com","camsoda.com","dolohen.com","sexemulator.com","juicyads.me","crakrevenue.com","adtng.com","landingtrk.com","go.oclasrv.com","oclasrv.com","pemsrv.com","s.magsrv.com","magsrv.com","ufouxbwn.com","playmogo.com","adex.com","adexmedias.com","adsessionserv.com","clickunder.com","popcash.com","onclickmega.com","ptrfc.com","dsnextgen.com","hotjar.com","histats.com","yandexmetrica.com","mc.yandex.ru","tracking.cimanow.net","adtival.network","bvtpk.com","wpu.sh","sexypages.club","1xbet.com","melbet.com","betwinner.com","linebet.com","22bet.com","mostbet.com","pin-up.com","1win.com","stake.com"};
    private static final String[] ADULT_WORDS={"porn","xxx","xnxx","xvideo","xhamster","redtube","youporn","pornhub","sex","nude","hentai","milf","erotic","escort","fuck","adult","onlyfans","camgirl","livecam","spankbang","brazzers","nsfw","sax","sexy","neked","naked","3gp-","sharmota","nik","a7a"};
    private boolean isAdultHost(String host){if(host==null)return false;host=host.toLowerCase(Locale.ROOT);for(String w:ADULT_WORDS){if(w.length()<=3){for(String part:host.split("[.\\-]"))if(part.equals(w))return true;}else if(host.contains(w))return true;}return false;}
    private String baseDomain(String host){if(host==null)return "";host=host.toLowerCase(Locale.ROOT);if(host.startsWith("www."))host=host.substring(4);String[] p=host.split("\\.");if(p.length<=2)return host;String sld=p[p.length-2];if(sld.length()<=3&&(sld.equals("co")||sld.equals("com")||sld.equals("net")||sld.equals("org")||sld.equals("gov")||sld.equals("edu")))return p[p.length-3]+"."+sld+"."+p[p.length-1];return sld+"."+p[p.length-1];}
    private String siteLabel(String host){String b=baseDomain(host);int i=b.indexOf('.');return i>0?b.substring(0,i):b;}
    private final HashSet<String> allowedSites=new HashSet<>();
    private long lastBlockToast=0;
    private int blockedCount=0;
    private boolean isAllowedSite(String host){if(host==null)return false;String b=baseDomain(host);if(allowedSites.contains(b))return true;String l=siteLabel(host);for(String a:allowedSites){int i=a.indexOf('.');String al=i>0?a.substring(0,i):a;if(al.length()>=4&&(l.contains(al)||al.contains(l)&&l.length()>=4))return true;}return false;}
    private void noteBlocked(){blockedCount++;long now=System.currentTimeMillis();if(now-lastBlockToast>2500){lastBlockToast=now;runOnUiThread(()->Toast.makeText(this,"🛡️ تم حظر صفحة منبثقة/إعلان ("+blockedCount+")",Toast.LENGTH_SHORT).show());}}
    private static final String POPUP_KILLER_JS="(function(){try{if(window.__alPK)return;window.__alPK=1;var noop=function(){return null;};try{Object.defineProperty(window,'open',{value:noop,writable:false,configurable:false});}catch(e){window.open=noop;}"
        +"var fix=function(){try{document.querySelectorAll('a[target]').forEach(function(a){a.removeAttribute('target');});"
        +"var W=innerWidth,H=innerHeight;document.querySelectorAll('body *').forEach(function(el){var cs=getComputedStyle(el);if(cs.position!=='fixed'&&cs.position!=='absolute')return;var z=parseInt(cs.zIndex)||0;if(z<100)return;var r=el.getBoundingClientRect();if(r.width>=W*0.8&&r.height>=H*0.8&&!el.querySelector('video,iframe[src*=\"embed\"],input')){var op=parseFloat(cs.opacity);var bg=cs.backgroundColor;if(op<0.2||bg==='rgba(0, 0, 0, 0)'||bg==='transparent'){el.remove();}}});}catch(e){}};"
        +"var AT=/\u0627\u0646\u0642\u0631 \u0644\u0644\u0645\u062a\u0627\u0628\u0639\u0629|\u0623\u0643\u062f \u0623\u0646 \u0639\u0645\u0631\u0643|\u0627\u0644\u0633\u0645\u0627\u062d. \u0644\u0639\u0631\u0636|Verifica que eres|Click (Allow|to continue)|Press Allow|not a robot|ADEX\\.COM|playmogo|18\\+ only|Are you 18/i;"+"var fix2=function(){try{var W=innerWidth,H=innerHeight;document.querySelectorAll('iframe,script[src],img[src],a[href]').forEach(function(el){var u=el.src||el.href;if(!u)return;var h;try{h=new URL(u,location.href).hostname;}catch(e){return;}if(window.__alb&&__alb.b(h)){if(el.tagName==='A'){el.removeAttribute('href');el.style.pointerEvents='none';}else el.remove();}});"+"document.querySelectorAll('body div,body section,body aside').forEach(function(el){var cs=getComputedStyle(el);if(cs.position!=='fixed'&&cs.position!=='absolute')return;if((parseInt(cs.zIndex)||0)<10)return;var r=el.getBoundingClientRect();if(r.width*r.height<W*H*0.12)return;if(el.querySelector('video'))return;if(AT.test((el.innerText||'').slice(0,600)))el.remove();});}catch(e){}};"+"fix();fix2();var tvFix=function(){try{var W=innerWidth,H=innerHeight;if(W>=600){var st=document.getElementById('__altv');if(!st){st=document.createElement('style');st.id='__altv';st.textContent='@media(min-width:600px){.ay-grid,[class*=\'grid\']{display:grid!important;grid-template-columns:repeat(auto-fill,minmax(140px,1fr))!important;gap:12px!important;padding:8px!important;box-sizing:border-box!important;}.ay-card,[class*=\'card\']{width:100%!important;max-width:180px!important;margin:0 auto!important;box-sizing:border-box!important;}.ay-card-media,a[class*=\'media\']{display:block!important;width:100%!important;aspect-ratio:2/3!important;max-height:260px!important;overflow:hidden!important;border-radius:8px!important;position:relative!important;}.ay-card-media img,a[class*=\'media\'] img,img[class*=\'poster\']{width:100%!important;height:100%!important;object-fit:cover!important;display:block!important;}img{max-height:80vh!important;}}';(document.head||document.documentElement).appendChild(st);}}}catch(e){}};tvFix();setInterval(function(){fix();fix2();tvFix();},1500);"
        +"document.addEventListener('click',function(e){var a=e.target&&e.target.closest?e.target.closest('a'):null;if(a&&a.href&&a.host&&a.host!==location.host&&!/^(javascript|#)/.test(a.getAttribute('href')||'')){var t=a.host.split('.').slice(-2)[0],h=location.host.split('.').slice(-2)[0];if(t.indexOf(h)<0&&h.indexOf(t)<0){e.preventDefault();e.stopImmediatePropagation();}}},true);"
        +"}catch(e){}})();";

    private String screen="home";
    private WebView entertainmentWeb;
    private FrameLayout webRoot;
    private View customView;
    private WebChromeClient.CustomViewCallback customCallback;
    private ProgressBar webProgress;
    private TextView webTitle;
    private final HashMap<String,String> sourceStatus=new HashMap<>();
    private final HashMap<String,String> sourceMovedTo=new HashMap<>();

    @SuppressWarnings("deprecation") private String htmlText(String x){return Build.VERSION.SDK_INT>=24?android.text.Html.fromHtml(x,android.text.Html.FROM_HTML_MODE_LEGACY).toString():android.text.Html.fromHtml(x).toString();}
    private SharedPreferences prefs(){return getPreferences(MODE_PRIVATE);}
    private JSONArray loadSources(){
        String s=prefs().getString("ent_sources_v2",null);
        if(s!=null){try{JSONArray a=new JSONArray(s);if(a.length()>0)return a;}catch(Exception ignored){}}
        JSONArray a=new JSONArray();
        for(String[] d:DEFAULT_SOURCES){JSONObject o=new JSONObject();try{o.put("name",d[0]);o.put("url",d[1]);}catch(Exception ignored){}a.put(o);}
        return a;
    }
    private void saveSources(JSONArray a){prefs().edit().putString("ent_sources_v2",a.toString()).apply();}
    private String hostOf(String url){try{String h=Uri.parse(url).getHost();return h==null?"":h.toLowerCase(Locale.ROOT);}catch(Exception e){return "";}}
    private boolean isAdHost(String host){if(host==null)return false;host=host.toLowerCase(Locale.ROOT);for(String a:AD_HOSTS)if(host.equals(a)||host.endsWith("."+a))return true;return (isAdultHost(host)||inBlocklist(host))&&!isAllowedSite(host);}

    private void showEntertainment(){
        destroyWeb();
        base("الترفيه");screen="ent_list";
        TextView krmzi=button(page,"📺  قرمزي — المسلسلات التركية كاملة\nآخر الحلقات • بحث • تشغيل مباشر مع الجودة الفعلية",()->{try{startActivity(new Intent(this,KrmziActivity.class));log("فتح مكتبة قرمزي");}catch(Exception e){toast("تعذر فتح المكتبة.");}});
        krmzi.setTextColor(gold);
        info("مكتبة المصادر","اضغط على المصدر لفتحه في مشغل بملء الشاشة. اضغط مطولًا على أي مصدر لتعديل رابطه أو حذفه، لأن عناوين هذه المواقع تتغير كثيرًا.");
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextColor(white);search.setHintTextColor(muted);search.setHint("ابحث عن مصدر...");page.addView(search);
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);page.addView(list);
        JSONArray sources=loadSources();
        Runnable[] render=new Runnable[1];
        render[0]=()->{
            list.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);int count=0;
            for(int i=0;i<sources.length();i++){
                JSONObject o=sources.optJSONObject(i);if(o==null)continue;
                final String name=o.optString("name"),url=o.optString("url");final int idx=i;
                if(!name.toLowerCase(Locale.ROOT).contains(q)&&!url.toLowerCase(Locale.ROOT).contains(q))continue;count++;
                String st=sourceStatus.get(url);
                TextView b=button(list,"🎞️  "+name+"\n"+hostOf(url)+(st==null?"":"\n"+st),()->openEntertainmentSource(name,url));
                b.setOnLongClickListener(v->{editSourceDialog(idx);return true;});
            }
            if(count==0)list.addView(txt("لا توجد مصادر مطابقة.",14,muted,false));
        };
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render[0].run();}public void afterTextChanged(android.text.Editable e){}});
        render[0].run();
        heading("أدوات");
        button(page,"🩺 فحص المصادر (هل تعمل؟)",()->checkSources(sources,render[0]));
        button(page,"➕ إضافة مصدر جديد",()->editSourceDialog(-1));
        boolean adblock=prefs().getBoolean("ent_adblock",true);
        button(page,adblock?"🛡️ مانع الإعلانات والنوافذ المنبثقة: مفعّل":"🛡️ مانع الإعلانات والنوافذ المنبثقة: متوقف",()->{prefs().edit().putBoolean("ent_adblock",!adblock).apply();showEntertainment();});
        button(page,"↺ استعادة المصادر الافتراضية",()->new AlertDialog.Builder(this).setTitle("استعادة المصادر").setMessage("سيتم حذف تعديلاتك وإرجاع القائمة الأصلية. متابعة؟").setNegativeButton("إلغاء",null).setPositiveButton("استعادة",(d,w)->{prefs().edit().remove("ent_sources_v2").remove("ent_sources").apply();sourceStatus.clear();sourceMovedTo.clear();showEntertainment();}).show());
        info("ملاحظة","هذه المصادر مواقع خارجية لا يتحكم بها التطبيق، وقد تتوقف أو تغيّر عناوينها في أي وقت. استخدم «فحص المصادر» لمعرفة ما يعمل منها، وعدّل الرابط عند انتقال الموقع.");
    }

    private void editSourceDialog(int index){
        JSONArray sources=loadSources();
        JSONObject cur=index>=0?sources.optJSONObject(index):null;
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(20),dp(8),dp(20),0);
        EditText name=new EditText(this);name.setHint("اسم المصدر");name.setSingleLine(true);
        EditText url=new EditText(this);url.setHint("https://example.com/");url.setSingleLine(true);url.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        if(cur!=null){name.setText(cur.optString("name"));String u=cur.optString("url");String moved=sourceMovedTo.get(u);url.setText(moved!=null?moved:u);if(moved!=null)toast("تم ملء العنوان الجديد الذي انتقل إليه الموقع.");}
        box.addView(name);box.addView(url);
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(index>=0?"تعديل المصدر":"إضافة مصدر").setView(box).setNegativeButton("إلغاء",null)
            .setPositiveButton("حفظ",(d,w)->{
                String n=name.getText().toString().trim(),u=url.getText().toString().trim();
                if(n.isEmpty()||u.isEmpty()){toast("أدخل الاسم والرابط.");return;}
                if(!u.startsWith("http://")&&!u.startsWith("https://"))u="https://"+u;
                try{JSONObject o=new JSONObject();o.put("name",n);o.put("url",u);JSONArray a=loadSources();if(index>=0)a.put(index,o);else a.put(o);saveSources(a);log((index>=0?"تعديل":"إضافة")+" مصدر ترفيه: "+n);}catch(Exception e){toast("تعذر الحفظ.");}
                showEntertainment();
            });
        if(index>=0)b.setNeutralButton("حذف",(d,w)->{JSONArray a=loadSources();a.remove(index);saveSources(a);log("حذف مصدر ترفيه");showEntertainment();});
        b.show();
    }

    private void checkSources(JSONArray sources,Runnable render){
        toast("جارٍ فحص المصادر...");
        for(int i=0;i<sources.length();i++){JSONObject o=sources.optJSONObject(i);if(o!=null)sourceStatus.put(o.optString("url"),"⏳ جارٍ الفحص...");}
        render.run();
        java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newFixedThreadPool(4);
        for(int i=0;i<sources.length();i++){
            JSONObject o=sources.optJSONObject(i);if(o==null)continue;final String url=o.optString("url");
            pool.execute(()->{
                String status;HttpURLConnection c=null;
                try{
                    String target=url;int code=0;String finalUrl=url;
                    for(int hop=0;hop<5;hop++){
                        c=(HttpURLConnection)new URL(target).openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(8000);
                        c.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Mobile Safari/537.36");
                        code=c.getResponseCode();String loc=c.getHeaderField("Location");c.disconnect();c=null;
                        if(code>=300&&code<400&&loc!=null){target=new URL(new URL(target),loc).toString();finalUrl=target;}else break;
                    }
                    String h1=hostOf(url),h2=hostOf(finalUrl);
                    if(!h2.isEmpty()&&!h1.equals(h2)){sourceMovedTo.put(url,finalUrl);}
                    if(code>=200&&code<400)status="✅ يعمل";
                    else if(code==403||code==503)status="⚠️ محمي (HTTP "+code+") — غالبًا يعمل داخل المشغل";
                    else status="❌ خطأ HTTP "+code;
                    if(!h2.isEmpty()&&!h1.equals(h2))status+="\n↪ انتقل إلى "+h2+" — اضغط مطولًا للتحديث";
                }catch(java.net.UnknownHostException e){status="❌ النطاق غير موجود (ربما تغيّر العنوان)";}
                catch(java.net.SocketTimeoutException e){status="❌ لا يستجيب (انتهت المهلة)";}
                catch(Exception e){status="❌ تعذر الاتصال";}
                finally{if(c!=null)c.disconnect();}
                final String s=status;
                runOnUiThread(()->{sourceStatus.put(url,s);if("ent_list".equals(screen))render.run();});
            });
        }
        pool.shutdown();
    }

    private TextView barButton(String label,Runnable action){
        TextView b=txt(label,20,gold,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(12),dp(4),dp(12),dp(4));b.setClickable(true);b.setOnClickListener(v->action.run());return b;
    }
    private void openExternal(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("تعذر فتح الرابط.");}}

    private void openEntertainmentSource(String name,String url){
        destroyWeb();
        screen="ent_web";
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(bg);
        LinearLayout bar=new LinearLayout(this);bar.setOrientation(0);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(4),dp(6),dp(4),dp(6));bar.setBackgroundColor(panel);bar.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        bar.addView(barButton("→",this::onBackPressed));
        webTitle=txt(name,15,white,true);webTitle.setSingleLine(true);webTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);bar.addView(webTitle,new LinearLayout.LayoutParams(0,-2,1));
        bar.addView(barButton("↻",()->{if(entertainmentWeb!=null)entertainmentWeb.reload();}));
        bar.addView(barButton("⇱",()->openExternal(entertainmentWeb!=null&&entertainmentWeb.getUrl()!=null?entertainmentWeb.getUrl():url)));
        bar.addView(barButton("✕",()->showEntertainment()));
        root.addView(bar,new LinearLayout.LayoutParams(-1,-2));
        webProgress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);webProgress.setMax(100);webProgress.setProgressTintList(ColorStateList.valueOf(gold));
        root.addView(webProgress,new LinearLayout.LayoutParams(-1,dp(3)));
        webRoot=new FrameLayout(this);webRoot.setBackgroundColor(Color.BLACK);root.addView(webRoot,new LinearLayout.LayoutParams(-1,0,1));
        entertainmentWeb=new WebView(this);entertainmentWeb.setBackgroundColor(Color.BLACK);
        webRoot.addView(entertainmentWeb,new FrameLayout.LayoutParams(-1,-1));
        setContentView(root);

        WebSettings ws=entertainmentWeb.getSettings();
        ws.setJavaScriptEnabled(true);ws.setDomStorageEnabled(true);ws.setDatabaseEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);ws.setLoadsImagesAutomatically(true);
        ws.setLoadWithOverviewMode(true);ws.setUseWideViewPort(true);
        ws.setBuiltInZoomControls(true);ws.setDisplayZoomControls(false);
        ws.setAllowFileAccess(false);ws.setAllowContentAccess(false);
        ws.setJavaScriptCanOpenWindowsAutomatically(false);ws.setSupportMultipleWindows(true);
        if(Build.VERSION.SDK_INT>=21)ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        ws.setUserAgentString(ws.getUserAgentString().replace("; wv",""));
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);
        try{ws.setRenderPriority(WebSettings.RenderPriority.HIGH);}catch(Exception ignored){}
        entertainmentWeb.setLayerType(View.LAYER_TYPE_HARDWARE,null);
        entertainmentWeb.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(entertainmentWeb,true);
        final boolean adblock=prefs().getBoolean("ent_adblock",true);
        if(adblock)entertainmentWeb.addJavascriptInterface(new AdBridge(),"__alb");
        allowedSites.clear();blockedCount=0;allowedSites.add(baseDomain(hostOf(url)));
        String movedTo=sourceMovedTo.get(url);if(movedTo!=null)allowedSites.add(baseDomain(hostOf(movedTo)));

        entertainmentWeb.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){
                Uri u=request.getUrl();String scheme=u.getScheme()==null?"":u.getScheme().toLowerCase(Locale.ROOT);
                if("http".equals(scheme)||"https".equals(scheme)){
                    if(adblock&&isAdHost(u.getHost())){noteBlocked();return true;}
                    if(adblock&&request.isForMainFrame()&&!isAllowedSite(u.getHost())){
                        // تحويل بدون نقر من المستخدم = انتقال الموقع لعنوان جديد، نسمح به ونحفظه
                        if(Build.VERSION.SDK_INT>=24&&request.isRedirect()&&!request.hasGesture()&&!isAdultHost(u.getHost())&&view.getUrl()!=null&&isAllowedSite(hostOf(view.getUrl()))&&view.copyBackForwardList().getSize()<=1){allowedSites.add(baseDomain(u.getHost()));return false;}
                        noteBlocked();return true;
                    }
                    return false;
                }
                if("intent".equals(scheme)){
                    try{Intent i=Intent.parseUri(u.toString(),Intent.URI_INTENT_SCHEME);String fb=i.getStringExtra("browser_fallback_url");if(fb!=null&&fb.startsWith("http"))view.loadUrl(fb);}catch(Exception ignored){}
                    return true;
                }
                return true; // منع روابط التطبيقات الخارجية والإعلانات (market:, tg:, ...)
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
                if(adblock&&isAdHost(request.getUrl().getHost()))return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));
                return null;
            }
            @Override public void onPageStarted(WebView view,String u,android.graphics.Bitmap favicon){if(webProgress!=null)webProgress.setVisibility(View.VISIBLE);if(adblock)view.evaluateJavascript(POPUP_KILLER_JS,null);}
            @Override public void onPageFinished(WebView view,String u){if(webProgress!=null)webProgress.setVisibility(View.GONE);if(adblock)view.evaluateJavascript(POPUP_KILLER_JS,null);}
            @Override public void onReceivedError(WebView view,WebResourceRequest request,WebResourceError error){
                if(request.isForMainFrame())showWebError(name,url,String.valueOf(error.getDescription()));
            }
        });
        entertainmentWeb.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView view,int p){if(webProgress!=null){webProgress.setProgress(p);webProgress.setVisibility(p>=100?View.GONE:View.VISIBLE);}if(adblock&&p>=30)view.evaluateJavascript(POPUP_KILLER_JS,null);}
            @Override public boolean onCreateWindow(WebView view,boolean isDialog,boolean isUserGesture,android.os.Message resultMsg){noteBlocked();return false;}
            @Override public boolean onJsAlert(WebView view,String u,String message,android.webkit.JsResult result){result.cancel();return true;}
            @Override public boolean onJsConfirm(WebView view,String u,String message,android.webkit.JsResult result){result.cancel();return true;}
            @Override public void onReceivedTitle(WebView view,String title){if(webTitle!=null&&title!=null&&!title.startsWith("http"))webTitle.setText(title);}
            @Override public void onShowCustomView(View view,CustomViewCallback callback){
                if(customView!=null){callback.onCustomViewHidden();return;}
                customView=view;customCallback=callback;
                FrameLayout decor=(FrameLayout)getWindow().getDecorView();
                view.setBackgroundColor(Color.BLACK);
                decor.addView(view,new FrameLayout.LayoutParams(-1,-1));
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                setVideoImmersive(true);
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            }
            @Override public void onHideCustomView(){exitFullscreenVideo();}
            @Override public android.graphics.Bitmap getDefaultVideoPoster(){return android.graphics.Bitmap.createBitmap(1,1,android.graphics.Bitmap.Config.ARGB_8888);}
        });
        entertainmentWeb.loadUrl(url);
        log("فتح مصدر ترفيه: "+name);
    }

    @SuppressWarnings("deprecation")
    private void setVideoImmersive(boolean on){
        View d=getWindow().getDecorView();
        if(on)d.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        else d.setSystemUiVisibility(0);
    }
    private void exitFullscreenVideo(){
        if(customView==null)return;
        ((FrameLayout)getWindow().getDecorView()).removeView(customView);
        customView=null;
        if(customCallback!=null){try{customCallback.onCustomViewHidden();}catch(Exception ignored){}customCallback=null;}
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setVideoImmersive(false);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }
    private void showWebError(String name,String url,String desc){
        if(webRoot==null)return;
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setGravity(Gravity.CENTER);box.setPadding(dp(24),dp(24),dp(24),dp(24));box.setBackgroundColor(bg);box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView t=txt("تعذر فتح "+name,20,gold,true);t.setGravity(Gravity.CENTER);box.addView(t);
        TextView m=txt("قد يكون الموقع متوقفًا أو غيّر عنوانه، أو أن الإنترنت غير متاح.\n("+desc+")",14,muted,false);m.setGravity(Gravity.CENTER);box.addView(m);
        button(box,"↻ إعادة المحاولة",()->{webRoot.removeView(box);if(entertainmentWeb!=null)entertainmentWeb.loadUrl(url);});
        button(box,"⇱ فتح في المتصفح",()->openExternal(url));
        button(box,"↩ رجوع إلى المصادر",this::showEntertainment);
        webRoot.addView(box,new FrameLayout.LayoutParams(-1,-1));
    }
    private void destroyWeb(){
        stopMic();
        exitFullscreenVideo();
        if(entertainmentWeb!=null){
            try{ViewGroup p=(ViewGroup)entertainmentWeb.getParent();if(p!=null)p.removeView(entertainmentWeb);entertainmentWeb.stopLoading();entertainmentWeb.loadUrl("about:blank");entertainmentWeb.destroy();}catch(Exception ignored){}
            entertainmentWeb=null;
        }
        webRoot=null;webProgress=null;webTitle=null;
    }
    @Override protected void onPause(){super.onPause();stopMic();if(entertainmentWeb!=null)entertainmentWeb.onPause();}
    @Override protected void onResume(){super.onResume();if(entertainmentWeb!=null)entertainmentWeb.onResume();}
    @Override protected void onDestroy(){destroyWeb();super.onDestroy();}
    @Override public void onBackPressed(){
        if(customView!=null){exitFullscreenVideo();return;}
        if("ent_web".equals(screen)){
            if(entertainmentWeb!=null&&entertainmentWeb.canGoBack()){entertainmentWeb.goBack();return;}
            showEntertainment();return;
        }
        if("boxsub".equals(screen)){showBox();return;}
        if("home".equals(screen)){super.onBackPressed();return;}
        showHome();
    }

    private List<PackageInfo> installed(){ArrayList<PackageInfo> out=new ArrayList<>();PackageManager pm=getPackageManager();try{out.addAll(pm.getInstalledPackages(PackageManager.GET_PERMISSIONS));}catch(Exception e){log("تعذر قراءة التطبيقات: "+e.getMessage());}Collections.sort(out,(a,b)->String.valueOf(pm.getApplicationLabel(a.applicationInfo)).compareToIgnoreCase(String.valueOf(pm.getApplicationLabel(b.applicationInfo))));return out;}
    private void showApps(){base("إدارة التطبيقات");List<PackageInfo> apps=installed();info("التطبيقات المثبتة", "عدد التطبيقات التي أتاح Android عرضها: "+apps.size()+"\nاختر تطبيقًا لعرض حجمه التقريبي وأذوناته وفتح صفحة إدارته.");EditText search=new EditText(this);search.setSingleLine(true);search.setHint("ابحث باسم التطبيق");search.setTextColor(white);search.setHintTextColor(muted);page.addView(search);LinearLayout list=new LinearLayout(this);list.setOrientation(1);page.addView(list);Runnable render=()->{list.removeAllViews();String q=search.getText().toString().toLowerCase(Locale.ROOT);int shown=0;for(PackageInfo pi:apps){String label=String.valueOf(getPackageManager().getApplicationLabel(pi.applicationInfo));if(!label.toLowerCase(Locale.ROOT).contains(q)&&!pi.packageName.toLowerCase(Locale.ROOT).contains(q))continue;shown++;String size="حجم ملف APK: "+formatBytes(new File(pi.applicationInfo.sourceDir).length());button(list,label+"\n"+pi.packageName+"\n"+size,()->appDetails(pi));}if(shown==0)list.addView(txt("لا توجد نتائج.",14,muted,false));};search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render.run();}public void afterTextChanged(android.text.Editable e){}});render.run();button(page,"فتح إعدادات الوصول إلى بيانات الاستخدام",()->openSettings(Settings.ACTION_USAGE_ACCESS_SETTINGS,"إعدادات الوصول إلى بيانات الاستخدام"));}
    private void appDetails(PackageInfo pi){String label=String.valueOf(getPackageManager().getApplicationLabel(pi.applicationInfo));base("تفاصيل التطبيق");long apk=new File(pi.applicationInfo.sourceDir).length();info(label, "الحزمة: "+pi.packageName+"\nحجم APK التقريبي: "+formatBytes(apk)+"\nحجم بيانات التطبيق لا يمكن قراءته دائمًا دون صلاحية خاصة من النظام.");StringBuilder perms=new StringBuilder();if(pi.requestedPermissions!=null){for(int i=0;i<pi.requestedPermissions.length;i++){String p=pi.requestedPermissions[i];boolean granted=pi.requestedPermissionsFlags!=null&&(pi.requestedPermissionsFlags[i]&PackageInfo.REQUESTED_PERMISSION_GRANTED)!=0;perms.append(granted?"✓ ":"○ ").append(permissionName(p)).append("\n");}}info("الأذونات التي يطلبها التطبيق",perms.length()==0?"لم يعلن التطبيق عن أذونات.":perms.toString());button(page,"فتح معلومات التطبيق وإدارة الأذونات والبطارية",()->{log("فتح معلومات التطبيق: "+pi.packageName);Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+pi.packageName));startActivity(i);});button(page,"فتح التطبيق",()->{Intent i=getPackageManager().getLaunchIntentForPackage(pi.packageName);if(i!=null)startActivity(i);else toast("لا يوجد نشاط تشغيل لهذا التطبيق.");});}
    private String permissionName(String p){int i=p.lastIndexOf('.');return i>=0?p.substring(i+1):p;}

    private void showPermissions(){base("مراجعة الأذونات");List<PackageInfo> apps=installed();int requested=0,granted=0;for(PackageInfo pi:apps)if(pi.requestedPermissions!=null)for(int i=0;i<pi.requestedPermissions.length;i++){requested++;if(pi.requestedPermissionsFlags!=null&&(pi.requestedPermissionsFlags[i]&PackageInfo.REQUESTED_PERMISSION_GRANTED)!=0)granted++;}info("ملخص الأذونات", "الأذونات المعلنة عبر التطبيقات: "+requested+"\nالممنوحة حاليًا: "+granted+"\nهذه قراءة للأذونات التي يعلن عنها كل تطبيق؛ بعض صلاحيات النظام الخاصة تُدار من صفحات مستقلة.");button(page,"قائمة التطبيقات وأذوناتها",this::showApps);button(page,"لوحة الخصوصية في Android",()->openSettings("android.settings.PRIVACY_SETTINGS","الخصوصية"));button(page,"مدير الأذونات",()->openSettings("android.intent.action.MANAGE_APP_PERMISSIONS","مدير الأذونات"));button(page,"الوصول الخاص للتطبيقات",()->openSettings("android.settings.MANAGE_SPECIAL_APP_ACCESS","الوصول الخاص"));button(page,"إمكانية الوصول",()->openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS,"إمكانية الوصول"));}

    private void showBattery(){base("تحليل البطارية");Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(b==null){info("البطارية","تعذر قراءة بيانات البطارية.");return;}int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,100),status=b.getIntExtra(BatteryManager.EXTRA_STATUS,-1),health=b.getIntExtra(BatteryManager.EXTRA_HEALTH,-1),plug=b.getIntExtra(BatteryManager.EXTRA_PLUGGED,0),temp=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1),volt=b.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);String charging=(status==BatteryManager.BATTERY_STATUS_CHARGING||status==BatteryManager.BATTERY_STATUS_FULL)?"قيد الشحن":"غير متصل بالشاحن";String healthText=health==BatteryManager.BATTERY_HEALTH_GOOD?"جيدة":health==BatteryManager.BATTERY_HEALTH_OVERHEAT?"مرتفعة الحرارة":health==BatteryManager.BATTERY_HEALTH_DEAD?"تالفة":health==BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE?"جهد مرتفع":"غير محددة";info("حالة البطارية","المستوى: "+(level*100/Math.max(1,scale))+"%\nالحالة: "+charging+"\nالصحة المعلنة: "+healthText+"\nدرجة الحرارة: "+(temp>=0?(temp/10.0)+" °C":"غير متاحة")+"\nالجهد: "+(volt>=0?volt+" mV":"غير متاح"));BatteryManager bm=(BatteryManager)getSystemService(BATTERY_SERVICE);if(Build.VERSION.SDK_INT>=21&&bm!=null){int cap=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);info("مستوى الشحن من BatteryManager",cap>=0?cap+"%":"غير متاح");}info("استهلاك التطبيقات","تفصيل استهلاك الطاقة لكل تطبيق يعتمد على إحصاءات النظام/الشركة المصنّعة ولا توفره واجهة Android العامة بشكل موحد. يمكنك فتح صفحة البطارية الرسمية لرؤية التفاصيل المتاحة على جهازك.");button(page,"فتح إعدادات البطارية",()->openSettings(Intent.ACTION_POWER_USAGE_SUMMARY,"استهلاك البطارية"));}

    private void showNetwork(){base("الإنترنت واستهلاك البيانات");ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network nw=cm==null?null:cm.getActiveNetwork();NetworkCapabilities nc=nw==null?null:cm.getNetworkCapabilities(nw);String type="غير متصل";if(nc!=null){if(nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))type="Wi‑Fi";else if(nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))type="بيانات الهاتف";else if(nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))type="Ethernet";else if(nc.hasTransport(NetworkCapabilities.TRANSPORT_VPN))type="VPN";}info("الشبكة الحالية",type+"\nالاتصال بالإنترنت: "+(nc!=null&&nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)?"متاح بحسب النظام":"غير مؤكد/غير متاح"));long rx=TrafficStats.getTotalRxBytes(),tx=TrafficStats.getTotalTxBytes(),mrx=TrafficStats.getMobileRxBytes(),mtx=TrafficStats.getMobileTxBytes();info("حركة البيانات منذ إعادة تشغيل الهاتف","إجمالي التنزيل: "+formatBytes(rx)+"\nإجمالي الرفع: "+formatBytes(tx)+"\nبيانات الهاتف تنزيل: "+formatBytes(mrx)+"\nبيانات الهاتف رفع: "+formatBytes(mtx)+"\nهذه عدادات تقريبية منذ الإقلاع وليست بديلاً عن دورة الفوترة لدى شركة الاتصالات.");button(page,"إعدادات الشبكة والإنترنت",()->openSettings(Settings.ACTION_NETWORK_OPERATOR_SETTINGS,"الشبكة"));button(page,"استخدام البيانات",()->openSettings(Settings.ACTION_DATA_USAGE_SETTINGS,"استخدام البيانات"));button(page,"إعدادات Wi‑Fi",()->openSettings(Settings.ACTION_WIFI_SETTINGS,"Wi‑Fi"));button(page,"إعدادات VPN",()->openSettings("android.settings.VPN_SETTINGS","VPN"));}

    private void showFiles(){base("إدارة الملفات");info("اختيار مجلد","اختر مجلدًا من منتقي Android. سيقرأ التطبيق أسماء الملفات وأحجامها وتواريخها داخل المجلد الذي تختاره فقط. لن يحذف أو ينقل أي ملف.");button(page,"اختيار مجلد للفحص",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_TREE);});if(selectedTree!=null){info("المجلد المحدد",selectedTree.toString());button(page,"إعادة فحص الملفات",()->scanTree());}}
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==PICK_BOX_APK||requestCode==PICK_BOX_FILE){if(resultCode==RESULT_OK&&data!=null){ArrayList<Uri> us=new ArrayList<>();if(data.getClipData()!=null)for(int i=0;i<data.getClipData().getItemCount();i++)us.add(data.getClipData().getItemAt(i).getUri());else if(data.getData()!=null)us.add(data.getData());if(!us.isEmpty())boxPushUris(us,requestCode==PICK_BOX_APK);}return;}if(requestCode==PICK_CHAT_FILE){if(resultCode==RESULT_OK&&data!=null)handlePickedFiles(data);return;}if(requestCode==REQ_SPEECH_INTENT){if(resultCode==RESULT_OK&&data!=null){ArrayList<String> r=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);if(r!=null&&!r.isEmpty()&&chatInput!=null){String cur=chatInput.getText().toString().trim();chatInput.setText(cur.isEmpty()?r.get(0):cur+" "+r.get(0));chatInput.setSelection(chatInput.getText().length());}}return;}if(requestCode==PICK_TREE&&resultCode==RESULT_OK&&data!=null){selectedTree=data.getData();int flags=data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);try{getContentResolver().takePersistableUriPermission(selectedTree,flags);}catch(Exception ignored){}log("اختيار مجلد للفحص");scanTree();}}
    private static class FileRow{String name,path,mime;long size,modified;}
    private void scanTree(){if(selectedTree==null)return;base("نتائج فحص الملفات");ArrayList<FileRow> rows=new ArrayList<>();try{Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(selectedTree,DocumentsContract.getTreeDocumentId(selectedTree));scanChildren(children,rows,0);}catch(Exception e){info("تعذر الفحص",e.getMessage()==null?"تعذر الوصول إلى المجلد.":e.getMessage());return;}Collections.sort(rows,(a,b)->Long.compare(b.size,a.size));long total=0;for(FileRow r:rows)total+=r.size;info("ملخص الملفات","عدد الملفات: "+rows.size()+"\nالحجم الإجمالي المعروف: "+formatBytes(total)+"\nالملفات الكبيرة (أكبر من 100 MB): "+rows.stream().filter(x->x.size>=100L*1024*1024).count());heading("أكبر الملفات");int limit=Math.min(80,rows.size());for(int i=0;i<limit;i++){FileRow r=rows.get(i);button(page,r.name+"\n"+formatBytes(r.size)+" • "+r.mime,()->fileInfo(r));}if(rows.size()>80)info("تنبيه","تم عرض أكبر 80 ملفًا فقط لتجنب بطء الواجهة.");button(page,"فحص الملفات المكررة (بصمة SHA-256)",()->findDuplicates(rows));}
    private void scanChildren(Uri children,ArrayList<FileRow> out,int depth){if(depth>12||out.size()>5000)return;String[] proj={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE,DocumentsContract.Document.COLUMN_SIZE,DocumentsContract.Document.COLUMN_LAST_MODIFIED};try(Cursor c=getContentResolver().query(children,proj,null,null,null)){if(c==null)return;while(c.moveToNext()&&out.size()<5000){String id=c.getString(0),name=c.getString(1),mime=c.getString(2);if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){Uri sub=DocumentsContract.buildChildDocumentsUriUsingTree(selectedTree,id);scanChildren(sub,out,depth+1);}else{FileRow r=new FileRow();r.name=name==null?"بدون اسم":name;r.path=id;r.mime=mime==null?"نوع غير معروف":mime;r.size=c.isNull(3)?0:c.getLong(3);r.modified=c.isNull(4)?0:c.getLong(4);out.add(r);}}}catch(Exception e){Log.w("AgentFiles","scan",e);}}
    private void fileInfo(FileRow r){String when=r.modified>0?new Date(r.modified).toString():"غير متاح";new AlertDialog.Builder(this).setTitle(r.name).setMessage("الحجم: "+formatBytes(r.size)+"\nالنوع: "+r.mime+"\nآخر تعديل: "+when+"\n\nلن يتم تعديل الملف.").setPositiveButton("حسنًا",null).show();}
    private void findDuplicates(ArrayList<FileRow> rows){base("فحص الملفات المكررة");info("طريقة الفحص","تتم مقارنة الملفات ذات الحجم نفسه باستخدام بصمة SHA‑256. الملفات التي لا يسمح مزود التخزين بقراءتها قد لا تدخل في المقارنة.");new Thread(()->{HashMap<String,ArrayList<String>> map=new HashMap<>();HashMap<Long,ArrayList<FileRow>> bySize=new HashMap<>();for(FileRow r:rows)if(r.size>0)bySize.computeIfAbsent(r.size,k->new ArrayList<>()).add(r);int done=0;for(ArrayList<FileRow> group:bySize.values()){if(group.size()<2)continue;for(FileRow r:group){try{Uri u=DocumentsContract.buildDocumentUriUsingTree(selectedTree,r.path);String hash=sha256(getContentResolver().openInputStream(u));if(hash!=null)map.computeIfAbsent(hash,k->new ArrayList<>()).add(r.name+" — "+formatBytes(r.size));}catch(Exception ignored){}if(++done>1500)break;}}ArrayList<String> dup=new ArrayList<>();for(ArrayList<String> g:map.values())if(g.size()>1)dup.add(String.join("\n",g));runOnUiThread(()->{if(isFinishing())return;if(dup.isEmpty())info("النتيجة","لم يتم العثور على ملفات مكررة يمكن إثبات تطابقها.");else{info("ملفات مكررة محتملة","عدد مجموعات التكرار: "+dup.size());for(String s:dup)info("مجموعة متطابقة",s);}info("الحماية","لم يُحذف أو يُنقل أي ملف.");});}).start();}
    private String sha256(InputStream in)throws Exception{if(in==null)return null;MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream x=in){byte[] b=new byte[32768];int n;while((n=x.read(b))>0)md.update(b,0,n);}StringBuilder s=new StringBuilder();for(byte v:md.digest())s.append(String.format(Locale.US,"%02x",v));return s.toString();}

    // ======================= الوكيل الذكي =======================
    private static final String[][] AI_PROVIDERS={
        {"Google Gemini (مجاني بحدود)","https://generativelanguage.googleapis.com/v1beta/openai/chat/completions","gemini-2.5-flash","https://aistudio.google.com/apikey"},
        {"Groq (مجاني بحدود وسريع جدًا)","https://api.groq.com/openai/v1/chat/completions","llama-3.3-70b-versatile","https://console.groq.com/keys"},
        {"OpenRouter","https://openrouter.ai/api/v1/chat/completions","openai/gpt-4o-mini","https://openrouter.ai/keys"},
        {"OpenAI","https://api.openai.com/v1/chat/completions","gpt-4o-mini","https://platform.openai.com/api-keys"},
        {"DeepSeek","https://api.deepseek.com/chat/completions","deepseek-chat","https://platform.deepseek.com/api_keys"},
        {"مخصص (متوافق مع OpenAI)","","",""}
    };
    private EditText chatInput;
    private LinearLayout chatMessages;
    private ScrollView chatScroll;
    private View typingView;
    private boolean chatBusy=false;
    private final ArrayList<JSONObject> conversation=new ArrayList<>();
    private boolean conversationLoaded=false;

    private JSONObject message(String role,String content){JSONObject o=new JSONObject();try{o.put("role",role);o.put("content",content);}catch(Exception ignored){}return o;}
    private void loadConversation(){
        if(conversationLoaded)return;conversationLoaded=true;
        try{JSONArray a=new JSONArray(prefs().getString("chat_history","[]"));for(int i=0;i<a.length();i++)conversation.add(a.getJSONObject(i));}catch(Exception ignored){}
    }
    private void saveConversation(){
        while(conversation.size()>60)conversation.remove(0);
        JSONArray a=new JSONArray();for(JSONObject o:conversation)a.put(o);
        prefs().edit().putString("chat_history",a.toString()).apply();
    }
    private boolean aiReady(){return prefs().getBoolean("cloud_enabled",false)&&prefs().getString("cloud_key_enc",null)!=null;}
    private String providerName(){int p=prefs().getInt("cloud_provider",0);return p>=0&&p<AI_PROVIDERS.length?AI_PROVIDERS[p][0]:"مخصص";}

    private void showAssistant(){
        destroyWeb();
        loadConversation();
        screen="chat";
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(bg);root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout bar=new LinearLayout(this);bar.setOrientation(0);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(4),dp(8),dp(4),dp(8));bar.setBackgroundColor(panel);
        bar.addView(barButton("→",this::showHome));
        LinearLayout titles=new LinearLayout(this);titles.setOrientation(1);
        TextView t=txt("🤖 الوكيل الذكي",17,gold,true);t.setPadding(0,0,0,0);titles.addView(t);
        TextView s=txt(aiReady()?"● متصل عبر "+providerName()+" • "+prefs().getString("cloud_model",""):"○ غير مُعد — اضغط ⚙ للإعداد",11,aiReady()?Color.rgb(120,210,140):muted,false);s.setPadding(0,0,0,0);titles.addView(s);
        bar.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        bar.addView(barButton("⚙",this::showCloudSettings));
        bar.addView(barButton("🗑",()->new AlertDialog.Builder(this).setTitle("مسح المحادثة").setMessage("هل تريد مسح المحادثة الحالية؟").setNegativeButton("إلغاء",null).setPositiveButton("مسح",(d,w)->{conversation.clear();saveConversation();deleteChatImages();showAssistant();}).show()));
        root.addView(bar,new LinearLayout.LayoutParams(-1,-2));

        chatScroll=new ScrollView(this);chatScroll.setFillViewport(true);
        chatMessages=new LinearLayout(this);chatMessages.setOrientation(1);chatMessages.setPadding(dp(12),dp(12),dp(12),dp(12));
        chatScroll.addView(chatMessages);
        root.addView(chatScroll,new LinearLayout.LayoutParams(-1,0,1));

        HorizontalScrollView chipsScroll=new HorizontalScrollView(this);chipsScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout chips=new LinearLayout(this);chips.setOrientation(0);chips.setPadding(dp(8),dp(4),dp(8),dp(4));
        String[][] quick={{"🧹 نظّف الجوال","نظّف جوالي من الملفات المكررة والكبيرة وغير المفيدة"},{"🛠️ أصلح الشبكة","افحص الشبكة وأصلح مشكلة الإنترنت"},{"🩺 فحص الأعطال","افحص أعطال الجهاز وأصلحها"},{"🗂️ رتّب التنزيلات","رتّب ملفات التنزيلات"},{"🔋 حالة البطارية","ما حالة بطارية هاتفي الآن؟ وهل تنصحني بشيء؟"},{"💡 نصائح تسريع","أعطني نصائح عملية لتسريع هاتفي الأندرويد وتوفير البطارية."},{"🎬 اقترح فيلمًا","اقترح عليّ 5 أفلام عربية أو أجنبية مميزة مع نبذة قصيرة."}};
        for(String[] q:quick){TextView c=txt(q[0],13,white,false);c.setPadding(dp(12),dp(6),dp(12),dp(6));c.setBackground(roundBg(panel,dp(16),gold));c.setOnClickListener(v->{chatInput.setText(q[1]);sendAssistantMessage();});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMarginEnd(dp(6));chips.addView(c,lp);}
        chipsScroll.addView(chips);root.addView(chipsScroll,new LinearLayout.LayoutParams(-1,-2));

        attachStrip=new LinearLayout(this);attachStrip.setOrientation(0);attachStrip.setPadding(dp(8),dp(4),dp(8),dp(4));attachStrip.setBackgroundColor(panel);
        attachScroll=new HorizontalScrollView(this);attachScroll.setHorizontalScrollBarEnabled(false);attachScroll.addView(attachStrip);
        root.addView(attachScroll,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout inputBar=new LinearLayout(this);inputBar.setOrientation(0);inputBar.setGravity(Gravity.BOTTOM);inputBar.setPadding(dp(8),dp(6),dp(8),dp(10));inputBar.setBackgroundColor(panel);
        TextView attach=roundIcon("📎");attach.setOnClickListener(v->pickChatFiles());
        LinearLayout.LayoutParams al=new LinearLayout.LayoutParams(dp(44),dp(44));al.setMarginEnd(dp(4));inputBar.addView(attach,al);
        micButton=roundIcon("🎤");micButton.setOnClickListener(v->toggleMic());
        micButton.setOnLongClickListener(v->{String l="ar".equals(prefs().getString("mic_lang","ar"))?"en":"ar";prefs().edit().putString("mic_lang",l).apply();toast("لغة المايك: "+("ar".equals(l)?"العربية":"English"));return true;});
        LinearLayout.LayoutParams ml=new LinearLayout.LayoutParams(dp(44),dp(44));ml.setMarginEnd(dp(6));inputBar.addView(micButton,ml);
        chatInput=new EditText(this);chatInput.setTextColor(white);chatInput.setHintTextColor(muted);chatInput.setHint("اكتب رسالتك...");chatInput.setMaxLines(5);chatInput.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        chatInput.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE|InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        inputBar.addView(chatInput,new LinearLayout.LayoutParams(0,-2,1));
        TextView send=txt("إرسال",15,bg,true);send.setGravity(Gravity.CENTER);send.setPadding(dp(16),dp(10),dp(16),dp(10));send.setBackground(roundBg(gold,dp(20),gold));send.setOnClickListener(v->sendAssistantMessage());
        LinearLayout.LayoutParams sl=new LinearLayout.LayoutParams(-2,-2);sl.setMarginStart(dp(6));inputBar.addView(send,sl);
        root.addView(inputBar,new LinearLayout.LayoutParams(-1,-2));
        setContentView(root);
        renderAttachStrip();

        if(conversation.isEmpty()){
            addChatBubble(aiReady()?"مرحبًا! أنا وكيلك الذكي. اسألني أي شيء، أو اطلب مني مساعدتك في هاتفك (البطارية، الشبكة، التطبيقات، الملفات) وسأفتح لك القسم المناسب.":"مرحبًا! لتفعيل الذكاء الاصطناعي الكامل أحتاج مفتاح API من مزود مثل Google Gemini أو Groq (كلاهما يقدم استخدامًا مجانيًا محدودًا).\n[[open:settings]]",true,false);
        }else{for(JSONObject m:conversation){String role=m.optString("role");if("user".equals(role))addChatBubble(m.optString("display",m.optString("content")),false,false,m.optJSONArray("images"));else if("assistant".equals(role))addChatBubble(m.optString("content"),true,false);}}
        if(chatBusy)showTyping();
        scrollChatToBottom();
    }
    private android.graphics.drawable.GradientDrawable roundBg(int color,int radius,int stroke){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(radius);if(stroke!=color)d.setStroke(dp(1),stroke);return d;}
    private void scrollChatToBottom(){if(chatScroll!=null)chatScroll.post(()->chatScroll.fullScroll(View.FOCUS_DOWN));}

    private static final java.util.regex.Pattern ACTION_TAG=java.util.regex.Pattern.compile("\\[\\[\\s*(open|retry)\\s*:?\\s*([a-z_]*)\\s*\\]\\]");
    private void addChatBubble(String body,boolean assistant,boolean isError){addChatBubble(body,assistant,isError,null);}
    private void addChatBubble(String body,boolean assistant,boolean isError,JSONArray images){
        if(chatMessages==null||!"chat".equals(screen))return;
        ArrayList<String[]> actions=new ArrayList<>();
        String clean=body==null?"":body;
        if(assistant){
            java.util.regex.Matcher m=ACTION_TAG.matcher(clean);
            while(m.find())actions.add(new String[]{m.group(1),m.group(2)});
            clean=ACTION_TAG.matcher(clean).replaceAll("").trim();
            clean=clean.replaceAll("\\*\\*(.+?)\\*\\*","$1").replaceAll("(?m)^#{1,6}\\s*","");
        }
        LinearLayout wrap=new LinearLayout(this);wrap.setOrientation(1);
        TextView t=txt(clean,15,assistant?white:bg,false);t.setTextIsSelectable(true);t.setLineSpacing(dp(3),1f);
        t.setPadding(dp(14),dp(10),dp(14),dp(10));
        t.setMaxWidth((int)(getResources().getDisplayMetrics().widthPixels*0.82));
        t.setBackground(roundBg(isError?Color.rgb(70,30,30):(assistant?panel:gold),dp(16),isError?Color.rgb(200,90,90):(assistant?Color.rgb(60,62,70):gold)));
        if(images!=null&&images.length()>0){
            LinearLayout row=new LinearLayout(this);row.setOrientation(0);
            for(int i=0;i<images.length()&&i<4;i++){
                try{android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();o.inSampleSize=4;android.graphics.Bitmap bm=android.graphics.BitmapFactory.decodeFile(images.getString(i),o);if(bm==null)continue;
                    ImageView iv=new ImageView(this);iv.setImageBitmap(bm);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);iv.setClipToOutline(true);iv.setBackground(roundBg(panel,dp(12),gold));
                    LinearLayout.LayoutParams il=new LinearLayout.LayoutParams(dp(92),dp(92));il.setMarginStart(dp(4));il.bottomMargin=dp(4);row.addView(iv,il);}catch(Exception ignored){}
            }
            if(row.getChildCount()>0)wrap.addView(row,new LinearLayout.LayoutParams(-2,-2));
        }
        if(!clean.isEmpty())wrap.addView(t,new LinearLayout.LayoutParams(-2,-2));
        for(String[] a:actions){
            String label;Runnable r;
            if("retry".equals(a[0])){label="↻ إعادة المحاولة";r=this::retryLast;}
            else{String[] info=actionFor(a[1]);if(info==null)continue;label=info[0];final String key=a[1];r=()->runAction(key);}
            TextView b=txt(label,13,gold,true);b.setPadding(dp(12),dp(6),dp(12),dp(6));b.setBackground(roundBg(bg,dp(14),gold));b.setOnClickListener(v->r.run());
            LinearLayout.LayoutParams bl=new LinearLayout.LayoutParams(-2,-2);bl.topMargin=dp(6);wrap.addView(b,bl);
        }
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.bottomMargin=dp(10);
        lp.gravity=assistant?Gravity.LEFT:Gravity.RIGHT;
        wrap.setGravity(assistant?Gravity.LEFT:Gravity.RIGHT);
        int pos=typingView!=null&&typingView.getParent()==chatMessages?chatMessages.indexOfChild(typingView):chatMessages.getChildCount();
        chatMessages.addView(wrap,pos,lp);
        scrollChatToBottom();
    }
    private String[] actionFor(String key){
        switch(key){
            case "battery":return new String[]{"🔋 فتح البطارية"};
            case "network":return new String[]{"📶 فتح الشبكة والبيانات"};
            case "apps":return new String[]{"🧩 فتح إدارة التطبيقات"};
            case "files":return new String[]{"📁 فتح إدارة الملفات"};
            case "permissions":return new String[]{"🔐 فتح الأذونات"};
            case "entertainment":return new String[]{"🎬 فتح الترفيه"};
            case "audit":return new String[]{"🛡️ فتح سجل الحماية"};
            case "settings":return new String[]{"⚙️ إعداد الذكاء الاصطناعي"};
            case "clean":return new String[]{"🧹 فحص وتنظيف الجوال"};
            case "organize":return new String[]{"🗂️ ترتيب مجلد التنزيلات"};
            case "doctor":return new String[]{"🛠️ فحص وإصلاح الأعطال"};
            case "netfix":return new String[]{"⚡ إصلاح سريع للشبكة"};
            case "update":return new String[]{"🔄 التحقق من التحديث"};
            default:return null;
        }
    }
    private void runAction(String key){
        log("الوكيل فتح قسم: "+key);
        switch(key){
            case "battery":showBattery();break;case "network":showNetwork();break;case "apps":showApps();break;case "files":showFiles();break;
            case "permissions":showPermissions();break;case "entertainment":showEntertainment();break;case "audit":showAudit();break;case "settings":showCloudSettings();break;
            case "clean":if(hasAllFiles())runCleanScan();else showCleaner();break;case "organize":confirmOrganize();break;case "doctor":showDoctor();break;case "netfix":quickNetFix();break;case "update":checkForUpdate(false);break;
        }
    }
    private void showTyping(){
        if(chatMessages==null||!"chat".equals(screen))return;
        if(typingView!=null&&typingView.getParent()!=null)((ViewGroup)typingView.getParent()).removeView(typingView);
        TextView t=txt("الوكيل يكتب…",14,muted,false);t.setPadding(dp(14),dp(8),dp(14),dp(8));t.setBackground(roundBg(panel,dp(16),panel));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.gravity=Gravity.LEFT;lp.bottomMargin=dp(10);
        typingView=t;chatMessages.addView(t,lp);scrollChatToBottom();
    }
    private void hideTyping(){if(typingView!=null&&typingView.getParent()!=null)((ViewGroup)typingView.getParent()).removeView(typingView);typingView=null;}

    private void sendAssistantMessage(){
        if(chatInput==null)return;
        if(chatBusy){toast("انتظر حتى ينتهي الرد الحالي.");return;}
        if(micListening)stopMic();
        String text=chatInput.getText().toString().trim();
        if(attachBusy>0){toast("انتظر حتى تجهز الملفات المرفقة.");return;}
        if(!pendingAttachments.isEmpty()){sendWithAttachments(text);return;}
        if(text.isEmpty()){toast("اكتب رسالتك أولًا.");return;}
        chatInput.setText("");
        if(FIX_INTENT.matcher(text).find()&&NET_DEVICE.matcher(text).find()){agentDiagnose(text,null);return;}
        if(text.contains("رتّب ملفات التنزيلات")||text.contains("رتب ملفات التنزيلات")){addChatBubble(text,false,false);String a="🗂️ سأنقل ملفات مجلد Download إلى مجلدات حسب النوع (صور، فيديو، مستندات…) بعد موافقتك.\n[[open:organize]]";conversation.add(message("user",text));conversation.add(message("assistant",a));saveConversation();addChatBubble(a,true,false);confirmOrganize();return;}
        if(CLEAN_INTENT.matcher(text).find()&&CLEAN_OBJ.matcher(text).find()){agentClean(text);return;}
        conversation.add(message("user",text));saveConversation();addChatBubble(text,false,false);
        if(!aiReady()){String a=offlineAnswer(text);conversation.add(message("assistant",a));saveConversation();addChatBubble(a,true,false);return;}
        chatBusy=true;showTyping();requestCloudAnswer();
    }
    private void retryLast(){
        if(chatBusy)return;
        if(conversation.isEmpty()||!"user".equals(conversation.get(conversation.size()-1).optString("role"))){toast("لا توجد رسالة لإعادة إرسالها.");return;}
        if(!aiReady()){showCloudSettings();return;}
        chatBusy=true;showTyping();requestCloudAnswer();
    }
    private String offlineAnswer(String q){
        String x=q.toLowerCase(Locale.ROOT);
        String tail="\n\n(أعمل الآن بدون ذكاء اصطناعي. للحصول على إجابات كاملة اضبط مزودًا مجانيًا مثل Gemini أو Groq.)\n[[open:settings]]";
        if(x.contains("بطاري")||x.contains("شحن")||x.contains("حرار"))return "معلومات بطاريتك الآن:\n"+batterySummary()+"\n[[open:battery]]"+tail;
        if(x.contains("شبك")||x.contains("انترنت")||x.contains("إنترنت")||x.contains("واي"))return "اتصالك الحالي: "+networkSummary()+"\nلفحص الشبكة وإصلاحها اضغط:\n[[open:doctor]]\n[[open:netfix]]"+tail;
        if(x.contains("تطبيق")||x.contains("برامج"))return "يمكنك مراجعة التطبيقات المثبتة وأحجامها وأذوناتها من هنا:\n[[open:apps]]"+tail;
        if(x.contains("ملف")||x.contains("مجلد")||x.contains("مساح")||x.contains("تخزين"))return "أستطيع فحص الجوال كاملًا وعرض الملفات المكررة والكبيرة وغير المفيدة لتحذفها بعد موافقتك، وترتيب التنزيلات:\n[[open:clean]]\n[[open:organize]]"+tail;
        if(x.contains("اذن")||x.contains("إذن")||x.contains("أذون")||x.contains("صلاح"))return "راجع أذونات التطبيقات من هنا:\n[[open:permissions]]"+tail;
        if(x.contains("فيلم")||x.contains("مسلسل")||x.contains("ترفيه")||x.contains("افلام")||x.contains("أفلام"))return "افتح قسم الترفيه لمشاهدة الأفلام والمسلسلات:\n[[open:entertainment]]"+tail;
        return "لم يتم إعداد مزود ذكاء اصطناعي بعد، لذلك لا أستطيع الإجابة على هذا السؤال."+tail;
    }
    private String batterySummary(){
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));if(b==null)return "غير متاحة";
        int level=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),scale=b.getIntExtra(BatteryManager.EXTRA_SCALE,100),status=b.getIntExtra(BatteryManager.EXTRA_STATUS,-1),temp=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
        boolean ch=status==BatteryManager.BATTERY_STATUS_CHARGING||status==BatteryManager.BATTERY_STATUS_FULL;
        return (level*100/Math.max(1,scale))+"% • "+(ch?"قيد الشحن":"غير متصل بالشاحن")+(temp>0?" • "+(temp/10.0)+"°C":"");
    }
    private String networkSummary(){
        try{ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network nw=cm==null?null:cm.getActiveNetwork();NetworkCapabilities nc=nw==null?null:cm.getNetworkCapabilities(nw);
            if(nc==null)return "غير متصل";if(nc.hasTransport(NetworkCapabilities.TRANSPORT_VPN))return "VPN";if(nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return "Wi‑Fi";if(nc.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))return "بيانات الهاتف";return "متصل";}catch(Exception e){return "غير معروف";}
    }
    private String systemPrompt(){
        String now=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US).format(new Date());
        return "أنت «وكيل Alameeere»، مساعد ذكي عربي داخل تطبيق Android اسمه Alameeere Agent Ultimate. أجب بالعربية بوضوح وإيجاز وبأسلوب ودود، إلا إذا طلب المستخدم لغة أخرى أو تفصيلًا أكثر. يمكنك الإجابة على أي سؤال عام (معلومات، كتابة، برمجة، ترجمة، نصائح).\n"
            +"يمكنك اقتراح فتح أقسام التطبيق بوضع وسم في سطر مستقل بالصيغة [[open:القسم]]، والأقسام المتاحة: battery (البطارية)، network (الشبكة والبيانات)، apps (إدارة التطبيقات)، files (فحص الملفات والمكررات)، permissions (الأذونات)، entertainment (الأفلام والمسلسلات)، audit (سجل الحماية). استخدم الوسم فقط عندما يفيد المستخدم، والوسم يظهر له زرًا يضغطه بنفسه، فلا تدّعِ أنك نفّذت أي إجراء على الهاتف.\n"
            +"أدوات تنفيذية متاحة لك كأزرار: [[open:clean]] يفحص الجوال كاملًا ويعرض الملفات المكررة والكبيرة وغير المفيدة ليحذفها المستخدم بعد التأكيد، [[open:organize]] يرتب مجلد التنزيلات حسب النوع، [[open:doctor]] يفحص الشبكة والجهاز ويعرض الإصلاحات، [[open:netfix]] إصلاح سريع للشبكة، [[open:update]] التحقق من تحديث التطبيق. عندما تصلك [نتيجة فحص الجهاز التلقائي] اشرح المشاكل بإيجاز ورتّب خطوات الإصلاح العملية وأضف الأزرار المناسبة.\n"
            +"لا تطلب كلمات مرور أو مفاتيح سرية.\n"
            +"معلومات الجهاز الحالية: الطراز "+Build.MANUFACTURER+" "+Build.MODEL+"، أندرويد "+Build.VERSION.RELEASE+"، البطارية "+batterySummary()+"، الاتصال "+networkSummary()+"، الوقت "+now+".";
    }

    private String callChat(String endpoint,String model,String key,JSONArray msgs,int maxTokens)throws Exception{
        HttpURLConnection conn=null;
        try{
            JSONObject body=new JSONObject();body.put("model",model);body.put("messages",msgs);body.put("temperature",0.7);if(maxTokens>0)body.put("max_tokens",maxTokens);
            conn=(HttpURLConnection)new URL(endpoint).openConnection();conn.setRequestMethod("POST");conn.setConnectTimeout(20000);conn.setReadTimeout(120000);conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type","application/json; charset=utf-8");conn.setRequestProperty("Accept","application/json");conn.setRequestProperty("Authorization","Bearer "+key);
            conn.setRequestProperty("HTTP-Referer","https://github.com/m7372/wa");conn.setRequestProperty("X-Title","Alameeere Agent Ultimate");
            try(OutputStream os=conn.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}
            int code=conn.getResponseCode();InputStream is=code>=200&&code<300?conn.getInputStream():conn.getErrorStream();
            String raw="";if(is!=null){ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=is){byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}raw=new String(out.toByteArray(),"UTF-8");}
            if(code<200||code>=300)throw new Exception(friendlyError(code,raw));
            JSONObject response=new JSONObject(raw);
            JSONArray choices=response.optJSONArray("choices");
            if(choices==null||choices.length()==0)throw new Exception("وصل رد فارغ من المزود.");
            JSONObject msg=choices.getJSONObject(0).optJSONObject("message");
            String answer=msg==null?"":msg.optString("content","");
            answer=answer.replaceAll("(?s)<think>.*?</think>","").trim();
            if(answer.isEmpty())throw new Exception("وصل رد فارغ من النموذج. جرّب نموذجًا آخر.");
            return answer;
        }finally{if(conn!=null)conn.disconnect();}
    }
    private String friendlyError(int code,String raw){
        String detail="";
        try{Object v=new org.json.JSONTokener(raw).nextValue();JSONObject o=v instanceof JSONArray?((JSONArray)v).optJSONObject(0):(JSONObject)v;
            if(o!=null){Object e=o.opt("error");if(e instanceof JSONObject)detail=((JSONObject)e).optString("message","");else if(e!=null)detail=String.valueOf(e);if(detail.isEmpty())detail=o.optString("message","");}}catch(Exception ignored){}
        if(detail.isEmpty())detail=raw.length()>200?raw.substring(0,200):raw;
        String hint;
        if(code==400)hint="الطلب غير مقبول — تحقق من اسم النموذج.";
        else if(code==401||code==403)hint="مفتاح API غير صحيح أو لا يملك صلاحية لهذا النموذج.";
        else if(code==404)hint="العنوان أو اسم النموذج غير صحيح.";
        else if(code==429)hint="تجاوزت حد الاستخدام المسموح، انتظر قليلًا ثم أعد المحاولة.";
        else if(code>=500)hint="خادم المزود مشغول أو متوقف مؤقتًا.";
        else hint="خطأ من المزود.";
        return hint+" (HTTP "+code+")"+(detail.isEmpty()?"":"\n"+detail);
    }

    private void requestCloudAnswer(){
        final String endpoint=prefs().getString("cloud_endpoint","");
        final String model=prefs().getString("cloud_model","");
        final JSONArray msgs=new JSONArray();
        msgs.put(message("system",systemPrompt()));
        int start=Math.max(0,conversation.size()-20);
        int imgBudget=6;boolean hasImages=false;
        for(int i=conversation.size()-1;i>=start;i--){JSONObject m=conversation.get(i);JSONArray im=m.optJSONArray("images");if(im!=null&&im.length()>0&&imgBudget>0){hasImages=true;imgBudget-=im.length();}}
        imgBudget=6;
        ArrayList<JSONObject> tmp=new ArrayList<>();
        for(int i=conversation.size()-1;i>=start;i--){JSONObject m=conversation.get(i);String r=m.optString("role");if(!"user".equals(r)&&!"assistant".equals(r))continue;
            JSONArray im=m.optJSONArray("images");
            if("user".equals(r)&&im!=null&&im.length()>0&&imgBudget>0){
                try{JSONArray parts=new JSONArray();JSONObject tp=new JSONObject();tp.put("type","text");tp.put("text",m.optString("content"));parts.put(tp);
                    for(int k=0;k<im.length()&&imgBudget>0;k++){String b64=fileToBase64(im.getString(k));if(b64==null)continue;JSONObject ip=new JSONObject();ip.put("type","image_url");JSONObject u=new JSONObject();u.put("url","data:image/jpeg;base64,"+b64);ip.put("image_url",u);parts.put(ip);imgBudget--;}
                    JSONObject o=new JSONObject();o.put("role","user");o.put("content",parts);tmp.add(0,o);}catch(Exception e){tmp.add(0,message(r,m.optString("content")));}
            }else tmp.add(0,message(r,m.optString("content")));}
        for(JSONObject o:tmp)msgs.put(o);
        final boolean withImages=hasImages;
        final String useModel=withImages?visionModelFor(model):model;
        new Thread(()->{
            String answer=null,error=null;
            try{
                String key=readSecret();if(key==null||key.isEmpty())throw new Exception("لم يتم حفظ مفتاح API. افتح الإعدادات.");
                if(withImages&&endpoint.contains("deepseek.com"))throw new Exception("مزود DeepSeek لا يدعم قراءة الصور. اختر Google Gemini أو OpenAI أو OpenRouter من الإعدادات لتحليل الصور.");
                try{answer=callChat(endpoint,useModel,key,msgs,0);}
                catch(Exception first){String m=String.valueOf(first.getMessage());if(m.contains("HTTP 429")||m.contains("HTTP 5")||first instanceof java.net.SocketTimeoutException){Thread.sleep(2500);answer=callChat(endpoint,useModel,key,msgs,0);}else if(withImages&&(m.contains("HTTP 400")||m.contains("HTTP 404")||m.contains("HTTP 413")))throw new Exception(m+"\n\nقد لا يدعم النموذج الحالي ("+useModel+") الصور أو أن الملف كبير. جرّب Google Gemini بنموذج gemini-2.5-flash.");else throw first;}
            }catch(java.net.UnknownHostException e){error="لا يوجد اتصال بالإنترنت أو أن عنوان المزود غير صحيح.";}
            catch(java.net.SocketTimeoutException e){error="انتهت مهلة الانتظار. تحقق من الإنترنت وأعد المحاولة.";}
            catch(Exception e){error=e.getMessage()==null?"خطأ غير معروف.":e.getMessage();}
            final String a=answer,err=error;
            runOnUiThread(()->{
                chatBusy=false;hideTyping();
                if(a!=null){conversation.add(message("assistant",a));saveConversation();addChatBubble(a,true,false);log("رد من الوكيل الذكي");}
                else{addChatBubble("⚠️ "+err+"\n[[retry]]\n[[open:settings]]",true,true);log("فشل الوكيل: "+err);}
            });
        }).start();
    }


    // ======================= مرفقات المحادثة والمايك =======================
    private static final int PICK_CHAT_FILE=702, REQ_SPEECH_INTENT=703, REQ_MIC=704;
    private static class ChatAttachment{String name="ملف",mime="";long size;String text;ArrayList<String> images=new ArrayList<>();String note;}
    private final ArrayList<ChatAttachment> pendingAttachments=new ArrayList<>();
    private int attachBusy=0;
    private LinearLayout attachStrip;private HorizontalScrollView attachScroll;
    private TextView micButton;private android.speech.SpeechRecognizer recognizer;private boolean micListening=false;private String micPrefix="";

    private TextView roundIcon(String label){TextView b=txt(label,19,white,false);b.setGravity(Gravity.CENTER);b.setPadding(0,0,0,0);b.setBackground(roundBg(bg,dp(22),gold));return b;}
    private File chatImageDir(){File d=new File(getFilesDir(),"chat_att");if(!d.exists())d.mkdirs();return d;}
    private void deleteChatImages(){File[] fs=chatImageDir().listFiles();if(fs!=null)for(File f:fs)f.delete();}
    private String fileToBase64(String path){try{File f=new File(path);if(!f.exists())return null;byte[] b=new byte[(int)f.length()];try(DataInputStream in=new DataInputStream(new FileInputStream(f))){in.readFully(b);}return Base64.encodeToString(b,Base64.NO_WRAP);}catch(Exception e){return null;}}
    private String visionModelFor(String model){
        String m=model==null?"":model.toLowerCase(Locale.ROOT);
        String ep=prefs().getString("cloud_endpoint","");
        if(ep.contains("groq.com")&&!m.contains("llama-4")&&!m.contains("vision"))return "meta-llama/llama-4-scout-17b-16e-instruct";
        return model;
    }
    private void pickChatFiles(){
        if(pendingAttachments.size()>=6){toast("الحد الأقصى 6 ملفات في الرسالة.");return;}
        new AlertDialog.Builder(this).setTitle("📎 إرفاق").setItems(new String[]{"🖼️ صورة من المعرض","📄 ملف (PDF، نص، مستند…)"},(d,w)->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
            if(w==0)i.setType("image/*");else i.setType("*/*");
            try{startActivityForResult(i,PICK_CHAT_FILE);}catch(Exception e){toast("لا يوجد منتقي ملفات على الجهاز.");}
        }).show();
    }
    private void handlePickedFiles(Intent data){
        ArrayList<Uri> uris=new ArrayList<>();
        if(data.getClipData()!=null){for(int i=0;i<data.getClipData().getItemCount();i++)uris.add(data.getClipData().getItemAt(i).getUri());}
        else if(data.getData()!=null)uris.add(data.getData());
        for(Uri u:uris){
            if(pendingAttachments.size()+attachBusy>=6){toast("تم الاكتفاء بأول 6 ملفات.");break;}
            attachBusy++;renderAttachStrip();
            new Thread(()->{ChatAttachment a=null;String err=null;try{a=readAttachment(u);}catch(Throwable e){err=e.getMessage();}
                final ChatAttachment fa=a;final String fe=err;
                runOnUiThread(()->{attachBusy--;if(fa!=null)pendingAttachments.add(fa);else toast("تعذر قراءة الملف: "+fe);renderAttachStrip();});}).start();
        }
    }
    private ChatAttachment readAttachment(Uri u)throws Exception{
        ChatAttachment a=new ChatAttachment();
        try(Cursor c=getContentResolver().query(u,new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE},null,null,null)){if(c!=null&&c.moveToFirst()){if(!c.isNull(0))a.name=c.getString(0);if(!c.isNull(1))a.size=c.getLong(1);}}catch(Exception ignored){}
        String mime=getContentResolver().getType(u);a.mime=mime==null?"":mime;
        String lower=a.name.toLowerCase(Locale.ROOT);
        if(a.mime.startsWith("image/")||lower.matches(".*\\.(jpe?g|png|webp|gif|bmp|heic|heif)$")){
            String path=saveScaledImage(u);if(path==null)throw new Exception("صيغة الصورة غير مدعومة.");a.images.add(path);return a;
        }
        if(a.mime.equals("application/pdf")||lower.endsWith(".pdf")){readPdf(u,a);return a;}
        boolean texty=a.mime.startsWith("text/")||a.mime.contains("json")||a.mime.contains("xml")||a.mime.contains("javascript")||a.mime.contains("csv")||
            lower.matches(".*\\.(txt|md|csv|tsv|json|xml|html?|css|js|ts|tsx|jsx|java|kt|py|c|cpp|h|cs|php|rb|go|rs|swift|sql|sh|yml|yaml|ini|cfg|conf|log|srt|vtt|m3u8?|gradle|properties)$");
        if(texty){
            ByteArrayOutputStream out=new ByteArrayOutputStream();int limit=120*1024;
            try(InputStream in=getContentResolver().openInputStream(u)){byte[] buf=new byte[8192];int n;while(in!=null&&(n=in.read(buf))!=-1&&out.size()<limit)out.write(buf,0,n);}
            String t=new String(out.toByteArray(),"UTF-8");if(t.length()>60000){t=t.substring(0,60000);a.note="(تم إرسال أول جزء فقط من الملف لأنه طويل)";}
            a.text=t;return a;
        }
        if(lower.endsWith(".docx")){String t=readDocx(u);if(t!=null&&!t.trim().isEmpty()){if(t.length()>60000){t=t.substring(0,60000);a.note="(تم إرسال أول جزء فقط)";}a.text=t;return a;}}
        a.note="(لا يمكن قراءة محتوى هذا النوع من الملفات، أُرسلت معلوماته فقط)";return a;
    }
    private String readDocx(Uri u){try(java.util.zip.ZipInputStream z=new java.util.zip.ZipInputStream(getContentResolver().openInputStream(u))){java.util.zip.ZipEntry e;while((e=z.getNextEntry())!=null){if("word/document.xml".equals(e.getName())){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=z.read(b))!=-1&&out.size()<4*1024*1024)out.write(b,0,n);String x=new String(out.toByteArray(),"UTF-8");x=x.replaceAll("</w:p>","\n").replaceAll("<w:tab/>","\t").replaceAll("<[^>]+>","");return htmlText(x);}}}catch(Exception ignored){}return null;}
    private String saveScaledImage(Uri u){
        try{
            android.graphics.BitmapFactory.Options o=new android.graphics.BitmapFactory.Options();o.inJustDecodeBounds=true;
            try(InputStream in=getContentResolver().openInputStream(u)){android.graphics.BitmapFactory.decodeStream(in,null,o);}
            int max=Math.max(o.outWidth,o.outHeight),sample=1;while(max/sample>2400)sample*=2;
            android.graphics.BitmapFactory.Options o2=new android.graphics.BitmapFactory.Options();o2.inSampleSize=sample;
            android.graphics.Bitmap bm;try(InputStream in=getContentResolver().openInputStream(u)){bm=android.graphics.BitmapFactory.decodeStream(in,null,o2);}
            if(bm==null)return null;
            int deg=0;if(Build.VERSION.SDK_INT>=24)try(InputStream in=getContentResolver().openInputStream(u)){android.media.ExifInterface ex=new android.media.ExifInterface(in);int or=ex.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,1);deg=or==6?90:or==3?180:or==8?270:0;}catch(Exception ignored){}
            return saveBitmap(bm,deg);
        }catch(Throwable e){return null;}
    }
    private String saveBitmap(android.graphics.Bitmap bm,int deg)throws IOException{
        float scale=Math.min(1f,1280f/Math.max(bm.getWidth(),bm.getHeight()));
        android.graphics.Matrix mx=new android.graphics.Matrix();mx.postScale(scale,scale);if(deg!=0)mx.postRotate(deg);
        android.graphics.Bitmap out=android.graphics.Bitmap.createBitmap(bm,0,0,bm.getWidth(),bm.getHeight(),mx,true);
        File f=new File(chatImageDir(),"img_"+System.currentTimeMillis()+"_"+(int)(Math.random()*10000)+".jpg");
        try(FileOutputStream fo=new FileOutputStream(f)){out.compress(android.graphics.Bitmap.CompressFormat.JPEG,82,fo);}
        return f.getAbsolutePath();
    }
    private void readPdf(Uri u,ChatAttachment a)throws Exception{
        try(ParcelFileDescriptor pfd=getContentResolver().openFileDescriptor(u,"r");android.graphics.pdf.PdfRenderer r=new android.graphics.pdf.PdfRenderer(pfd)){
            int pages=r.getPageCount(),n=Math.min(pages,5);
            for(int i=0;i<n;i++){try(android.graphics.pdf.PdfRenderer.Page pg=r.openPage(i)){float sc=1400f/Math.max(pg.getWidth(),pg.getHeight());int w=Math.max(1,(int)(pg.getWidth()*sc)),h=Math.max(1,(int)(pg.getHeight()*sc));
                android.graphics.Bitmap bm=android.graphics.Bitmap.createBitmap(w,h,android.graphics.Bitmap.Config.ARGB_8888);bm.eraseColor(Color.WHITE);pg.render(bm,null,null,android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);a.images.add(saveBitmap(bm,0));}}
            a.note="(ملف PDF من "+pages+" صفحة"+(pages>n?"؛ أُرسلت أول "+n+" صفحات كصور":"، أُرسلت صفحاته كصور")+")";
        }
    }
    private void renderAttachStrip(){
        if(attachStrip==null)return;attachStrip.removeAllViews();
        for(ChatAttachment a:new ArrayList<>(pendingAttachments)){
            String icon=!a.images.isEmpty()&&!a.name.toLowerCase(Locale.ROOT).endsWith(".pdf")?"🖼️":a.name.toLowerCase(Locale.ROOT).endsWith(".pdf")?"📕":a.text!=null?"📄":"📦";
            String nm=a.name.length()>22?a.name.substring(0,20)+"…":a.name;
            TextView c=txt(icon+" "+nm+"  ✕",12,white,false);c.setPadding(dp(10),dp(6),dp(10),dp(6));c.setBackground(roundBg(bg,dp(14),gold));
            c.setOnClickListener(v->{pendingAttachments.remove(a);for(String p:a.images)new File(p).delete();renderAttachStrip();});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMarginEnd(dp(6));attachStrip.addView(c,lp);
        }
        if(attachBusy>0){TextView c=txt("⏳ جارٍ تجهيز "+attachBusy+" ملف…",12,muted,false);c.setPadding(dp(10),dp(6),dp(10),dp(6));attachStrip.addView(c);}
        if(attachScroll!=null)attachScroll.setVisibility(attachStrip.getChildCount()>0?View.VISIBLE:View.GONE);
    }
    private void sendWithAttachments(String text){
        StringBuilder content=new StringBuilder(),display=new StringBuilder();JSONArray imgs=new JSONArray();
        content.append(text.isEmpty()?"حلّل المرفقات التالية واشرح محتواها باختصار.":text);
        display.append(text);
        for(ChatAttachment a:pendingAttachments){
            display.append(display.length()>0?"\n":"").append("📎 ").append(a.name);
            content.append("\n\n[مرفق: ").append(a.name).append(a.mime.isEmpty()?"":" • "+a.mime).append(a.size>0?" • "+formatBytes(a.size):"").append("]");
            if(a.note!=null)content.append("\n").append(a.note);
            if(a.text!=null)content.append("\n----- محتوى الملف -----\n").append(a.text).append("\n----- نهاية الملف -----");
            for(String p:a.images)imgs.put(p);
        }
        pendingAttachments.clear();chatInput.setText("");renderAttachStrip();
        JSONObject m=message("user",content.toString());try{m.put("display",display.toString());if(imgs.length()>0)m.put("images",imgs);}catch(Exception ignored){}
        conversation.add(m);saveConversation();addChatBubble(display.toString(),false,false,imgs);
        if(!aiReady()){String a="لقراءة الملفات والصور أحتاج إعداد مزود ذكاء اصطناعي أولًا (Google Gemini مجاني ويدعم الصور وملفات PDF).\n[[open:settings]]";conversation.add(message("assistant",a));saveConversation();addChatBubble(a,true,false);return;}
        chatBusy=true;showTyping();requestCloudAnswer();
    }

    private void toggleMic(){if(micListening){stopMic();return;}if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},REQ_MIC);return;}startMic();}
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] results){
        super.onRequestPermissionsResult(requestCode,permissions,results);
        if(requestCode==REQ_MIC){if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)startMic();else{toast("يلزم إذن المايك لتحويل صوتك إلى نص.");if(!shouldShowRequestPermissionRationale(Manifest.permission.RECORD_AUDIO))new AlertDialog.Builder(this).setTitle("إذن المايك").setMessage("الإذن مرفوض. افتح إعدادات التطبيق ← الأذونات ← الميكروفون واختر «السماح».").setNegativeButton("إلغاء",null).setPositiveButton("فتح الإعدادات",(d,w)->startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())))).show();}}
    }
    private Intent speechIntent(){
        String lang="ar".equals(prefs().getString("mic_lang","ar"))?"ar-SA":"en-US";
        Intent i=new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,lang);i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,lang);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_PARTIAL_RESULTS,true);i.putExtra(android.speech.RecognizerIntent.EXTRA_MAX_RESULTS,1);
        i.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT,"تحدّث الآن…");
        i.putExtra(android.speech.RecognizerIntent.EXTRA_CALLING_PACKAGE,getPackageName());
        return i;
    }
    private void startMic(){
        if(chatInput==null)return;
        if(!android.speech.SpeechRecognizer.isRecognitionAvailable(this)){
            try{startActivityForResult(speechIntent(),REQ_SPEECH_INTENT);}catch(Exception e){new AlertDialog.Builder(this).setTitle("التعرف على الصوت غير متاح").setMessage("جهازك لا يحتوي على خدمة تحويل الصوت إلى نص. ثبّت أو حدّث تطبيق Google ثم أعد المحاولة.").setPositiveButton("فتح المتجر",(d,w)->openExternal("https://play.google.com/store/apps/details?id=com.google.android.googlequicksearchbox")).setNegativeButton("إغلاق",null).show();}
            return;
        }
        try{
            if(recognizer!=null){recognizer.destroy();recognizer=null;}
            recognizer=android.speech.SpeechRecognizer.createSpeechRecognizer(this);
            micPrefix=chatInput.getText().toString().trim();
            recognizer.setRecognitionListener(new android.speech.RecognitionListener(){
                public void onReadyForSpeech(Bundle p){setMicUi(true);}
                public void onBeginningOfSpeech(){}
                public void onRmsChanged(float v){if(micButton!=null){float s=1f+Math.max(0,Math.min(10,v))/40f;micButton.setScaleX(s);micButton.setScaleY(s);}}
                public void onBufferReceived(byte[] b){}
                public void onEndOfSpeech(){}
                public void onError(int e){setMicUi(false);String m;switch(e){case android.speech.SpeechRecognizer.ERROR_NO_MATCH:case android.speech.SpeechRecognizer.ERROR_SPEECH_TIMEOUT:m="لم أسمع كلامًا واضحًا، حاول مرة أخرى.";break;case android.speech.SpeechRecognizer.ERROR_NETWORK:case android.speech.SpeechRecognizer.ERROR_NETWORK_TIMEOUT:m="التعرف على الصوت يحتاج اتصالًا بالإنترنت.";break;case android.speech.SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:m="يلزم إذن المايك.";break;case android.speech.SpeechRecognizer.ERROR_RECOGNIZER_BUSY:m="المايك مشغول، حاول بعد لحظة.";break;case android.speech.SpeechRecognizer.ERROR_CLIENT:return;default:m="تعذر التعرف على الصوت (رمز "+e+").";}toast(m);}
                public void onResults(Bundle r){setMicUi(false);ArrayList<String> l=r.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);if(l!=null&&!l.isEmpty())putSpeech(l.get(0));}
                public void onPartialResults(Bundle r){ArrayList<String> l=r.getStringArrayList(android.speech.SpeechRecognizer.RESULTS_RECOGNITION);if(l!=null&&!l.isEmpty()&&!l.get(0).isEmpty())putSpeech(l.get(0));}
                public void onEvent(int t,Bundle p){}
            });
            recognizer.startListening(speechIntent());setMicUi(true);
        }catch(Exception e){setMicUi(false);try{startActivityForResult(speechIntent(),REQ_SPEECH_INTENT);}catch(Exception e2){toast("تعذر تشغيل المايك: "+e.getMessage());}}
    }
    private void putSpeech(String said){if(chatInput==null)return;chatInput.setText(micPrefix.isEmpty()?said:micPrefix+" "+said);chatInput.setSelection(chatInput.getText().length());}
    private void setMicUi(boolean on){micListening=on;if(micButton!=null){micButton.setText(on?"⏹":"🎤");micButton.setBackground(roundBg(on?Color.rgb(170,40,40):bg,dp(22),on?Color.rgb(230,90,90):gold));if(!on){micButton.setScaleX(1f);micButton.setScaleY(1f);}}if(chatInput!=null)chatInput.setHint(on?"🎙️ أستمع إليك… تحدّث الآن":"اكتب رسالتك...");}
    private void stopMic(){if(recognizer!=null){try{recognizer.stopListening();recognizer.destroy();}catch(Exception ignored){}recognizer=null;}if(micListening)setMicUi(false);}

    private void showCloudSettings(){
        destroyWeb();
        base("إعداد الذكاء الاصطناعي");
        info("كيف يعمل؟","اختر مزودًا، ثم الصق مفتاح API الخاص بك. أسهل خيار مجاني: Google Gemini أو Groq. يُحفظ المفتاح مشفرًا داخل الهاتف بـ Android Keystore ولا يُرسل إلا إلى المزود الذي تختاره.");
        final int savedProvider=prefs().getInt("cloud_provider",0);
        Spinner spinner=new Spinner(this);
        String[] names=new String[AI_PROVIDERS.length];for(int i=0;i<names.length;i++)names[i]=AI_PROVIDERS[i][0];
        ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);spinner.setAdapter(ad);
        page.addView(txt("المزود",14,gold,true));page.addView(spinner);
        page.addView(txt("عنوان API",14,gold,true));
        EditText endpoint=field("https://.../chat/completions",prefs().getString("cloud_endpoint",AI_PROVIDERS[0][1]));
        page.addView(txt("اسم النموذج",14,gold,true));
        EditText model=field("اسم النموذج",prefs().getString("cloud_model",AI_PROVIDERS[0][2]));
        page.addView(txt("مفتاح API",14,gold,true));
        boolean hasKey=prefs().getString("cloud_key_enc",null)!=null;
        EditText key=field(hasKey?"محفوظ ✓ (اتركه فارغًا للإبقاء عليه)":"الصق المفتاح هنا","");key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        final int[] selected={Math.min(savedProvider,AI_PROVIDERS.length-1)};
        spinner.setSelection(selected[0]);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            boolean first=true;
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                selected[0]=pos;if(first){first=false;return;}
                if(!AI_PROVIDERS[pos][1].isEmpty()){endpoint.setText(AI_PROVIDERS[pos][1]);model.setText(AI_PROVIDERS[pos][2]);}
            }
            public void onNothingSelected(AdapterView<?> p){}
        });
        button(page,"🔑 احصل على مفتاح مجاني من موقع المزود",()->{String u=AI_PROVIDERS[selected[0]][3];if(u.isEmpty())toast("أدخل بيانات مزودك المخصص يدويًا.");else openExternal(u);});
        button(page,"💾 حفظ وتفعيل",()->{
            String ep=endpoint.getText().toString().trim(),mo=model.getText().toString().trim(),k=key.getText().toString().trim();
            if(!ep.startsWith("https://")){toast("استخدم عنوان HTTPS آمنًا.");return;}
            if(mo.isEmpty()){toast("أدخل اسم النموذج.");return;}
            if(k.isEmpty()&&!hasKey){toast("أدخل مفتاح API.");return;}
            try{if(!k.isEmpty())saveSecret(k);prefs().edit().putString("cloud_endpoint",ep).putString("cloud_model",mo).putInt("cloud_provider",selected[0]).putBoolean("cloud_enabled",true).apply();log("تفعيل الذكاء الاصطناعي: "+AI_PROVIDERS[selected[0]][0]);toast("تم الحفظ. جارٍ فتح المحادثة.");showAssistant();}
            catch(Exception e){toast("تعذر حفظ المفتاح بأمان: "+e.getMessage());}
        });
        button(page,"🧪 اختبار الاتصال",()->{
            String ep=endpoint.getText().toString().trim(),mo=model.getText().toString().trim(),k=key.getText().toString().trim();
            ProgressDialog pd=ProgressDialog.show(this,null,"جارٍ اختبار الاتصال...",true,false);
            new Thread(()->{String result;boolean ok;
                try{String useKey=k.isEmpty()?readSecret():k;if(useKey==null||useKey.isEmpty())throw new Exception("أدخل مفتاح API أولًا.");JSONArray m=new JSONArray();m.put(message("user","قل: الاتصال يعمل"));result=callChat(ep,mo,useKey,m,30);ok=true;}
                catch(Exception e){result=e.getMessage();ok=false;}
                final String r=result;final boolean success=ok;
                runOnUiThread(()->{try{pd.dismiss();}catch(Exception ignored){}new AlertDialog.Builder(this).setTitle(success?"✅ الاتصال ناجح":"❌ فشل الاتصال").setMessage(success?"رد النموذج: "+r+"\n\nاضغط «حفظ وتفعيل» لبدء الاستخدام.":r).setPositiveButton("حسنًا",null).show();});
            }).start();
        });
        button(page,"⏸ إيقاف الذكاء الاصطناعي",()->{prefs().edit().putBoolean("cloud_enabled",false).apply();log("إيقاف الذكاء الاصطناعي");toast("تم الإيقاف.");});
        button(page,"🗑 حذف المفتاح المحفوظ",()->{prefs().edit().remove("cloud_key_enc").remove("cloud_key_iv").putBoolean("cloud_enabled",false).apply();log("حذف مفتاح API");toast("تم حذف المفتاح.");showCloudSettings();});
        info("تنبيه","رسائلك تُرسل إلى المزود الذي تختاره. المزودات المجانية لها حدود يومية. لا تشارك مفتاحك مع أحد، ولا تكتبه داخل المحادثة.");
    }

    private EditText field(String hint,String value){EditText e=new EditText(this);e.setTextColor(white);e.setHintTextColor(muted);e.setHint(hint);e.setText(value);e.setSingleLine(true);page.addView(e);return e;}
    private SecretKey getSecretKey()throws Exception{java.security.KeyStore ks=java.security.KeyStore.getInstance("AndroidKeyStore");ks.load(null);if(ks.containsAlias("alameeere_cloud_key"))return (SecretKey)ks.getKey("alameeere_cloud_key",null);KeyGenerator kg=KeyGenerator.getInstance("AES","AndroidKeyStore");android.security.keystore.KeyGenParameterSpec spec=new android.security.keystore.KeyGenParameterSpec.Builder("alameeere_cloud_key",android.security.keystore.KeyProperties.PURPOSE_ENCRYPT|android.security.keystore.KeyProperties.PURPOSE_DECRYPT).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE).build();kg.init(spec);return kg.generateKey();}
    private void saveSecret(String value)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,getSecretKey());byte[] iv=c.getIV(),enc=c.doFinal(value.getBytes("UTF-8"));getPreferences(MODE_PRIVATE).edit().putString("cloud_key_iv",Base64.encodeToString(iv,Base64.NO_WRAP)).putString("cloud_key_enc",Base64.encodeToString(enc,Base64.NO_WRAP)).apply();}
    private String readSecret()throws Exception{String ivs=getPreferences(MODE_PRIVATE).getString("cloud_key_iv",null),es=getPreferences(MODE_PRIVATE).getString("cloud_key_enc",null);if(ivs==null||es==null)return null;Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,getSecretKey(),new GCMParameterSpec(128,Base64.decode(ivs,Base64.NO_WRAP)));return new String(c.doFinal(Base64.decode(es,Base64.NO_WRAP)),"UTF-8");}

    private void showAudit(){base("سجل الحماية والعمليات");info("سجل الجلسة الحالية",audit.isEmpty()?"لا توجد عمليات مسجلة بعد.":String.join("\n\n",audit));info("سياسة الحماية","• لا حذف تلقائي للتطبيقات أو الملفات.\n• لا تعطيل للتطبيقات.\n• لا تغيير لإعداد حساس من الخلفية.\n• فتح صفحات النظام يتم بعد موافقتك.\n• سجل العمليات محفوظ محليًا داخل التطبيق حتى تمسحه يدويًا.");button(page,"مسح سجل الجلسة",()->new AlertDialog.Builder(this).setTitle("مسح السجل").setMessage("هل تريد مسح سجل هذه الجلسة؟").setNegativeButton("إلغاء",null).setPositiveButton("مسح",(d,w)->{audit.clear();getPreferences(MODE_PRIVATE).edit().remove("audit").apply();showAudit();}).show());}
    private void openSettings(String action,String label){try{Intent i=new Intent(action);if(i.resolveActivity(getPackageManager())==null)throw new Exception("صفحة الإعداد غير متاحة على هذا الجهاز.");new AlertDialog.Builder(this).setTitle("موافقة مطلوبة").setMessage("سيتم فتح إعداد Android: "+label+"\nلن يغيّر التطبيق الإعداد بنفسه. هل تريد المتابعة؟").setNegativeButton("إلغاء",(d,w)->log("إلغاء فتح: "+label)).setPositiveButton("فتح",(d,w)->{log("فتح إعداد النظام: "+label);startActivity(i);}).show();}catch(Exception e){toast(e.getMessage());}}
    private void log(String s){String stamp=new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date());audit.add(0,stamp+" — "+s);if(audit.size()>100)audit.remove(audit.size()-1);getPreferences(MODE_PRIVATE).edit().putString("audit",String.join("\n",audit)).apply();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String formatBytes(long n){if(n<0)return "غير متاح";if(n<1024)return n+" B";double v=n;String[] u={"B","KB","MB","GB","TB"};int i=0;while(v>=1024&&i<u.length-1){v/=1024;i++;}return df.format(v)+" "+u[i];}

    // ======================= حواف الشاشة (Android 15) =======================
    @SuppressWarnings("deprecation")
    private void setupInsets(){
        View content=findViewById(android.R.id.content);if(content==null)return;
        content.setOnApplyWindowInsetsListener((v,ins)->{
            int l,t,r,b;
            if(Build.VERSION.SDK_INT>=30){android.graphics.Insets i=ins.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());l=i.left;t=i.top;r=i.right;b=i.bottom;}
            else{l=ins.getSystemWindowInsetLeft();t=ins.getSystemWindowInsetTop();r=ins.getSystemWindowInsetRight();b=ins.getSystemWindowInsetBottom();}
            if(customView!=null){l=t=r=b=0;}
            v.setPadding(l,t,r,b);return ins;
        });
        content.requestApplyInsets();
    }

    // ======================= التحديث من داخل التطبيق =======================
    private static final String UPDATE_API="https://api.github.com/repos/m7372/wa/releases/latest";
    private static final String ACTION_INSTALL_STATUS="com.alameeere.agentultimate.INSTALL_STATUS";
    @SuppressWarnings("deprecation")
    private long myVersionCode(){try{PackageInfo p=getPackageManager().getPackageInfo(getPackageName(),0);return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}catch(Exception e){return 0;}}
    private String myVersionName(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){return "?";}}
    private String readStreamText(InputStream is)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=is){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}return new String(out.toByteArray(),"UTF-8");}
    private void checkForUpdate(boolean silent){
        if(silent){long last=prefs().getLong("upd_last",0);if(System.currentTimeMillis()-last<3*3600_000L)return;}
        prefs().edit().putLong("upd_last",System.currentTimeMillis()).apply();
        if(!silent)toast("جارٍ التحقق من وجود تحديث…");
        new Thread(()->{
            try{
                HttpURLConnection c=(HttpURLConnection)new URL(UPDATE_API).openConnection();c.setConnectTimeout(12000);c.setReadTimeout(15000);c.setRequestProperty("Accept","application/vnd.github+json");
                int code=c.getResponseCode();if(code==404)throw new Exception("لا يوجد إصدار منشور بعد");if(code!=200)throw new Exception("HTTP "+code);
                JSONObject j=new JSONObject(readStreamText(c.getInputStream()));
                long remote=0;try{remote=Long.parseLong(j.optString("tag_name","").replaceAll("[^0-9]",""));}catch(Exception ignored){}
                String apkUrl=null;long size=0;JSONArray as=j.optJSONArray("assets");
                if(as!=null)for(int i=0;i<as.length();i++){JSONObject a=as.getJSONObject(i);if(a.optString("name").endsWith(".apk")){apkUrl=a.optString("browser_download_url");size=a.optLong("size");break;}}
                final long r=remote;final String url=apkUrl;final long sz=size;final String notes=(j.optString("name","")+"\n"+j.optString("body","")).trim();
                runOnUiThread(()->{
                    if(isFinishing())return;
                    if(r>myVersionCode()&&url!=null){
                        new AlertDialog.Builder(this).setTitle("🔄 تحديث جديد متاح").setMessage("الإصدار الحالي: "+myVersionName()+"\nرقم البناء الجديد: "+r+"\nالحجم: "+formatBytes(sz)+(notes.isEmpty()?"":"\n\n"+notes)).setNegativeButton("لاحقًا",null).setPositiveButton("تحديث الآن",(d,w)->downloadAndInstall(url,sz)).show();
                    }else if(!silent)infoDialog("لا يوجد تحديث","أنت تستخدم أحدث إصدار ("+myVersionName()+").");
                });
            }catch(Exception e){if(!silent)runOnUiThread(()->toast("تعذر التحقق من التحديث: "+e.getMessage()));}
        }).start();
    }
    private void downloadAndInstall(String url,long size){
        if(Build.VERSION.SDK_INT>=26&&!getPackageManager().canRequestPackageInstalls()){
            new AlertDialog.Builder(this).setTitle("إذن تثبيت التحديثات").setMessage("فعّل «السماح من هذا المصدر» لهذا التطبيق، ثم ارجع واضغط «تحديث الآن» مرة أخرى.").setPositiveButton("فتح الإعداد",(d,w)->{try{startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));}catch(Exception e){toast("افتح الإعدادات يدويًا");}}).setNegativeButton("إلغاء",null).show();return;}
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setPadding(dp(24),dp(20),dp(24),dp(20));
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle("جارٍ تنزيل التحديث…").setView(pb).setCancelable(false).show();
        new Thread(()->{
            PackageInstaller.Session session=null;
            try{
                HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setInstanceFollowRedirects(true);c.setConnectTimeout(15000);c.setReadTimeout(30000);
                int code=c.getResponseCode();if(code!=200)throw new Exception("HTTP "+code);
                long total=c.getContentLength();if(total<=0)total=size;
                PackageInstaller pi=getPackageManager().getPackageInstaller();
                PackageInstaller.SessionParams sp=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
                sp.setAppPackageName(getPackageName());if(total>0)sp.setSize(total);
                int id=pi.createSession(sp);session=pi.openSession(id);
                try(InputStream in=c.getInputStream();OutputStream out=session.openWrite("update.apk",0,total>0?total:-1)){
                    byte[] b=new byte[65536];int n;long done=0;int lastP=-1;
                    while((n=in.read(b))>0){out.write(b,0,n);done+=n;if(total>0){int p=(int)(done*100/total);if(p!=lastP){lastP=p;runOnUiThread(()->pb.setProgress(p));}}}
                    session.fsync(out);
                }
                Intent i=new Intent(this,MainActivity.class).setAction(ACTION_INSTALL_STATUS).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                int flags=PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0);
                PendingIntent pend=PendingIntent.getActivity(this,id,i,flags);
                session.commit(pend.getIntentSender());session.close();session=null;
                runOnUiThread(dlg::dismiss);log("تنزيل التحديث وبدء التثبيت");
            }catch(Exception e){if(session!=null)try{session.abandon();}catch(Exception ignored){}runOnUiThread(()->{dlg.dismiss();toast("فشل التحديث: "+e.getMessage());});}
        }).start();
    }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);handleInstallIntent(intent);}
    @SuppressWarnings("deprecation")
    private void handleInstallIntent(Intent intent){
        if(intent==null||!ACTION_INSTALL_STATUS.equals(intent.getAction()))return;
        int st=intent.getIntExtra(PackageInstaller.EXTRA_STATUS,-999);
        if(st==PackageInstaller.STATUS_PENDING_USER_ACTION){Intent confirm=intent.getParcelableExtra(Intent.EXTRA_INTENT);if(confirm!=null){confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);try{startActivity(confirm);}catch(Exception e){toast("تعذر فتح شاشة التثبيت");}}}
        else if(st==PackageInstaller.STATUS_SUCCESS)toast("تم التحديث بنجاح ✅");
        else if(st!=-999){String m=intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);infoDialog("لم يكتمل التحديث",(st==PackageInstaller.STATUS_FAILURE_CONFLICT||st==PackageInstaller.STATUS_FAILURE_INCOMPATIBLE?"توقيع النسخة المثبتة مختلف. احذف التطبيق مرة واحدة وثبّت آخر نسخة، وبعدها تعمل التحديثات من داخل التطبيق.\n\n":"")+(m==null?"":m));}
    }

    // ======================= قائمة الحظر الكبيرة =======================
    private static volatile long[] blockHashes=new long[0];
    private static long fnv(String s){long h=0xcbf29ce484222325L;for(int i=0;i<s.length();i++){h^=s.charAt(i);h*=0x100000001b3L;}return h;}
    private static final String BLOCKLIST_URL="https://raw.githubusercontent.com/StevenBlack/hosts/master/alternates/gambling-porn/hosts";
    private File blocklistFile(){return new File(getFilesDir(),"blockhosts.bin");}
    private void loadBlocklist(boolean forceDownload){
        new Thread(()->{
            try{
                File f=blocklistFile();
                if(blockHashes.length==0&&f.exists()){try{blockHashes=readHashes(f);}catch(Exception ignored){}}
                boolean stale=!f.exists()||System.currentTimeMillis()-f.lastModified()>5L*86400_000L;
                if(!forceDownload&&!stale)return;
                HttpURLConnection c=(HttpURLConnection)new URL(BLOCKLIST_URL).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(90000);
                if(c.getResponseCode()!=200)throw new Exception("HTTP "+c.getResponseCode());
                long[] arr=new long[262144];int n=0;
                try(BufferedReader br=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){String line;while((line=br.readLine())!=null){
                    if(!line.startsWith("0.0.0.0 "))continue;String d=line.substring(8).trim();int cut=d.indexOf(' ');if(cut>0)d=d.substring(0,cut);cut=d.indexOf('#');if(cut>=0)d=d.substring(0,cut).trim();
                    if(d.isEmpty()||d.equals("0.0.0.0"))continue;if(n==arr.length)arr=Arrays.copyOf(arr,n*2);arr[n++]=fnv(d.toLowerCase(Locale.ROOT));}}
                arr=Arrays.copyOf(arr,n);Arrays.sort(arr);
                if(n>1000){try(DataOutputStream o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(f)))){o.writeInt(n);for(long v:arr)o.writeLong(v);}blockHashes=arr;}
                final int cnt=n;if(forceDownload)runOnUiThread(()->toast("تم تحديث قائمة الحظر: "+df.format(cnt)+" نطاق"));
            }catch(Exception e){Log.w("Blocklist","load",e);if(forceDownload)runOnUiThread(()->toast("تعذر تحديث قائمة الحظر"));}
        }).start();
    }
    private long[] readHashes(File f)throws IOException{try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(f)))){int n=in.readInt();long[] a=new long[n];for(int i=0;i<n;i++)a[i]=in.readLong();return a;}}
    private boolean inBlocklist(String host){long[] a=blockHashes;if(a.length==0||host==null)return false;String h=host;while(true){if(Arrays.binarySearch(a,fnv(h))>=0)return true;int i=h.indexOf('.');if(i<0||h.indexOf('.',i+1)<0)return false;h=h.substring(i+1);}}
    private class AdBridge{@android.webkit.JavascriptInterface public boolean b(String host){return isAdHost(host);}}

    // ======================= تنظيف وترتيب الجوال =======================
    private static class CleanItem{File file;String reason,group;long size;boolean checked;}
    private final ArrayList<CleanItem> cleanItems=new ArrayList<>();
    private boolean hasAllFiles(){return Build.VERSION.SDK_INT<30?checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)==PackageManager.PERMISSION_GRANTED:Environment.isExternalStorageManager();}
    private void requestAllFiles(){
        if(Build.VERSION.SDK_INT>=30){try{startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(Exception e){openSettings(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION,"الوصول لكل الملفات");}}
        else requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.WRITE_EXTERNAL_STORAGE},702);
    }
    private void showCleaner(){
        base("🧹 تنظيف وترتيب الجوال");
        StatFs st=new StatFs(Environment.getExternalStorageDirectory().getPath());long total=st.getTotalBytes(),free=st.getAvailableBytes();
        info("مساحة التخزين","المستخدم: "+formatBytes(total-free)+" من "+formatBytes(total)+"\nالمتاح: "+formatBytes(free)+" ("+(total>0?free*100/total:0)+"%)");
        if(!hasAllFiles()){info("صلاحية مطلوبة","لفحص الجوال كاملًا وحذف ما تختاره، فعّل «السماح بإدارة كل الملفات» لهذا التطبيق ثم ارجع.");button(page,"🔓 منح صلاحية الملفات",this::requestAllFiles);button(page,"↻ تحقّقت، أعد المحاولة",this::showCleaner);return;}
        button(page,"🔍 فحص شامل (مكررة • كبيرة • غير مفيدة)",this::runCleanScan);
        button(page,"🗂️ ترتيب مجلد التنزيلات حسب النوع",this::confirmOrganize);
        if(!cleanItems.isEmpty())button(page,"📋 عرض نتائج آخر فحص",this::showCleanResults);
        info("الأمان","لا يُحذف أي ملف إلا بعد مراجعتك وتأكيدك. الملفات الكبيرة لا تُحدد تلقائيًا، وتبقى أقدم نسخة من كل ملف مكرر.");
    }
    private CleanItem ci(File f,String reason,String group,boolean checked){CleanItem c=new CleanItem();c.file=f;c.reason=reason;c.group=group;c.checked=checked;c.size=f.isFile()?f.length():0;return c;}
    private void walk(File dir,ArrayList<File> out,ArrayList<File> emptyDirs,int depth,TextView status){
        if(depth>16||out.size()>250000)return;
        String p=dir.getAbsolutePath();
        if(p.endsWith("/Android/data")||p.endsWith("/Android/obb"))return;
        File[] list=dir.listFiles();if(list==null)return;
        if(list.length==0){if(depth>=2&&!p.contains("/Android/"))emptyDirs.add(dir);return;}
        for(File f:list){
            if(f.isDirectory()){String n=f.getName();if(n.startsWith(".")&&!n.equals(".thumbnails"))continue;walk(f,out,emptyDirs,depth+1,status);}
            else{out.add(f);if(out.size()%2000==0){int c=out.size();runOnUiThread(()->status.setText("جارٍ قراءة الملفات… "+c));}}
        }
    }
    private String fileFingerprint(File f){
        try(RandomAccessFile r=new RandomAccessFile(f,"r")){
            MessageDigest md=MessageDigest.getInstance("SHA-256");long len=r.length();byte[] b=new byte[65536];
            if(len<=64L*1024*1024){int n;while((n=r.read(b))>0)md.update(b,0,n);}
            else{long[] offs={0,len/4,len/2,3*len/4,len-1048576};for(long o:offs){r.seek(Math.max(0,o));long left=1048576;int n;while(left>0&&(n=r.read(b,0,(int)Math.min(b.length,left)))>0){md.update(b,0,n);left-=n;}}}
            StringBuilder s=new StringBuilder();for(byte v:md.digest())s.append(String.format(Locale.US,"%02x",v));return len+":"+s;
        }catch(Exception e){return null;}
    }
    private void runCleanScan(){
        if(!hasAllFiles()){showCleaner();return;}
        base("🔍 جارٍ فحص الجوال…");
        TextView status=txt("جارٍ قراءة الملفات…",14,muted,false);page.addView(status);page.addView(new ProgressBar(this));
        new Thread(()->{
            ArrayList<File> all=new ArrayList<>();ArrayList<File> emptyDirs=new ArrayList<>();
            File root=Environment.getExternalStorageDirectory();String rootPath=root.getAbsolutePath();
            walk(root,all,emptyDirs,0,status);
            ArrayList<CleanItem> items=new ArrayList<>();HashSet<String> used=new HashSet<>();long now=System.currentTimeMillis();
            for(File f:all){String n=f.getName().toLowerCase(Locale.ROOT),p=f.getAbsolutePath().toLowerCase(Locale.ROOT);String reason=null;long len=f.length();
                if(len==0)reason="ملف فارغ (0 بايت)";
                else if(p.contains("/.thumbnails/"))reason="صور مصغّرة مؤقتة (يعيد النظام إنشاءها)";
                else if(n.endsWith(".tmp")||n.endsWith(".temp")||n.endsWith(".crdownload")||n.endsWith(".part")||n.endsWith(".partial"))reason="ملف مؤقت أو تنزيل غير مكتمل";
                else if(n.endsWith(".log")||n.endsWith(".bak")||n.endsWith(".old"))reason="سجل أو نسخة احتياطية قديمة";
                else if((n.endsWith(".apk")||n.endsWith(".xapk"))&&(p.contains("/download/")||p.contains("/bluetooth/")||p.contains("/telegram/"))&&now-f.lastModified()>2L*86400_000L)reason="ملف تثبيت APK قديم (التطبيق مثبت أو لم يعد مطلوبًا)";
                else if(p.contains("/lost.dir/"))reason="بقايا ملفات من بطاقة الذاكرة";
                if(reason!=null){items.add(ci(f,reason,"🗑️ ملفات غير مفيدة",true));used.add(f.getAbsolutePath());}
            }
            for(File d:emptyDirs)items.add(ci(d,"مجلد فارغ","🗑️ ملفات غير مفيدة",true));
            runOnUiThread(()->status.setText("جارٍ البحث عن الملفات المكررة… ("+df.format(all.size())+" ملف)"));
            HashMap<Long,ArrayList<File>> bySize=new HashMap<>();
            for(File f:all){long len=f.length();if(len>=4096&&!used.contains(f.getAbsolutePath()))bySize.computeIfAbsent(len,k->new ArrayList<>()).add(f);}
            int checked=0;
            for(ArrayList<File> g:bySize.values()){if(g.size()<2)continue;
                HashMap<String,ArrayList<File>> byHash=new HashMap<>();
                for(File f:g){String h=fileFingerprint(f);if(h!=null)byHash.computeIfAbsent(h,k->new ArrayList<>()).add(f);if(++checked%200==0){int c=checked;runOnUiThread(()->status.setText("جارٍ مقارنة الملفات المتشابهة… "+c));}}
                for(ArrayList<File> same:byHash.values()){if(same.size()<2)continue;
                    Collections.sort(same,(a,b)->Long.compare(a.lastModified(),b.lastModified()));
                    String keep=same.get(0).getAbsolutePath().replace(rootPath,"");
                    for(int i=1;i<same.size();i++){items.add(ci(same.get(i),"نسخة مكررة — الأصل محفوظ في: "+keep,"📑 ملفات مكررة",true));used.add(same.get(i).getAbsolutePath());}
                }
            }
            ArrayList<File> big=new ArrayList<>();for(File f:all)if(f.length()>=100L*1024*1024&&!used.contains(f.getAbsolutePath()))big.add(f);
            Collections.sort(big,(a,b)->Long.compare(b.length(),a.length()));
            SimpleDateFormat sdf=new SimpleDateFormat("yyyy/MM/dd",Locale.US);
            for(int i=0;i<Math.min(100,big.size());i++){File f=big.get(i);items.add(ci(f,"ملف كبير • آخر تعديل "+sdf.format(new Date(f.lastModified())),"📦 ملفات كبيرة (راجعها بنفسك)",false));}
            final int files=all.size();
            runOnUiThread(()->{if(isFinishing())return;cleanItems.clear();cleanItems.addAll(items);log("فحص الجوال: "+files+" ملف، "+items.size()+" نتيجة");showCleanResults();});
        }).start();
    }
    @SuppressWarnings("deprecation")
    private void openFileExternally(File f){
        try{StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build());String n=f.getName();String ext=n.contains(".")?n.substring(n.lastIndexOf('.')+1).toLowerCase(Locale.ROOT):"";String mime=android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
            Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(Uri.fromFile(f),mime==null?"*/*":mime);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}catch(Exception e){toast("لا يوجد تطبيق لفتح هذا الملف");}
    }
    private void showCleanResults(){
        base("📋 نتائج فحص الجوال");
        if(cleanItems.isEmpty()){info("الجوال نظيف ✅","لم أجد ملفات مكررة أو غير مفيدة أو كبيرة.");button(page,"↩ رجوع",this::showCleaner);return;}
        LinkedHashMap<String,ArrayList<CleanItem>> groups=new LinkedHashMap<>();
        for(String g:new String[]{"📑 ملفات مكررة","🗑️ ملفات غير مفيدة","📦 ملفات كبيرة (راجعها بنفسك)"})groups.put(g,new ArrayList<>());
        for(CleanItem c:cleanItems)groups.computeIfAbsent(c.group,k->new ArrayList<>()).add(c);
        TextView summary=txt("",15,gold,true);page.addView(summary);
        Runnable upd=()->{long s=0;int n=0;for(CleanItem c:cleanItems)if(c.checked){s+=c.size;n++;}summary.setText("المحدد للحذف: "+n+" عنصر • "+formatBytes(s));};
        button(page,"🗑️ حذف المحدد",this::confirmDelete);
        String rootPath=Environment.getExternalStorageDirectory().getAbsolutePath();
        for(Map.Entry<String,ArrayList<CleanItem>> e:groups.entrySet()){
            if(e.getValue().isEmpty())continue;
            long gs=0;for(CleanItem c:e.getValue())gs+=c.size;
            heading(e.getKey()+" — "+e.getValue().size()+" • "+formatBytes(gs));
            LinearLayout row=new LinearLayout(this);row.setOrientation(0);
            TextView all=txt("✔ تحديد الكل",13,gold,true);TextView none=txt("     ✖ إلغاء التحديد",13,muted,true);row.addView(all);row.addView(none);page.addView(row);
            ArrayList<CheckBox> boxes=new ArrayList<>();int shown=0;
            for(CleanItem c:e.getValue()){
                if(shown++>=300){c.checked=false;continue;}
                CheckBox cb=new CheckBox(this);cb.setChecked(c.checked);cb.setTextColor(white);cb.setButtonTintList(ColorStateList.valueOf(gold));cb.setTextSize(12);cb.setPadding(dp(4),dp(6),dp(4),dp(6));
                cb.setText(c.file.getName()+"  ("+formatBytes(c.size)+")\n"+c.file.getAbsolutePath().replace(rootPath,"")+"\n"+c.reason);
                cb.setOnCheckedChangeListener((v,ch)->{c.checked=ch;upd.run();});
                cb.setOnLongClickListener(v->{openFileExternally(c.file);return true;});
                page.addView(cb);boxes.add(cb);
            }
            all.setOnClickListener(v->{for(CheckBox b:boxes)b.setChecked(true);});
            none.setOnClickListener(v->{for(CheckBox b:boxes)b.setChecked(false);});
        }
        info("تلميح","اضغط مطولًا على أي ملف لمعاينته قبل الحذف.");
        upd.run();
    }
    private void confirmDelete(){
        ArrayList<CleanItem> sel=new ArrayList<>();long s=0;for(CleanItem c:cleanItems)if(c.checked){sel.add(c);s+=c.size;}
        if(sel.isEmpty()){toast("لم تحدد أي ملف.");return;}
        new AlertDialog.Builder(this).setTitle("تأكيد الحذف").setMessage("سيتم حذف "+sel.size()+" عنصر نهائيًا وتحرير "+formatBytes(s)+".\nلا يمكن التراجع عن ذلك.").setNegativeButton("إلغاء",null).setPositiveButton("احذف",(d,w)->deleteItems(sel)).show();
    }
    private void deleteItems(ArrayList<CleanItem> sel){
        base("🗑️ جارٍ الحذف…");page.addView(new ProgressBar(this));
        new Thread(()->{int ok=0,fail=0;long freed=0;HashSet<String> paths=new HashSet<>();
            for(CleanItem c:sel){boolean r;if(c.file.isDirectory()){String[] l=c.file.list();r=l!=null&&l.length==0&&c.file.delete();}else r=c.file.delete();if(r){ok++;freed+=c.size;paths.add(c.file.getAbsolutePath());}else fail++;}
            try{android.media.MediaScannerConnection.scanFile(this,paths.toArray(new String[0]),null,null);}catch(Exception ignored){}
            final int o=ok,f=fail;final long fr=freed;
            runOnUiThread(()->{cleanItems.removeIf(c->paths.contains(c.file.getAbsolutePath()));log("حذف "+o+" ملف وتحرير "+formatBytes(fr));showCleaner();infoDialog("تم التنظيف ✅","حُذف "+o+" عنصر وتحرّرت "+formatBytes(fr)+(f>0?"\nتعذر حذف "+f+" عنصر.":""));});
        }).start();
    }
    private static final String[][] ORGANIZE_TYPES={{"صور","jpg,jpeg,png,gif,webp,heic,bmp"},{"فيديو","mp4,mkv,avi,mov,3gp,webm,ts,m4v"},{"صوتيات","mp3,m4a,aac,wav,ogg,opus,flac,amr"},{"مستندات","pdf,doc,docx,xls,xlsx,ppt,pptx,txt,csv,rtf,odt"},{"تطبيقات APK","apk,xapk,apks"},{"مضغوطات","zip,rar,7z,tar,gz"}};
    private String typeFolder(String name){int i=name.lastIndexOf('.');if(i<0)return null;String ext=name.substring(i+1).toLowerCase(Locale.ROOT);for(String[] t:ORGANIZE_TYPES)for(String e:t[1].split(","))if(e.equals(ext))return t[0];return null;}
    private void confirmOrganize(){
        if(!hasAllFiles()){showCleaner();return;}
        File dl=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File[] list=dl.listFiles();int n=0;if(list!=null)for(File f:list)if(f.isFile()&&typeFolder(f.getName())!=null)n++;
        if(n==0){infoDialog("ترتيب التنزيلات","مجلد التنزيلات مرتب بالفعل.");return;}
        new AlertDialog.Builder(this).setTitle("ترتيب التنزيلات").setMessage("سيتم نقل "+n+" ملف داخل مجلد Download إلى مجلدات فرعية:\nصور • فيديو • صوتيات • مستندات • تطبيقات APK • مضغوطات\n\nلن يُحذف أي ملف.").setNegativeButton("إلغاء",null).setPositiveButton("رتّب",(d,w)->organizeDownloads()).show();
    }
    private void organizeDownloads(){
        new Thread(()->{File dl=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);File[] list=dl.listFiles();int moved=0,fail=0;ArrayList<String> scan=new ArrayList<>();
            if(list!=null)for(File f:list){if(!f.isFile())continue;String t=typeFolder(f.getName());if(t==null)continue;File dir=new File(dl,t);dir.mkdirs();File dest=new File(dir,f.getName());int k=1;
                while(dest.exists()){String n=f.getName();int dot=n.lastIndexOf('.');dest=new File(dir,(dot>0?n.substring(0,dot):n)+" ("+(k++)+")"+(dot>0?n.substring(dot):""));}
                if(f.renameTo(dest)){moved++;scan.add(f.getAbsolutePath());scan.add(dest.getAbsolutePath());}else fail++;}
            try{android.media.MediaScannerConnection.scanFile(this,scan.toArray(new String[0]),null,null);}catch(Exception ignored){}
            final int m=moved,fl=fail;runOnUiThread(()->{log("ترتيب التنزيلات: نقل "+m+" ملف");infoDialog("تم الترتيب ✅","نُقل "+m+" ملف إلى مجلدات حسب النوع داخل Download."+(fl>0?"\nتعذر نقل "+fl+" ملف.":""));});
        }).start();
    }

    // ======================= إصلاح الشبكة والأعطال =======================
    private void showDoctor(){
        base("🛠️ إصلاح الشبكة والأعطال");
        page.addView(txt("جارٍ فحص الجهاز والشبكة…",14,muted,false));page.addView(new ProgressBar(this));
        new Thread(()->{ArrayList<String[]> r=runDiagnostics();runOnUiThread(()->{if(!isFinishing())renderDoctor(r);});}).start();
    }
    @SuppressWarnings("deprecation")
    private ArrayList<String[]> runDiagnostics(){
        ArrayList<String[]> out=new ArrayList<>();
        ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        Network nw=cm==null?null:cm.getActiveNetwork();NetworkCapabilities nc=nw==null?null:cm.getNetworkCapabilities(nw);
        boolean airplane=Settings.Global.getInt(getContentResolver(),Settings.Global.AIRPLANE_MODE_ON,0)==1;
        if(airplane)out.add(new String[]{"bad","وضع الطيران مفعّل","كل الاتصالات متوقفة. أوقف وضع الطيران.","airplane"});
        if(nc==null)out.add(new String[]{"bad","لا يوجد اتصال بالشبكة","الجهاز غير متصل بـ Wi‑Fi ولا ببيانات الهاتف.","internet_panel"});
        else{
            boolean validated=nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            out.add(new String[]{validated?"ok":"warn","نوع الاتصال: "+networkSummary(),validated?"النظام تحقق من وصول الإنترنت.":"متصل بالشبكة لكن النظام لم يتأكد من وصول الإنترنت.",validated?"":"internet_panel"});
            if(nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL))out.add(new String[]{"bad","الشبكة تطلب تسجيل دخول","هذه شبكة Wi‑Fi عامة تحتاج صفحة دخول.","wifi"});
            if(nc.hasTransport(NetworkCapabilities.TRANSPORT_VPN))out.add(new String[]{"warn","VPN مفعّل","إذا كان الإنترنت بطيئًا أو لا يعمل، جرّب إيقاف الـVPN.","vpn"});
            int down=nc.getLinkDownstreamBandwidthKbps();if(down>0)out.add(new String[]{down<1000?"warn":"ok","السرعة التقديرية للرابط",down>=1000?df.format(down/1000.0)+" Mbps":down+" Kbps",""});
            if(nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)){try{WifiManager wm=(WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);int rssi=wm.getConnectionInfo().getRssi();int lvl=WifiManager.calculateSignalLevel(rssi,5);
                out.add(new String[]{lvl<=1?"bad":lvl==2?"warn":"ok","قوة إشارة Wi‑Fi",rssi+" dBm ("+(lvl*25)+"%)"+(lvl<=2?" — اقترب من الراوتر أو أعد تشغيله.":""),lvl<=2?"wifi":""});}catch(Exception ignored){}}
        }
        long t0=System.currentTimeMillis();boolean dnsOk=false;try{java.net.InetAddress.getByName("www.google.com");dnsOk=true;}catch(Exception ignored){}long dnsMs=System.currentTimeMillis()-t0;
        out.add(new String[]{dnsOk?(dnsMs>1500?"warn":"ok"):"bad","تحويل أسماء المواقع (DNS)",dnsOk?"يعمل خلال "+dnsMs+" ms"+(dnsMs>1500?" — بطيء، جرّب DNS خاص: dns.google":""):"لا يعمل: المواقع لن تفتح رغم وجود اتصال. فعّل DNS خاص: dns.google",dnsOk&&dnsMs<=1500?"":"private_dns"});
        int code=-1;long httpMs=0;try{long t=System.currentTimeMillis();HttpURLConnection c=(HttpURLConnection)new URL("https://connectivitycheck.gstatic.com/generate_204").openConnection();c.setConnectTimeout(7000);c.setReadTimeout(7000);c.setInstanceFollowRedirects(false);code=c.getResponseCode();httpMs=System.currentTimeMillis()-t;c.disconnect();}catch(Exception ignored){}
        out.add(new String[]{code==204?(httpMs>2000?"warn":"ok"):"bad","الوصول الفعلي للإنترنت",code==204?"يعمل • زمن الاستجابة "+httpMs+" ms"+(httpMs>2000?" — بطيء":""):code>0?"الشبكة تعيد توجيهك (رمز "+code+") — قد تحتاج تسجيل دخول للشبكة.":"تعذر الوصول للإنترنت.",code==204&&httpMs<=2000?"":"internet_panel"});
        try{String mode=Settings.Global.getString(getContentResolver(),"private_dns_mode");if("hostname".equals(mode))out.add(new String[]{"ok","DNS خاص","مفعّل: "+Settings.Global.getString(getContentResolver(),"private_dns_specifier"),""});}catch(Exception ignored){}
        StatFs sf=new StatFs(Environment.getDataDirectory().getPath());long free=sf.getAvailableBytes(),tot=sf.getTotalBytes();int pct=(int)(tot>0?free*100/tot:100);
        out.add(new String[]{pct<10?"bad":pct<20?"warn":"ok","مساحة التخزين","المتاح "+formatBytes(free)+" ("+pct+"%)"+(pct<20?" — قلة المساحة تسبب البطء وتعليق التطبيقات.":""),pct<20?"clean":""});
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();am.getMemoryInfo(mi);int rp=(int)(mi.availMem*100/Math.max(1,mi.totalMem));
        out.add(new String[]{mi.lowMemory||rp<12?"bad":rp<25?"warn":"ok","الذاكرة العشوائية RAM","المتاح "+formatBytes(mi.availMem)+" من "+formatBytes(mi.totalMem)+(rp<25?" — أغلق التطبيقات المفتوحة أو أعد تشغيل الجهاز.":""),rp<25?"restart":""});
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if(b!=null){double tc=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0)/10.0;int health=b.getIntExtra(BatteryManager.EXTRA_HEALTH,0);
            out.add(new String[]{tc>=45?"bad":tc>=40?"warn":"ok","حرارة البطارية",tc+"°C"+(tc>=40?" — الجهاز ساخن: أوقف الشحن والألعاب واتركه يبرد.":""),""});
            if(health==BatteryManager.BATTERY_HEALTH_DEAD||health==BatteryManager.BATTERY_HEALTH_OVERHEAT||health==BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE)out.add(new String[]{"bad","صحة البطارية","النظام يبلغ عن مشكلة في البطارية. افحصها لدى مركز صيانة.","battery"});}
        long up=SystemClock.elapsedRealtime();long days=up/86400000L;
        out.add(new String[]{days>=7?"warn":"ok","مدة التشغيل منذ آخر إعادة تشغيل",days>0?days+" يوم":(up/3600000L)+" ساعة",days>=7?"restart":""});
        PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);if(pm!=null&&pm.isPowerSaveMode())out.add(new String[]{"warn","وضع توفير الطاقة مفعّل","قد يبطئ الجهاز ويؤخر الإشعارات ويقيد البيانات في الخلفية.","battery_saver"});
        try{if(Build.VERSION.SDK_INT>=24&&cm!=null&&cm.getRestrictBackgroundStatus()==ConnectivityManager.RESTRICT_BACKGROUND_STATUS_ENABLED)out.add(new String[]{"warn","موفّر البيانات مفعّل","التطبيقات لا تستخدم الإنترنت في الخلفية.","data_saver"});}catch(Exception ignored){}
        try{if(Settings.Global.getInt(getContentResolver(),Settings.Global.AUTO_TIME,1)==0)out.add(new String[]{"warn","التاريخ والوقت يدوي","الوقت الخاطئ يمنع فتح المواقع الآمنة. فعّل الضبط التلقائي.","datetime"});}catch(Exception ignored){}
        return out;
    }
    private String diagText(ArrayList<String[]> rows){StringBuilder s=new StringBuilder();for(String[] r:rows)s.append("bad".equals(r[0])?"🔴 ":"warn".equals(r[0])?"🟡 ":"🟢 ").append(r[1]).append(": ").append(r[2]).append('\n');return s.toString().trim();}
    private void renderDoctor(ArrayList<String[]> rows){
        base("🛠️ إصلاح الشبكة والأعطال");
        int bad=0,warn=0;for(String[] r:rows){if("bad".equals(r[0]))bad++;else if("warn".equals(r[0]))warn++;}
        info(bad==0&&warn==0?"✅ كل شيء سليم":"نتيجة الفحص",(bad>0?"🔴 مشاكل: "+bad+"\n":"")+(warn>0?"🟡 تنبيهات: "+warn+"\n":"")+"🟢 سليم: "+(rows.size()-bad-warn));
        button(page,"⚡ إصلاح سريع للشبكة",this::quickNetFix);
        for(String[] r:rows){String icon="bad".equals(r[0])?"🔴 ":"warn".equals(r[0])?"🟡 ":"🟢 ";info(icon+r[1],r[2]);if(!r[3].isEmpty()){String l=fixLabel(r[3]);if(l!=null){final String k=r[3];button(page,"🔧 "+l,()->runFix(k));}}}
        button(page,"↻ إعادة الفحص",this::showDoctor);
        final String rep=diagText(rows);
        button(page,"🤖 اشرح لي النتيجة (الوكيل)",()->{showAssistant();agentDiagnose("اشرح نتيجة فحص جهازي ورتّب خطوات الإصلاح",rows);});
        log("فحص الأعطال: "+bad+" مشكلة، "+warn+" تنبيه");
    }
    private String fixLabel(String k){switch(k){case "airplane":return "إيقاف وضع الطيران";case "internet_panel":return "لوحة الإنترنت السريعة";case "wifi":return "إعدادات Wi‑Fi";case "vpn":return "إعدادات VPN";case "private_dns":return "ضبط DNS خاص (نسخ dns.google)";case "clean":return "تنظيف الجوال";case "restart":return "طريقة إعادة التشغيل";case "battery":return "تفاصيل البطارية";case "battery_saver":return "إعدادات توفير الطاقة";case "data_saver":return "إعدادات موفّر البيانات";case "datetime":return "إعدادات التاريخ والوقت";default:return null;}}
    private void runFix(String k){log("إصلاح: "+k);switch(k){
        case "airplane":openSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS,"وضع الطيران");break;
        case "internet_panel":openSettings(Build.VERSION.SDK_INT>=29?Settings.Panel.ACTION_INTERNET_CONNECTIVITY:Settings.ACTION_WIRELESS_SETTINGS,"الإنترنت");break;
        case "wifi":openSettings(Build.VERSION.SDK_INT>=29?Settings.Panel.ACTION_WIFI:Settings.ACTION_WIFI_SETTINGS,"Wi‑Fi");break;
        case "vpn":openSettings("android.settings.VPN_SETTINGS","VPN");break;
        case "private_dns":{ClipboardManager cb=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cb!=null)cb.setPrimaryClip(ClipData.newPlainText("dns","dns.google"));toast("نُسخ dns.google — افتح «DNS خاص» والصقه في اسم المضيف");openSettings(Settings.ACTION_WIRELESS_SETTINGS,"الشبكة");break;}
        case "clean":showCleaner();break;
        case "restart":infoDialog("إعادة التشغيل","اضغط مطولًا على زر التشغيل (أو زر التشغيل مع خفض الصوت في بعض الأجهزة) ثم اختر «إعادة التشغيل». إعادة التشغيل مرة أسبوعيًا تحل كثيرًا من البطء والتعليق.");break;
        case "battery":showBattery();break;
        case "battery_saver":openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS,"توفير الطاقة");break;
        case "data_saver":openSettings(Settings.ACTION_DATA_USAGE_SETTINGS,"البيانات");break;
        case "datetime":openSettings(Settings.ACTION_DATE_SETTINGS,"التاريخ والوقت");break;
    }}
    private void quickNetFix(){
        try{WebView w=new WebView(this);w.clearCache(true);w.destroy();}catch(Exception ignored){}
        try{java.security.Security.setProperty("networkaddress.cache.ttl","0");}catch(Exception ignored){}
        try{ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);Network n=cm.getActiveNetwork();if(n!=null)cm.reportNetworkConnectivity(n,false);}catch(Exception ignored){}
        log("إصلاح سريع للشبكة");
        new AlertDialog.Builder(this).setTitle("⚡ إصلاح سريع").setMessage("نظّفت ذاكرة الاتصال المؤقتة وطلبت من النظام إعادة فحص الشبكة.\n\nإذا بقيت المشكلة نفّذ بالترتيب:\n1) شغّل وضع الطيران 10 ثوانٍ ثم أوقفه.\n2) انسَ شبكة Wi‑Fi وأعد الاتصال بها.\n3) أعد تشغيل الراوتر.\n4) فعّل DNS خاص: dns.google\n5) إعادة ضبط إعدادات الشبكة من إعدادات النظام.").setPositiveButton("وضع الطيران",(d,w)->runFix("airplane")).setNeutralButton("إعادة الفحص",(d,w)->showDoctor()).setNegativeButton("إغلاق",null).show();
    }
    private String fixToTag(String k){switch(k){case "clean":return "clean";case "private_dns":case "internet_panel":case "wifi":case "airplane":return "netfix";default:return null;}}
    private void agentDiagnose(String userText,ArrayList<String[]> preRows){
        if(chatBusy){toast("انتظر حتى ينتهي الرد الحالي.");return;}
        addChatBubble(userText,false,false);chatBusy=true;showTyping();
        new Thread(()->{
            ArrayList<String[]> rows=preRows!=null?preRows:runDiagnostics();String rep=diagText(rows);
            runOnUiThread(()->{
                conversation.add(message("user",userText+"\n\n[نتيجة فحص الجهاز التلقائي من التطبيق]\n"+rep));saveConversation();
                if(aiReady()){requestCloudAnswer();return;}
                chatBusy=false;hideTyping();
                int bad=0;for(String[] r:rows)if(!"ok".equals(r[0]))bad++;
                String a="🩺 فحصت جهازك والشبكة:\n\n"+rep+"\n\n"+(bad==0?"لا توجد مشاكل واضحة ✅":"وجدت "+bad+" نقطة تحتاج انتباهك. اضغط الأزرار للإصلاح:")+"\n[[open:netfix]]\n[[open:doctor]]"+(rep.contains("مساحة التخزين")&&rep.contains("🔴 مساحة")||rep.contains("🟡 مساحة")?"\n[[open:clean]]":"");
                conversation.add(message("assistant",a));saveConversation();addChatBubble(a,true,false);
            });
        }).start();
    }
    private void agentClean(String userText){
        addChatBubble(userText,false,false);
        StatFs st=new StatFs(Environment.getExternalStorageDirectory().getPath());long total=st.getTotalBytes(),free=st.getAvailableBytes();
        String a="🧹 مساحة جوالك: المتاح "+formatBytes(free)+" من "+formatBytes(total)+".\n"+(hasAllFiles()?"سأفحص الجوال كاملًا وأعرض لك الملفات المكررة والكبيرة وغير المفيدة، ولن أحذف شيئًا قبل موافقتك.":"أحتاج أولًا صلاحية «إدارة كل الملفات» لأفحص الجوال وأحذف ما تختاره.")+"\n[[open:clean]]\n[[open:organize]]";
        conversation.add(message("user",userText));conversation.add(message("assistant",a));saveConversation();addChatBubble(a,true,false);
        if(hasAllFiles())new android.os.Handler(Looper.getMainLooper()).postDelayed(()->{if("chat".equals(screen))runCleanScan();},1200);
    }
    private static final java.util.regex.Pattern FIX_INTENT=java.util.regex.Pattern.compile("(اصلح|أصلح|إصلاح|اصلاح|افحص|فحص|عطل|أعطال|اعطال|مشكل|لا يعمل|ما يشتغل|مايشتغل|بطيء|بطئ|بطء|يعلق|تعليق|معلق|يهنق|ثقيل)");
    private static final java.util.regex.Pattern NET_DEVICE=java.util.regex.Pattern.compile("(شبك|نت|إنترنت|انترنت|واي|wifi|wi-fi|dns|جوال|جهاز|هاتف|تلفون|موبايل|بطاري|سخون|حرار)",java.util.regex.Pattern.CASE_INSENSITIVE);
    private static final java.util.regex.Pattern CLEAN_INTENT=java.util.regex.Pattern.compile("(نظف|نظّف|تنظيف|مكرر|احذف|حذف|رتب|رتّب|ترتيب|فرّغ|فرغ|وفر مساحة|المساحة ممتلئ|ممتلئة)");
    private static final java.util.regex.Pattern CLEAN_OBJ=java.util.regex.Pattern.compile("(ملف|جوال|هاتف|تلفون|موبايل|مساحة|تخزين|جهاز|تنزيل|صور|فيديو)");

}
