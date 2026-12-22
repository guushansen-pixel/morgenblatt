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

import java.text.Normalizer;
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
 * Waechter tagsueber (Morgenblatt 2.8, Vorbild Inoreader "Monitoring Feeds"):
 * um 10, 13, 16 und 19 Uhr holt Android die Feeds (hoechstens 40, wichtigste
 * zuerst) und sucht in den Schlagzeilen nach dem, was die Web-App vorgibt:
 * verfolgte Geschichten (mind. min ihrer Woerter) und Waechter-Woerter (die
 * ganze Wortgruppe am Stueck). Gleiche Regeln wie watchSpecs/watchHit in
 * index.html: fold (klein, Umlaute ae/oe/ue/ss, ohne Akzente), Wortgrenzen.
 *
 * Neues meldet eine Benachrichtigung, hoechstens 2 am Tag. Eine neue Regel
 * merkt sich beim ersten Lauf nur, was schon da ist (keine alten Meldungen).
 * Treffer bleiben fuer die App liegen (hits), bis eine neue Ausgabe gebaut
 * oder "Gesehen" getippt wird. Ohne Regeln wird nichts geplant und nichts
 * geholt. Muster wie MbMorning (setAndAllowWhileIdle, Neustart, goAsync).
 */
public class MbWatch extends BroadcastReceiver {
    static final String PREFS = "watch_prefs";
    static final String ACTION = "com.daniel.morgenblatt.WATCH";
    private static final String CHANNEL = "waechter";
    private static final int[] SLOTS = {10, 13, 16, 19};
    private static final int MAX_PER_DAY = 2;
    private static final Pattern ITEM = Pattern.compile("<(item|entry)[\\s>]([\\s\\S]*?)</(item|entry)>", Pattern.CASE_INSENSITIVE);
    private static final Pattern TITLE = Pattern.compile("<title[^>]*>([\\s\\S]*?)</title>", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINK = Pattern.compile("<link[^>]*?href=[\"']([^\"']+)[\"'][^>]*>|<link[^>]*>([\\s\\S]*?)</link>", Pattern.CASE_INSENSITIVE);

    // ---- Planung ------------------------------------------------------------

    static void configure(Context c, boolean on, String specsJson, String urlsJson) {
        prefs(c).edit().putBoolean("on", on).putString("specs", specsJson).putString("urls", urlsJson).apply();
        if (on) schedule(c); else cancel(c);
    }

    static void reschedule(Context c) {
        if (prefs(c).getBoolean("on", false)) schedule(c);
    }

    private static void schedule(Context c) {
        Calendar now = Calendar.getInstance(), at = null;
        for (int h : SLOTS) {
            Calendar x = (Calendar) now.clone();
            x.set(Calendar.HOUR_OF_DAY, h); x.set(Calendar.MINUTE, 0); x.set(Calendar.SECOND, 0); x.set(Calendar.MILLISECOND, 0);
            if (x.getTimeInMillis() > now.getTimeInMillis() + 60000) { at = x; break; }
        }
        if (at == null) {
            at = (Calendar) now.clone();
            at.add(Calendar.DAY_OF_YEAR, 1);
            at.set(Calendar.HOUR_OF_DAY, SLOTS[0]); at.set(Calendar.MINUTE, 0); at.set(Calendar.SECOND, 0); at.set(Calendar.MILLISECOND, 0);
        }
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), pending(c));
    }

    private static void cancel(Context c) {
        ((AlarmManager) c.getSystemService(Context.ALARM_SERVICE)).cancel(pending(c));
    }

    private static PendingIntent pending(Context c) {
        Intent i = new Intent(c, MbWatch.class).setAction(ACTION);
        return PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }

    // ---- Treffer fuer die App -----------------------------------------------

    static String hits(Context c) { return prefs(c).getString("hits", "[]"); }

    static void clearHits(Context c) {
        prefs(c).edit().putString("hits", "[]").apply();
        ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(8);
    }

    // ---- Empfaenger ---------------------------------------------------------

    @Override
    public void onReceive(final Context context, Intent intent) {
        final Context c = context.getApplicationContext();
        String a = intent.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) { reschedule(c); return; }
        if (!ACTION.equals(a) || !prefs(c).getBoolean("on", false)) return;
        schedule(c);   // gleich den naechsten Lauf planen
        final PendingResult result = goAsync();
        new Thread(() -> {
            try { run(c); } catch (Throwable ignored) { }
            result.finish();
        }, "MbWatch").start();
    }

    private static void run(final Context c) throws Exception {
        SharedPreferences p = prefs(c);
        JSONArray specs = new JSONArray(p.getString("specs", "[]")), urlArr = new JSONArray(p.getString("urls", "[]"));
        if (specs.length() == 0 || urlArr.length() == 0) return;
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
        boolean any = false;
        for (String x : texts) if (x != null) { any = true; break; }
        if (!any) return;   // ohne Netz nichts merken: sonst gaelte eine neue Regel als vorbereitet und meldete beim naechsten Lauf alte Meldungen

        Set<String> primed = new HashSet<>(p.getStringSet("primed", new HashSet<>()));
        JSONArray seenArr = new JSONArray(p.getString("seen", "[]"));
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < seenArr.length(); i++) seen.add(seenArr.getString(i));
        JSONArray hits = new JSONArray(p.getString("hits", "[]"));
        List<String> heads = new ArrayList<>(), labels = new ArrayList<>();
        for (String xml : texts) {
            if (xml == null) continue;
            Matcher m = ITEM.matcher(xml);
            while (m.find()) {
                String body = m.group(2);
                Matcher t = TITLE.matcher(body);
                if (!t.find()) continue;
                String title = clean(t.group(1));
                if (title.isEmpty()) continue;
                String key = fold(title).trim();
                if (seen.contains(key)) continue;
                for (int s = 0; s < specs.length(); s++) {
                    JSONObject sp = specs.getJSONObject(s);
                    if (!hit(key, sp)) continue;
                    seen.add(key);
                    String id = sp.optString("id");
                    if (!primed.contains(id)) break;   // erster Lauf einer Regel: nur merken, nicht melden
                    Matcher l = LINK.matcher(body);
                    String link = "";
                    if (l.find()) link = clean(l.group(1) != null ? l.group(1) : l.group(2));
                    if (!link.startsWith("https://")) link = "";
                    hits.put(new JSONObject().put("t", title).put("l", link).put("w", sp.optString("label")).put("at", System.currentTimeMillis()));
                    heads.add(title);
                    labels.add(sp.optString("label"));
                    break;
                }
            }
        }
        primed = new HashSet<>();   // ab jetzt gelten alle aktuellen Regeln als vorbereitet, entfernte fallen raus
        for (int s = 0; s < specs.length(); s++) primed.add(specs.getJSONObject(s).optString("id"));
        // Gedaechtnis begrenzen: die letzten 400 Schlagzeilen, 20 Treffer
        JSONArray seenOut = new JSONArray();
        List<String> all = new ArrayList<>();
        for (int i = 0; i < seenArr.length(); i++) all.add(seenArr.getString(i));
        for (String k : seen) if (!all.contains(k)) all.add(k);
        for (int i = Math.max(0, all.size() - 400); i < all.size(); i++) seenOut.put(all.get(i));
        JSONArray hitsOut = new JSONArray();
        for (int i = Math.max(0, hits.length() - 20); i < hits.length(); i++) hitsOut.put(hits.get(i));
        String today = String.format(Locale.ROOT, "%tF", Calendar.getInstance());
        int sent = today.equals(p.getString("day", "")) ? p.getInt("sent", 0) : 0;
        boolean notify = !heads.isEmpty() && sent < MAX_PER_DAY;
        p.edit().putStringSet("primed", primed).putString("seen", seenOut.toString()).putString("hits", hitsOut.toString())
                .putString("day", today).putInt("sent", notify ? sent + 1 : sent).apply();
        if (notify) notify(c, heads, labels);
    }

    /** Wie watchHit in index.html. key ist schon gefaltet. */
    static boolean hit(String key, JSONObject sp) {
        String a = " " + key + " ";
        JSONArray w = sp.optJSONArray("w");
        if (w == null || w.length() == 0) return false;
        if (sp.optInt("phrase", 0) == 1) {
            StringBuilder ph = new StringBuilder();
            for (int i = 0; i < w.length(); i++) { if (i > 0) ph.append(' '); ph.append(w.optString(i)); }
            return a.contains(" " + ph + " ");
        }
        int n = 0;
        for (int i = 0; i < w.length(); i++) if (a.contains(" " + w.optString(i) + " ")) n++;
        return n >= sp.optInt("min", 2);
    }

    /** Wie fold() + Wortgrenzen in index.html: klein, ae/oe/ue/ss, ohne Akzente, nur a-z 0-9 und -. */
    static String fold(String s) {
        String x = s.toLowerCase(Locale.GERMAN).replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss");
        x = Normalizer.normalize(x, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return x.replaceAll("[^a-z0-9-]+", " ");
    }

    /** Titel wie stripHtml in index.html: ohne CDATA/Tags, HTML-Zeichen entschluesselt (sonst passt fold nicht zu dem der App). */
    static String clean(String s) {
        boolean cdata = s.contains("<![CDATA[");
        String x = s.replace("<![CDATA[", "").replace("]]>", "");
        if (!cdata) x = unescape(x);          // XML-Ebene
        x = unescape(x.replaceAll("<[^>]+>", " "));   // HTML-Ebene
        return x.replaceAll("[\\u00ad\\u200b]", "").replaceAll("[\\s\\u00a0]+", " ").trim().replaceAll("(?i)^heise\\+\\s*\\|\\s*", "");
    }

    private static final Pattern ENTITY = Pattern.compile("&(#\\d{1,7}|#[xX][0-9a-fA-F]{1,6}|[a-zA-Z][a-zA-Z0-9]{1,7});");
    private static final java.util.Map<String, String> NAMED = new java.util.HashMap<>();
    static {
        String[] n = {"amp", "&", "lt", "<", "gt", ">", "quot", "\"", "apos", "'", "nbsp", " ", "auml", "ä", "ouml", "ö", "uuml", "ü", "Auml", "Ä", "Ouml", "Ö", "Uuml", "Ü", "szlig", "ß",
                "ndash", "–", "mdash", "—", "bdquo", "„", "ldquo", "“", "rdquo", "”", "sbquo", "‚", "lsquo", "‘", "rsquo", "’", "laquo", "«", "raquo", "»", "hellip", "…", "euro", "€", "shy", "",
                "eacute", "é", "egrave", "è", "agrave", "à", "aacute", "á", "oacute", "ó", "iacute", "í", "ccedil", "ç", "ntilde", "ñ"};
        for (int i = 0; i < n.length; i += 2) NAMED.put(n[i], n[i + 1]);
    }

    /** &amp;uuml;, &amp;#8222;, &amp;#x201E; -> Zeichen; Unbekanntes wird ein Leerzeichen. */
    static String unescape(String s) {
        if (s.indexOf('&') < 0) return s;
        Matcher m = ENTITY.matcher(s);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String e = m.group(1), v = " ";
            try {
                if (e.charAt(0) != '#') v = NAMED.containsKey(e) ? NAMED.get(e) : " ";
                else v = new String(Character.toChars(e.charAt(1) == 'x' || e.charAt(1) == 'X' ? Integer.parseInt(e.substring(2), 16) : Integer.parseInt(e.substring(1))));
            } catch (Exception ignored) { }
            m.appendReplacement(out, Matcher.quoteReplacement(v));
        }
        return m.appendTail(out).toString();
    }

    @SuppressWarnings("deprecation")
    private static void notify(Context c, List<String> heads, List<String> labels) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Wächter tagsüber", NotificationManager.IMPORTANCE_DEFAULT));
        Intent open = new Intent(c, MainActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        StringBuilder big = new StringBuilder();
        for (int i = 0; i < heads.size() && i < 5; i++) big.append("• ").append(heads.get(i)).append('\n');
        String first = heads.get(0).length() > 90 ? heads.get(0).substring(0, 87) + "…" : heads.get(0);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        String label = labels.get(0).length() > 40 ? labels.get(0).substring(0, 38) + " …" : labels.get(0);
        b.setContentTitle(heads.size() == 1 ? "Wächter: neu zu „" + label + "“" : "Wächter: " + heads.size() + " Neuigkeiten")
                .setContentText(first)
                .setStyle(new Notification.BigTextStyle().bigText(big.toString().trim()))
                .setSmallIcon(c.getApplicationInfo().icon)
                .setContentIntent(pi)
                .setAutoCancel(true);
        nm.notify(8, b.build());
    }
}
