package __PACKAGE__;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Process;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Seit Morgenblatt 2.6: Meldungsliste fuer Fundus („Neu in Morgenblatt“ auf einer Karte).
 *
 * Die Web-App legt per MbAndroid.publishNews eine Datei ab: {at, items:[{id, t, l, src, seen, v}]}
 * - die Meldungen der Ausgaben der letzten 14 Tage mit Bedeutungsvektor (int8 Base64).
 * query content://com.daniel.morgenblatt.news/items liefert sie als eine Zeile "json" -
 * nur an Apps mit Daniels Signatur (wie der Briefkasten von HealthLog). Inhalt:
 * Nur Titel, Link, Quelle, Tag - keine Gesundheits- oder Leseprofil-Daten.
 */
public class MbNews extends ContentProvider {
    static final String FILE = "mb_news.json";

    @Override public boolean onCreate() { return true; }

    static void write(Context c, String json) {
        if (json == null || json.length() > 4 * 1024 * 1024) return;
        File tmp = new File(c.getFilesDir(), FILE + ".tmp");
        try (FileOutputStream o = new FileOutputStream(tmp)) { o.write(json.getBytes(StandardCharsets.UTF_8)); }
        catch (Exception e) { return; }
        //noinspection ResultOfMethodCallIgnored
        tmp.renameTo(new File(c.getFilesDir(), FILE));
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        Context c = getContext();
        if (c == null || u == null || !"items".equals(u.getLastPathSegment())) return null;
        int uid = Binder.getCallingUid();
        if (uid != Process.myUid() && c.getPackageManager().checkSignatures(uid, Process.myUid()) != PackageManager.SIGNATURE_MATCH)
            throw new SecurityException("Nur Daniels eigene Apps");
        MatrixCursor m = new MatrixCursor(new String[] { "json" });
        File f = new File(c.getFilesDir(), FILE);
        if (!f.exists()) return m;
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] b = new byte[(int) f.length()];
            int n = 0; while (n < b.length) { int r = in.read(b, n, b.length - n); if (r < 0) break; n += r; }
            m.addRow(new Object[] { new String(b, 0, n, StandardCharsets.UTF_8) });
        } catch (Exception e) { /* leer */ }
        return m;
    }

    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues v) { return null; }
    @Override public int delete(Uri uri, String s, String[] a) { return 0; }
    @Override public int update(Uri uri, ContentValues v, String s, String[] a) { return 0; }
}
