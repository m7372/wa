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
}
