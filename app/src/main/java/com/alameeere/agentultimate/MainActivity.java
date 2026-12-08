package com.alameeere.agentultimate;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DecimalFormat;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(12,13,16), panel = Color.rgb(25,27,32);
    private final int gold = Color.rgb(218,181,104), white = Color.WHITE;
    private LinearLayout page;
    private boolean deviceInfoVisible = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        showHome();
    }

    private void showHome() {
        deviceInfoVisible = false;
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20),dp(28),dp(20),dp(28));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(page);
        setContentView(scroll);

        page.addView(text("Alameeere Agent",27,white,true));
        TextView sub = text("ULTIMATE  •  مساعدك الذكي لإدارة الهاتف والمشاريع",13,gold,false);
        sub.setPadding(0,dp(5),0,dp(20)); page.addView(sub);
        TextView status = text("الحالة: المرحلة الأولى مفعّلة — معلومات الجهاز وفتح إعدادات النظام",14,Color.LTGRAY,false);
        status.setBackgroundColor(panel); status.setPadding(dp(14),dp(14),dp(14),dp(14)); page.addView(status);

        section(page,"إدارة الهاتف");
        card(page,"📱 معلومات الجهاز","طراز الهاتف وإصدار Android والبطارية والتخزين والذاكرة",this::showDeviceInfo);
        card(page,"⚙️ إعدادات الهاتف","فتح إعدادات الشاشة والصوت والبطارية والأمان",() -> showSettingsMenu("إعدادات الهاتف", new String[]{"الشاشة","الصوت","البطارية","الأمان والخصوصية","التاريخ والوقت","إمكانية الوصول"}, new String[]{Settings.ACTION_DISPLAY_SETTINGS,Settings.ACTION_SOUND_SETTINGS,Settings.ACTION_BATTERY_SAVER_SETTINGS,Settings.ACTION_SECURITY_SETTINGS,Settings.ACTION_DATE_SETTINGS,Settings.ACTION_ACCESSIBILITY_SETTINGS}));
        card(page,"📶 الشبكة والاتصالات","فتح إعدادات Wi-Fi والشبكات وVPN والبلوتوث",() -> showSettingsMenu("الشبكة والاتصالات", new String[]{"Wi-Fi","الشبكة والإنترنت","VPN","البلوتوث","معلومات الشبكة"}, new String[]{Settings.ACTION_WIFI_SETTINGS,Settings.ACTION_WIRELESS_SETTINGS,Settings.ACTION_VPN_SETTINGS,Settings.ACTION_BLUETOOTH_SETTINGS,Settings.ACTION_NETWORK_OPERATOR_SETTINGS}));
        card(page,"🧩 التطبيقات","فتح إدارة التطبيقات وإعدادات الأذونات",() -> showSettingsMenu("إدارة التطبيقات", new String[]{"كل التطبيقات","إعدادات التطبيقات","الأذونات والخصوصية"}, new String[]{Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS,Settings.ACTION_APPLICATION_SETTINGS,Settings.ACTION_PRIVACY_SETTINGS}));

        section(page,"المواقع والملفات");
        card(page,"📁 الملفات","فتح منتقي الملفات لاختيار ملف بنفسك دون رفعه للإنترنت",this::openFilePicker);
        card(page,"🌐 مواقعي","GitHub وRender وCloudflare — الربط سيضاف بعد تجهيز تسجيل الدخول الآمن",() -> toast("ربط الحسابات لم يُفعّل بعد. لن نطلب منك كلمات المرور هنا."));
        card(page,"🔗 فتح الروابط","فتح رابط تختاره عبر متصفح الهاتف",() -> toast("سيُضاف إدخال الرابط وفحصه في المرحلة القادمة."));
        card(page,"📚 قارئ الملفات","اختيار ملف لفتحه بالتطبيق المناسب",this::openFilePicker);

        section(page,"المساعد الذكي");
        card(page,"🤖 المساعد","واجهة الأوامر العربية — محرك الذكاء الاصطناعي سيُضاف لاحقًا",() -> toast("محرك المساعد لم يُفعّل بعد. نبدأ أولًا بوظائف الهاتف الآمنة."));
        TextView note = text("المرحلة الأولى: قراءة معلومات أساسية وفتح صفحات إعدادات Android فقط. لا يحذف التطبيق ملفات أو تطبيقات، ولا يغيّر إعدادًا حساسًا تلقائيًا.",12,Color.LTGRAY,false);
        note.setPadding(dp(4),dp(22),dp(4),dp(8)); page.addView(note);
    }

    private void showDeviceInfo() {
        deviceInfoVisible = true;
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(bg);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(20),dp(24),dp(20),dp(24)); box.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); scroll.addView(box); setContentView(scroll);
        box.addView(text("معلومات الجهاز",24,gold,true));
        addInfo(box,"الشركة المصنّعة",Build.MANUFACTURER);
        addInfo(box,"طراز الجهاز",Build.MODEL);
        addInfo(box,"إصدار Android",Build.VERSION.RELEASE);
        addInfo(box,"مستوى API",String.valueOf(Build.VERSION.SDK_INT));
        addInfo(box,"اسم الجهاز",Build.DEVICE);
        Intent battery = registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level=battery.getIntExtra(BatteryManager.EXTRA_LEVEL,-1), scale=battery.getIntExtra(BatteryManager.EXTRA_SCALE,100);
            int pct=(level>=0 && scale>0)?Math.round(level*100f/scale):-1;
            addInfo(box,"البطارية",pct>=0?pct+"%":"غير متاح");
            int status=battery.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
            String charging=(status==BatteryManager.BATTERY_STATUS_CHARGING || status==BatteryManager.BATTERY_STATUS_FULL)?"متصل بالشاحن":"غير متصل بالشاحن";
            addInfo(box,"حالة الشحن",charging);
            int temp=battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
            addInfo(box,"حرارة البطارية",temp>=0?new DecimalFormat("0.0").format(temp/10.0)+"°C":"غير متاح");
        }
        try {
            StatFs stat=new StatFs(Environment.getDataDirectory().getPath());
            long total=stat.getTotalBytes(), free=stat.getAvailableBytes();
            addInfo(box,"التخزين الداخلي الكلي",formatBytes(total));
            addInfo(box,"المساحة المتاحة",formatBytes(free));
            addInfo(box,"المساحة المستخدمة",formatBytes(total-free));
        } catch(Exception e) { addInfo(box,"التخزين","تعذر قراءة معلومات التخزين"); }
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo();
        ((ActivityManager)getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(mi);
        addInfo(box,"الذاكرة العشوائية المتاحة",formatBytes(mi.availMem));
        addInfo(box,"حالة الشبكة",getNetworkType());
        button(box,"تحديث المعلومات",this::showDeviceInfo);
        button(box,"العودة للرئيسية",this::showHome);
    }

    private String getNetworkType() {
        try {
            ConnectivityManager cm=(ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n=cm.getActiveNetwork();
            if(n==null) return "غير متصل";
            NetworkCapabilities c=cm.getNetworkCapabilities(n);
            if(c==null) return "متصل";
            if(c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "Wi-Fi";
            if(c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "بيانات الهاتف";
            if(c.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return "VPN";
            if(c.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "Ethernet";
            return "متصل بنوع شبكة آخر";
        } catch(Exception e) { return "غير متاح"; }
    }

    private void showSettingsMenu(String title,String[] labels,String[] actions) {
        new android.app.AlertDialog.Builder(this).setTitle(title).setItems(labels,(dialog,which)->openSettings(actions[which])).setNegativeButton("إلغاء",null).show();
    }
    private void openSettings(String action) {
        try { startActivity(new Intent(action)); }
        catch(ActivityNotFoundException e) { toast("هذا الخيار غير متاح في إصدار الهاتف. افتح الإعدادات يدويًا."); }
        catch(Exception e) { toast("تعذر فتح صفحة الإعدادات."); }
    }
    private void openFilePicker() {
        try { Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("*/*"); i.addCategory(Intent.CATEGORY_OPENABLE); startActivity(i); }
        catch(Exception e) { toast("تعذر فتح منتقي الملفات."); }
    }
    private void addInfo(LinearLayout parent,String label,String value) {
        LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.VERTICAL); row.setPadding(dp(14),dp(11),dp(14),dp(11)); row.setBackgroundColor(panel);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(8); parent.addView(row,lp);
        row.addView(text(label,13,gold,true)); TextView v=text(value,16,white,false); v.setPadding(0,dp(4),0,0); row.addView(v);
    }
    private void button(LinearLayout parent,String label,Runnable action) {
        TextView t=text(label,16,white,true); t.setGravity(android.view.Gravity.CENTER); t.setPadding(dp(12),dp(15),dp(12),dp(15)); t.setBackgroundColor(panel); t.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.topMargin=dp(8); parent.addView(t,lp);
    }
    private String formatBytes(long bytes) { if(bytes<0)return "غير متاح"; String[] u={"B","KB","MB","GB","TB"}; double x=bytes; int i=0; while(x>=1024 && i<u.length-1){x/=1024;i++;} return new DecimalFormat("0.##").format(x)+" "+u[i]; }
    private TextView text(String value,int size,int color,boolean bold) { TextView t=new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t; }
    private void section(LinearLayout p,String title) { TextView t=text(title,18,gold,true); t.setPadding(0,dp(22),0,dp(10)); p.addView(t); }
    private void card(LinearLayout p,String title,String desc,Runnable action) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16),dp(14),dp(16),dp(14)); c.setBackgroundColor(panel); c.setClickable(true); c.setFocusable(true);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(10); p.addView(c,lp);
        c.addView(text(title,16,white,true)); TextView d=text(desc,12,Color.LTGRAY,false); d.setPadding(0,dp(6),0,0); c.addView(d); c.setOnClickListener(v->action.run());
    }
    private void toast(String message) { Toast.makeText(this,message,Toast.LENGTH_LONG).show(); }
    @Override public void onBackPressed() {
        if (deviceInfoVisible) { showHome(); } else { super.onBackPressed(); }
    }
    private int dp(int v) { return Math.round(v*getResources().getDisplayMetrics().density); }
}
