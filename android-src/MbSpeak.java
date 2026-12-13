package __PACKAGE__;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.webkit.WebView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

/**
 * Vorlesen (Morgenblatt 2.8): die Ausgabe ueber die Sprachausgabe von Android
 * (TextToSpeech), deutsche Stimme, wenn moeglich eine Offline-Stimme. Kein Netz,
 * keine Cloud. Die Web-App schickt die Abschnitte (Begruessung, Wetter, Briefing,
 * je Meldung einer) als JSON-Array; alle kommen auf einmal in die Warteschlange,
 * damit es auch bei ausgeschaltetem Bildschirm weiterliest.
 *
 * status(): "pruefe" | "bereit" | "keine deutsche Stimme" | "nicht verfuegbar"
 *   (Aenderung per window.mbSpeakStatus())
 * speak(json, from): ab Abschnitt from vorlesen. Rueckrufe window.mbSpeak(ev, i)
 *   mit ev = "start" (Abschnitt i beginnt), "done", "stop", "error".
 * stop(): anhalten.
 * Waehrend des Vorlesens bittet die App um Audio-Fokus (Musik wird leiser).
 */
public class MbSpeak implements TextToSpeech.OnInitListener {
    private final WebView webView;
    private final AudioManager audio;
    private final TextToSpeech tts;
    private volatile String status = "pruefe";
    private volatile int last = -1;
    private AudioFocusRequest focus;

    MbSpeak(Context c, WebView w) {
        webView = w;
        audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        tts = new TextToSpeech(c.getApplicationContext(), this);
    }

    @Override
    public void onInit(int st) {
        if (st != TextToSpeech.SUCCESS) { setStatus("nicht verfuegbar"); return; }
        try {
            int r = tts.setLanguage(Locale.GERMANY);
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) { setStatus("keine deutsche Stimme"); return; }
            // Offline-Stimme bevorzugen (gleiche Sprache, ohne Netz, beste Qualitaet)
            Voice best = null;
            if (tts.getVoices() != null) for (Voice v : tts.getVoices()) {
                if (v.getLocale() == null || !"de".equals(v.getLocale().getLanguage()) || v.isNetworkConnectionRequired()) continue;
                if (v.getFeatures() != null && v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                if (best == null || v.getQuality() > best.getQuality()) best = v;
            }
            if (best != null) tts.setVoice(best);
            tts.setSpeechRate(1.05f);
            tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { js("start", idx(id)); }
                @Override public void onDone(String id) { if (idx(id) >= last) { release(); js("done", idx(id)); } }
                @Override public void onError(String id) { release(); js("error", idx(id)); }
                @Override public void onStop(String id, boolean interrupted) { }
            });
            setStatus("bereit");
        } catch (Throwable t) {
            setStatus("nicht verfuegbar");
        }
    }

    String status() { return status; }

    void speak(String json, int from) {
        if (!"bereit".equals(status)) { js("error", -1); return; }
        try {
            JSONArray a = new JSONArray(json == null ? "[]" : json);
            if (from < 0 || from >= a.length()) { js("done", -1); return; }
            last = a.length() - 1;
            grab();
            int max = Math.max(200, TextToSpeech.getMaxSpeechInputLength() - 10);
            for (int i = from; i < a.length(); i++) {
                String t = a.getString(i);
                if (t.length() > max) t = t.substring(0, max);
                tts.speak(t, i == from ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, new Bundle(), "mb" + i);
            }
        } catch (Exception e) {
            release();
            js("error", -1);
        }
    }

    void stop() {
        last = -1;
        try { tts.stop(); } catch (Throwable ignored) { }
        release();
        js("stop", -1);
    }

    // ---- intern -------------------------------------------------------------

    private void grab() {
        try {
            if (focus == null) focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).build();
            audio.requestAudioFocus(focus);
        } catch (Throwable ignored) { }
    }

    private void release() {
        try { if (focus != null) audio.abandonAudioFocusRequest(focus); } catch (Throwable ignored) { }
    }

    private static int idx(String id) {
        try { return Integer.parseInt(id.substring(2)); } catch (Exception e) { return -1; }
    }

    private void setStatus(String s) {
        status = s;
        webView.post(() -> webView.evaluateJavascript("window.mbSpeakStatus && window.mbSpeakStatus(" + JSONObject.quote(s) + ")", null));
    }

    private void js(String ev, int i) {
        webView.post(() -> webView.evaluateJavascript("window.mbSpeak && window.mbSpeak(" + JSONObject.quote(ev) + "," + i + ")", null));
    }
}
