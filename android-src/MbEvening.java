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
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Feierabend-Ausgabe und Termin-Radar (Morgenblatt 2.11): einmal am Tag zur
 * eingestellten Stunde (Standard 18 Uhr) holt Android die Feeds (hoechstens 40)
 * und sucht in den Schlagzeilen nach den Stichwoertern der aktiven Lagebilder
 * (Regeln wie beim Waechter, MbWatch.hit/fold). Was die App schon kennt
 * (known, gefaltete Titel), zaehlt nicht. Dazu die Termine von morgen aus dem
 * Termin-Radar (radar [{d, t}], die App rechnet sie aus).
 *
 * Benachrichtigung nur, wenn es etwas gibt: Neues zu einem Lagebild oder ein
 * Termin morgen. Tipp oeffnet die App, die dann die Feierabend-Ausgabe mit dem
 * Bedeutungsmodell und Gemini Nano baut. Muster wie MbMorning/MbWatch
 * (setAndAllowWhileIdle, Neustart, goAsync).
 */
public class MbEvening extends BroadcastReceiver {
    static final String PREFS = "evening_prefs";
    static final String ACTION = "com.daniel.morgenblatt.EVENING";
    private static final String CHANNEL = "feierabend";
    private static final Pattern ITEM = Pattern.compile("<(item|entry)[\\s>]([\\s\\S]*?)</(item|entry)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern TITLE = Pattern.compile("<title[^>]*>([\\s\\S]*?)</title>", Pattern.CASE_INSENSITIVE);

    // ---- Planung ------------------------------------------------------------

    static void configure(Context c, boolean on, int hour, int minute, String specs, String known, String urls, String radar) {
        prefs(c).edit().putBoolean("on", on).putInt("h", hour).putInt("m", minute).putString("specs", specs)
                .putString("known", known).putString("urls", urls).putString("radar", radar).apply();
        if (on) schedule(c, hour, minute); else cancel(c);
    }

    static void reschedule(Context c) {
        SharedPreferences p = prefs(c);
        if (p.getBoolean("on", false)) schedule(c, p.getInt("h", 18), p.getInt("m", 0));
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
        Intent i = new Intent(c, MbEvening.class).setAction(ACTION);
        return PendingIntent.getBroadcast(c, 2, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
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
        schedule(c, p.getInt("h", 18), p.getInt("m", 0));   // gleich den naechsten Tag planen
        final PendingResult result = goAsync();
        new Thread(() -> {
            try { run(c); } catch (Throwable ignored) { }
            result.finish();
        }, "MbEvening").start();
    }

    private static void run(final Context c) throws Exception {
        SharedPreferences p = prefs(c);
        JSONArray specs = new JSONArray(p.getString("specs", "[]")), urlArr = new JSONArray(p.getString("urls", "[]"));
        JSONArray knownArr = new JSONArray(p.getString("known", "[]")), radar = new JSONArray(p.getString("radar", "[]"));
        Set<String> known = new HashSet<>();
        for (int i = 0; i < knownArr.length(); i++) known.add(knownArr.getString(i));

        // Termine von morgen
        Calendar tm = Calendar.getInstance();
        tm.add(Calendar.DAY_OF_YEAR, 1);
        String tomorrow = String.format(Locale.ROOT, "%tF", tm);
        List<String> dates = new ArrayList<>();
        for (int i = 0; i < radar.length(); i++) {
            JSONObject e = radar.getJSONObject(i);
            if (tomorrow.equals(e.optString("d"))) dates.add(e.optString("t"));
        }

        // Neues zu den Lagebildern
        List<String> heads = new ArrayList<>(), labels = new ArrayList<>();
        if (specs.length() > 0 && urlArr.length() > 0) {
            final List<String> urls = new ArrayList<>();
            for (int i = 0; i < urlArr.length() && i < 40; i++) urls.add(urlArr.getString(i));
            final String[] texts = new String[urls.size()];
            ExecutorService ex = Executors.newFixedThreadPool(6);
            for (int i = 0; i < urls.size(); i++) {
                final int k = i;
                ex.execute(() -> { try { texts[k] = MbBridge.download(urls.get(k), 8000, 10000); } catch (Exception ignored) { } });
            }
            ex.shutdown();
            ex.awaitTermination(45, TimeUnit.SECONDS);
            ex.shutdownNow();
            Set<String> seen = new HashSet<>();
            for (String xml : texts) {
                if (xml == null) continue;
                Matcher m = ITEM.matcher(xml);
                while (m.find()) {
                    Matcher t = TITLE.matcher(m.group(2));
                    if (!t.find()) continue;
                    String title = MbWatch.clean(t.group(1));
                    String key = MbWatch.fold(title).trim();
                    if (title.isEmpty() || known.contains(key) || !seen.add(key)) continue;
                    for (int s = 0; s < specs.length(); s++) {
                        JSONObject sp = specs.getJSONObject(s);
                        if (!MbWatch.hit(key, sp)) continue;
                        heads.add(title);
                        String label = sp.optString("label");
                        if (!labels.contains(label)) labels.add(label);
                        break;
                    }
                }
            }
        }
        p.edit().putLong("at", System.currentTimeMillis()).putInt("n", heads.size()).apply();
        if (!heads.isEmpty() || !dates.isEmpty()) notify(c, heads, labels, dates);
    }

    private static String cut(String s, int n) { return s.length() > n ? s.substring(0, n - 1) + "…" : s; }

    @SuppressWarnings("deprecation")
    private static void notify(Context c, List<String> heads, List<String> labels, List<String> dates) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Feierabend-Ausgabe", NotificationManager.IMPORTANCE_DEFAULT));
        Intent open = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 2, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        StringBuilder big = new StringBuilder();
        for (int i = 0; i < heads.size() && i < 4; i++) big.append("🗺 ").append(cut(heads.get(i), 90)).append('\n');
        for (int i = 0; i < dates.size() && i < 3; i++) big.append("📅 Morgen: ").append(cut(dates.get(i), 90)).append('\n');
        String text;
        if (!labels.isEmpty()) text = labels.size() == 1 ? "Neues zu „" + cut(labels.get(0), 40) + "“" : "Neues zu " + labels.size() + " Lagebildern";
        else text = "Morgen: " + cut(dates.get(0), 80);
        if (!labels.isEmpty() && !dates.isEmpty()) text += " · " + dates.size() + (dates.size() == 1 ? " Termin morgen" : " Termine morgen");
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        b.setContentTitle("Feierabend-Ausgabe")
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(big.toString().trim()))
                .setSmallIcon(c.getApplicationInfo().icon)
                .setContentIntent(pi)
                .setAutoCancel(true);
        nm.notify(9, b.build());
    }
}
