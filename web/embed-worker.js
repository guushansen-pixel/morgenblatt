// Bedeutungssuche: rechnet Embeddings mit multilingual-e5-small (int8) komplett
// lokal. Modell und Laufzeit liegen unter ./models und ./vendor (tools/fetch-ai.mjs);
// es wird nichts aus dem Netz geladen (allowRemoteModels = false).
import { pipeline, env } from './vendor/transformers.min.js';

const base = new URL('./', self.location.href).href;
env.allowRemoteModels = false;
env.allowLocalModels = true;
// Muss ein Pfad sein, keine http-URL: sonst prueft transformers.js lokale Dateien gar nicht.
env.localModelPath = new URL('models/', base).pathname;
env.useBrowserCache = false;
env.backends.onnx.wasm.wasmPaths = {
  mjs: base + 'vendor/ort-wasm-simd-threaded.mjs',
  wasm: base + 'vendor/ort-wasm-simd-threaded.wasm',
};
env.backends.onnx.wasm.numThreads = 1;   // ohne crossOriginIsolated keine Threads
env.backends.onnx.wasm.proxy = false;

/* transformers.js prueft lokale Dateien mit einem vollen GET und liest die
 * Antwort nicht – danach kommt der echte Abruf. In der APK laeuft jeder Abruf
 * durch AssetHost.java; die 113-MB-Datei wuerde also doppelt durch die
 * WebView-Schnittstelle geschoben. Deshalb: jede Datei genau einmal lesen,
 * danach aus dem Speicher beantworten, dabei Fortschritt melden. */
const files = new Map();
const timing = { fetchMs: 0 };
const origFetch = self.fetch.bind(self);
env.fetch = (input, init) => {
  const url = String(input && input.url ? input.url : input);
  if (!/\.(onnx|json)(\?|$)/.test(url)) return origFetch(input, init);
  if (!files.has(url)) files.set(url, readOnce(url));
  return files.get(url).then(f => f.status === 200
    ? new Response(f.buf, { status: 200, headers: { 'content-type': f.type, 'content-length': String(f.buf.byteLength) } })
    : new Response(null, { status: f.status }));
};
async function readOnce(url) {
  const t0 = performance.now();
  const r = await origFetch(url);
  if (!r.ok) return { status: r.status };
  const total = +r.headers.get('content-length') || 0;
  let buf;
  if (r.body && /\.onnx/.test(url)) {
    const reader = r.body.getReader();
    const chunks = [];
    let got = 0, last = 0;
    for (;;) {
      const { done, value } = await reader.read();
      if (done) break;
      chunks.push(value); got += value.length;
      if (got - last > 4e6) { last = got; self.postMessage({ type: 'progress', loaded: got, total: total || 118e6 }); }
    }
    const out = new Uint8Array(got);
    let p = 0;
    for (const c of chunks) { out.set(c, p); p += c.length; }
    buf = out.buffer;
  } else {
    buf = await r.arrayBuffer();
  }
  timing.fetchMs += performance.now() - t0;
  return { status: 200, buf, type: r.headers.get('content-type') || 'application/octet-stream' };
}

let ready = null;
function load() {
  if (!ready) {
    const t0 = performance.now();
    ready = pipeline('feature-extraction', 'Xenova/multilingual-e5-small', { dtype: 'q8', device: 'wasm' })
      .then(p => {
        self.postMessage({ type: 'ready', ms: Math.round(performance.now() - t0), fetchMs: Math.round(timing.fetchMs) });
        files.clear();   // Speicher freigeben, das Modell steckt jetzt in WebAssembly
        return p;
      }, err => {
        self.postMessage({ type: 'failed', error: String(err && err.message || err) });
        throw err;
      });
  }
  return ready;
}

self.onmessage = async e => {
  const { id, texts } = e.data;
  try {
    const ext = await load();
    if (!texts || !texts.length) { self.postMessage({ id, dim: 0, data: new Float32Array(0) }); return; }
    const out = await ext(texts, { pooling: 'mean', normalize: true });
    const data = new Float32Array(out.data);
    self.postMessage({ id, dim: out.dims[out.dims.length - 1], data }, [data.buffer]);
  } catch (err) {
    self.postMessage({ id, error: String(err && err.message || err) });
  }
};
