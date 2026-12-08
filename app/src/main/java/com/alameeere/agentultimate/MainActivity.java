package com.alameeere.agentultimate;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(12,13,16), panel = Color.rgb(25,27,32);
    private final int gold = Color.rgb(218,181,104), white = Color.WHITE;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        setContentView(home());
    }

    private View home() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20),dp(28),dp(20),dp(28));
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        scroll.addView(page);

        TextView brand = text("Alameeere Agent",27,white,true);
        page.addView(brand);
        TextView sub = text("ULTIMATE  •  مساعدك الذكي لإدارة الهاتف والمشاريع",13,gold,false);
        sub.setPadding(0,dp(5),0,dp(20)); page.addView(sub);
        TextView status = text("الحالة: الإصدار التأسيسي — الوحدات ستُفعّل تدريجيًا",14,Color.LTGRAY,false);
        status.setBackgroundColor(panel); status.setPadding(dp(14),dp(14),dp(14),dp(14)); page.addView(status);

        section(page,"إدارة الهاتف");
        card(page,"📱 إعدادات الهاتف","الشاشة والصوت والبطارية والأمان","سيتم ربط صفحات إعدادات Android في المرحلة التالية.");
        card(page,"📶 الشبكة والاتصالات","Wi-Fi وبيانات الهاتف وVPN وDNS وشرائح SIM","سيتم الفحص وفتح إعدادات النظام المسموح بها.");
        card(page,"🧩 التطبيقات","مراجعة التطبيقات والأذونات والتشغيل بالخلفية","لن يتم حذف أو تعطيل أي تطبيق دون موافقتك.");
        card(page,"📁 الملفات","فرز الملفات واكتشاف الملفات الكبيرة والمكررة","سيُطلب إذن الوصول المناسب قبل التعامل مع الملفات.");

        section(page,"المواقع والملفات");
        card(page,"🌐 مواقعي","GitHub وRender وCloudflare ومواقعك","الربط سيتم عبر OAuth أو مفاتيح آمنة، دون وضع كلمات المرور داخل التطبيق.");
        card(page,"🔗 فتح الروابط","متصفح داخلي ومعاينة الروابط","سيتم إضافة فحص أساسي للرابط قبل فتحه.");
        card(page,"📚 قارئ الملفات","PDF وOffice وTXT وCSV وHTML وJSON وغيرها","ستُضاف قارئات الصيغ تدريجيًا.");

        section(page,"المساعد الذكي");
        card(page,"🤖 المساعد","وضع محلي دون إنترنت ووضع متصل","المساعد المحلي سيعمل للمهام التي لا تحتاج خدمات سحابية.");

        TextView note = text("تنبيه: هذه نسخة تأسيسية للواجهة فقط. لم تُفعّل بعد صلاحيات التحكم أو الربط بالحسابات أو تعديل إعدادات النظام.",12,Color.LTGRAY,false);
        note.setPadding(dp(4),dp(22),dp(4),dp(8)); page.addView(note);
        return scroll;
    }

    private TextView text(String value,int size,int color,boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }
    private void section(LinearLayout p,String title) {
        TextView t=text(title,18,gold,true); t.setPadding(0,dp(22),0,dp(10)); p.addView(t);
    }
    private void card(LinearLayout p,String title,String desc,String msg) {
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(16),dp(14),dp(16),dp(14)); c.setBackgroundColor(panel);
        c.setClickable(true); c.setFocusable(true);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(10); p.addView(c,lp);
        c.addView(text(title,16,white,true));
        TextView d=text(desc,12,Color.LTGRAY,false); d.setPadding(0,dp(6),0,0); c.addView(d);
        c.setOnClickListener(v -> Toast.makeText(this,msg,Toast.LENGTH_LONG).show());
    }
    private int dp(int v) { return Math.round(v*getResources().getDisplayMetrics().density); }
}
