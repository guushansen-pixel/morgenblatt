package __PACKAGE__;

import android.app.Activity;
import android.webkit.WebView;

import com.google.mlkit.genai.common.DownloadCallback;
import com.google.mlkit.genai.common.FeatureStatus;
import com.google.mlkit.genai.common.GenAiException;
import com.google.mlkit.genai.prompt.GenerateContentRequest;
import com.google.mlkit.genai.prompt.GenerateContentResponse;
import com.google.mlkit.genai.prompt.Generation;
import com.google.mlkit.genai.prompt.TextPart;
import com.google.mlkit.genai.prompt.java.GenerativeModelFutures;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Gemini Nano auf dem Geraet (ML Kit GenAI Prompt API ueber Android AICore),
 * Kopie von Fundus' FundusAi ohne Bilder. Fuer die Kurzfassung eines Artikels
 * (Morgenblatt 2.0): der Artikeltext bleibt auf dem Geraet, kein Server.
 *
 * status(): "bereit" | "herunterladbar" | "laedt" | "nicht verfuegbar" | "pruefe"
 * download(): Modell ueber AICore laden lassen (teilen sich alle Apps).
 * prompt(id, text): Antwort per window.mbAi(id, ok, text).
 */
public class MbAi {
    private final WebView webView;
    private final ExecutorService exec = Executors.newSingleThreadExecutor();
    private GenerativeModelFutures model;
    private volatile String status = "pruefe";

    MbAi(Activity activity, WebView webView) {
        this.webView = webView;
        exec.execute(this::init);
    }

    private void init() {
        try {
            model = GenerativeModelFutures.from(Generation.INSTANCE.getClient());
            refresh();
        } catch (Throwable t) {
            status = "nicht verfuegbar";
        }
    }

    private void refresh() {
        if (model == null) { status = "nicht verfuegbar"; return; }
        try {
            int s = model.checkStatus().get();
            if (s == FeatureStatus.AVAILABLE) status = "bereit";
            else if (s == FeatureStatus.DOWNLOADABLE) status = "herunterladbar";
            else if (s == FeatureStatus.DOWNLOADING) status = "laedt";
            else status = "nicht verfuegbar";
        } catch (Throwable t) {
            status = "nicht verfuegbar";
        }
        js("window.mbAiStatus && window.mbAiStatus(" + JSONObject.quote(status) + ")");
    }

    String status() { return status; }

    void download() {
        exec.execute(() -> {
            if (model == null) return;
            status = "laedt";
            try {
                model.download(new DownloadCallback() {
                    @Override public void onDownloadStarted(long bytesToDownload) { }
                    @Override public void onDownloadProgress(long totalBytesDownloaded) { }
                    @Override public void onDownloadCompleted() { exec.execute(MbAi.this::refresh); }
                    @Override public void onDownloadFailed(GenAiException e) { exec.execute(MbAi.this::refresh); }
                });
            } catch (Throwable t) {
                refresh();
            }
        });
    }

    void prompt(final int id, final String text) {
        exec.execute(() -> {
            if (model == null || !"bereit".equals(status)) {
                answer(id, false, "Gemini Nano ist nicht bereit (" + status + ")");
                return;
            }
            try {
                GenerateContentRequest.Builder rb = new GenerateContentRequest.Builder(new TextPart(text));
                rb.setTemperature(0.2f);
                GenerateContentResponse r = model.generateContent(rb.build()).get();
                String out = r.getCandidates().isEmpty() ? "" : r.getCandidates().get(0).getText();
                answer(id, true, out == null ? "" : out);
            } catch (Throwable t) {
                answer(id, false, String.valueOf(t.getMessage()));
            }
        });
    }

    private void answer(int id, boolean ok, String text) {
        js("window.mbAi && window.mbAi(" + id + "," + ok + "," + JSONObject.quote(text) + ")");
    }

    private void js(final String call) {
        webView.post(() -> webView.evaluateJavascript(call, null));
    }
}
