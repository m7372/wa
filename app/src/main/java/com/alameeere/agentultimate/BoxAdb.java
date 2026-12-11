package com.alameeere.agentultimate;

import android.content.Context;
import android.util.Base64;
import com.tananaev.adblib.AdbBase64;
import com.tananaev.adblib.AdbConnection;
import com.tananaev.adblib.AdbCrypto;
import com.tananaev.adblib.AdbStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.TimeUnit;

/** اتصال ADB عبر الشبكة بجهاز Android TV / رسيفر أندرويد (مثل DreamMax B9S2). */
public class BoxAdb {
    public interface Progress { void on(long done, long total); }

    private static AdbCrypto crypto;
    private Socket socket;
    private AdbConnection conn;
    public final String host; public final int port;

    public BoxAdb(String host, int port) { this.host = host; this.port = port; }

    private static synchronized AdbCrypto crypto(Context c) throws Exception {
        if (crypto != null) return crypto;
        AdbBase64 b64 = data -> Base64.encodeToString(data, Base64.NO_WRAP);
        File priv = new File(c.getFilesDir(), "adbkey"), pub = new File(c.getFilesDir(), "adbkey.pub");
        if (priv.exists() && pub.exists()) {
            try { crypto = AdbCrypto.loadAdbKeyPair(b64, priv, pub); return crypto; } catch (Exception ignored) {}
        }
        crypto = AdbCrypto.generateAdbKeyPair(b64);
        crypto.saveAdbKeyPair(priv, pub);
        return crypto;
    }

    /** يتصل وينتظر موافقة المستخدم على شاشة الرسيفر حتى waitSec ثانية. */
    public void connect(Context c, int waitSec) throws Exception {
        AdbCrypto cr = crypto(c);
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 5000);
        socket.setTcpNoDelay(true);
        conn = AdbConnection.create(socket, cr);
        boolean ok;
        try { ok = conn.connect(waitSec, TimeUnit.SECONDS, false); }
        catch (Exception e) { close(); throw e; }
        if (!ok) { close(); throw new IOException("لم تتم الموافقة على الاتصال من شاشة الرسيفر خلال المهلة."); }
    }

    public boolean isConnected() { return conn != null && socket != null && socket.isConnected() && !socket.isClosed(); }

    public void close() {
        try { if (conn != null) conn.close(); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        conn = null; socket = null;
    }

    private byte[] readAll(AdbStream s, int limit) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try { while (true) { byte[] d = s.read(); if (d != null) out.write(d); if (out.size() > limit) break; } }
        catch (Exception ignored) {}
        try { s.close(); } catch (Exception ignored) {}
        return out.toByteArray();
    }

    public synchronized String shell(String cmd) throws Exception {
        if (conn == null) throw new IOException("غير متصل بالرسيفر.");
        AdbStream s = conn.open("shell:" + cmd);
        return new String(readAll(s, 2 * 1024 * 1024), "UTF-8").replace("\r\n", "\n").trim();
    }

    /** أمر يُرجع بيانات ثنائية (مثل لقطة الشاشة) دون تحويل الأسطر. */
    public synchronized byte[] exec(String cmd) throws Exception {
        if (conn == null) throw new IOException("غير متصل بالرسيفر.");
        AdbStream s = conn.open("exec:" + cmd);
        return readAll(s, 20 * 1024 * 1024);
    }

    private static byte[] syncHeader(String id, int len) {
        ByteBuffer b = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        b.put(id.getBytes()); b.putInt(len); return b.array();
    }

    /** نقل ملف إلى الرسيفر عبر بروتوكول sync الخاص بـ ADB. */
    public synchronized void push(InputStream in, long total, String remotePath, Progress p) throws Exception {
        if (conn == null) throw new IOException("غير متصل بالرسيفر.");
        AdbStream s = conn.open("sync:");
        try {
            byte[] spec = (remotePath + ",33188").getBytes("UTF-8");
            ByteArrayOutputStream first = new ByteArrayOutputStream();
            first.write(syncHeader("SEND", spec.length)); first.write(spec);
            s.write(first.toByteArray());
            int chunk = 4096 - 8;
            byte[] buf = new byte[chunk]; long done = 0; int n;
            while ((n = readFully(in, buf)) > 0) {
                byte[] pkt = new byte[8 + n];
                System.arraycopy(syncHeader("DATA", n), 0, pkt, 0, 8);
                System.arraycopy(buf, 0, pkt, 8, n);
                s.write(pkt);
                done += n; if (p != null) p.on(done, total);
            }
            s.write(syncHeader("DONE", (int) (System.currentTimeMillis() / 1000)));
            byte[] resp = s.read();
            String id = resp != null && resp.length >= 4 ? new String(resp, 0, 4) : "";
            if (!"OKAY".equals(id)) {
                String msg = resp != null && resp.length > 8 ? new String(resp, 8, resp.length - 8, "UTF-8") : "رفض الرسيفر الملف";
                throw new IOException(msg);
            }
            try { s.write(syncHeader("QUIT", 0)); } catch (Exception ignored) {}
        } finally { try { s.close(); } catch (Exception ignored) {} }
    }

    private static int readFully(InputStream in, byte[] b) throws IOException {
        int off = 0;
        while (off < b.length) { int r = in.read(b, off, b.length - off); if (r < 0) break; off += r; }
        return off;
    }

    /** فحص سريع: هل المنفذ مفتوح؟ */
    public static boolean portOpen(String host, int port, int timeoutMs) {
        try (Socket s = new Socket()) { s.connect(new InetSocketAddress(host, port), timeoutMs); return true; }
        catch (Exception e) { return false; }
    }

    // ======================= ADB عبر كابل USB (OTG) =======================
    /** واجهة ADB في جهاز USB (class 255 / subclass 66 / protocol 1). */
    public static android.hardware.usb.UsbInterface findAdbInterface(android.hardware.usb.UsbDevice d) {
        for (int i = 0; i < d.getInterfaceCount(); i++) {
            android.hardware.usb.UsbInterface f = d.getInterface(i);
            if (f.getInterfaceClass() == 255 && f.getInterfaceSubclass() == 66 && f.getInterfaceProtocol() == 1) return f;
        }
        return null;
    }

    /** يتصل بالرسيفر عبر الكابل ويشغّل ADB على الشبكة (مثل الأمر adb tcpip 5555). */
    public static String usbTcpip(Context c, android.hardware.usb.UsbManager um, android.hardware.usb.UsbDevice d, int port, int waitSec) throws Exception {
        android.hardware.usb.UsbInterface intf = findAdbInterface(d);
        if (intf == null) throw new IOException("الجهاز الموصول لا يعرض واجهة ADB. فعّل «تصحيح أخطاء USB» في الرسيفر أو جرّب منفذ USB الآخر.");
        android.hardware.usb.UsbEndpoint in = null, out = null;
        for (int i = 0; i < intf.getEndpointCount(); i++) {
            android.hardware.usb.UsbEndpoint e = intf.getEndpoint(i);
            if (e.getType() != android.hardware.usb.UsbConstants.USB_ENDPOINT_XFER_BULK) continue;
            if (e.getDirection() == android.hardware.usb.UsbConstants.USB_DIR_IN) in = e; else out = e;
        }
        if (in == null || out == null) throw new IOException("تعذر العثور على قنوات USB الخاصة بـ ADB.");
        android.hardware.usb.UsbDeviceConnection uc = um.openDevice(d);
        if (uc == null) throw new IOException("تعذر فتح جهاز USB. تأكد من الموافقة على إذن USB.");
        if (!uc.claimInterface(intf, true)) { uc.close(); throw new IOException("تعذر حجز واجهة USB. أغلق أي تطبيق آخر يستخدم الكابل وأعد المحاولة."); }
        UsbSocket s = new UsbSocket(uc, intf, in, out);
        AdbConnection ac = null;
        try {
            ac = AdbConnection.create(s, crypto(c));
            if (!ac.connect(waitSec, TimeUnit.SECONDS, false))
                throw new IOException("لم تتم الموافقة من شاشة التلفزيون خلال المهلة. اختر «السماح دائمًا» ثم موافق.");
            AdbStream st = ac.open("tcpip:" + port);
            byte[] r = null;
            try { r = st.read(); } catch (Exception ignored) {}
            String res = r == null ? "" : new String(r, "UTF-8").trim();
            return res.isEmpty() ? "restarting in TCP mode port: " + port : res;
        } finally {
            try { if (ac != null) ac.close(); } catch (Exception ignored) {}
            try { s.close(); } catch (Exception ignored) {}
        }
    }

    /** مقبس وهمي ينقل رسائل ADB عبر USB، ويرسل الرأس (24 بايت) والبيانات كل منهما في دفعة مستقلة كما يتوقع adbd. */
    static class UsbSocket extends Socket {
        private final android.hardware.usb.UsbDeviceConnection uc;
        private final android.hardware.usb.UsbInterface intf;
        private final android.hardware.usb.UsbEndpoint epIn, epOut;
        private volatile boolean closed;

        UsbSocket(android.hardware.usb.UsbDeviceConnection uc, android.hardware.usb.UsbInterface intf,
                  android.hardware.usb.UsbEndpoint in, android.hardware.usb.UsbEndpoint out) {
            super(); this.uc = uc; this.intf = intf; this.epIn = in; this.epOut = out;
        }

        private final InputStream is = new InputStream() {
            private final byte[] buf = new byte[16384]; private int pos, len;
            @Override public int read() throws IOException { byte[] b = new byte[1]; int n = read(b, 0, 1); return n < 0 ? -1 : (b[0] & 0xff); }
            @Override public int read(byte[] b, int off, int l) throws IOException {
                if (l == 0) return 0;
                while (pos >= len) {
                    if (closed) throw new IOException("USB closed");
                    int n = uc.bulkTransfer(epIn, buf, buf.length, 0);
                    if (n < 0) throw new IOException("انقطع اتصال USB");
                    pos = 0; len = n;
                }
                int c = Math.min(l, len - pos); System.arraycopy(buf, pos, b, off, c); pos += c; return c;
            }
        };

        private final java.io.OutputStream os = new java.io.OutputStream() {
            private final ByteArrayOutputStream pend = new ByteArrayOutputStream();
            @Override public void write(int b) throws IOException { write(new byte[]{(byte) b}, 0, 1); }
            @Override public synchronized void write(byte[] b, int off, int l) throws IOException {
                pend.write(b, off, l);
                byte[] a = pend.toByteArray(); int p = 0;
                while (a.length - p >= 24) {
                    int dl = (a[p + 12] & 0xff) | ((a[p + 13] & 0xff) << 8) | ((a[p + 14] & 0xff) << 16) | ((a[p + 15] & 0xff) << 24);
                    if (dl < 0 || a.length - p < 24 + dl) break;
                    send(a, p, 24); if (dl > 0) send(a, p + 24, dl);
                    p += 24 + dl;
                }
                pend.reset(); if (p < a.length) pend.write(a, p, a.length - p);
            }
            private void send(byte[] a, int off, int l) throws IOException {
                while (l > 0) {
                    if (closed) throw new IOException("USB closed");
                    int n = uc.bulkTransfer(epOut, a, off, Math.min(l, 16384), 5000);
                    if (n < 0) throw new IOException("تعذر الإرسال عبر USB");
                    off += n; l -= n;
                }
            }
        };

        @Override public InputStream getInputStream() { return is; }
        @Override public java.io.OutputStream getOutputStream() { return os; }
        @Override public boolean isConnected() { return !closed; }
        @Override public boolean isClosed() { return closed; }
        @Override public synchronized void close() {
            if (closed) return; closed = true;
            try { uc.releaseInterface(intf); } catch (Exception ignored) {}
            try { uc.close(); } catch (Exception ignored) {}
        }
    }
}
