package __PACKAGE__;

import android.content.Context;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Liefert die Web-App aus den Assets unter einer festen https-Adresse aus
 * (https://appassets.androidplatform.net/www/...), statt ueber file://.
 *
 * Grund: Die Bedeutungssuche laedt Modell und WebAssembly per fetch() und
 * startet einen Modul-Worker - beides geht unter file:// nicht. Die Adresse
 * ist die von Android fuer genau diesen Zweck vorgesehene (wie androidx
 * WebViewAssetLoader), es geht dabei nichts ins Netz: alles wird hier aus der
 * APK beantwortet.
 */
final class AssetHost {
    static final String HOST = "appassets.androidplatform.net";
    static final String START = "https://" + HOST + "/www/index.html";

    private static final Map<String, String> MIME = new HashMap<>();
    static {
        MIME.put("html", "text/html");
        MIME.put("js", "text/javascript");
        MIME.put("mjs", "text/javascript");
        MIME.put("css", "text/css");
        MIME.put("json", "application/json");
        MIME.put("wasm", "application/wasm");
        MIME.put("onnx", "application/octet-stream");
        MIME.put("svg", "image/svg+xml");
        MIME.put("png", "image/png");
        MIME.put("jpg", "image/jpeg");
        MIME.put("webp", "image/webp");
    }

    private AssetHost() { }

    static boolean isLocal(Uri uri) {
        return uri != null && "https".equals(uri.getScheme()) && HOST.equals(uri.getHost());
    }

    static WebResourceResponse serve(Context ctx, WebResourceRequest request) {
        Uri uri = request.getUrl();
        if (!isLocal(uri)) return null;
        String path = uri.getPath();
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "no-cache");
        if (path == null || !path.startsWith("/www/") || path.contains("..")) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", headers, null);
        }
        String asset = path.substring(1);
        String ext = asset.substring(asset.lastIndexOf('.') + 1).toLowerCase();
        String mime = MIME.containsKey(ext) ? MIME.get(ext) : "application/octet-stream";
        try {
            // Grosser Puffer: das Modell (113 MB) wird sonst in kleinen Haeppchen
            // durch die WebView-Schnittstelle gereicht und laedt spuerbar langsamer.
            InputStream in = new java.io.BufferedInputStream(
                    ctx.getAssets().open(asset, android.content.res.AssetManager.ACCESS_STREAMING), 1 << 20);
            String enc = mime.startsWith("text/") || mime.endsWith("json") ? "utf-8" : null;
            return new WebResourceResponse(mime, enc, 200, "OK", headers, in);
        } catch (Exception e) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", headers, null);
        }
    }
}
