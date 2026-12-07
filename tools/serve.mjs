// Testserver fuer den Browser (localStorage braucht eine echte http-Origin):
// http://localhost:8290/web/  -  /proxy?url=https://... holt einen Feed vom PC aus,
// stellvertretend fuer die native Bruecke (MbAndroid.fetchUrl), die es im Browser
// nicht gibt (CORS). Nur https, nur GET, nur fuer den lokalen Test.
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const PORT = 8290;
const TYPES = { '.html': 'text/html; charset=utf-8', '.json': 'application/json', '.js': 'text/javascript', '.xml': 'application/xml' };
const UA = 'Mozilla/5.0 (Linux; Android 16) AppleWebKit/537.36 (KHTML, like Gecko) Mobile Safari/537.36';

http.createServer(async (req, res) => {
  const u = new URL(req.url, 'http://x');
  if (u.pathname === '/proxy') {
    const target = u.searchParams.get('url') || '';
    if (!/^https:\/\//.test(target)) { res.writeHead(400).end('nur https'); return; }
    try {
      const r = await fetch(target, { headers: { 'User-Agent': UA, 'Accept': 'application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.5', 'Accept-Language': 'de-DE,de;q=0.9,en;q=0.7' }, redirect: 'follow', signal: AbortSignal.timeout(15000) });
      const buf = Buffer.from(await r.arrayBuffer());
      res.writeHead(r.status, { 'Content-Type': 'text/plain; charset=utf-8', 'Cache-Control': 'no-store' }).end(decode(buf, r.headers.get('content-type')));
    } catch (e) { res.writeHead(502).end(String(e.message)); }
    return;
  }
  const p = path.normalize(path.join(ROOT, decodeURIComponent(u.pathname)));
  if (!p.startsWith(ROOT)) { res.writeHead(403).end(); return; }
  const file = fs.existsSync(p) && fs.statSync(p).isDirectory() ? path.join(p, 'index.html') : p;
  fs.readFile(file, (err, buf) => {
    if (err) { res.writeHead(404).end('not found'); return; }
    res.writeHead(200, { 'Content-Type': TYPES[path.extname(file)] || 'application/octet-stream', 'Cache-Control': 'no-store' }).end(buf);
  });
}).listen(PORT, () => console.log('http://localhost:' + PORT + '/web/'));

// Wie MbBridge.java: Zeichensatz aus dem Header, sonst aus <?xml encoding>, sonst UTF-8
function decode(buf, ct) {
  let cs = (/charset=([\w-]+)/i.exec(ct || '') || [])[1];
  if (!cs) cs = (/encoding=["']([\w-]+)/i.exec(buf.subarray(0, 200).toString('latin1')) || [])[1];
  try { return new TextDecoder((cs || 'utf-8').toLowerCase()).decode(buf); } catch (e) { return buf.toString('utf8'); }
}
