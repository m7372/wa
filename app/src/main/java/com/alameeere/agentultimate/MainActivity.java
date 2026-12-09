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
    private final int bg=Color.rgb(12,13,16), panel=Color.rgb(27,29,34), gold=Color.rgb(225,190,112), white=Color.WHITE, muted=Color.LTGRAY;
    private LinearLayout page; private ScrollView scroll; private final ArrayList<String> audit=new ArrayList<>();
    private static final int PICK_TREE=701;
    private Uri selectedTree;
    private final java.text.DecimalFormat df=new java.text.DecimalFormat("#,##0.##");

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);String saved=getPreferences(MODE_PRIVATE).getString("audit","");if(!saved.isEmpty())audit.addAll(Arrays.asList(saved.split("\\n")));showHome();}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(4),0,dp(4));return t;}
    private void base(String title){scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(24),dp(18),dp(28));page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);scroll.addView(page);setContentView(scroll);TextView h=txt(title,24,gold,true);page.addView(h);button(page,"⌂  الرئيسية",this::showHome);}
    private void heading(String s){TextView t=txt(s,18,gold,true);t.setPadding(0,dp(18),0,dp(8));page.addView(t);}
    private void info(String title,String body){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(12),dp(14),dp(12));c.setBackgroundColor(panel);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);page.addView(c,lp);c.addView(txt(title,16,white,true));c.addView(txt(body,13,muted,false));}
    private void button(LinearLayout p,String label,Runnable action){TextView b=txt(label,16,white,true);b.setGravity(Gravity.CENTER);b.setBackgroundColor(panel);b.setPadding(dp(12),dp(15),dp(12),dp(15));b.setClickable(true);b.setFocusable(true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(8);p.addView(b,lp);b.setOnClickListener(v->action.run());}
    private void showHome(){
        base("Alameeere Agent Ultimate");
        page.addView(txt("ULTIMATE  •  مساعدك الذكي لإدارة الهاتف والمشاريع",13,gold,false));
        info("لوحة التحكم","اختر أحد الأقسام. الأيقونات مربعة ومرتبة في شبكة من عمودين.");
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);page.addView(grid);
        addTileRow(grid,"🧩\nإدارة التطبيقات",this::showApps,"🎬\nالترفيه",this::showEntertainment);
        addTileRow(grid,"📁\nإدارة الملفات",this::showFiles,"🔐\nالأذونات",this::showPermissions);
        addTileRow(grid,"🔋\nالبطارية",this::showBattery,"📶\nالشبكة والبيانات",this::showNetwork);
        addTileRow(grid,"🤖\nالوكيل الذكي",this::showAssistant,"☁️\nالذكاء السحابي",this::showCloudSettings);
        addTileRow(grid,"🛡️\nسجل الحماية",this::showAudit,"⚙️\nمعلومات التطبيق",()->infoDialog("Alameeere Agent Ultimate","إدارة الهاتف والمشاريع بواجهة عربية."));
        info("ضوابط الأمان","لا يحذف التطبيق ملفات أو تطبيقات، ولا يغيّر إعدادًا حساسًا تلقائيًا. الإجراءات التي تتطلب صلاحية نظام تفتح صفحة Android الرسمية لتنفذها بنفسك.");
    }
    private void addTileRow(LinearLayout parent,String left,Runnable leftAction,String right,Runnable rightAction){
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,-2);rowLp.bottomMargin=dp(10);parent.addView(row,rowLp);
        row.addView(tile(left,leftAction),new LinearLayout.LayoutParams(0,dp(116),1));
        View gap=new View(this);row.addView(gap,new LinearLayout.LayoutParams(dp(10),1));
        row.addView(tile(right,rightAction),new LinearLayout.LayoutParams(0,dp(116),1));
    }
    private TextView tile(String label,Runnable action){
        TextView v=txt(label,16,white,true);v.setGravity(Gravity.CENTER);v.setLineSpacing(dp(5),1f);v.setBackground(tileBackground());v.setClickable(true);v.setFocusable(true);v.setOnClickListener(view->action.run());return v;
    }
    private android.graphics.drawable.Drawable tileBackground(){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(panel);d.setCornerRadius(dp(18));d.setStroke(dp(1),gold);return d;
    }
    private void infoDialog(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("حسنًا",null).show();}

    private static final String[][] ENTERTAINMENT_SOURCES={
        {"AloyTV","https://aloytv.co/"},
        {"شوف لايف","https://shooflive.watch/"},
        {"سيما وبس","https://cimawbas.sbs/"},
        {"شوف فري","https://shoffree.cc/"},
        {"We Sima","https://wecima.bar/"},
        {"MySeed","https://m.myseed.tv/"},
        {"Akwam","https://akwams.org/"},
        {"Hackers IQ Pro","https://wecima.bar/"}
    };
    private void showEntertainment(){
        base("الترفيه");
        info("مكتبة المصادر","كل مصادر الأفلام والمسلسلات مجمعة هنا داخل قسم واحد. اختر المصدر لفتحه داخل التطبيق.");
        EditText search=new EditText(this);search.setSingleLine(true);search.setTextColor(white);search.setHintTextColor(muted);search.setHint("ابحث عن مصدر...");page.addView(search);
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);page.addView(list);
        Runnable render=()->{list.removeAllViews();String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);int count=0;for(String[] source:ENTERTAINMENT_SOURCES){if(!source[0].toLowerCase(Locale.ROOT).contains(q))continue;count++;button(list,"🎞️  "+source[0],()->openEntertainmentSource(source[0],source[1]));}if(count==0)list.addView(txt("لا توجد مصادر مطابقة.",14,muted,false));};
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){render.run();}public void afterTextChanged(android.text.Editable e){}});render.run();
        info("ملاحظة التوافق","الملفات المرفوعة هي سكربتات Python مستقلة وبعضها يعتمد على Playwright أو curl أو خوادم API. لا يمكن تشغيلها مباشرة داخل APK كما هي؛ هذه النسخة تجمع المصادر في واجهة واحدة وتفتح مواقعها داخل التطبيق. استخراج الروابط والمشغل الموحد لكل مصدر يحتاج تحويلًا واختبارًا منفصلًا.");
    }
    private void openEntertainmentSource(String name,String url){
        base(name);button(page,"↻ تحديث الصفحة",()->{if(entertainmentWeb!=null)entertainmentWeb.reload();});button(page,"فتح في المتصفح الخارجي",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){toast("تعذر فتح الرابط.");}});
        entertainmentWeb=new WebView(this);
        entertainmentWeb.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(620)));
        WebSettings ws=entertainmentWeb.getSettings();
        ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true);
        ws.setLoadsImagesAutomatically(true); ws.setAllowFileAccess(false);
        ws.setAllowContentAccess(false); ws.setJavaScriptCanOpenWindowsAutomatically(false);
        ws.setSupportMultipleWindows(false); ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if(Build.VERSION.SDK_INT>=26) ws.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(entertainmentWeb,false);
        entertainmentWeb.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView view,String target){
                try{Uri u=Uri.parse(target);String scheme=u.getScheme();
                    if("https".equalsIgnoreCase(scheme)){return false;}
                    if("http".equalsIgnoreCase(scheme)){toast("تم منع رابط غير مشفر لحماية الاتصال.");return true;}
                    if("intent".equalsIgnoreCase(scheme)){return true;}
                }catch(Exception ignored){}
                return true;
            }
        });
        entertainmentWeb.setWebChromeClient(new WebChromeClient());
        page.addView(entertainmentWeb); entertainmentWeb.loadUrl(url);
    }
    private WebView entertainmentWeb;
    @Override public void onBackPressed(){
        if(entertainmentWeb!=null && entertainmentWeb.canGoBack()) { entertainmentWeb.goBack(); return; }
        entertainmentWeb=null;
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
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==PICK_TREE&&resultCode==RESULT_OK&&data!=null){selectedTree=data.getData();int flags=data.getFlags()&(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);try{getContentResolver().takePersistableUriPermission(selectedTree,flags);}catch(Exception ignored){}log("اختيار مجلد للفحص");scanTree();}}
    private static class FileRow{String name,path,mime;long size,modified;}
    private void scanTree(){if(selectedTree==null)return;base("نتائج فحص الملفات");ArrayList<FileRow> rows=new ArrayList<>();try{Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(selectedTree,DocumentsContract.getTreeDocumentId(selectedTree));scanChildren(children,rows,0);}catch(Exception e){info("تعذر الفحص",e.getMessage()==null?"تعذر الوصول إلى المجلد.":e.getMessage());return;}Collections.sort(rows,(a,b)->Long.compare(b.size,a.size));long total=0;for(FileRow r:rows)total+=r.size;info("ملخص الملفات","عدد الملفات: "+rows.size()+"\nالحجم الإجمالي المعروف: "+formatBytes(total)+"\nالملفات الكبيرة (أكبر من 100 MB): "+rows.stream().filter(x->x.size>=100L*1024*1024).count());heading("أكبر الملفات");int limit=Math.min(80,rows.size());for(int i=0;i<limit;i++){FileRow r=rows.get(i);button(page,r.name+"\n"+formatBytes(r.size)+" • "+r.mime,()->fileInfo(r));}if(rows.size()>80)info("تنبيه","تم عرض أكبر 80 ملفًا فقط لتجنب بطء الواجهة.");button(page,"فحص الملفات المكررة (بصمة SHA-256)",()->findDuplicates(rows));}
    private void scanChildren(Uri children,ArrayList<FileRow> out,int depth){if(depth>12||out.size()>5000)return;String[] proj={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE,DocumentsContract.Document.COLUMN_SIZE,DocumentsContract.Document.COLUMN_LAST_MODIFIED};try(Cursor c=getContentResolver().query(children,proj,null,null,null)){if(c==null)return;while(c.moveToNext()&&out.size()<5000){String id=c.getString(0),name=c.getString(1),mime=c.getString(2);if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)){Uri sub=DocumentsContract.buildChildDocumentsUriUsingTree(selectedTree,id);scanChildren(sub,out,depth+1);}else{FileRow r=new FileRow();r.name=name==null?"بدون اسم":name;r.path=id;r.mime=mime==null?"نوع غير معروف":mime;r.size=c.isNull(3)?0:c.getLong(3);r.modified=c.isNull(4)?0:c.getLong(4);out.add(r);}}}catch(Exception e){Log.w("AgentFiles","scan",e);}}
    private void fileInfo(FileRow r){String when=r.modified>0?new Date(r.modified).toString():"غير متاح";new AlertDialog.Builder(this).setTitle(r.name).setMessage("الحجم: "+formatBytes(r.size)+"\nالنوع: "+r.mime+"\nآخر تعديل: "+when+"\n\nلن يتم تعديل الملف.").setPositiveButton("حسنًا",null).show();}
    private void findDuplicates(ArrayList<FileRow> rows){base("فحص الملفات المكررة");info("طريقة الفحص","تتم مقارنة الملفات ذات الحجم نفسه باستخدام بصمة SHA‑256. الملفات التي لا يسمح مزود التخزين بقراءتها قد لا تدخل في المقارنة.");new Thread(()->{HashMap<String,ArrayList<String>> map=new HashMap<>();HashMap<Long,ArrayList<FileRow>> bySize=new HashMap<>();for(FileRow r:rows)if(r.size>0)bySize.computeIfAbsent(r.size,k->new ArrayList<>()).add(r);int done=0;for(ArrayList<FileRow> group:bySize.values()){if(group.size()<2)continue;for(FileRow r:group){try{Uri u=DocumentsContract.buildDocumentUriUsingTree(selectedTree,r.path);String hash=sha256(getContentResolver().openInputStream(u));if(hash!=null)map.computeIfAbsent(hash,k->new ArrayList<>()).add(r.name+" — "+formatBytes(r.size));}catch(Exception ignored){}if(++done>1500)break;}}ArrayList<String> dup=new ArrayList<>();for(ArrayList<String> g:map.values())if(g.size()>1)dup.add(String.join("\n",g));runOnUiThread(()->{if(isFinishing())return;if(dup.isEmpty())info("النتيجة","لم يتم العثور على ملفات مكررة يمكن إثبات تطابقها.");else{info("ملفات مكررة محتملة","عدد مجموعات التكرار: "+dup.size());for(String s:dup)info("مجموعة متطابقة",s);}info("الحماية","لم يُحذف أو يُنقل أي ملف.");});}).start();}
    private String sha256(InputStream in)throws Exception{if(in==null)return null;MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream x=in){byte[] b=new byte[32768];int n;while((n=x.read(b))>0)md.update(b,0,n);}StringBuilder s=new StringBuilder();for(byte v:md.digest())s.append(String.format(Locale.US,"%02x",v));return s.toString();}

    private EditText chatInput;
    private LinearLayout chatMessages;
    private final ArrayList<JSONObject> conversation=new ArrayList<>();
    private void showAssistant(){
        base("الوكيل الاصطناعي");
        info("عقل الوكيل – المرحلة الثالثة","اكتب طلبك بالعربية. يقدّم التطبيق محادثة عبر NoTrack أو واجهة API سحابية تضبطها بنفسك، مع أدوات محلية محدودة لفتح أقسام الهاتف. لا ينفّذ أوامر النظام أو يدير GitHub وRender وCloudflare تلقائيًا في هذا الإصدار.");
        button(page,"⚙️ إعداد الاتصال السحابي",this::showCloudSettings);
        button(page,"🧠 إعداد KEMO AI – NoTrack",this::showNoTrackSettings);
        chatMessages=new LinearLayout(this);chatMessages.setOrientation(1);page.addView(chatMessages);
        if(conversation.isEmpty()) addChatBubble("الوكيل","مرحبًا! أستطيع مساعدتك في فهم طلبك، وفحص أقسام الهاتف المتاحة، والإجابة عبر النموذج السحابي بعد ضبط الاتصال. لن أنفذ إجراءً حساسًا دون موافقتك.",false);
        else for(JSONObject m:conversation){String role=m.optString("role");if(!"system".equals(role))addChatBubble("assistant".equals(role)?"الوكيل":"أنت",m.optString("content"),"assistant".equals(role));}
        chatInput=new EditText(this);chatInput.setTextColor(white);chatInput.setHintTextColor(muted);chatInput.setHint("اكتب ما تريد من الوكيل...");chatInput.setMinLines(2);chatInput.setGravity(Gravity.TOP|Gravity.RIGHT);page.addView(chatInput);
        button(page,"إرسال الطلب",()->sendAssistantMessage());
        button(page,"مسح المحادثة",()->new AlertDialog.Builder(this).setTitle("مسح المحادثة").setMessage("هل تريد مسح المحادثة الحالية؟").setNegativeButton("إلغاء",null).setPositiveButton("مسح",(d,w)->{conversation.clear();showAssistant();}).show());
        heading("أمثلة للمهام المحلية");button(page,"عرض التطبيقات المثبتة",this::showApps);button(page,"فحص الملفات",this::showFiles);button(page,"مراجعة الأذونات",this::showPermissions);button(page,"تحليل البطارية",this::showBattery);button(page,"تحليل الشبكة",this::showNetwork);
    }
    private void addChatBubble(String who,String body,boolean assistant){info(who,body);}
    private void sendAssistantMessage(){String text=chatInput.getText().toString().trim();if(text.isEmpty()){toast("اكتب طلبك أولًا.");return;}chatInput.setText("");conversation.add(message("user",text));addChatBubble("أنت",text,false);String local=localAnswer(text);if(local!=null){conversation.add(message("assistant",local));addChatBubble("الوكيل",local,true);log("رد محلي على طلب الوكيل");return;}if(getPreferences(MODE_PRIVATE).getBoolean("notrack_enabled",false)){addChatBubble("الوكيل","أتصل بخدمة KEMO AI – NoTrack…",true);requestNoTrackAnswer();}else if(getPreferences(MODE_PRIVATE).getBoolean("cloud_enabled",false)){addChatBubble("الوكيل","أحلل طلبك عبر الاتصال السحابي…",true);requestCloudAnswer();}else{String answer="لم أجد إجراءً محليًا مطابقًا لهذا الطلب. يمكنك تفعيل الذكاء السحابي من زر الإعدادات وإدخال عنوان الخدمة ومفتاح API الخاص بك. لا تضع المفتاح في المحادثة.";conversation.add(message("assistant",answer));addChatBubble("الوكيل",answer,true);}}
    private JSONObject message(String role,String content){JSONObject o=new JSONObject();try{o.put("role",role);o.put("content",content);}catch(Exception ignored){}return o;}
    private String localAnswer(String q){String x=q.toLowerCase(Locale.ROOT);if(x.contains("تطبيق")||x.contains("البرامج")){return "أستطيع فتح إدارة التطبيقات الآن. ستظهر قائمة التطبيقات ويمكنك مراجعة معلومات كل تطبيق. هل تريد فتح القسم؟";}if(x.contains("بطاري")||x.contains("حرار")){return "يمكنني عرض مستوى البطارية وحرارتها وحالتها من قسم البطارية. افتح قسم البطارية من أمثلة المهام المحلية أسفل المحادثة.";}if(x.contains("ملف")||x.contains("مجلد")){return "يمكنني فحص مجلد تختاره بنفسك عبر منتقي Android، وعرض الأحجام والتكرارات دون حذف أو تعديل أي ملف.";}if(x.contains("اذن")||x.contains("أذن")||x.contains("صلاح")){return "يمكنني عرض الأذونات المعلنة وفتح صفحات Android الرسمية لإدارتها يدويًا.";}if(x.contains("شبك")||x.contains("انترنت")||x.contains("إنترنت")||x.contains("بيانات")){return "يمكنني عرض نوع الاتصال وعدادات نقل البيانات المتاحة منذ إقلاع الهاتف.";}return null;}
    private void showCloudSettings(){base("إعداد الذكاء السحابي");info("الخصوصية","الاتصال اختياري. أدخل عنوان API متوافقًا مع OpenAI واسم النموذج ومفتاحك. يحفظ التطبيق المفتاح مشفرًا باستخدام Android Keystore، ولا يرسله إلا إلى العنوان الذي تحدده.");EditText endpoint=field("عنوان API الكامل",getPreferences(MODE_PRIVATE).getString("cloud_endpoint","https://api.openai.com/v1/chat/completions"));EditText model=field("اسم النموذج",getPreferences(MODE_PRIVATE).getString("cloud_model","gpt-4o-mini"));EditText key=field("مفتاح API (اتركه فارغًا للإبقاء على المفتاح الحالي)","");key.setInputType(129);page.addView(key);button(page,"حفظ وتفعيل الاتصال",()->{String ep=endpoint.getText().toString().trim(),mo=model.getText().toString().trim(),k=key.getText().toString().trim();if(!ep.startsWith("https://")){toast("استخدم عنوان HTTPS آمنًا.");return;}if(mo.isEmpty()){toast("أدخل اسم النموذج.");return;}try{if(!k.isEmpty())saveSecret(k);getPreferences(MODE_PRIVATE).edit().putString("cloud_endpoint",ep).putString("cloud_model",mo).putBoolean("cloud_enabled",true).apply();log("تفعيل إعداد الذكاء السحابي");toast("تم حفظ الإعدادات. اختبر المحادثة الآن.");showAssistant();}catch(Exception e){toast("تعذر حفظ المفتاح بأمان: "+e.getMessage());}});button(page,"إيقاف الاتصال السحابي",()->{getPreferences(MODE_PRIVATE).edit().putBoolean("cloud_enabled",false).apply();log("إيقاف الذكاء السحابي");toast("تم إيقاف الاتصال السحابي.");});info("تنبيه","استخدام النموذج قد يترتب عليه استهلاك بيانات أو رسوم لدى مزود الخدمة. لا تشارك مفاتيحك مع أي شخص.");}

    private void showNoTrackSettings(){
        base("إعداد KEMO AI – NoTrack");
        info("طريقة الاتصال","يستخدم هذا الخيار خدمة notrack.ai مباشرة عبر جلسة ويب وواجهة /api/dispatch، بنفس إعدادات السكربت المرفوع. لا يحتاج مفتاح API في السكربت الحالي. قد تتغير الخدمة أو تتطلب تسجيل الدخول في أي وقت.");
        boolean enabled=getPreferences(MODE_PRIVATE).getBoolean("notrack_enabled",false);
        info("حالة الاتصال",enabled?"KEMO AI – NoTrack مفعّل للمحادثات الجديدة.":"KEMO AI – NoTrack غير مفعّل.");
        button(page,enabled?"إيقاف KEMO AI – NoTrack":"تفعيل KEMO AI – NoTrack",()->{getPreferences(MODE_PRIVATE).edit().putBoolean("notrack_enabled",!enabled).apply();log((!enabled?"تفعيل":"إيقاف")+" KEMO AI – NoTrack");showNoTrackSettings();});
        button(page,"مسح جلسة NoTrack الحالية",()->{getPreferences(MODE_PRIVATE).edit().remove("notrack_chat_id").apply();toast("تم مسح معرّف الجلسة المحلية.");});
        info("الخصوصية والحدود","عند الإرسال، يُرسل نص رسالتك إلى notrack.ai. لا ترسل كلمات مرور أو بيانات حساسة. لا يحتوي السكربت على محرك تنفيذ أو تحكم بالهاتف؛ هو عميل محادثة فقط. لا يتم إرسال ملفات مرفقة في هذه النسخة.");
    }

    private void requestNoTrackAnswer(){
        final String prompt=conversation.get(conversation.size()-1).optString("content","");
        new Thread(()->{
            HttpURLConnection conn=null;
            try{
                CookieManager cookies=CookieManager.getInstance();
                cookies.setAcceptCookie(true);
                URL homeUrl=new URL("https://notrack.ai/");
                HttpURLConnection home=(HttpURLConnection)homeUrl.openConnection();
                home.setRequestMethod("GET");home.setConnectTimeout(20000);home.setReadTimeout(30000);
                home.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/139.0.0.0 Mobile Safari/537.36");
                home.setRequestProperty("Accept-Language","ar-EG,ar;q=0.9,en-US;q=0.8,en;q=0.7");
                int homeCode=home.getResponseCode();
                InputStream homeStream=homeCode>=200&&homeCode<400?home.getInputStream():home.getErrorStream();
                if(homeStream!=null)try(InputStream stream=homeStream){byte[] discard=new byte[2048];while(stream.read(discard)>0){}}
                String cookie=home.getHeaderField("Set-Cookie");
                if(cookie!=null)cookies.setCookie("https://notrack.ai",cookie);
                String storedCookie=cookies.getCookie("https://notrack.ai");
                home.disconnect();
                JSONObject payload=new JSONObject();
                payload.put("user_input",prompt);payload.put("mode","usual");payload.put("model","C");payload.put("persona","normal");payload.put("max_turns",6);
                String savedChatId=getPreferences(MODE_PRIVATE).getString("notrack_chat_id",null);payload.put("chat_id",savedChatId==null?JSONObject.NULL:savedChatId);
                payload.put("attachments",new JSONArray());payload.put("regenerate",false);payload.put("edit",false);payload.put("edit_mid",JSONObject.NULL);payload.put("via","typed");
                conn=(HttpURLConnection)new URL("https://notrack.ai/api/dispatch").openConnection();
                conn.setRequestMethod("POST");conn.setConnectTimeout(20000);conn.setReadTimeout(90000);conn.setDoOutput(true);
                conn.setRequestProperty("User-Agent","Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/139.0.0.0 Mobile Safari/537.36");
                conn.setRequestProperty("Accept","text/event-stream, application/json");conn.setRequestProperty("Accept-Language","ar-EG,ar;q=0.9,en-US;q=0.8,en;q=0.7");
                conn.setRequestProperty("Origin","https://notrack.ai");conn.setRequestProperty("Referer","https://notrack.ai/chat");conn.setRequestProperty("Content-Type","application/json");
                conn.setRequestProperty("X-App-Key","sv_x9k2m7p4q8n3r6t1w5y0z");conn.setRequestProperty("X-App-Sig","0de08ec6cd0526dcc699041ed8e6dfb3");conn.setRequestProperty("X-App-Chk","cebe2159");conn.setRequestProperty("X-Device-ID","3b29c9ef4e872d8a");conn.setRequestProperty("X-Device-Name","Samsung SM-S901B");
                if(storedCookie!=null&&!storedCookie.isEmpty())conn.setRequestProperty("Cookie",storedCookie);
                try(OutputStream os=conn.getOutputStream()){os.write(payload.toString().getBytes("UTF-8"));}
                int code=conn.getResponseCode();InputStream stream=code>=200&&code<300?conn.getInputStream():conn.getErrorStream();
                ByteArrayOutputStream out=new ByteArrayOutputStream();if(stream!=null)try(InputStream in=stream){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
                String raw=new String(out.toByteArray(),"UTF-8");
                if(code==401||code==403)throw new Exception("رفض الموقع الجلسة أو يتطلب تسجيل الدخول (HTTP "+code+").");
                if(code<200||code>=300)throw new Exception("خطأ الخدمة HTTP "+code+": "+raw.substring(0,Math.min(700,raw.length())));
                String answer=null,newChatId=null;boolean sawSse=false;
                for(String line:raw.split("\r?\n")){
                    line=line.trim();if(!line.startsWith("data:"))continue;sawSse=true;String data=line.substring(5).trim();if(data.isEmpty()||"[DONE]".equals(data))continue;
                    try{JSONObject event=new JSONObject(data);String type=event.optString("type");if("chat_meta".equals(type)){String id=event.optString("chat_id","");if(!id.isEmpty())newChatId=id;}else if("message".equals(type)){String content=event.optString("content","");if(!content.trim().isEmpty())answer=content.trim();}}catch(Exception ignored){}
                }
                if(!sawSse){try{JSONObject obj=new JSONObject(raw);newChatId=obj.optString("chat_id",obj.optString("id",null));String[] keys={"answer","response","reply","message","content","text","output"};for(String k:keys){String v=obj.optString(k,"");if(!v.isEmpty()){answer=v;break;}}}catch(Exception ignored){}}
                if(newChatId!=null&&!newChatId.isEmpty())getPreferences(MODE_PRIVATE).edit().putString("notrack_chat_id",newChatId).apply();
                if(answer==null||answer.isEmpty())throw new Exception("لم يصل رد نهائي من NoTrack. قد تكون صيغة الخدمة تغيرت.");
                final String result=answer;runOnUiThread(()->{conversation.add(message("assistant",result));if(chatMessages!=null)addChatBubble("KEMO AI – NoTrack",result,true);log("استلام رد من KEMO AI – NoTrack");});
            }catch(Exception e){String err="تعذر الاتصال بـ NoTrack: "+e.getMessage();runOnUiThread(()->{conversation.add(message("assistant",err));if(chatMessages!=null)addChatBubble("الوكيل",err,true);log("فشل اتصال NoTrack: "+e.getMessage());});}
            finally{if(conn!=null)conn.disconnect();}
        }).start();
    }

    private EditText field(String hint,String value){EditText e=new EditText(this);e.setTextColor(white);e.setHintTextColor(muted);e.setHint(hint);e.setText(value);e.setSingleLine(true);page.addView(e);return e;}
    private SecretKey getSecretKey()throws Exception{java.security.KeyStore ks=java.security.KeyStore.getInstance("AndroidKeyStore");ks.load(null);if(ks.containsAlias("alameeere_cloud_key"))return (SecretKey)ks.getKey("alameeere_cloud_key",null);KeyGenerator kg=KeyGenerator.getInstance("AES","AndroidKeyStore");android.security.keystore.KeyGenParameterSpec spec=new android.security.keystore.KeyGenParameterSpec.Builder("alameeere_cloud_key",android.security.keystore.KeyProperties.PURPOSE_ENCRYPT|android.security.keystore.KeyProperties.PURPOSE_DECRYPT).setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE).build();kg.init(spec);return kg.generateKey();}
    private void saveSecret(String value)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,getSecretKey());byte[] iv=c.getIV(),enc=c.doFinal(value.getBytes("UTF-8"));getPreferences(MODE_PRIVATE).edit().putString("cloud_key_iv",Base64.encodeToString(iv,Base64.NO_WRAP)).putString("cloud_key_enc",Base64.encodeToString(enc,Base64.NO_WRAP)).apply();}
    private String readSecret()throws Exception{String ivs=getPreferences(MODE_PRIVATE).getString("cloud_key_iv",null),es=getPreferences(MODE_PRIVATE).getString("cloud_key_enc",null);if(ivs==null||es==null)return null;Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,getSecretKey(),new GCMParameterSpec(128,Base64.decode(ivs,Base64.NO_WRAP)));return new String(c.doFinal(Base64.decode(es,Base64.NO_WRAP)),"UTF-8");}
    private void requestCloudAnswer(){new Thread(()->{HttpURLConnection conn=null;try{String endpoint=getPreferences(MODE_PRIVATE).getString("cloud_endpoint","");String model=getPreferences(MODE_PRIVATE).getString("cloud_model","gpt-4o-mini");String key=readSecret();if(key==null||key.isEmpty())throw new Exception("لم يتم حفظ مفتاح API. افتح إعدادات الذكاء السحابي.");JSONObject body=new JSONObject();body.put("model",model);JSONArray msgs=new JSONArray();msgs.put(message("system","أنت وكيل مساعد عربي لتطبيق Alameeere Agent Ultimate. أجب بالعربية بوضوح. لا تدّع تنفيذ أي إجراء على الهاتف. قبل أي إجراء حساس اطلب موافقة المستخدم. لا تطلب كلمات مرور أو مفاتيح سرية."));for(JSONObject m:conversation)msgs.put(m);body.put("messages",msgs);conn=(HttpURLConnection)new URL(endpoint).openConnection();conn.setRequestMethod("POST");conn.setConnectTimeout(20000);conn.setReadTimeout(30000);conn.setDoOutput(true);conn.setRequestProperty("Content-Type","application/json; charset=utf-8");conn.setRequestProperty("Authorization","Bearer "+key);try(OutputStream os=conn.getOutputStream()){os.write(body.toString().getBytes("UTF-8"));}int code=conn.getResponseCode();InputStream is=code>=200&&code<300?conn.getInputStream():conn.getErrorStream();ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=is.read(buf))>0)out.write(buf,0,n);JSONObject response=new JSONObject(new String(out.toByteArray(),"UTF-8"));if(code<200||code>=300)throw new Exception("خطأ الخدمة HTTP "+code+": "+response.optString("error",response.toString()));String answer=response.getJSONArray("choices").getJSONObject(0).getJSONObject("message").optString("content","لم يصل رد نصي.");runOnUiThread(()->{conversation.add(message("assistant",answer));if(chatMessages!=null)addChatBubble("الوكيل",answer,true);log("استلام رد من الذكاء السحابي");});}catch(Exception e){String err="تعذر الاتصال بالنموذج: "+e.getMessage();runOnUiThread(()->{conversation.add(message("assistant",err));if(chatMessages!=null)addChatBubble("الوكيل",err,true);});}finally{if(conn!=null)conn.disconnect();}}).start();}

    private void showAudit(){base("سجل الحماية والعمليات");info("سجل الجلسة الحالية",audit.isEmpty()?"لا توجد عمليات مسجلة بعد.":String.join("\n\n",audit));info("سياسة الحماية","• لا حذف تلقائي للتطبيقات أو الملفات.\n• لا تعطيل للتطبيقات.\n• لا تغيير لإعداد حساس من الخلفية.\n• فتح صفحات النظام يتم بعد موافقتك.\n• سجل العمليات محفوظ محليًا داخل التطبيق حتى تمسحه يدويًا.");button(page,"مسح سجل الجلسة",()->new AlertDialog.Builder(this).setTitle("مسح السجل").setMessage("هل تريد مسح سجل هذه الجلسة؟").setNegativeButton("إلغاء",null).setPositiveButton("مسح",(d,w)->{audit.clear();getPreferences(MODE_PRIVATE).edit().remove("audit").apply();showAudit();}).show());}
    private void openSettings(String action,String label){try{Intent i=new Intent(action);if(i.resolveActivity(getPackageManager())==null)throw new Exception("صفحة الإعداد غير متاحة على هذا الجهاز.");new AlertDialog.Builder(this).setTitle("موافقة مطلوبة").setMessage("سيتم فتح إعداد Android: "+label+"\nلن يغيّر التطبيق الإعداد بنفسه. هل تريد المتابعة؟").setNegativeButton("إلغاء",(d,w)->log("إلغاء فتح: "+label)).setPositiveButton("فتح",(d,w)->{log("فتح إعداد النظام: "+label);startActivity(i);}).show();}catch(Exception e){toast(e.getMessage());}}
    private void log(String s){String stamp=new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date());audit.add(0,stamp+" — "+s);if(audit.size()>100)audit.remove(audit.size()-1);getPreferences(MODE_PRIVATE).edit().putString("audit",String.join("\n",audit)).apply();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String formatBytes(long n){if(n<0)return "غير متاح";if(n<1024)return n+" B";double v=n;String[] u={"B","KB","MB","GB","TB"};int i=0;while(v>=1024&&i<u.length-1){v/=1024;i++;}return df.format(v)+" "+u[i];}
}
