package __PACKAGE__;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONArray;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Morgenausgabe (Morgenblatt 2.0): einmal am Tag zur eingestellten Zeit
 * (Standard 7:00) holt die App die Feeds im Hintergrund vorab und meldet
 * "Dein Morgenblatt ist da" mit den ersten Schlagzeilen. Beim Oeffnen baut
 * die Web-App die Ausgabe aus diesen Dateien (prefetched), ohne zu warten.
 *
 * Muster wie Breathe Well (ReminderScheduler/-Receiver/BootReceiver), hier in
 * einer Klasse: Einmal-Alarm pro Tag mit setAndAllowWhileIdle (keine
 * Exakt-Alarm-Berechtigung, ein paar Minuten Drift sind egal), nach dem
 * Neustart und bei jedem App-Start neu geplant. Der Abruf laeuft per goAsync
 * im Empfaenger, 6 Feeds parallel, insgesamt hoechstens ~45 s; was bis dahin
 * nicht da ist, holt die App beim Oeffnen selbst.
 *
 * Einstellungen liegen in eigenen SharedPreferences (der Empfaenger kann
 * localStorage nicht lesen): an/aus, Uhrzeit, Feed-Adressen (wichtigste zuerst).
 * Vorab geholte Feeds liegen in cacheDir/prefetch und werden nach Gebrauch
 * geloescht. Es geht nichts an einen eigenen Server.
 */
public class MbMorning extends BroadcastReceiver {
    static final String PREFS = "morning_prefs";
    static final String ACTION = "com.daniel.morgenblatt.MORNING";
    private static final String CHANNEL = "morgenausgabe";
    private static final Pattern ITEM_TITLE = Pattern.compile("<(item|entry)[\\s>][\\s\\S]*?<title[^>]*>([\\s\\S]*?)</title>", Pattern.CASE_INSENSITIVE);

    // ---- Planung ------------------------------------------------------------

    static void configure(Context c, boolean on, int hour, int minute, String urlsJson) {
        prefs(c).edit().putBoolean("on", on).putInt("h", hour).putInt("m", minute).putString("urls", urlsJson).apply();
        if (on) schedule(c, hour, minute); else cancel(c);
    }

    static void reschedule(Context c) {
        SharedPreferences p = prefs(c);
        if (p.getBoolean("on", false)) schedule(c, p.getInt("h", 7), p.getInt("m", 0));
    }

    private static void schedule(Context c, int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pending(c));
    }

    private static void cancel(Context c) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pending(c));
    }

    private static PendingIntent pending(Context c) {
        Intent i = new Intent(c, MbMorning.class).setAction(ACTION);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }

    // ---- Empfaenger ---------------------------------------------------------

    @Override
    public void onReceive(final Context context, Intent intent) {
        final Context c = context.getApplicationContext();
        String a = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) { reschedule(c); return; }
        if (!ACTION.equals(a)) return;
        SharedPreferences p = prefs(c);
        if (!p.getBoolean("on", false)) return;
        schedule(c, p.getInt("h", 7), p.getInt("m", 0));   // gleich den naechsten Tag planen
        final PendingResult result = goAsync();
        new Thread(() -> {
            try { prefetchAndNotify(c); } catch (Throwable ignored) { }
            result.finish();
        }, "MbMorning").start();
    }

    private static void prefetchAndNotify(final Context c) throws Exception {
        JSONArray arr = new JSONArray(prefs(c).getString("urls", "[]"));
        final List<String> urls = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) urls.add(arr.getString(i));
        final File dir = dir(c);
        clear(c);
        final String[] texts = new String[urls.size()];
        ExecutorService ex = Executors.newFixedThreadPool(6);
        for (int i = 0; i < urls.size(); i++) {
            final int k = i;
            ex.execute(() -> {
                try {
                    String t = MbBridge.download(urls.get(k), 8000, 10000);
                    texts[k] = t;
                    try (FileOutputStream out = new FileOutputStream(new File(dir, key(urls.get(k))))) {
                        out.write(t.getBytes(StandardCharsets.UTF_8));
                    }
                } catch (Exception ignored) { }
            });
        }
        ex.shutdown();
        ex.awaitTermination(45, TimeUnit.SECONDS);
        int n = 0;
        List<String> heads = new ArrayList<>();
        for (int i = 0; i < texts.length; i++) {
            if (texts[i] == null) continue;
            n++;
            if (heads.size() < 4) { String h = firstTitle(texts[i]); if (h != null && !heads.contains(h)) heads.add(h); }
        }
        prefs(c).edit().putLong("at", System.currentTimeMillis()).putInt("n", n).apply();
        notify(c, n, urls.size(), heads);
    }

    @SuppressWarnings("deprecation")
    private static void notify(Context c, int n, int total, List<String> heads) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Morgenausgabe", NotificationManager.IMPORTANCE_DEFAULT));
        Intent open = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        StringBuilder big = new StringBuilder();
        for (String h : heads) big.append("• ").append(h).append('\n');
        String text = n > 0 ? (heads.isEmpty() ? n + " Quellen bereit" : heads.get(0)) : "Zum Lesen bitte öffnen (Netz war nicht erreichbar)";
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        b.setContentTitle("Dein Morgenblatt ist da")
                .setContentText(text)
                .setSmallIcon(c.getApplicationInfo().icon)
                .setContentIntent(pi)
                .setAutoCancel(true);
        if (big.length() > 0) b.setStyle(new Notification.BigTextStyle().bigText(big.toString().trim() + "\n" + n + " von " + total + " Quellen bereit"));
        nm.notify(7, b.build());
    }

    // ---- Vorab-Dateien ------------------------------------------------------

    static String read(Context c, String url, int maxAgeMin) {
        try {
            File f = new File(dir(c), key(url));
            if (!f.exists() || System.currentTimeMillis() - f.lastModified() > maxAgeMin * 60000L) return "";
            byte[] b = new byte[(int) f.length()];
            try (FileInputStream in = new FileInputStream(f)) {
                int off = 0, r;
                while (off < b.length && (r = in.read(b, off, b.length - off)) > 0) off += r;
            }
            return new String(b, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "";
        }
    }

    static void clear(Context c) {
        File[] fs = dir(c).listFiles();
        if (fs != null) for (File f : fs) f.delete();
    }

    static String info(Context c) {
        SharedPreferences p = prefs(c);
        return p.getLong("at", 0) + "," + p.getInt("n", 0);
    }

    private static File dir(Context c) {
        File d = new File(c.getCacheDir(), "prefetch");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    private static String key(String url) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-1").digest(url.getBytes(StandardCharsets.UTF_8));
            StringBuilder s = new StringBuilder();
            for (byte x : h) s.append(String.format("%02x", x));
            return s.append(".xml").toString();
        } catch (Exception e) {
            return Integer.toHexString(url.hashCode()) + ".xml";
        }
    }

    /** Erste Schlagzeile eines Feeds (fuer die Benachrichtigung), ohne CDATA/Tags/Entities. */
    static String firstTitle(String xml) {
        Matcher m = ITEM_TITLE.matcher(xml);
        if (!m.find()) return null;
        String t = m.group(2).replace("<![CDATA[", "").replace("]]>", "").replaceAll("<[^>]+>", "")
                .replace("&amp;", "&").replace("&quot;", "\"").replace("&#039;", "'").replace("&#39;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replaceAll("^heise\\+\\s*\\|\\s*", "").replaceAll("\\s+", " ").trim();
        if (t.isEmpty()) return null;
        return t.length() > 90 ? t.substring(0, 87) + "…" : t;
    }
}
