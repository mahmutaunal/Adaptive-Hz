// Music and effects of the vertical video, all synthesised here (no recordings):
//   node vertical-sound.mjs [lang]      after "node render.mjs vertical-video", with the same CUT
// Reads out/adaptive-hz-vertical-cues.json and adds the sound to out/adaptive-hz-vertical-<lang>.mp4.
import { readFileSync, writeFileSync, renameSync } from 'node:fs';
import { spawnSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const out = fileURLToPath(new URL('./out/', import.meta.url)), lang = process.argv[2] || 'en', name = 'adaptive-hz-vertical' + (process.env.CUT ? '-' + process.env.CUT : '');
const cues = JSON.parse(readFileSync(`${out}${name}-cues.json`));
// A shot that is not in this cut has no time (NaN), and a sound without a time is not played.
const at = shot => cues.shots.find(s => s.name === shot)?.start ?? NaN;
const SR = 48000, n = Math.round(SR * cues.duration), L = new Float32Array(n), R = new Float32Array(n), W = new Float32Array(n);

/* ---------- instruments ---------- */
let seed = 11; const rnd = () => (seed = (seed * 16807) % 2147483647) / 1073741823.5 - 1;
const hz = m => 440 * 2 ** ((m - 69) / 12), sin = (f, t) => Math.sin(2 * Math.PI * f * t);
function add(t0, d, f, { g = .2, pan = 0, wet = .15 } = {}) {
  const s = Math.round(t0 * SR), l = g * (1 - Math.max(0, pan)), r = g * (1 + Math.min(0, pan));
  for (let i = Math.max(0, -s); i < d * SR && s + i < n; i++) { const v = f(i / SR) * Math.min(1, (d * SR - i) / 400); L[s + i] += v * l; R[s + i] += v * r; W[s + i] += v * g * wet; }
}
const pluck = (t, m, g = .1, pan = 0, wet = .35) => { const f = hz(m); add(t, .9, x => (sin(f, x) + .4 * sin(f * 2, x) * Math.exp(-x * 9) + .2 * sin(f * 3, x) * Math.exp(-x * 18)) * Math.exp(-x * 6.5) * Math.min(1, x * 400), { g, pan, wet }); };
const bell = (t, m, g = .14, pan = 0) => { const f = hz(m); add(t, 1.3, x => (sin(f, x) + .35 * sin(f * 4, x) * Math.exp(-x * 20)) * Math.exp(-x * 4.5) * Math.min(1, x * 500), { g, pan, wet: .55 }); };
const bass = (t, m, d, g = .24) => { const f = hz(m); add(t, d, x => (sin(f, x) + .35 * sin(f * 2, x) + .12 * sin(f * 3, x)) * Math.min(1, x * 120) * Math.exp(-x * 2), { g, wet: 0 }); };
const pad = (t, notes, d, g = .024) => notes.forEach((m, k) => { const f = hz(m); add(t, d, x => (sin(f * 1.002, x) + sin(f * .998, x) + .25 * sin(f * 2, x)) * Math.min(1, x / .4) * Math.min(1, (d - x) / .5), { g, pan: k % 2 ? .35 : -.35, wet: .6 }); });
const noise = (t, d, env, g, from, to, o) => { let y = 0, z = 0; add(t, d, x => { const c = from + (to - from) * x / d; y += c * (rnd() - y); z += c * .25 * (y - z); return (y - z) * env(x); }, { g, ...o }); };
const kick = (t, g = .42) => add(t, .3, x => Math.sin(2 * Math.PI * (47 * x + 5 * (1 - Math.exp(-x * 26)))) * Math.exp(-x * 13), { g, wet: 0 });
const hat = (t, g = .05) => noise(t, .06, x => Math.exp(-x * 70), g * 2, .95, .95, { pan: .3, wet: .05 });
const snap = (t, g = .1) => { for (const d of [0, .012]) noise(t + d, .14, x => Math.exp(-x * 38), g, .6, .4, { wet: .35 }); };
const whoosh = (t, d = .5, g = .14) => noise(t, d, x => Math.sin(Math.PI * Math.min(1, x / d)) ** 2, g, .03, .3, { wet: .25 });
const tap = (t, g = .3) => { add(t, .07, x => sin(1500 * Math.exp(-x * 18), x) * Math.exp(-x * 75), { g, wet: .1 }); add(t, .06, x => sin(210, x) * Math.exp(-x * 60), { g: g * .9, wet: 0 }); };
const chime = (t, notes, gap = .08, g = .13) => notes.forEach((m, i) => bell(t + i * gap, m, g));

/* ---------- music: 120 beats a minute, every scene starts on a beat ---------- */
const SHAPE = { Fm: [42, [54, 57, 61, 64]], D: [38, [50, 54, 57, 61]], A: [45, [57, 61, 64, 69]], E: [40, [52, 56, 59, 64]], Bm: [47, [54, 59, 62, 66]], Cm: [37, [52, 56, 61, 64]] };
const SONG = { dark: ['Fm', 'D', 'Bm', 'E'], show: ['A', 'E', 'Fm', 'D'], setup: ['D', 'E', 'Fm', 'A', 'D', 'E', 'Cm', 'Fm', 'Bm', 'E', 'A', 'D'], use: ['A', 'E', 'Fm', 'D', 'A', 'E', 'D', 'E'] };
const PICK = [[0, 2, 3, 2, 1, 2, 3, 1], [3, 1, 2, 0, 3, 2, 1, 2], [0, 1, 2, 3, 2, 3, 1, 2]];
// beat, note: four bars, and an answer to them
const TUNE = [[[0, 73], [1.5, 71], [2.5, 69], [4, 71], [5.5, 68], [8, 69], [9.5, 73], [10.5, 76], [12, 74], [13.5, 73]], [[0, 76], [1.5, 73], [3, 76], [4, 71], [7, 73], [8, 74], [9.5, 73], [10.5, 69], [12, 71], [14, 68]]];
const A = at('touch'), D = at('open-app') || at('list'), B = at('intro') || D, N = at('saving'), E = at('app'), P = at('supported') || E, Z = at('studio');
// kind of music by time: 0 sparse, 1 steady, 2 full
const level = t => t < A ? 0 : t < B ? 2 : t < D ? 1 : t < N ? 2 : t < P ? 0 : t < E ? 1 : 2;
// In the setup every step adds something: 1 no drums, 2 kick, 3 hats and another figure, 4 a break, 5 everything.
const step = t => ['apk', 'open', 'store', 'grant', 'background'].filter(x => t >= at(x)).length;
for (let b = 0; b < Z * 2; b++) {
  const t = b / 2, v = level(t), part = t < A || (t >= N && t < P) ? [0, 'dark'] : t < B ? [A, 'show'] : t < D ? [B, 'setup'] : t < N ? [D, 'use'] : [t < E ? P : E, 'show'];
  const beat = (t - part[0]) * 2, bar = Math.floor(beat / 4), line = SONG[part[1]], [root, c] = SHAPE[line[bar % line.length]], first = beat % 4 === 0;
  const s = part[1] === 'setup' ? step(t) : 9, drums = s === 2 || s === 3 || s === 5 || s === 9, hats = s === 3 || s === 5 || s === 9, figure = s === 3 ? 2 : Math.floor(bar / 4) % 2, reveal = t >= at('thats') && t < A;
  if (first) pad(t, c.map(m => m + 12), Math.min(2.3, [A, B, D, N, P, E, Z].find(x => x > t) + .3 - t), v ? .02 : .026);
  if (reveal) continue;
  if (v === 0) { if (first) bass(t, root, 1.4, .17); if (beat % 2 === 0) { kick(t, .16); kick(t + .16, .1); } pluck(t, c[beat % 4] + 12, .045, b % 2 ? .3 : -.3); continue; }
  if (drums && beat % 2 === 0) kick(t, v === 2 ? .42 : .32);
  if (beat % 2 && (v === 2 || s === 5)) snap(t, v === 2 ? .1 : .06);
  if (beat % 2 === 0) bass(t, root, .48, v === 2 ? .24 : .19);
  if (drums && beat % 4 === 3) bass(t + .25, root + 7, .24, .15);
  for (let h = 0; h < 2; h++) { const e = (beat % 4) * 2 + h; pluck(t + h * .25, c[PICK[figure][e]] + 12, v === 2 ? .07 : .05, e % 2 ? .3 : -.3); if (hats) hat(t + h * .25, (h ? .045 : .022) * (v === 2 ? 1.2 : .8)); }
}
for (const [from, to] of [[D, N], [E, Z]]) for (let s = from, i = 0; s < to; s += 8, i++) for (const [beat, m] of TUNE[i % 2]) if (s + beat / 2 < to - .2) bell(s + beat / 2, m, .07, .15);

/* ---------- effects at the exact moments of the picture ---------- */
cues.taps.forEach((t, i) => { const near = Math.min(t - (cues.taps[i - 1] ?? -9), (cues.taps[i + 1] ?? 999) - t); tap(t, near < .3 ? .15 : .28); });
for (const [t, now, before] of cues.rate) if (t !== N) {   // at N the video goes back to the other phone
  const up = now > before; bell(t, up ? 76 : 73, .1, -.1); bell(t + .07, up ? 81 : 69, .1, .1); }
whoosh(at('hook') + 2.5, .5, .1);
// The battery of the day: notes fall while it drains.
for (const [s, to] of [[at('always-90'), 7], [N, 5]]) for (let i = 0; i < to; i++) pluck(s + .25 + i * .24, 78 - i * 2 - (i > 3), .07, .2);
// The slowed comparison can be heard too: nine steps on the left, six on the right.
for (const [rate, m, pan] of [[90, 81, -.6], [60, 69, .6]]) for (let k = 1; k <= Math.floor(590 / 5400 * rate); k++) pluck(at('compare') + .35 + 2.7 * k / (590 / 5400 * rate), m, .09, pan, .2);
bell(at('wanted') + .28, 76, .13, -.2); bell(at('wanted') + 1.58, 69, .13, .2);
noise(at('thats') - 1.3, 1.3, x => (x / 1.3) ** 2.4, .16, .05, .4, { wet: .2 }); kick(at('thats') + .05, .5); bass(at('thats') + .05, 42, 2, .25); chime(at('thats') + .1, [69, 73, 76, 81], .09, .14);
// Each setup step is announced a little higher.
['apk', 'open', 'store', 'grant', 'background'].forEach((x, i) => { const t = at(x); whoosh(t - .1, .45, .11); chime(t + .08, [[61, 66], [62, 69], [64, 69], [66, 73], [68, 76]][i], .09, .11); });
for (let i = 0; i < 5; i++) pluck(at('intro') + .2 + i * .22, [66, 69, 73, 76, 78][i], .08, 0);
chime(at('done') + .1, [73, 78], .08, .1); chime(at('running') + .1, [73, 78], .08, .1); chime(at('granted') + .1, [73, 76, 81], .07, .12); chime(at('ready') + .12, [69, 73, 76, 81, 85], .08, .14);
for (let i = 0; i < 14; i++) tap(at('computer') + .42 + i * .064, .05 + .02 * (i % 3));
for (const x of ['open-app', 'minimum', 'list', ...(process.env.CUT ? ['game', 'feed'] : []), 'delay', 'pick', 'saving', 'supported', 'community', 'app']) whoosh(at(x) - .1, .42, .11);
[.35, 2.7, 5].forEach((d, i) => bell(at('supported') + d + .05, 69 + [0, 4, 7][i], .11));
[.3, 2.1, 2.4, 2.7, 3, 3.7].forEach((d, i) => bell(at('community') + d + .05, [66, 69, 71, 73, 76, 81][i], .1, (i % 3 - 1) * .3));
chime(E + .15, [69, 73, 76], .07, .12); bell(E + 1.65, 81, .11);
// AlpWare Studio, the same signature as in the other videos: A, W, name
whoosh(Z - .1, .6, .2); pad(Z + .1, [48, 55, 60, 64], 2.8, .045); bass(Z + .35, 36, 2.2, .26); bell(Z + .4, 67, .17, -.2); bell(Z + .65, 72, .17, .2); bell(Z + 1.05, 79, .2);

/* ---------- room, limit, file ---------- */
function room(combs) {
  const o = new Float32Array(n);
  for (const [d, g] of combs) { const b = new Float32Array(Math.round(d * SR)); let lp = 0; for (let i = 0; i < n; i++) { const j = i % b.length, y = b[j]; lp += .45 * (y - lp); b[j] = W[i] + lp * g; o[i] += y * .25; } }
  for (const size of [964, 332]) { const b = new Float32Array(size); for (let i = 0; i < n; i++) { const j = i % size, y = b[j], x = o[i]; b[j] = x + y * .6; o[i] = y - b[j] * .6; } }
  return o;
}
const rl = room([[.0297, .84], [.0371, .82], [.0411, .8], [.0437, .79]]), rr = room([[.0307, .84], [.0359, .82], [.0421, .8], [.0449, .79]]);
const wav = Buffer.alloc(44 + n * 4); wav.write('RIFF', 0); wav.writeUInt32LE(36 + n * 4, 4); wav.write('WAVEfmt ', 8);
wav.writeUInt32LE(16, 16); wav.writeUInt16LE(1, 20); wav.writeUInt16LE(2, 22); wav.writeUInt32LE(SR, 24); wav.writeUInt32LE(SR * 4, 28); wav.writeUInt16LE(4, 32); wav.writeUInt16LE(16, 34); wav.write('data', 36); wav.writeUInt32LE(n * 4, 40);
for (let i = 0; i < n; i++) { const fade = Math.min(1, (n - i) / (SR * .5)); wav.writeInt16LE(Math.round(Math.tanh((L[i] + rl[i]) * 1.1) * .9 * fade * 32767), 44 + i * 4); wav.writeInt16LE(Math.round(Math.tanh((R[i] + rr[i]) * 1.1) * .9 * fade * 32767), 46 + i * 4); }
const sound = `${out}${name}.wav`, film = `${out}${name}-${lang}.mp4`, mixed = film.replace('.mp4', '-sound.mp4');
writeFileSync(sound, wav); console.log(sound);
if (process.argv[3] === 'wav') process.exit();

const run = (...a) => { const r = spawnSync('ffmpeg', ['-hide_banner', '-y', ...a], { encoding: 'utf8' }); if (r.status) throw new Error(r.stderr); return r.stderr; };
const target = 'loudnorm=I=-14:TP=-1.5:LRA=11', limit = 'alimiter=limit=0.8:level=false', m = JSON.parse(run('-i', sound, '-af', `${limit},${target}:print_format=json`, '-f', 'null', '-').match(/\{[^{}]*\}/)[0]);
run('-i', film, '-i', sound, '-map', '0:v', '-map', '1:a', '-c:v', 'copy', '-af', `${limit},${target}:measured_I=${m.input_i}:measured_TP=${m.input_tp}:measured_LRA=${m.input_lra}:measured_thresh=${m.input_thresh}:offset=${m.target_offset},aresample=${SR}`, '-c:a', 'aac', '-b:a', '256k', '-movflags', '+faststart', mixed);
renameSync(mixed, film); console.log(film);
