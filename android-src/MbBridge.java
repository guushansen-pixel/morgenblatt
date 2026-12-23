package __PACKAGE__;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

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
 * Native Bruecke "MbAndroid" (Morgenblatt).
 *
 * fetchUrl(url, id): laedt genau eine Adresse (nur https, hoechstens 5 MB,
 *   Weiterleitungen nur auf https) auf einem eigenen Thread. Meldung per
 *   window.mbFetched(id, status), den Text holt die Web-App mit takeFetched(id).
 *   Der WebView darf fremde Feeds wegen CORS nicht lesen, deshalb nativ.
 *   Das ist der einzige Netzzugriff der App: an die Feed-Adressen, die in der
 *   App stehen, und (seit 2.0, nur auf Tipp) an den Artikel fuer die Kurzfassung.
 *   Zeichensatz: Content-Type-Header, sonst encoding im XML-Prolog, sonst UTF-8.
 * shareText(t) / shareToFundus(t): Teilen-Menue bzw. direkt an Fundus (seit 2.0).
 * copyText(t): Zwischenablage.
 * setLightBars(light): Statusleisten-Symbole passend zum Papier (seit 1.1).
 * setMorning(on, h, m, urlsJson) / prefetched(url) / clearPrefetch():
 *   Morgenausgabe (seit 2.0, siehe MbMorning.java).
 * aiStatus() / aiDownload() / aiPrompt(id, text): Gemini Nano auf dem Geraet
 *   (seit 2.0, siehe MbAi.java).
 * speakStatus() / speak(json, from) / speakStop(): Vorlesen ueber die
 *   Android-Sprachausgabe (seit 2.8, siehe MbSpeak.java).
 * setWatch(on, specsJson, urlsJson) / watchHits() / watchClear(): Waechter
 *   tagsueber (seit 2.8, siehe MbWatch.java).
 * setEvening(on, h, m, specsJson, knownJson, urlsJson, radarJson): Feierabend-Ausgabe
 *   und Termin-Radar am Vortag (seit 2.11, siehe MbEvening.java).
 */
public class MbBridge {
    static final int MAX_BYTES = 5 * 1024 * 1024;
    private static final Pattern CS_HEADER = Pattern.compile("charset=\\s*\"?([\\w.:-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern CS_XML = Pattern.compile("<\\?xml[^>]*encoding=[\"']([\\w.:-]+)[\"']", Pattern.CASE_INSENSITIVE);
    private static final String FUNDUS = "com.daniel.fundus";

    private final Activity activity;
    private final WebView webView;
    private final HashMap<Integer, String> fetched = new HashMap<>();
    private final MbAi ai;
    private final MbSpeak speaker;

    MbBridge(Activity a, WebView w) {
        activity = a; webView = w;
        ai = new MbAi(a, w);
        speaker = new MbSpeak(a, w);
        // Alarme gehen bei App-Updates verloren: bei jedem Start neu planen.
        MbMorning.reschedule(a);
        MbWatch.reschedule(a);
        MbEvening.reschedule(a);
    }

    // ---- Abruf ------------------------------------------------------------

    /** Laedt eine https-Adresse und liefert den Text (Zeichensatz dekodiert). Wirft bei Fehler/Status != 200. */
    static String download(String url, int connectMs, int readMs) throws IOException {
        String u = url;
        HttpURLConnection c = null;
        int status = 0;
        for (int hop = 0; hop < 6; hop++) {
            if (u == null || !u.startsWith("https://")) throw new IOException("nur https");
            c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(connectMs);
            c.setReadTimeout(readMs);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android " + Build.VERSION.RELEASE + ") AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36 Morgenblatt/2.0");
            c.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml;q=0.9, text/xml;q=0.9, text/html;q=0.8, */*;q=0.5");
            c.setRequestProperty("Accept-Language", "de-DE,de;q=0.9,en;q=0.7");
            status = c.getResponseCode();
            if (status >= 300 && status < 400 && c.getHeaderField("Location") != null) {
                u = new URL(new URL(u), c.getHeaderField("Location")).toString();
                c.disconnect();
                continue;
            }
            break;
        }
        try {
            if (status != 200) throw new HttpStatus(status);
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
            return text;
        } finally {
            c.disconnect();
        }
    }

    static class HttpStatus extends IOException {
        final int status;
        HttpStatus(int s) { super("HTTP " + s); status = s; }
    }

    @JavascriptInterface
    public void fetchUrl(final String url, final int id) {
        new Thread(() -> {
            int status;
            try {
                String text = download(url, 12000, 15000);
                synchronized (fetched) { fetched.put(id, text); }
                status = 200;
            } catch (HttpStatus e) {
                status = e.status;
            } catch (Exception e) {
                status = -1;
            }
            js("window.mbFetched && window.mbFetched(" + id + "," + status + ")");
        }, "MbFetch").start();
    }

    @JavascriptInterface
    public String takeFetched(int id) {
        synchronized (fetched) { String t = fetched.remove(id); return t == null ? "" : t; }
    }

    // ---- Teilen, Fundus, Zwischenablage -------------------------------------

    @JavascriptInterface
    public void shareText(final String text) {
        activity.runOnUiThread(() -> chooser(text));
    }

    /** Direkt an Fundus (dessen Teilen-Ziel); ist Fundus nicht installiert, das normale Teilen-Menue. */
    @JavascriptInterface
    public void shareToFundus(final String text) {
        activity.runOnUiThread(() -> {
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("text/plain");
            i.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
            i.setPackage(FUNDUS);
            try {
                activity.startActivity(i);
            } catch (ActivityNotFoundException e) {
                chooser(text);
            }
        });
    }

    private void chooser(String text) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, text == null ? "" : text);
        activity.startActivity(Intent.createChooser(i, "Teilen"));
    }

    @JavascriptInterface
    public void copyText(final String text) {
        activity.runOnUiThread(() -> {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Morgenblatt", text == null ? "" : text));
        });
    }

    // ---- Statusleiste -------------------------------------------------------

    /** Seit 1.1: dunkle Statusleisten-Symbole auf dem hellen Papier, helle im Nachtmodus. */
    @SuppressWarnings("deprecation")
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

    // ---- Morgenausgabe (MbMorning) -----------------------------------------

    /** Ein/aus, Uhrzeit und die Feed-Adressen (JSON-Array, wichtigste zuerst) fuer den Vorab-Abruf. */
    @JavascriptInterface
    public void setMorning(final boolean on, final int hour, final int minute, final String urlsJson) {
        activity.runOnUiThread(() -> {
            String urls = "[]";
            try { urls = new JSONArray(urlsJson == null ? "[]" : urlsJson).toString(); } catch (Exception ignored) { }
            MbMorning.configure(activity, on, hour, minute, urls);
        });
    }

    /** Benachrichtigungen erlauben lassen (Android 13+), nur auf ausdruecklichen Wunsch der Web-App. */
    @JavascriptInterface
    public boolean askNotify() {
        if (Build.VERSION.SDK_INT < 33) return true;
        if (activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return true;
        activity.runOnUiThread(() -> activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2701));
        return false;
    }

    /** Vorab geholter Feed (hoechstens maxAgeMin alt) oder "". */
    @JavascriptInterface
    public String prefetched(String url, int maxAgeMin) { return MbMorning.read(activity, url, maxAgeMin); }

    @JavascriptInterface
    public void clearPrefetch() { MbMorning.clear(activity); }

    /** Wann zuletzt vorab geholt wurde (ms) und wie viele Feeds, als "zeit,anzahl". */
    @JavascriptInterface
    public String prefetchInfo() { return MbMorning.info(activity); }

    // ---- Umzug auf die appassets-Adresse (seit 2.5, MbMigrate.java) ---------
    @JavascriptInterface
    public void migrateSave(String json) { MbMigrate.save(activity, json); }

    @JavascriptInterface
    public String migrateTake() { return MbMigrate.take(activity); }

    @JavascriptInterface
    public void migrateDone() { MbMigrate.clear(activity); }

    // ---- Fundus (seit 2.5): Inhaltsliste lesen, Karte oeffnen -----------------
    /** Titel + Vektoren der Fundus-Karten (FundusIndex, Signatur-geprueft); Antwort per window.mbFundus(json). */
    @JavascriptInterface
    public void fundusIndex() {
        new Thread(() -> {
            String json = "";
            try (android.database.Cursor c = activity.getContentResolver().query(android.net.Uri.parse("content://com.daniel.fundus.index/cards"), null, null, null, null)) {
                if (c != null && c.moveToFirst()) json = c.getString(0);
            } catch (Exception e) { json = ""; }
            js("window.mbFundus && window.mbFundus(" + JSONObject.quote(json) + ")");
        }).start();
    }

    /** Seit 2.6: Meldungsliste fuer Fundus ablegen (MbNews, nur Daniels Apps). */
    @JavascriptInterface
    public void publishNews(final String json) { new Thread(() -> MbNews.write(activity, json)).start(); }

    @JavascriptInterface
    public void openFundus(final String cardId) {
        activity.runOnUiThread(() -> {
            try {
                Intent i = new Intent("com.daniel.fundus.OPEN_CARD");
                i.setClassName("com.daniel.fundus", "com.daniel.fundus.MainActivity");
                i.putExtra("card_id", cardId);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(i);
            } catch (Exception e) {
                android.widget.Toast.makeText(activity, "Fundus nicht gefunden", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ---- Tagesform aus HealthLog (seit 2.4) -----------------------------------
    /** Holt ueber HealthLogs Briefkasten (Signatur-geprueft) die Oura-Werte; Antwort per window.mbOura(json). */
    @JavascriptInterface
    public void ouraMorning() {
        new Thread(() -> {
            String json = "{\"error\":\"healthlog\"}";
            try (android.database.Cursor c = activity.getContentResolver().query(android.net.Uri.parse("content://com.daniel.healthlog.inbox/oura"), null, null, null, null)) {
                if (c != null && c.moveToFirst()) json = c.getString(0);
            } catch (Exception e) { json = "{\"error\":\"healthlog\"}"; }
            json = markLoose(json);
            js("window.mbOura && window.mbOura(" + JSONObject.quote(json) + ")");
        }).start();
    }

    /**
     * Seit 2.11.3: „Ring sass locker“ (HealthLog 2.18, Feld schlaf_unvollstaendig) aus HealthLogs Verlauf
     * (.../history, Zeilen date/json mit "row") an die Oura-Tage haengen. Fehlt der Verlauf, bleibt alles wie es war.
     */
    private String markLoose(String json) {
        try {
            JSONObject o = new JSONObject(json), days = o.optJSONObject("days");
            if (days == null || days.length() == 0) return json;
            String since = null;
            for (java.util.Iterator<String> it = days.keys(); it.hasNext(); ) { String k = it.next(); if (since == null || k.compareTo(since) < 0) since = k; }
            try (android.database.Cursor c = activity.getContentResolver().query(android.net.Uri.parse("content://com.daniel.healthlog.inbox/history"), null, null, new String[] { since }, null)) {
                while (c != null && c.moveToNext()) {
                    JSONObject d = days.optJSONObject(c.getString(0));
                    if (d == null) continue;
                    JSONObject row = new JSONObject(c.getString(1)).optJSONObject("row");
                    if (row != null && row.optBoolean("schlaf_unvollstaendig", false)) d.put("schlaf_unvollstaendig", true);
                }
            }
            return o.toString();
        } catch (Exception e) { return json; }
    }

    // ---- Gemini Nano (MbAi) -------------------------------------------------

    @JavascriptInterface
    public String aiStatus() { return ai.status(); }

    @JavascriptInterface
    public void aiDownload() { ai.download(); }

    @JavascriptInterface
    public void aiPrompt(int id, String text) { ai.prompt(id, text); }

    // ---- Vorlesen (MbSpeak, seit 2.8) ----------------------------------------

    @JavascriptInterface
    public String speakStatus() { return speaker.status(); }

    @JavascriptInterface
    public void speak(String json, int from) { speaker.speak(json, from); }

    @JavascriptInterface
    public void speakStop() { speaker.stop(); }

    // ---- Waechter tagsueber (MbWatch, seit 2.8) -------------------------------

    /** Regeln (JSON wie watchSpecs in index.html) und Feed-Adressen; on=false plant nichts. */
    @JavascriptInterface
    public void setWatch(final boolean on, final String specsJson, final String urlsJson) {
        String specs = "[]", urls = "[]";
        try { specs = new JSONArray(specsJson == null ? "[]" : specsJson).toString(); } catch (Exception ignored) { }
        try { urls = new JSONArray(urlsJson == null ? "[]" : urlsJson).toString(); } catch (Exception ignored) { }
        MbWatch.configure(activity, on, specs, urls);
    }

    /** Treffer seit der letzten Ausgabe als JSON [{t, l, w, at}]. */
    @JavascriptInterface
    public String watchHits() { return MbWatch.hits(activity); }

    @JavascriptInterface
    public void watchClear() { MbWatch.clearHits(activity); }

    // ---- Feierabend-Ausgabe und Termin-Radar (MbEvening, seit 2.11) ----------

    /** Uhrzeit, Regeln (wie watchSpecs), schon bekannte Titel, Feed-Adressen, Termine [{d, t}]; on=false plant nichts. */
    @JavascriptInterface
    public void setEvening(final boolean on, final int hour, final int minute, final String specsJson, final String knownJson, final String urlsJson, final String radarJson) {
        String specs = "[]", known = "[]", urls = "[]", radar = "[]";
        try { specs = new JSONArray(specsJson == null ? "[]" : specsJson).toString(); } catch (Exception ignored) { }
        try { known = new JSONArray(knownJson == null ? "[]" : knownJson).toString(); } catch (Exception ignored) { }
        try { urls = new JSONArray(urlsJson == null ? "[]" : urlsJson).toString(); } catch (Exception ignored) { }
        try { radar = new JSONArray(radarJson == null ? "[]" : radarJson).toString(); } catch (Exception ignored) { }
        MbEvening.configure(activity, on, hour, minute, specs, known, urls, radar);
    }

    // ---- intern -------------------------------------------------------------

    static Charset charsetFor(String contentType, byte[] data) {
        String name = null;
        if (contentType != null) { Matcher m = CS_HEADER.matcher(contentType); if (m.find()) name = m.group(1); }
        if (name == null) {
            String head = new String(data, 0, Math.min(2048, data.length), Charset.forName("ISO-8859-1"));
            Matcher m = CS_XML.matcher(head);
            if (m.find()) name = m.group(1);
            else {
                Matcher h = Pattern.compile("<meta[^>]+charset=[\"']?([\\w.:-]+)", Pattern.CASE_INSENSITIVE).matcher(head);
                if (h.find()) name = h.group(1);
            }
        }
        try { if (name != null) return Charset.forName(name); } catch (Exception ignored) { }
        return Charset.forName("UTF-8");
    }

    private void js(final String code) {
        webView.post(() -> webView.evaluateJavascript(code, null));
    }
}
