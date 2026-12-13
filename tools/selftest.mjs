// Selbsttest ohne Browserfenster: startet tools/serve.mjs, oeffnet die App in
// Chromium (Playwright) mit Zeitzone Europe/Berlin und ruft mbTests() auf.
// Exit-Code 1, sobald ein Test FAIL meldet oder die Seite einen Fehler wirft.
//   node tools/selftest.mjs
// Braucht Playwright mit Chromium (CI: npm i --no-save playwright && npx playwright install chromium).
import { spawn } from 'node:child_process';
import { createRequire } from 'node:module';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const require = createRequire(import.meta.url);   // CJS-Aufloesung, findet auch global installiertes Playwright
const { chromium } = require('playwright');

const HERE = path.dirname(fileURLToPath(import.meta.url));
const BASE = 'http://127.0.0.1:8290';

const server = spawn(process.execPath, [path.join(HERE, 'serve.mjs')], { stdio: ['ignore', 'pipe', 'inherit'] });
const stop = () => { try { server.kill(); } catch (e) {} };
process.on('exit', stop);

async function waitForServer() {
  for (let i = 0; i < 50; i++) {
    try { if ((await fetch(BASE + '/web/')).ok) return; } catch (e) {}
    await new Promise(r => setTimeout(r, 200));
  }
  throw new Error('Testserver startet nicht');
}

let code = 1;
try {
  await waitForServer();
  const browser = await chromium.launch();
  const ctx = await browser.newContext({ timezoneId: 'Europe/Berlin', locale: 'de-DE' });
  // Kein Netz nach draussen: die Tests sind rein, Feeds/Proxy werden nicht gebraucht
  await ctx.route('**/*', r => r.request().url().startsWith(BASE + '/') && !r.request().url().startsWith(BASE + '/proxy') ? r.continue() : r.abort());
  const page = await ctx.newPage();
  const pageErrors = [];
  page.on('pageerror', e => pageErrors.push(String(e && e.stack || e)));
  await page.goto(BASE + '/web/?nofetch=1', { waitUntil: 'load' });
  await page.waitForFunction(() => typeof window.mbTests === 'function', null, { timeout: 15000 });
  const lines = await page.evaluate(async () => { const r = await window.mbTests(); return r.map(String); });
  await browser.close();

  const fails = lines.filter(l => l.startsWith('FAIL'));
  for (const l of lines) console.log(l);
  console.log('\n' + (lines.length - fails.length) + '/' + lines.length + ' OK, ' + fails.length + ' Fehler');
  if (pageErrors.length) console.log('\nFehler auf der Seite:\n' + pageErrors.join('\n'));
  if (fails.length) console.log('\nFehlgeschlagen:\n' + fails.join('\n'));
  code = !lines.length || fails.length || pageErrors.length ? 1 : 0;
} catch (e) {
  console.error(e);
} finally {
  stop();
  process.exit(code);
}
