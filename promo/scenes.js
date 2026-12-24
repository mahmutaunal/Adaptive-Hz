// The shots of the video. Every shot is a pure function of its own time in seconds,
// so any frame can be rendered alone and always looks the same.
import * as ui from './ui.js';
import { icon, esc, T } from './ui.js';

const S = k => ui.S[k];
const clamp = (x, a = 0, b = 1) => Math.min(b, Math.max(a, x));
const ease = (t, from, len = .45) => { const x = clamp((t - from) / len); return x * x * (3 - 2 * x); };
const lerp = (a, b, p) => a + (b - a) * p;

const CHAPTERS = ['what', 'install', 'setup', 'use', 'best'];
const PHONE = { x: 1130, y: 84, scale: 1.6 };

/* ---------- parts ---------- */
const caption = ({ chapter, step, title, body, soft, extra = '' }) =>
  `<div class="chapter">${step ? `<b>${step}</b>` : ''}${esc(T.chapters[chapter])}</div>
    <h1>${esc(title)}</h1>${body ? `<p>${esc(body)}</p>` : ''}${soft ? `<p class="soft">${esc(soft)}</p>` : ''}${extra}`;
const row = ({ ic, name, text, hz, cls = '', bg, p = 1 }) =>
  `<div class="mode panel ${cls}"${p < 1 ? ` style="opacity:${p}"` : ''}><div class="ic"${bg ? ` style="background:${bg};border-radius:50%"` : ''}>${icon(ic, 40)}</div>
    <div class="grow"><strong>${esc(name)}</strong><span>${esc(text)}</span></div>${hz ? `<b class="hz">${esc(hz)}</b>` : ''}</div>`;
const rows = list => `<div class="modes">${list.map(row).join('')}</div>`;

// A finger rests on an element of the phone or on a point "x,y" in dp.
const finger = (target, opacity, scale = 1) => opacity <= 0 ? '' : `<div class="finger" data-target="${target}" style="opacity:${opacity};transform:scale(${scale})"></div>`;
// One tap: the finger appears, presses at the given time and leaves.
const tap = (t, at, target) => {
  const o = ease(t, at - .5, .25) - ease(t, at + .22, .2), press = ease(t, at - .14, .14) - ease(t, at + .02, .16);
  return finger(target, o, 1.12 - .3 * press);
};
const focus = (target, p) => p <= 0 ? '' : `<div class="focus" data-focus="${target}" style="opacity:${p}"></div>`;
const between = (t, a, b, f = .2) => ease(t, a, f) - ease(t, b, f);

function meter(hz, label) {
  const R = 124, a0 = 200, a1 = -20;
  const pt = deg => [150 + R * Math.cos(deg * Math.PI / 180), 146 - R * Math.sin(deg * Math.PI / 180)];
  const arc = (to, color) => { const [x0, y0] = pt(a0), [x1, y1] = pt(to); return `<path d="M${x0} ${y0}A${R} ${R} 0 ${a0 - to > 180 ? 1 : 0} 1 ${x1} ${y1}" fill="none" stroke="${color}" stroke-width="22" stroke-linecap="round"/>`; };
  const high = clamp((hz - 60) / 60);
  return `<div class="meter"><svg width="300" height="214" viewBox="0 0 300 214" style="position:absolute">${arc(a1, '#ffffff22')}${arc(lerp(a0, a1, hz / 120), `color-mix(in srgb,#6fa0ff ${high * 100}%,#7fe0a3)`)}</svg>
    <div class="val">${Math.round(hz)}<small> Hz</small></div><div class="lab">${esc(label)}</div></div>`;
}
// The same movement at both rates, 12 times slower than real time.
function lanes(t) {
  const real = t / 12;
  const lane = (r, color) => {   // older positions stay visible for a moment, so the steps can be counted
    const now = Math.floor(real * r + 1e-6), keep = Math.round(r * .07), at = k => { const f = (k / r / .25) % 2; return lerp(6, 94, f < 1 ? f : 2 - f); };
    let h = '';
    for (let k = Math.max(0, now - keep); k <= now; k++) h += `<i style="left:${at(k)}%;background:${color};opacity:${k === now ? 1 : .1 + .32 * (1 - (now - k) / (keep + 1))}"></i>`;
    return `<div class="lane"><b>${r} Hz</b>${h}</div>`;
  };
  return `<div class="col" style="gap:14px;margin-left:118px">${lane(120, '#6fa0ff')}${lane(60, '#7fe0a3')}</div>`;
}
const apps = (game, reader) => [['game', game], ['reader', reader], ['music', 'def'], ['notes', 'def'], ['gallery', 'def']];

/* ---------- shots ---------- */
const accessibilityCaption = () => caption({ chapter: 'setup', step: '1 / 3', title: T.accessibility.title, body: T.accessibility.body, soft: T.accessibility.why });

export const SHOTS = [
  { id: 'what', chapter: 'what', len: 8, still: 3.6,
    caption(t) {
      const down = 1.1, up = 4, drop = up + 2;   // two seconds, the default delay of the app
      const hz = lerp(60, 120, ease(t, down, .2) - ease(t, drop, .3));
      const label = t < down || t >= drop + .1 ? T.what.idle : t < up ? T.what.touching : T.what.waiting;
      return caption({ chapter: 'what', title: T.what.title, body: T.what.body, extra: `
        <div class="panel" style="margin-top:44px;padding:28px 34px;display:flex;align-items:center;gap:44px">${meter(hz, label)}
          <div class="grow col" style="gap:20px"><div style="font-size:27px;color:#c9d7f7">${esc(T.what.compare)}</div>${lanes(t + 1)}</div></div>` });
    },
    phone(t) {   // the list follows the finger and coasts a little after the release
      const y = 520 - 300 * ease(t, 1.2, 1) + 190 * ease(t, 2.3, .7) - 230 * ease(t, 3.1, .95), coast = t < 4 ? 0 : 60 * (1 - Math.exp(-(t - 4) * 3.2));
      return ui.phone({ ...PHONE, body: ui.feed(), scroll: 60 + (520 - y) + coast, over: finger(`205,${y}`, between(t, .9, 4), 1.12 - .22 * between(t, 1, 3.95, .15)) });
    } },

  { id: 'download', chapter: 'install', len: 5.5, still: 2.9,
    caption: () => caption({ chapter: 'install', step: '1 / 2', title: T.download.title, body: T.download.body }),
    phone: t => ui.phone({ ...PHONE, body: ui.releasePage({ pressed: t > 2.7 && t < 3.1 }), over: ui.snack(ease(t, 3.5, .25)) + tap(t, 2.8, 'apk') + tap(t, 4.9, 'snack-open') }) },

  { id: 'install', chapter: 'install', len: 4.5, still: 2,
    caption: () => caption({ chapter: 'install', step: '2 / 2', title: T.install.title, body: T.install.body }),
    phone: t => ui.phone({ ...PHONE, body: ui.releasePage({}), over: ui.installDialog(ease(t, .3, .25), t > 2.5) + tap(t, 2.1, 'install') + tap(t, 4, 'install') }) },

  { id: 'accessibility', chapter: 'setup', len: 4, still: 3.2, caption: accessibilityCaption,
    phone: t => ui.phone({ ...PHONE, title: S('home_title'), body: ui.setup({}), bottom: ui.setupBottom(false), over: tap(t, 3.3, 'acc-btn') }) },

  { id: 'accessibility-on', chapter: 'setup', len: 4.4, still: 4.2, caption: accessibilityCaption,
    phone(t) {
      if (t < 1.35) return ui.phone({ ...PHONE, title: T.phone.installedApps, back: true, body: ui.servicesPage(), over: tap(t, 1, 'app-entry') });
      return ui.phone({ ...PHONE, title: S('app_name'), back: true, body: ui.accessibilityPage(ease(t, 3.5, .2)), over: ui.allowDialog(between(t, 2.25, 3.45)) + tap(t, 2.1, 'service') + tap(t, 3.2, 'allow-service') });
    } },

  { id: 'restricted', chapter: 'setup', len: 5.6, still: 4.4,
    caption: () => caption({ chapter: 'setup', step: '1 / 3', title: T.restricted.title, body: T.restricted.body }),
    phone(t) {
      if (t < 2.1) return ui.phone({ ...PHONE, title: S('app_name'), back: true, body: ui.accessibilityPage(0), over: ui.restrictedDialog(ease(t, .3, .2)) + tap(t, 1.75, 'restricted-ok') });
      return ui.phone({ ...PHONE, title: T.phone.appInfo, back: true, body: ui.appInfoPage(), over: ui.overflow(between(t, 3.15, 4.9, .15)) + tap(t, 3.05, 'more') + tap(t, 4.6, 'allow') });
    } },

  { id: 'adb', chapter: 'setup', len: 7.4, still: 3.2,
    caption(t) {
      const pasted = t > 2.3, sent = t > 3.5, cursor = `<span style="opacity:${t % 1 < .6 ? .8 : 0}">▌</span>`;
      return caption({ chapter: 'setup', step: '2 / 3', title: T.adb.title, body: T.adb.body, extra: `
        <div class="term"><header><i></i>${esc(T.adb.terminal)}</header><pre><em>$</em> ${pasted ? esc(ui.COMMAND) : ''}${sent ? '\n<em>$</em> ' : ''}${cursor}</pre></div>` });
    },
    phone(t) {
      const done = t > 5;
      return ui.phone({ ...PHONE, title: S('home_title'), scroll: 298, body: ui.setup({ acc: true, adb: done }), bottom: ui.setupBottom(done),
        over: ui.toast(S('setup_adb_command_copied'), between(t, 1.4, 3.1)) + ui.toast(S('toast_adb_verified'), ease(t, 5.05, .2)) + tap(t, 1.3, 'copy') + (done ? '' : tap(t, 4.75, 'adb-btn')) });
    } },

  { id: 'shizuku', chapter: 'setup', len: 5, still: 2.9,
    caption: () => caption({ chapter: 'setup', step: '3 / 3', title: T.shizuku.title, body: T.shizuku.body, soft: T.shizuku.required }),
    phone: t => ui.phone({ ...PHONE, title: S('home_title'), scroll: 298, body: ui.setup({ acc: true, adb: true, shizuku: t > 3.3 }), bottom: ui.setupBottom(true), over: focus('shizuku', ease(t, .3)) + (t > 3.3 ? '' : tap(t, 3, 'shizuku-btn')) }) },

  { id: 'modes', chapter: 'use', len: 7.8, still: 1.6,
    caption(t) {
      const m = mode(t), one = (id, ic, name, k) => ({ ic, name, text: T.modes[k], hz: T.modes[k + 'Hz'], cls: m === id ? 'on' : 'off' });
      return caption({ chapter: 'use', title: T.modes.title, extra: rows([one('adaptive', 'speed', S('mode_adaptive'), 'adaptive'), one('min', 'eco', S('minimum'), 'minimum'), one('max', 'bolt', S('maximum'), 'maximum')]) });
    },
    phone(t) {
      const min = ease(t, 2.7, .18), max = ease(t, 5.2, .18);
      return ui.phone({ ...PHONE, title: S('home_title'), settings: true, body: ui.dashboard({ mode: mode(t), sel: { adaptive: 1 - min, min: min - max, max }, apps: apps('def', 'def') }), over: tap(t, 2.7, 'mode-min') + tap(t, 5.2, 'mode-max') });
    } },

  { id: 'per-app', chapter: 'use', len: 9.4, still: 8.6,
    caption: t => caption({ chapter: 'use', title: T.perApp.title, body: T.perApp.body, extra: rows([
      { ic: 'sports_esports', bg: '#6d4bd8', name: S('profile_mode_maximum'), text: T.perApp.game, p: ease(t, 4) },
      { ic: 'menu_book', bg: '#c2662d', name: S('profile_mode_minimum'), text: T.perApp.reader, p: ease(t, 7) }]) }),
    phone(t) {
      const game = between(t, 1.4, 3.8, .22), reader = between(t, 4.9, 6.8, .22), pan = between(t, 1.35, 3.85, .4) + between(t, 4.85, 6.85, .4);
      const open = game > 0 ? ui.profileDialog('game', t > 2.5 ? 'max' : 'def', game) : reader > 0 ? ui.profileDialog('reader', t > 5.8 ? 'min' : 'def', reader) : '';
      const taps = tap(t, 1.2, 'app-game') + (game > .5 ? tap(t, 2.5, 'opt-max') + tap(t, 3.6, 'apply') : '') + tap(t, 4.7, 'app-reader') + (reader > .5 ? tap(t, 5.8, 'opt-min') + tap(t, 6.6, 'apply') : '');
      return ui.phone({ ...PHONE, y: lerp(PHONE.y, -190, clamp(pan)), title: S('per_app_profiles_title'), back: true, scroll: 200, body: ui.perApp({ apps: apps(t > 3.7 ? 'max' : 'def', t > 6.7 ? 'min' : 'def') }),
        over: focus('app-game', ease(t, 7.2)) + focus('app-reader', ease(t, 7.2)) + open + taps });
    } },

  { id: 'best', chapter: 'best', len: 11.2, still: 10.9,
    caption(t) {
      const cur = item(t), B = T.best, one = (i, ic, k) => ({ ic: i < cur ? 'check' : ic, name: B[k], text: B[k + 'Body'], cls: i === cur ? 'on' : i > cur ? 'off' : '' });
      return caption({ chapter: 'best', title: B.title, extra: rows([one(0, 'touch_app', 'shizuku'), one(1, 'battery_saver', 'battery'), one(2, 'sync', 'stability'), one(3, 'speed', 'delay')]) });
    },
    phone(t) {
      const cur = item(t), drag = ease(t, 9.35, .8), delay = lerp(5, 3, drag);
      return ui.phone({ ...PHONE, title: S('settings_title'), back: true, scroll: lerp(110, 402, ease(t, 5.05, .7)),
        body: ui.settings({ shizuku: true, battery: t > 4.3, stability: ease(t, 6.95, .2), delay: drag === 1 ? 3 : delay }),
        over: focus(['s-shizuku', 's-battery', 's-stability', 's-delay'][cur], ease(t, [.2, 2.8, 5.75, 8.4][cur], .3)) + tap(t, 4.2, 's-battery') + tap(t, 6.95, 's-stability') + finger('handle', between(t, 8.95, 10.3), 1) });
    } },

  { id: 'end', len: 4.6, still: 3 },
];
const mode = t => t < 2.7 ? 'adaptive' : t < 5.2 ? 'min' : 'max';
const item = t => t < 2.8 ? 0 : t < 5.6 ? 1 : t < 8.4 ? 2 : 3;
const end = p => `<div class="end" style="opacity:${p}"><img src="/logo.png" style="transform:scale(${.9 + .1 * p})"><h1>${esc(S('app_name'))}</h1><p>${esc(T.end.tagline)}</p><div class="url">${esc(T.end.url)}</div><div class="ver">${esc(T.end.version)}</div></div>`;

let at = 0;
for (const s of SHOTS) { s.start = at; at += s.len; }
export const DURATION = at;

/* ---------- one frame: the shot, its chapter bar and the transitions ---------- */
export function html(time) {
  const i = SHOTS.findLastIndex(x => time >= x.start - 1e-6), s = SHOTS[i], t = time - s.start, prev = SHOTS[i - 1], next = SHOTS[i + 1];
  const fade = i ? ease(t, 0, .35) : 1;
  if (!s.chapter) return `<div style="opacity:${1 - fade}">${prev.phone(prev.len)}</div>` + end(ease(t, .15, .5));

  // The caption stays when the next shot continues the same step.
  const enter = !prev || prev.caption === s.caption ? 1 : ease(t, .1, .35), leave = next.caption === s.caption ? 0 : ease(t, s.len - .18, .18);
  const same = SHOTS.filter(x => x.chapter === s.chapter), a = same[0].start, b = same.at(-1).start + same.at(-1).len, n = CHAPTERS.indexOf(s.chapter);
  return `<div class="chapters">${CHAPTERS.map((_, k) => `<i><u style="width:${k < n ? 100 : k === n ? Math.round((time - a) / (b - a) * 128) / 1.28 : 0}%"></u></i>`).join('')}</div>
    <div class="caption" style="opacity:${enter * (1 - leave)};transform:translateY(${14 * (1 - enter)}px)">${s.caption(t)}</div>
    ${fade < 1 ? prev.phone(prev.len) : ''}<div style="opacity:${fade}">${s.phone(t)}</div><div class="note">${esc(T.note)}</div>`;
}
