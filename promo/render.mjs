#!/usr/bin/env node
// Renders the video or its still frames with headless Chrome and ffmpeg. Needs no npm packages.
//   node render.mjs stills [lang]        one PNG per shot
//   node render.mjs sheet  [lang] [step] small overview of the whole timeline
//   node render.mjs video  [lang]        the finished MP4
//   node render.mjs check  [lang]        lays out every frame without drawing it and reports errors
//   node render.mjs screens [lang]       the app's screens alone, to compare with assets/*.png
//   node render.mjs vertical [lang]      still frames of the vertical video (1080 × 1920)
//   node render.mjs vertical-video|-sheet|-check [lang]   the same as above for the moving version
//   CUT=short                            draws the 41-second version of it
//   node render.mjs store  [lang]        images for the store and the website (1440 × 2560, WebP)
//   node render.mjs serve  [lang]        live preview in a browser
import { createServer } from 'node:http';
import { readFile, mkdir, rm } from 'node:fs/promises';
import { existsSync, mkdtempSync } from 'node:fs';
import { spawn } from 'node:child_process';
import { join, dirname, extname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { tmpdir } from 'node:os';

const here = dirname(fileURLToPath(import.meta.url)), repo = dirname(here);
const [cmd = 'stills', lang = 'en', step = '1'] = process.argv.slice(2);
const out = process.env.OUT || join(here, 'out');
const FPS = 60, WORKERS = Number(process.env.WORKERS || 5);
const CHROME = process.env.CHROME || '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const FONT = [process.env.ROBOTO, join(here, 'Roboto.ttf'),
  '/Applications/Android Studio.app/Contents/plugins/design-tools/resources/layoutlib/data/fonts/Roboto-Regular.ttf'].find(f => f && existsSync(f));
if (!FONT) throw new Error('Roboto not found. Set ROBOTO to a variable Roboto font file.');

/* ---------- texts: the app's strings.xml plus texts/<lang>.json ---------- */
async function strings(folder) {
  const xml = await readFile(join(repo, 'app/src/main/res', folder, 'strings.xml'), 'utf8'), r = {};
  for (const [, name, raw] of xml.matchAll(/<string name="([^"]+)"[^>]*>([\s\S]*?)<\/string>/g)) {
    r[name] = raw.replace(/\\n/g, '\n').replace(/\\(['"@?])/g, '$1').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&').trim();
  }
  return r;
}
async function texts(l) {
  const folder = { en: 'values', tr: 'values-tr', es: 'values-es', 'pt-BR': 'values-pt-rBR' }[l];
  if (!folder) throw new Error('Unknown language ' + l);
  return { app: { ...await strings('values'), ...await strings(folder) }, video: JSON.parse(await readFile(join(here, 'texts', l + '.json'), 'utf8')),
    store: JSON.parse(await readFile(join(here, 'texts/store.json'), 'utf8')),
    vertical: existsSync(join(here, 'texts', `vertical-${l}.json`)) ? JSON.parse(await readFile(join(here, 'texts', `vertical-${l}.json`), 'utf8')) : undefined };
}

/* ---------- local server ---------- */
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png', '.woff2': 'font/woff2' };
const server = createServer(async (q, s) => {
  try {
    const u = new URL(q.url, 'http://x');
    if (u.pathname === '/texts') { s.setHeader('content-type', 'application/json'); return s.end(JSON.stringify(await texts(u.searchParams.get('lang')))); }
    if (u.pathname === '/font/roboto.ttf') return s.end(await readFile(FONT));
    if (u.pathname === '/logo.png') { s.setHeader('content-type', 'image/png'); return s.end(await readFile(join(repo, 'assets/logo.png'))); }
    const name = u.pathname === '/' ? 'index.html' : u.pathname.slice(1);
    if (!/^[\w-]+\.(html|js|css|png|woff2)$/.test(name)) { s.statusCode = 404; return s.end(); }
    s.setHeader('content-type', TYPES[extname(name)]); s.end(await readFile(join(here, name)));
  } catch (e) { s.statusCode = 500; s.end(String(e)); }
});
await new Promise(r => server.listen(Number(process.env.PORT || 0), '127.0.0.1', r));
const upright = cmd.startsWith('vertical'), job = cmd.replace('vertical-', ''), cut = process.env.CUT || '', name = upright ? 'adaptive-hz-vertical' + (cut && '-' + cut) : 'adaptive-hz', [W, H] = upright ? [1080, 1920] : cmd === 'store' ? [1440, 2560] : [1920, 1080];
const base = `http://127.0.0.1:${server.address().port}/${upright ? 'vertical.html' : cmd === 'store' ? 'store.html' : ''}?lang=${lang}${upright && job !== 'vertical' ? '&motion=1&cut=' + cut : ''}`;
if (cmd === 'serve') { console.log(base + '&play=1'); await new Promise(() => {}); }

/* ---------- Chrome over the DevTools protocol ---------- */
async function browser() {
  const dir = mkdtempSync(join(tmpdir(), 'ahz-chrome-'));
  const p = spawn(CHROME, ['--headless=new', '--remote-debugging-port=0', `--user-data-dir=${dir}`, '--no-first-run', '--hide-scrollbars', '--force-color-profile=srgb', `--window-size=${W},${H}`, 'about:blank'], { stdio: ['ignore', 'ignore', 'pipe'] });
  const exited = new Promise(r => p.on('exit', r));   // Chrome may close before it answers
  const ws = await new Promise((ok, no) => { let b = ''; p.stderr.on('data', d => { b += d; const m = b.match(/listening on (ws:\S+)/); if (m) ok(m[1]); }); p.on('exit', () => no(new Error('Chrome closed: ' + b))); });
  const sock = new WebSocket(ws); await new Promise(r => sock.onopen = r);
  let id = 0; const wait = new Map();
  sock.onmessage = m => { const d = JSON.parse(m.data); if (wait.has(d.id)) { const [ok, no] = wait.get(d.id); wait.delete(d.id); d.error ? no(new Error(d.error.message)) : ok(d.result); } };
  const send = (method, params = {}, sessionId) => new Promise((ok, no) => { wait.set(++id, [ok, no]); sock.send(JSON.stringify({ id, method, params, sessionId })); });
  return { send, async close() { send('Browser.close').catch(() => {}); const late = setTimeout(() => p.kill('SIGKILL'), 5000); await exited; clearTimeout(late); sock.close(); await rm(dir, { recursive: true, force: true, maxRetries: 5 }); } };
}
async function page(b) {
  const { targetId } = await b.send('Target.createTarget', { url: 'about:blank', newWindow: true });
  const { sessionId } = await b.send('Target.attachToTarget', { targetId, flatten: true });
  const send = (m, p) => b.send(m, p, sessionId);
  await send('Emulation.setDeviceMetricsOverride', { width: W, height: H, deviceScaleFactor: 1, mobile: false });
  await send('Page.navigate', { url: base });
  const run = async e => { const r = await send('Runtime.evaluate', { expression: e, awaitPromise: true, returnByValue: true }); if (r.exceptionDetails) throw new Error(r.exceptionDetails.exception?.description || r.exceptionDetails.text); return r.result.value; };
  for (let i = 0; !(await run('window.ready === true')); i++) { if (i > 100) throw new Error('The page did not start'); await new Promise(r => setTimeout(r, 100)); }
  const shot = async (time, opt = { format: 'png' }) => { await run(`renderFrame(${time})`); return Buffer.from((await send('Page.captureScreenshot', opt)).data, 'base64'); };
  return { run, shot, send };
}

const b = await browser(), extra = [];
try {
  await mkdir(out, { recursive: true });
  const { writeFile } = await import('node:fs/promises');
  const first = await page(b), info = await first.run('window.info');
  if (job === 'vertical') {
    // ONLY=9 draws one scene.
    const dir = join(out, `vertical-${lang}`); await mkdir(dir, { recursive: true });
    for (const [i, { scene, name }] of info.frames.entries()) {
      if (process.env.ONLY && !process.env.ONLY.split(',').includes(String(scene))) continue;
      const part = info.frames.slice(0, i + 1).filter(f => f.scene === scene).length, f = `${String(scene).padStart(2, '0')}-${part}-${name}.png`;
      const bad = await first.run(`renderFrame(${i})`);
      await writeFile(join(dir, f), Buffer.from((await first.send('Page.captureScreenshot', { format: 'png' })).data, 'base64'));
      console.log(f, bad.length ? '  !! ' + bad.join('; ') : '');
    }
    console.log(dir);
  } else if (job === 'store') {
    const dir = join(out, `store-${lang}`); await mkdir(dir, { recursive: true });
    for (let i = 0; i < info.count; i++) {
      const bad = await first.run(`renderFrame(${i})`), f = join(dir, `${i + 1}.webp`);
      await writeFile(f, Buffer.from((await first.send('Page.captureScreenshot', { format: 'webp', quality: 94 })).data, 'base64'));
      console.log(f, bad.length ? '  !! ' + bad.join('; ') : '');
    }
  } else if (job === 'stills') {
    let n = 0;
    for (const s of info.shots) {
      const f = join(out, `${lang}-${String(++n).padStart(2, '0')}-${s.id}.png`);
      await writeFile(f, await first.shot(s.start + s.still)); console.log(f);
    }
  } else if (job === 'check') {
    const errors = await first.run(`(async () => { const e = []; for (const f of new Set(uniqueFrames(${FPS}, 0, Math.round(info.duration * ${FPS})))) { try { const bad = await renderFrame(f / ${FPS}); if (bad?.length) e.push((f / ${FPS}).toFixed(2) + ' s: ' + bad.join('; ')); } catch (x) { e.push((f / ${FPS}).toFixed(2) + ' s: ' + x.message); } } return e; })()`);
    console.log(errors.length ? errors.join('\n') : 'All frames are fine.'); process.exitCode = errors.length ? 1 : 0;
  } else if (job === 'sheet') {
    const f = join(out, `${upright ? 'vertical-' : ''}${lang}-sheet`); await mkdir(f, { recursive: true });
    let n = 0;
    for (let t = Number(process.env.FROM || 0); t < Math.min(info.duration, Number(process.env.TO || Infinity)); t += Number(step)) await writeFile(join(f, String(++n).padStart(3, '0') + '.png'), await first.shot(t));
    console.log(f, n);
  } else if (job === 'screens') {
    await first.send('Emulation.setDeviceMetricsOverride', { width: 1080, height: 2400, deviceScaleFactor: 1, mobile: false });
    await first.run("document.head.insertAdjacentHTML('beforeend', '<style>html,body{width:1080px;height:2400px}.screen{border-radius:0}</style>')");
    for (const n of ['dashboard', 'setup', 'apps', 'settings']) {
      await first.run(`renderScreen('${n}')`);
      const f = join(out, `${lang}-screen-${n}.png`);
      await writeFile(f, Buffer.from((await first.send('Page.captureScreenshot', { format: 'png' })).data, 'base64')); console.log(f);
    }
  } else if (job === 'video') {
    // FROM and TO (seconds) render only a part.
    const from = Math.round(Number(process.env.FROM || 0) * FPS), to = Math.round(Math.min(info.duration, Number(process.env.TO || Infinity)) * FPS);
    const file = join(out, `${name}-${lang}.mp4`), look = await first.run(`uniqueFrames(${FPS}, ${from}, ${to})`), unique = [...new Set(look)];
    if (info.cues) await writeFile(join(out, `${name}-cues.json`), JSON.stringify(info.cues));
    console.log(`${look.length} frames, ${unique.length} different`);
    const ff = spawn('ffmpeg', ['-y', '-v', 'error', '-f', 'image2pipe', '-c:v', 'png', '-framerate', String(FPS), '-i', '-', '-an', '-c:v', 'libx264', '-level', '4.2', '-preset', process.env.PRESET || 'slow', '-crf', process.env.CRF || '18',
      '-vf', 'scale=out_color_matrix=bt709:out_range=tv,format=yuv420p', '-colorspace', 'bt709', '-color_primaries', 'bt709', '-color_trc', 'bt709', '-movflags', '+faststart', file], { stdio: ['pipe', 'inherit', 'inherit'] });
    const ended = new Promise((ok, no) => ff.on('exit', c => c ? no(new Error('ffmpeg ' + c)) : ok()));
    // Every page draws the next free frame. The frames reach ffmpeg in order.
    const shots = new Map(), open = Array.from({ length: WORKERS - 1 }, async () => { extra.push(await browser()); });
    await Promise.all(open);
    const pages = [first, ...await Promise.all(extra.map(page))];
    let next = 0, written = 0, wake = () => {};
    const work = async p => { while (next < unique.length) { if (next - written > WORKERS * 6) { await new Promise(r => setTimeout(r, 5)); continue; } const f = unique[next++]; shots.set(f, await p.shot(f / FPS, { format: 'png', optimizeForSpeed: true })); wake(); } };
    const working = Promise.all(pages.map(work));
    for (let i = 0, last = -1; i < look.length; i++) {
      while (!shots.has(look[i])) await Promise.race([new Promise(r => wake = r), working.then(() => { if (!shots.has(look[i])) throw new Error('Missing frame ' + i); })]);
      if (look[i] !== last) { if (last >= 0) { shots.delete(last); written++; } last = look[i]; }
      if (!ff.stdin.write(shots.get(last))) await new Promise(r => ff.stdin.once('drain', r));
      if (i % 600 === 0) console.log(`${i}/${look.length}`);
    }
    ff.stdin.end(); await ended; console.log(file);
  }
} finally { await Promise.all([b, ...extra].map(x => x.close())); server.close(); server.closeAllConnections(); }

// Everything is written and closed here; an idle handle must not keep the command open.
process.exit(process.exitCode ?? 0);
