// Time and movement of the vertical video. Every moment is a pure function of the time in seconds.
import * as ui from './ui.js';
import * as v from './vertical-ui.js';
import { S, T } from './ui.js';
import { FRAMES, K, RATES, TWO, C, ease, out, finger, gauge, caption, steps, camera, wanted, compare, checklist, terminal, supported, community, appCard, studio, apps, setup, dash, bar, feed, WALL, CREAM } from './vertical.js';

const lerp = (a, b, p) => a + (b - a) * p;
const clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x));

/* ---------- fingers ---------- */
let heard = null;   // collects the taps of a shot for the sound
const touchAt = (target, pos, opacity, scale) => opacity <= 0 ? '' : finger(target, pos).replace('></div>', ` style="opacity:${opacity.toFixed(3)};transform:scale(${scale.toFixed(3)})"></div>`);
// One tap: the finger arrives, presses at the given second and leaves.
function tap(t, at, target, pos, quick) {
  heard?.add(at);
  const press = ease(t, at - .1, .1) - ease(t, at + .03, .14), lead = quick ? .1 : .34;
  return touchAt(target, pos, ease(t, at - lead, quick ? .06 : .18) - ease(t, at + .12, quick ? .06 : .16), 1.14 - .32 * press);
}
// Scrolling: the list follows the finger and coasts after the release. swipes: [down, up, distance in dp]
function drag(t, base, swipes, x = 215, y0 = 350) {
  let scroll = base, over = '';
  for (const [down, up, by] of swipes) {
    const p = clamp((t - down - .08) / (up - down - .08)), moved = by * p * p * (1.5 - .5 * p);
    scroll += moved + (t > up ? 1.5 * by / (up - down) / 5.5 * (1 - Math.exp(-(t - up) * 5.5)) : 0);
    over += touchAt(`${x},${(y0 - moved).toFixed(1)}`, undefined, ease(t, down - .16, .14) - ease(t, up, .14), 1.14 - .24 * (ease(t, down - .06, .1) - ease(t, up, .1)));
  }
  return { scroll, over, on: swipes.some(([a, b]) => t >= a && t < b) };
}
// The gauge of the app itself: high from the touch until two seconds after it.
function adaptive(t, touches, { high = 90, low = 60, delay = 2, start = false } = {}) {
  let g = { hz: start ? high : low, high };
  for (const [a, b] of touches) {
    if (t >= a && t < b) return { hz: high, touch: true, high };
    if (t >= b) g = t < b + delay ? { hz: high, wait: (t - b) / delay, high } : { hz: low, high };
  }
  return g;
}

/* ---------- shots ---------- */
const still = name => { const f = FRAMES.find(x => x[1] === name)[2](); return f.phone ? { ...f, phone: { ...f.phone, over: (f.phone.over || '').replace(/<div class="finger"[^>]*><\/div>/g, '') } } : f; };
// The afternoon goes on after the widget.
const CLOCK = { list: '4:05', 'game-rule': '4:05', game: '4:06', 'reader-rule': '4:20', reader: '4:21', feed: '4:30', delay: '4:31', pick: '4:45', 'touch-80': '4:46' };
// A shot starts from its still frame; move(t, frame) returns what changes.
const shot = (name, len, move = () => ({}), opt = {}) => ({ name, len, ...opt, spec: t => { const f = still(name), r = { ...f, ...move(t, f) }; return CLOCK[name] && r.phone ? { ...r, phone: { ...r.phone, time: CLOCK[name] } } : r; } });
const on = (f, change) => ({ phone: { ...f.phone, ...change } });
const tapped = (at, target, pos) => (t, f) => on(f, { over: f.phone.over + tap(t, at, target, pos) });

function day(t, until, clock = [480, 1300]) {   // the hours of a day run past: 8:00 AM to 9:40 PM
  const p = ease(t, .1, 1.9), m = Math.round(lerp(...clock, p)), h = Math.floor(m / 60), mm = String(m % 60).padStart(2, '0');
  return { time: `${(h + 11) % 12 + 1}:${mm}`, clock: `${(h + 11) % 12 + 1}:${mm} ${h < 12 ? 'AM' : 'PM'}`, battery: Math.round(lerp(100, until, p)) };
}
const today = (until, hz) => (t, f) => { const d = day(t, until); return { gauge: { hz, clock: d.clock, battery: d.battery }, ...on(f, { time: d.time, battery: d.battery }) }; };

const SWIPE1 = [[.5, 1.15, 230], [1.5, 2.6, 210], [5.9, 6.95, 220]], first = t => { const d = drag(t, 60, SWIPE1); return { gauge: adaptive(t, [[.5, 2.6], [5.9, 6.95]]), phone: feed(d.scroll, d.over) }; };
const SWIPE2 = [[.25, .8, 220], [1.1, 1.85, 240]], DAY = [[-1, 1.85]];
const reading = t => { const d = drag(t, 60, SWIPE2); return { gauge: adaptive(t, DAY), phone: feed(d.scroll, d.over) }; };
const S24 = [[.35, 1, 200], [1.2, 1.7, 190]];

const list = (game, over, f) => on(f, { body: ui.perApp({ apps: apps(game) }), over });
const rates = (picked, over, scroll = 0) => dash({ mode: 'adaptive', twoRates: null, picked }, over, scroll);
const wake = t => ease(t, 0, .2);
const TAPS = [.5, .74, .98, 1.22, 1.46, 1.7, 1.94], DIGITS = '482915', KEYS = [.55, .76, .97, 1.18, 1.39, 1.6];

const ALL = [
  /* 1 */ shot('hook', 5, t => { const d = drag(t, 30, [[-.3, .5, 170], [.72, 1.4, 200]]); return { lines: [1.3, 2.6], gauge: { hz: 90, touch: t < 1.4 }, phone: { ...feed(d.scroll, d.over), time: '7:58' } }; }),
  /* 2 */ shot('two-choices', 3.4, (t, f) => on(f, { time: '7:59' })),
  shot('always-90', 4.6, today(18, 90)),
  /* 3 */ shot('always-60', 2.3, (t, f) => ({ gauge: { hz: t < 1.05 ? 90 : 60, touch: t > 1 && t < 1.25 }, ...on(f, { body: v.displayRates(t < 1.05 ? 'high' : 'standard'), over: tap(t, 1, 'standard', [.86, .6]) }) })),
  shot('compare', 3.7, t => ({ art: compare(t) })),
  /* 4 */ shot('wanted', 3.6, t => ({ art: wanted(t) })),
  shot('thats', 2.4, t => ({ art: `<div style="opacity:${ease(t, .05, .2)};transform-origin:540px 800px;transform:scale(${lerp(.82, 1, out(t, .05, .6))})">${still('thats').art}</div>` })),
  /* 5 */ shot('touch', 2.6, first),
  shot('let-go', 5.4, t => first(t + 2.6), { join: true }),
  /* 6 */ shot('intro', 3, t => ({ art: checklist(t) })),
  /* 7 */ shot('apk', 2.6, (t, f) => ({ pan: 48, ...on(f, { body: ui.releasePage({ pressed: t > .95 && t < 1.3 }), over: ui.snack(ease(t, 1.35, .2)) + tap(t, .95, 'apk', [.8, .5]) + tap(t, 2.1, 'snack-open') }) })),
  shot('browser', 1.9, (t, f) => on(f, { body: v.unknownApps(ease(t, 1, .15)), over: tap(t, 1, 'source', [.9, .5]) })),
  shot('install', 2.5, (t, f) => on(f, { over: ui.installDialog(1, t > 1.2) + tap(t, .95, 'install') + tap(t, 2, 'install') })),
  /* 8 */ shot('open', 1.8, tapped(1.25, 'acc-btn', [.82, .5])),
  shot('installed-apps', 2.3, tapped(1.75, 'app-entry', [.84, .5])),
  shot('restricted', 2, (t, f) => ({ pan: lerp(0, 210, ease(t, .6, .4)), ...on(f, { over: ui.restrictedDialog(ease(t, .7, .18)) + tap(t, .6, 'service', [.9, .5]) + tap(t, 1.6, 'restricted-ok') }) })),
  shot('app-info', 1.5, tapped(1, 'app-info', [1.05, .55])),
  shot('allow-restricted', 2, (t, f) => on(f, { over: ui.overflow(ease(t, .65, .12)) + tap(t, .6, 'more') + tap(t, 1.5, 'allow', [.9, 1.02]) })),
  shot('allow-service', 2.4, (t, f) => ({ pan: lerp(0, 190, ease(t, .6, .4) - ease(t, 1.75, .4)), ...on(f, { body: ui.accessibilityPage(ease(t, 1.7, .18)), over: ui.allowDialog(ease(t, .7, .18) - ease(t, 1.68, .14)) + tap(t, .6, 'service', [.9, .5]) + tap(t, 1.5, 'allow-service') }) })),
  shot('done', 1),
  /* 9 */ shot('store', 1.7, tapped(1.1, 'store-install', [.8, .5])),
  shot('build-number', 2.7, (t, f) => { const n = TAPS.filter(x => t >= x).length; return on(f, { over: (n > 2 ? v.wideToast(n > 6 ? T.vertical.developer : n === 6 ? T.vertical.buildToast.replace('3 steps', '1 step') : T.vertical.buildToast.replace('3', 7 - n), 432) : '') + TAPS.map(x => tap(t, x, 'build', [.82, .5], true)).join('') }); }),
  shot('wireless', 2, (t, f) => on(f, { body: v.wirelessDebugging(ease(t, 1.1, .15)), over: tap(t, 1.1, 'wireless', [.9, .5]) })),
  shot('pairing', 1.3, tapped(.85, 'pairing', [.8, .6])),
  shot('notifications', 1.3, tapped(.85, 'notify', [.84, .5])),
  shot('pair-device', 1.3, tapped(.85, 'pair', [.87, .55])),
  shot('pair-code', 1.6),
  shot('reply', 2.9, (t, f) => { const n = KEYS.filter(x => t >= x).length, k = KEYS.findIndex(x => t >= x && t < x + .12); return on(f, { over: v.notification(DIGITS.slice(0, n)) + v.keypad(k < 0 ? '' : DIGITS[k]) + KEYS.map((x, i) => tap(t, x, 'k-' + DIGITS[i], undefined, true)).join('') + tap(t, 2.3, 'send') }); }),
  shot('start', 1.3, tapped(.85, 'start', [.8, .6])),
  shot('running', 1.1),
  shot('grant-access', 1.9, tapped(1.25, 'shizuku-btn', [.85, .5])),
  shot('allow-access', 1.9, tapped(1.1, 'always', [.84, .5])),
  /* 10 */ shot('grant', 1.9, tapped(1.25, 'grant', [.82, .5])),
  shot('granted', 1.5),
  shot('computer', 2.6, t => ({ art: terminal(t) })),
  /* 11 */ shot('background', 2.8, (t, f) => { const bat = t > .7, usage = t > 1.35, stab = t > 2.1; return { pan: lerp(150, 275, ease(t, .8, .9)), phone: setup({ acc: true, adb: true, shizuku: true, bat, usage, stab }, 610, (bat ? '' : tap(t, .62, 'bat-btn', [.82, .5])) + (bat && !usage ? tap(t, 1.27, 'usage-btn', [.82, .5]) : '') + (usage ? tap(t, 2.02, 'stab-btn', [.82, .5]) : '')) }; }),
  shot('continue', 1.5, tapped(.95, 'continue', [.82, .5])),
  shot('quick-access', 2.6, (t, f) => on(f, { over: v.quickAccess({ tileAdded: t > .78, widgetAdded: t > 1.38 }) + tap(t, .7, 'add-tile', [.82, .5]) + tap(t, 1.3, 'add-widget', [.82, .5]) + tap(t, 2.1, 'sheet-done', [.82, .5]) })),
  shot('ready', 2.1),
  /* 12 */ shot('open-app', 1.7, (t, f) => ({ gauge: adaptive(t, [[1.15, 9]]), ...on(f, { over: tap(t, 1.15, 'h-feed', [.84, .5]) }) })),
  shot('scroll', 1.85, reading),
  shot('read', 3.1, t => reading(t + 1.85), { join: true }),
  shot('video', 3.1, (t, f) => on(f, { body: v.video(T.vertical.videoApp.subtitles[t < 1.6 ? 0 : 1], 42 + t * .25) })),
  shot('subtitle', 2.25, (t, f) => on(f, { body: v.video(T.vertical.videoApp.subtitles[t < 1.1 ? 1 : 2], 42.78 + t * .25) }), { join: true }),
  /* 13 */ shot('minimum', 2.8, (t, f) => { const d = drag(t, 0, [[1.6, 2.5, 110]]), min = ease(t, .98, .15), touch = (t >= .9 && t < 1.15) || d.on; return { gauge: t < .9 ? { hz: 90, wait: .2 + t / 2 } : { hz: t < 1 ? 90 : 60, touch }, phone: { ...dash({ mode: t < .98 ? 'adaptive' : 'min', sel: { adaptive: 1 - min, min, max: 0 } }, tap(t, .9, 'mode-min', [.95, .98]) + d.over, d.scroll), time: '3:30' } }; }),
  shot('maximum', 2.5, (t, f) => { const max = ease(t, .98, .15), hz = t < .98 ? 60 : 90; return { gauge: { hz, touch: t >= .9 && t < 1.15 }, phone: { ...dash({ mode: t < .98 ? 'min' : 'max', sel: { adaptive: 0, min: 1 - max, max } }, tap(t, .9, 'mode-max', [.8, .98]), 0), time: '3:31' } }; }),
  shot('widget', 2.7, (t, f) => ({ gauge: t < 1.2 ? { hz: 90 } : adaptive(t, [[1.2, 1.42]]), ...on(f, { body: v.home({ withWidget: true, mode: t < 1.28 ? 'max' : 'adaptive' }), over: tap(t, 1.2, 'w-adaptive', [.95, .98]) }) })),
  /* 14 */ shot('list', 1.8, tapped(1.25, 'app-game', [.62, .6])),
  shot('game-rule', 2.4, (t, f) => list('def', ui.profileDialog('game', t < .9 ? 'def' : 'max', 1, TWO) + tap(t, .85, 'opt-max', [.925, .5]) + tap(t, 1.8, 'apply', [.86, .85]), f)),
  shot('game', 2, (t, f) => on(f, { body: v.game(1 + t * 300, 205 + 62 * Math.sin(t * 2.2)) })),
  shot('reader-rule', 2.9, (t, f) => { const p = ease(t, .62, .18); return { pan: lerp(0, 196, ease(t, .55, .4)), ...list('max', ui.profileDialog('reader', t < 1.4 ? 'def' : 'min', p, TWO).repeat(p > 0 ? 1 : 0) + (p < .5 ? tap(t, .55, 'app-reader', [.62, .6]) : tap(t, 1.35, 'opt-min', [.925, .5]) + tap(t, 2.3, 'apply', [.86, .85])), f) }; }),
  shot('reader', 1.9, (t, f) => { const p = ease(t, .55, .35), d = touchAt(`${lerp(340, 110, ease(t, .5, .4))},330`, undefined, ease(t, .32, .14) - ease(t, .95, .14), .95); return { gauge: { hz: 60, touch: t > .42 && t < .98 }, ...on(f, { body: `<div style="position:relative;width:822.86px;display:flex;transform:translateX(${-411.43 * p}px)"><div style="width:411.43px">${v.reader(0)}</div><div style="width:411.43px">${v.reader(1)}</div></div>`, over: d }) }; }),
  shot('feed', 2, t => { const d = drag(t, 200, [[.3, .95, 210], [1.15, 1.8, 210]]); return { gauge: adaptive(t, [[.3, 1.8]]), phone: feed(d.scroll, d.over) }; }),
  /* 15 */ shot('delay', 5, (t, f) => { const p = ease(t, 1.1, 1), x = lerp(5, 3, p); return on(f, { body: ui.settings({ shizuku: true, battery: true, stability: 1, delay: p === 1 ? 3 : x }), over: touchAt('handle', undefined, ease(t, .6, .2) - ease(t, 2.5, .2), 1.14 - .24 * (ease(t, .85, .1) - ease(t, 2.4, .1))) }); }),
  /* 16 */ shot('pick', 4.4, (t, f) => { const a = ease(t, .78, .16) - ease(t, 2.02, .14), b = ease(t, 2.72, .16) - ease(t, 3.82, .14), one = t > 1.9 ? 80 : 0, two = t > 3.7 ? 30 : 0;
    const open = (label, chosen, p) => p <= 0 ? '' : `<div style="position:absolute;inset:0;z-index:8;opacity:${p}">${v.rateDialog(label, RATES, chosen)}</div>`;
    return { phone: rates([one, two], open(S.custom_adaptive_target_label, one || null, a) + open(S.custom_adaptive_idle_label, two || null, b) + (t < 1.2 ? tap(t, .7, 'rate-touch', [.8, .5]) : t < 2.2 ? tap(t, 1.85, 'rate-80', [.85, .5]) : t < 3 ? tap(t, 2.65, 'rate-idle', [.8, .5]) : tap(t, 3.65, 'rate-30', [.85, .5]))) }; }),
  shot('touch-80', 4.6, t => { const d = drag(t, 200, S24); return { gauge: adaptive(t, [[.35, 1.7]], { high: 80, low: 30 }), phone: feed(d.scroll, d.over) }; }),
  /* 17 */ shot('saving', 5.3, today(26, 60)),
  shot('slowed', 3.7, t => { const d = drag(t, 30, [[.1, .7, 190]]); return { gauge: adaptive(t, [[-1, .7]]), phone: { ...feed(d.scroll, d.over), time: '9:41', battery: 26 } }; }),
  /* 18 */ shot('supported', 11, t => ({ art: supported(t) })),
  /* 19 */ shot('community', 5.6, t => ({ lines: [.1, 1.9], art: community(t) })),
  shot('send-result', 3.4, tapped(2.3, 'device', [.84, .5])),
  /* 20 */ shot('app', 5, t => ({ art: appCard(t) })),
  /* 21 */ shot('studio', 3, t => ({ art: studio(t) })),
];
// CUT=short: the 41-second version. It uses the same shots, some with another length or a small change.
// The rule is chosen on screen before its result, so nobody thinks the app sets 90 Hz in games by itself.
const CUTS = { short: [['hook'], ['wanted'], ['thats'], ['touch'], ['let-go'],
  ['list', 2], ['game-rule', 2.5, s => t => ({ ...s.spec(t), title: C('game').split(/(?<=\.) /)[0] })], ['game', 2], ['feed', 2.5, s => t => s.spec(t - .4)],
  ['saving', 5], ['app'], ['studio']] };
const cut = CUTS[new URLSearchParams(globalThis.location?.search).get('cut')];
export const SHOTS = cut ? cut.map(([name, len, change]) => { const s = ALL.find(x => x.name === name); return { ...s, len: len || s.len, spec: change ? change(s) : s.spec }; }) : ALL;
let at = 0;
for (const s of SHOTS) { s.start = at; at = Math.round((at + s.len) * 1000) / 1000; }
export const DURATION = at;

/* ---------- what the sound needs, and when the gauge changes ---------- */
let changes = [];
export function cues() {
  const taps = [], rate = [], rings = [];
  for (const s of SHOTS) {
    heard = new Set(); s.spec(0); for (let t = 0; t < s.len; t += .05) s.spec(t);
    for (const x of heard) taps.push(+(s.start + x).toFixed(3)); heard = null;
  }
  let last, waiting = false;
  for (let i = 0; i < DURATION * 60; i++) {
    const s = SHOTS.findLast(x => i / 60 >= x.start - 1e-6), g = s.spec(i / 60 - s.start).gauge;
    if (g && last && g.hz !== last) rate.push([i / 60, g.hz, last]);
    const w = g?.wait != null; if (w && !waiting) rings.push(i / 60); waiting = w; last = g?.hz;
  }
  changes = rate.map(x => x[0]);
  return { duration: DURATION, taps: taps.sort((a, b) => a - b), rate, rings, shots: SHOTS.map(({ name, start, len }) => ({ name, start, len })) };
}

/* ---------- one moment: the shot and its transition from the one before ---------- */
const place = f => f.step ? (f.sub ? 640 : 580) : f.gauge ? 690 : 520;
const css = (opacity, y = 0) => `opacity:${opacity.toFixed(3)}${y ? `;transform:translateY(${y.toFixed(1)}px)` : ''}`;
const layer = (f, html, style = '') => `<div class="layer ${f.bg || ''}"${style ? ` style="${style}"` : ''}>${html}</div>`;
export function html(time) {
  const i = Math.max(0, SHOTS.findLastIndex(x => time >= x.start - 1e-6)), s = SHOTS[i], t = time - s.start, f = s.spec(t);
  const before = SHOTS[i - 1], p = before && t < .7 ? before.spec(before.len) : null;
  let h = '';
  // background
  h += p && (p.bg || '') !== (f.bg || '') ? `<div class="back ${p.bg || ''}"></div><div class="back ${f.bg || ''}" style="opacity:${ease(t, 0, .4)}"></div>` : `<div class="back ${f.bg || ''}"></div>`;
  // phone: both screens move with the same camera while the new one fades in
  const go = p ? ease(t, 0, .4) : 1, top = place(f), pan = f.pan || 0;
  if (f.phone && p?.phone) {
    const y = lerp(place(p), top, go), c = lerp(p.pan || 0, pan, go), show = s.join ? 1 : ease(t, 0, .2);
    if (show < 1) h += layer(p, camera(y, c, p.phone));
    h += layer(f, camera(y, c, f.phone), show < 1 ? css(show) : '');
  } else if (f.phone) h += layer(f, camera(top, pan, f.phone), p ? css(ease(t, 0, .15), 900 * (1 - out(t, 0, .6))) : '');
  else if (p?.phone && t < .3) h += layer(p, camera(place(p), p.pan || 0, p.phone), css(1 - ease(t, .05, .2), 500 * ease(t, 0, .3)));
  if (p?.art && t < .2) h += layer(p, p.art, css(1 - ease(t, 0, .16)));
  if (f.art) h += layer(f, f.art);
  // texts
  const swap = (key, draw, y = 24) => {
    const a = p && p[key] !== undefined && draw(p, before.len), b = f[key] !== undefined && draw(f, t), same = a && a === b;
    if (a && !same && t < .15) h += layer(p, a, css(1 - ease(t, 0, .13)));
    if (b) h += layer(f, b, same || !p || (key === 'title' && f.lines) ? '' : t < .5 ? css(ease(t, .08, .22), y * (1 - out(t, .08, .4))) : '');
  };
  swap('title', (x, at) => x.title ? caption(x, x.step ? 306 : 220, at) : '');
  if (f.step) h += layer(f, steps(f.step), p && !p.step ? css(ease(t, .05, .25)) : '');
  else if (p?.step && t < .15) h += layer(p, steps(p.step), css(1 - ease(t, 0, .13)));
  if (f.gauge) { const last = changes.findLast(x => x <= time + 1e-6); h += layer(f, gauge({ ...f.gauge, pop: last == null ? 1 : out(time, last, .35) }), p && !p.gauge ? css(ease(t, .05, .25), 30 * (1 - out(t, .05, .4))) : ''); }
  else if (p?.gauge && t < .15) h += layer(p, gauge(p.gauge), css(1 - ease(t, 0, .13)));
  swap('tag', x => x.tag ? `<div class="tagname">${x.tag}</div>` : '', 0);
  swap('note', x => x.note ? `<div class="legal">${ui.esc(x.note)}</div>` : '', 0);
  return `<div class="stage moving">${h}</div>`;
}
export function uniqueFrames(fps, from, to) { let last, first = from; const r = []; for (let i = from; i < to; i++) { const h = html(i / fps); if (h !== last) { last = h; first = i; } r.push(first); } return r; }
