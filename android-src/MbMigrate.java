package __PACKAGE__;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Einmaliger Umzug (seit 2.5): Bis 2.4 lief die Seite unter file://, seit 2.5 unter
 * https://appassets.androidplatform.net (AssetHost.java, wegen des Bedeutungsmodells).
 * localStorage haengt an der Adresse - deshalb liest www/migrate.html beim ersten Start
 * die alten Daten unter file:// aus (save), und die neue Seite holt sie sich (take/clear).
 * Die alten Daten unter file:// bleiben dabei unangetastet.
 */
final class MbMigrate {
    private static final String PREFS = "mb_migrate", FILE = "migrate.json";
    private MbMigrate() { }

    private static SharedPreferences p(Context c) { return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE); }

    static String startUrl(Context c) {
        return p(c).getBoolean("saved", false) ? AssetHost.START : "file:///android_asset/www/migrate.html";
    }

    static synchronized void save(Context c, String json) {
        if (json != null && json.length() > 2) {
            try (FileOutputStream o = new FileOutputStream(new File(c.getFilesDir(), FILE))) { o.write(json.getBytes(StandardCharsets.UTF_8)); }
            catch (Exception e) { return; }   // ohne Datei kein Haken: naechster Start versucht es nochmal
        }
        p(c).edit().putBoolean("saved", true).apply();
    }

    static synchronized String take(Context c) {
        File f = new File(c.getFilesDir(), FILE);
        if (!f.exists()) return "";
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] b = new byte[(int) f.length()];
            int n = 0; while (n < b.length) { int r = in.read(b, n, b.length - n); if (r < 0) break; n += r; }
            return new String(b, 0, n, StandardCharsets.UTF_8);
        } catch (Exception e) { return ""; }
    }

    static synchronized void clear(Context c) {
        //noinspection ResultOfMethodCallIgnored
        new File(c.getFilesDir(), FILE).delete();
    }
}
