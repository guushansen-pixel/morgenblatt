package __PACKAGE__;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Native Bruecke "MbAndroid" (Morgenblatt 1.0).
 *
 * fetchUrl(url, id): laedt genau einen RSS/Atom-Feed (nur https, hoechstens
 *   5 MB, Weiterleitungen nur auf https) auf einem eigenen Thread. Meldung per
 *   window.mbFetched(id, status), den Text holt die Web-App mit takeFetched(id).
 *   Der WebView selbst darf wegen CORS fremde Feeds nicht lesen, deshalb nativ.
 *   Das ist der einzige Netzzugriff der App: nur an die Feed-Adressen, die in
 *   der App stehen, nie an einen eigenen Server.
 *   Zeichensatz: Content-Type-Header, sonst encoding im XML-Prolog, sonst UTF-8.
 * shareText(t): Android-Teilen-Menue (z. B. an Fundus oder den Claude-Chat).
 * copyText(t): Zwischenablage (im WebView sonst gesperrt).
 */
public class MbBridge {
    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final Pattern CS_HEADER = Pattern.compile("charset=\\s*\"?([\\w.:-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern CS_XML = Pattern.compile("<\\?xml[^>]*encoding=[\"']([\\w.:-]+)[\"']", Pattern.CASE_INSENSITIVE);

    private final Activity activity;
    private final WebView webView;
    private final HashMap<Integer, String> fetched = new HashMap<>();

    MbBridge(Activity a, WebView w) { activity = a; webView = w; }

    @JavascriptInterface
    public void fetchUrl(final String url, final int id) {
        new Thread(() -> {
            int status = 0;
            try {
                String u = url;
                HttpURLConnection c = null;
                for (int hop = 0; hop < 6; hop++) {
                    if (u == null || !u.startsWith("https://")) throw new IOException("nur https");
                    c = (HttpURLConnection) new URL(u).openConnection();
                    c.setConnectTimeout(12000);
                    c.setReadTimeout(15000);
                    c.setInstanceFollowRedirects(false);
                    c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android " + Build.VERSION.RELEASE + ") AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36 Morgenblatt/1.0");
                    c.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml;q=0.9, text/xml;q=0.9, */*;q=0.5");
                    c.setRequestProperty("Accept-Language", "de-DE,de;q=0.9,en;q=0.7");
                    status = c.getResponseCode();
                    if (status >= 300 && status < 400 && c.getHeaderField("Location") != null) {
                        u = new URL(new URL(u), c.getHeaderField("Location")).toString();
                        c.disconnect();
                        continue;
                    }
                    break;
                }
                if (status == 200) {
                    byte[] data;
                    try (InputStream in = c.getInputStream()) {
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        byte[] buf = new byte[16384];
                        int n, total = 0;
                        while ((n = in.read(buf)) > 0) {
                            total += n;
                            if (total > MAX_BYTES) throw new IOException("zu gross");
                            out.write(buf, 0, n);
                        }
                        data = out.toByteArray();
                    }
                    String text = new String(data, charsetFor(c.getContentType(), data));
                    if (text.length() > 0 && text.charAt(0) == '\uFEFF') text = text.substring(1);
                    synchronized (fetched) { fetched.put(id, text); }
                }
                c.disconnect();
            } catch (Exception e) {
                if (status == 200) status = 0;
                if (status == 0) status = -1;
            }
            final int st = status;
            js("window.mbFetched && window.mbFetched(" + id + "," + st + ")");
        }, "MbFetch").start();
    }

    @JavascriptInterface
    public String takeFetched(int id) {
        synchronized (fetched) { String t = fetched.remove(id); return t == null ? "" : t; }
    }

    @JavascriptInterface
    public void shareText(final String text) {
        activity.runOnUiThread(() -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
            activity.startActivity(Intent.createChooser(i, "Teilen"));
        });
    }

    @JavascriptInterface
    public void copyText(final String text) {
        activity.runOnUiThread(() -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Morgenblatt", text == null ? "" : text));
        });
    }

    /** Seit 1.1: dunkle Statusleisten-Symbole auf dem hellen Papier, helle im Nachtmodus. */
    @JavascriptInterface
    public void setLightBars(final boolean light) {
        activity.runOnUiThread(() -> {
            android.view.Window w = activity.getWindow();
            if (Build.VERSION.SDK_INT >= 30) {
                android.view.WindowInsetsController c = w.getInsetsController();
                if (c == null) return;
                int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                c.setSystemBarsAppearance(light ? mask : 0, mask);
            } else {
                android.view.View d = w.getDecorView();
                int f = d.getSystemUiVisibility();
                f = light ? (f | android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR) : (f & ~android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                d.setSystemUiVisibility(f);
            }
        });
    }

    private static Charset charsetFor(String contentType, byte[] data) {
        String name = null;
        if (contentType != null) { Matcher m = CS_HEADER.matcher(contentType); if (m.find()) name = m.group(1); }
        if (name == null) {
            String head = new String(data, 0, Math.min(200, data.length), Charset.forName("ISO-8859-1"));
            Matcher m = CS_XML.matcher(head);
            if (m.find()) name = m.group(1);
        }
        try { if (name != null) return Charset.forName(name); } catch (Exception ignored) { }
        return Charset.forName("UTF-8");
    }

    private void js(final String code) {
        webView.post(() -> webView.evaluateJavascript(code, null));
    }
}
