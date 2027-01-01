// The pictures of the vertical video (1080 × 1920) as still frames. promo/senaryo-dikey.md is the script,
// vertical-motion.js adds time and movement.
// Every frame is one moment of a scene: caption on top, rate gauge below it, then a large cropped phone.
import * as ui from './ui.js';
import * as v from './vertical-ui.js';
import { icon, esc, S, T } from './ui.js';

export const K = 2.25, LEFT = 77;
export const RATES = [10, 24, 30, 48, 60, 80, 120];   // Galaxy S24
export const TWO = '60 / 90';                         // Galaxy A52

/* ---------- parts ---------- */
// Progress of something that starts at a given second. Without a time (the stills) everything is finished.
const end = Infinity, clamp = x => Math.min(1, Math.max(0, x));
export const ease = (t, from, len = .3) => { const x = clamp((t - from) / len); return x * x * (3 - 2 * x); };
export const out = (t, from, len = .5) => 1 - (1 - clamp((t - from) / len)) ** 4;
const rise = (t, at, by = 40) => t === end ? '' : ` style="opacity:${ease(t, at, .25)};transform:translateY(${by * (1 - out(t, at))}px)"`;

export const finger = (target, [fx, fy] = [.5, .5]) => `<div class="finger" data-target="${target}" data-fx="${fx}" data-fy="${fy}"></div>`;
const HIGH = 'hi', LOW = 'lo';
// 90 and 60 (80 and 30 on the S24) keep the colours of the gauge, also inside a sentence.
const paint = (text, high = 90, low = 60) => esc(text).replace(new RegExp(`\\b(${high}|${low})( Hz)?(?![\\d%])`, 'g'), (m, n) => `<span class="${+n === high ? HIGH : LOW}">${m.replace(' ', ' ')}</span>`);

// wait: 0..1, how much of the drop delay has passed
export function gauge({ hz, touch, wait, clock, battery, high = 90, pop = 1, label }) {
  const color = hz >= high ? 'var(--hi)' : 'var(--lo)', L = 2 * Math.PI * 50;
  const ring = wait == null ? 1 : wait;
  const side = battery
    ? `<div class="when"><b>${esc(clock)}</b><div class="batt"><i style="width:${battery}%;background:${battery < 20 ? '#ff8a7a' : '#7fe0a3'}"></i></div><span>${battery}%</span></div>`
    : `<div class="side"><span>${esc(label || (touch ? T.vertical.touching : wait != null ? T.vertical.waiting : T.vertical.idle))}</span>
        <svg width="356" height="40">${Array.from({ length: Math.round(hz / 3) }, (_, i, n = Math.round(hz / 3)) => `<rect x="${(i * 352 / Math.max(1, n - 1)).toFixed(1)}" width="4" height="40" rx="2" fill="${color}"/>`).join('')}</svg></div>`;
  return `<div class="gauge"><svg width="116" height="116" viewBox="0 0 116 116"><circle cx="58" cy="58" r="50" fill="${touch ? 'var(--hi)' : 'none'}" fill-opacity=".22" stroke="#ffffff26" stroke-width="9"/>
      <circle cx="58" cy="58" r="50" fill="none" stroke="${wait != null ? 'var(--lo)' : color}" stroke-width="9" stroke-linecap="round" stroke-dasharray="${L * ring} ${L}" transform="rotate(-90 58 58)"/>
      <g transform="translate(34 34) scale(2)" fill="#fff" opacity="${touch ? 1 : .42}">${ui.icon('touch_app', 24)}</g></svg>
    <div class="num" style="color:${color}${pop < 1 ? `;transform:scale(${1 + .16 * (1 - pop)})` : ''}">${hz}<small>Hz</small></div>${side}</div>`;
}
export const caption = (f, top, t = end) => {
  const c = f.title, text = Array.isArray(c) ? c : [c];
  return `<div class="cap${f.small ? ' small' : ''}" style="top:${top}px">${text.map((x, i) => `<h1${f.lines ? rise(t, f.lines[i], 24) : ''}>${paint(x, ...(f.colors || []))}</h1>`).join('')}${f.sub ? `<p>${esc(f.sub)}</p>` : ''}</div>`;
};
export const steps = n => `<div class="steps"><b>${esc(T.vertical.step.replace('%s', Math.min(n, 5)))}</b><div>${[1, 2, 3, 4, 5].map(i => `<i class="${i < n ? 'done' : i === n ? 'now' : ''}"></i>`).join('')}</div></div>`;

// The camera: pan moves the phone up behind the caption, in dp.
// A screen stops at its end, unless the real list is longer than the drawing (more).
export function camera(top, pan, { more, ...phone }, style = '') {
  return `<div class="cam${pan ? ' pan' : ''}${more ? ' more' : ''}" style="top:${top}px;--fade:${Math.min(1, pan / 20)}${style}">${ui.phone({ x: LEFT, y: 30 - pan * K, scale: K, ...phone })}</div>`;
}

/* ---------- pictures without a phone ---------- */
export function wanted(t = end) {
  const one = (hz, cls, label, on) => `<div class="want"${rise(t, on ? .25 : 1.55)}><div class="spot ${on ? 'on' : ''}"></div><div><b class="${cls}">${hz}<small> Hz</small></b><span>${esc(label)}</span></div></div>`;
  return `<div class="wants">${one(90, HIGH, T.vertical.touch, true)}${one(60, LOW, T.vertical.noTouch, false)}</div>`;
}
// Both lanes show the same third of a second of a scrolling card, so the steps can be counted.
export function compare(t = end) {
  const H = 780, card = 190, speed = 5400;   // px per second
  const lane = (hz, cls, color) => {
    const all = Math.floor((H - card) / speed * hz + 1e-6), n = t === end ? all : Math.floor(clamp((t - .35) / 2.7) * (H - card) / speed * hz + 1e-6);
    return `<div class="lane2"><b class="${cls}">${hz} Hz</b><div style="height:${H}px">${Array.from({ length: n + 1 }, (_, i) => `<i style="top:${H - card - i * speed / hz}px;border-color:${color};${i === n ? `background:#fff;opacity:1` : `opacity:${.25 + .5 * i / all}`}">${i === n ? `<u style="background:linear-gradient(135deg,#8fb2ea,#9ccfb4)"></u><s></s><s style="width:60%"></s>` : ''}</i>`).join('')}</div></div>`;
  };
  return `<div class="lanes">${lane(90, HIGH, 'var(--hi)')}${lane(60, LOW, 'var(--lo)')}</div><div class="foot" style="top:1500px;text-align:center">${esc(T.vertical.slow)}</div>`;
}
export const checklist = (t = end) => `<div class="list">${T.vertical.steps.map((x, i) => `<div${rise(t, .15 + i * .22)}><b>${i + 1}</b><span>${esc(x)}</span><i></i></div>`).join('')}</div>`;
export const terminal = (t = end) => `<div class="term2"${rise(t, .1, 160)}><header>${esc(T.vertical.terminal)}</header><pre><em>$</em> ${t < 1.5 ? esc(ui.COMMAND.slice(0, Math.round(clamp((t - .4) / .9) * ui.COMMAND.length))) + '▌' : `${esc(ui.COMMAND)}\n<em>$</em> ▌`}</pre></div>`;
export function supported(t = end) {
  const s = T.vertical.support, one = (at, ic, color, a, b) => `<div${rise(t, at, 60)}><div class="ic" style="background:${color}">${icon(ic, 54)}</div><div><b>${esc(a)}</b><p>${esc(b)}</p></div></div>`;
  return `<div class="stat">${one(.35, 'check_circle', '#23875d', s.working, s.workingBody)}${one(2.7, 'search', '#2f66c8', s.testers, s.testersBody)}${one(5, 'help_outline', '#566489', s.others, s.othersBody)}</div><div class="foot" style="top:1420px;opacity:${t === end ? 1 : ease(t, 6.6)}">${esc(s.foot)}</div>`;
}
export function community(t = end) {
  const c = T.vertical.community, mini = (at, name, tag, cls = '') => `<div class="mini ${cls}"${rise(t, at, 50)}><div>${cls === 'you' ? '<b>?</b>' : `<em>${icon('check', 84)}</em>`}</div><strong>${esc(name)}</strong>${tag ? `<span>${esc(tag)}</span>` : ''}</div>`;
  return `<div class="minis">${mini(.3, c.mine, c.mineBody, 'mine')}${c.phones.map((p, i) => mini(2.1 + i * .3, p, c.report)).join('')}${mini(3.7, c.yours, '', 'you')}</div>`;
}
export const appCard = (t = end) => `<div class="appcard"><img src="/logo.png"${rise(t, .05)}><h1${rise(t, .15)}>${esc(S.app_name)}</h1><h2${rise(t, .5)}>${esc(T.vertical.card.tagline)}</h2><p${rise(t, 1.1)}>${esc(T.vertical.card.facts)}</p><div${rise(t, 1.6)}>${esc(T.vertical.card.url)}</div></div>`;
// The same closing as in the other AlpWare Studio videos, at its final position.
export function studio(t = end) {
  const half = (at, shape) => `<div style="position:absolute;inset:0;clip-path:polygon(${shape})"><img src="/alpware-mark.png" style="transform:translateY(${(1 - out(t, at, .65)) * 72}%)"></div>`;
  const EDGE = '54% 0,54% 43%,53% 47%,51% 51%,48% 54.4%,48% 70%', x = clamp((t - .2) / 1.1), io = x < .5 ? 8 * x ** 4 : 1 - (-2 * x + 2) ** 4 / 2;
  const mark = t === end ? '<img src="/alpware-mark.png">' : half(.2, `0 0,${EDGE},0 70%`) + half(.42, `100% 0,${EDGE},100% 70%`);
  const name = t === end ? esc(T.vertical.studio) : [...T.vertical.studio].map((c, i) => { const p = out(t, .95 + i * .028, .45); return `<i style="display:inline-block;font-style:normal;white-space:pre;opacity:${p};transform:translateY(${(1 - p) * 36}px)">${esc(c)}</i>`; }).join('');
  return `<div class="studio"><div class="mark" style="transform:scale(${1.08 - .08 * io})">${mark}</div><h1>${name}</h1><p style="opacity:${t === end ? 1 : clamp((t - 1.2) / .4)}">${esc(T.vertical.disclaimer)}</p></div>`;
}

/* ---------- screens used more than once ---------- */
export const apps = (game = 'def', reader = 'def') => [['game', game], ['reader', reader], ['feed', 'def'], ['video', 'def'], ['music', 'def']];
const appTitle = () => S.home_title;
export const setup = (state, scroll, over = '', ready = state.acc && state.adb) => ({ title: appTitle(), scroll, body: v.setup(state), bottom: ui.setupBottom(ready), over });
export const dash = (o, over = '', scroll = 0) => ({ title: appTitle(), settings: true, scroll, body: ui.dashboard({ apps: apps(), twoRates: TWO, ...o }), over });
export const bar = color => `color:#fff;background:${color}`, WALL = '#27497f', CREAM = 'background:#fbf6ea';
export const feed = (scroll, over = '') => ({ body: ui.feed(), scroll, over });
export const C = k => T.vertical.captions[k];

/* ---------- the frames ---------- */
// scene, name, bg, title, sub, step, gauge, pan, phone, art, note. Functions, because the texts arrive later.
export const FRAMES = [
  [1, 'hook', () => ({ bg: 'night', title: C('hook'), gauge: { hz: 90 }, phone: { ...feed(150), time: '9:12' } })],
  [2, 'two-choices', () => ({ bg: 'night', title: C('two'), gauge: { hz: 90 }, phone: { title: T.vertical.display.title, back: true, body: v.displayRates('high'), time: '9:12' } })],
  [2, 'always-90', () => ({ bg: 'night', title: C('always90'), gauge: { hz: 90, clock: '9:40 PM', battery: 18 }, phone: { body: v.reader(0), time: '9:40', battery: 18, status: CREAM } })],
  [3, 'always-60', () => ({ bg: 'night', title: C('always60'), gauge: { hz: 60, touch: true }, phone: { title: T.vertical.display.title, back: true, body: v.displayRates('standard'), over: finger('standard', [.86, .6]), time: '9:41' } })],
  [3, 'compare', () => ({ bg: 'night', title: C('always60'), art: compare() })],
  [4, 'wanted', () => ({ bg: 'night', title: C('wanted'), art: wanted() })],
  [4, 'thats', () => ({ title: '', art: `<div class="hello"><img src="/logo.png"><h1>${esc(C('thats'))}</h1></div>` })],

  [5, 'touch', () => ({ title: C('touch'), gauge: { hz: 90, touch: true }, phone: feed(210, finger('205,330')) })],
  [5, 'let-go', () => ({ title: C('letGo'), gauge: { hz: 90, wait: .62 }, phone: feed(380) })],
  [5, 'rest', () => ({ title: C('letGo'), gauge: { hz: 60 }, phone: feed(380) })],

  [6, 'intro', () => ({ title: C('full'), art: checklist() })],
  [7, 'apk', () => ({ step: 1, title: C('apk'), pan: 20, phone: { body: ui.releasePage({ pressed: true }), over: finger('apk', [.8, .5]) } })],
  [7, 'browser', () => ({ step: 1, title: C('browser'), phone: { title: T.vertical.sources.title, back: true, body: v.unknownApps(true), over: finger('source', [.9, .5]) } })],
  [7, 'install', () => ({ step: 1, title: C('apk'), pan: 250, phone: { body: ui.releasePage({}), over: ui.installDialog(1, false) + finger('install') } })],

  [8, 'open', () => ({ step: 2, title: C('service'), pan: 60, phone: setup({}, 110, finger('acc-btn', [.82, .5])) })],
  [8, 'installed-apps', () => ({ step: 2, title: C('reads'), phone: { title: T.phone.installedApps, back: true, body: ui.servicesPage(), over: finger('app-entry', [.84, .5]) } })],
  [8, 'restricted', () => ({ step: 2, title: C('restricted'), sub: C('restrictedPath'), pan: 210, phone: { title: S.app_name, back: true, body: ui.accessibilityPage(0), over: ui.restrictedDialog(1) + finger('restricted-ok') } })],
  [8, 'app-info', () => ({ step: 2, title: C('restricted'), sub: C('restrictedPath'), pan: 60, phone: setup({}, 110, finger('app-info', [1.05, .55])) })],
  [8, 'allow-restricted', () => ({ step: 2, title: C('restricted'), sub: C('restrictedPath'), phone: { title: T.phone.appInfo, back: true, body: ui.appInfoPage(), over: ui.overflow(1) + finger('allow', [.9, 1.02]) } })],
  [8, 'allow-service', () => ({ step: 2, title: C('switchOn'), pan: 190, phone: { title: S.app_name, back: true, body: ui.accessibilityPage(1), over: ui.allowDialog(1) + finger('allow-service') } })],
  [8, 'done', () => ({ step: 2, title: C('switchOn'), phone: setup({ acc: true }, 110) })],

  [9, 'store', () => ({ step: 3, title: C('helper'), phone: { title: '', back: true, body: v.store(), over: finger('store-install', [.8, .5]) } })],
  [9, 'build-number', () => ({ step: 3, title: C('build'), sub: C('buildPath'), phone: { title: T.vertical.softwareTitle, back: true, body: v.softwareInfo(), over: v.wideToast(T.vertical.buildToast, 432) + finger('build', [.82, .5]) } })],
  [9, 'wireless', () => ({ step: 3, title: C('wireless'), sub: C('wirelessPath'), phone: { title: T.vertical.wireless.title, back: true, body: v.wirelessDebugging(), over: finger('wireless', [.9, .5]) } })],
  [9, 'pairing', () => ({ step: 3, title: C('pairing'), phone: { title: T.vertical.shizuku.name, body: v.shizukuApp(false), over: finger('pairing', [.8, .6]) } })],
  [9, 'notifications', () => ({ step: 3, title: C('pairing'), pan: 250, phone: { title: T.vertical.shizuku.name, body: v.shizukuApp(false), over: v.notifyAllow() + finger('notify', [.84, .5]) } })],
  [9, 'pair-device', () => ({ step: 3, title: C('code'), phone: { title: T.vertical.wireless.title, back: true, body: v.wirelessDebugging(), over: finger('pair', [.87, .55]) } })],
  [9, 'pair-code', () => ({ step: 3, title: C('code'), pan: 250, phone: { title: T.vertical.wireless.title, back: true, body: v.wirelessDebugging(), over: v.pairCode() } })],
  [9, 'reply', () => ({ step: 3, title: C('code'), phone: { title: T.vertical.wireless.title, back: true, body: v.wirelessDebugging(), over: v.notification('482915') + finger('send'), status: 'color:#fff;z-index:10' } })],
  [9, 'start', () => ({ step: 3, title: C('start'), phone: { title: T.vertical.shizuku.name, body: v.shizukuApp(false), over: finger('start', [.8, .6]) } })],
  [9, 'running', () => ({ step: 3, title: C('start'), phone: { title: T.vertical.shizuku.name, body: v.shizukuApp(true) } })],
  [9, 'grant-access', () => ({ step: 3, title: C('access'), pan: 130, phone: setup({ acc: true }, 620, finger('shizuku-btn', [.85, .5])) })],
  [9, 'allow-access', () => ({ step: 3, title: C('access'), pan: 260, phone: setup({ acc: true }, 620, v.shizukuAllow() + finger('always', [.84, .5])) })],

  [10, 'grant', () => ({ step: 4, title: C('grant'), phone: setup({ acc: true, shizuku: true }, 275, finger('grant', [.82, .5])) })],
  [10, 'granted', () => ({ step: 4, title: C('grant'), phone: setup({ acc: true, adb: true, shizuku: true }, 275, v.wideToast(S.root_grant_success, 400)) })],
  [10, 'computer', () => ({ step: 4, title: C('computer'), phone: setup({ acc: true }, 275), art: terminal() })],

  [11, 'background', () => ({ step: 5, title: C('background'), pan: 275, phone: setup({ acc: true, adb: true, shizuku: true, bat: true, usage: true, stab: false }, 610, finger('stab-btn', [.82, .5])) })],
  [11, 'continue', () => ({ step: 5, title: C('continue'), pan: 400, phone: setup({ acc: true, adb: true, shizuku: true, bat: true, usage: true, stab: true }, 760, finger('continue', [.82, .5])) })],
  [11, 'quick-access', () => ({ step: 5, title: C('shortcuts'), pan: 380, phone: dash({ mode: 'adaptive' }, v.quickAccess({ tileAdded: true, widgetAdded: false }) + finger('add-widget', [.82, .5])) })],
  [11, 'ready', () => ({ step: 6, title: C('ready'), phone: dash({ mode: 'adaptive' }) })],

  [12, 'open-app', () => ({ bg: 'day', title: C('open'), gauge: { hz: 90, touch: true }, phone: { body: v.home(), status: bar(WALL), over: finger('h-feed', [.84, .5]) } })],
  [12, 'scroll', () => ({ bg: 'day', title: C('open'), gauge: { hz: 90, touch: true }, phone: feed(480, finger('215,300')) })],
  [12, 'read', () => ({ bg: 'day', title: C('read'), gauge: { hz: 60 }, phone: feed(640) })],
  [12, 'video', () => ({ bg: 'day', title: C('watch'), gauge: { hz: 60 }, phone: { body: v.video(T.vertical.videoApp.subtitles[0]), time: '1:15' } })],
  [12, 'subtitle', () => ({ bg: 'day', title: C('real'), gauge: { hz: 60 }, phone: { body: v.video(T.vertical.videoApp.subtitles[1]), time: '1:15' } })],
  [13, 'minimum', () => ({ bg: 'day', title: C('minimum'), gauge: { hz: 60, touch: true }, phone: { ...dash({ mode: 'min' }, finger('mode-min', [.95, .98])), time: '3:30' } })],
  [13, 'maximum', () => ({ bg: 'day', title: C('maximum'), gauge: { hz: 90 }, phone: { ...dash({ mode: 'max' }), time: '3:31' } })],
  [13, 'widget', () => ({ bg: 'day', title: C('widget'), gauge: { hz: 90, touch: true }, phone: { body: v.home({ withWidget: true }), status: bar(WALL), time: '3:32', over: finger('w-adaptive', [.95, .98]) } })],
  [14, 'list', () => ({ title: C('rule'), phone: { more: true, title: S.per_app_profiles_title, back: true, scroll: 190, body: ui.perApp({ apps: apps() }), over: finger('app-game', [.62, .6]) } })],
  [14, 'game-rule', () => ({ title: C('game'), pan: 196, phone: { more: true, title: S.per_app_profiles_title, back: true, scroll: 190, body: ui.perApp({ apps: apps() }), over: ui.profileDialog('game', 'max', 1, TWO) + finger('opt-max', [.925, .5]) } })],
  [14, 'game', () => ({ title: C('game'), gauge: { hz: 90 }, phone: { body: v.game(), status: bar('#33217a') } })],
  [14, 'reader-rule', () => ({ title: C('reader'), pan: 196, phone: { more: true, title: S.per_app_profiles_title, back: true, scroll: 190, body: ui.perApp({ apps: apps('max') }), over: ui.profileDialog('reader', 'min', 1, TWO) + finger('opt-min', [.925, .5]) } })],
  [14, 'reader', () => ({ title: C('reader'), gauge: { hz: 60, touch: true }, phone: { body: v.reader(1), over: finger('345,330'), status: CREAM } })],
  [14, 'feed', () => ({ title: C('else'), gauge: { hz: 90, touch: true }, phone: feed(300, finger('215,310')) })],
  [15, 'delay', () => ({ title: C('delay'), sub: C('delayRange'), pan: 75, phone: { more: true, title: S.settings_title, back: true, scroll: 440, body: ui.settings({ shizuku: true, battery: true, stability: 1, delay: 3 }), over: finger('handle') } })],
  [16, 'pick', () => ({ title: C('pick'), tag: 'Galaxy S24', pan: 248, phone: dash({ mode: 'adaptive', twoRates: null }, v.rateDialog(S.custom_adaptive_target_label, RATES, 80) + finger('rate-80', [.85, .5])), note: C('pickNote') })],
  [16, 'touch-80', () => ({ title: C('picked'), colors: [80, 30], tag: 'Galaxy S24', gauge: { hz: 80, high: 80, touch: true }, phone: feed(300, finger('215,260')), note: C('pickNote') })],
  [16, 'picked', () => ({ title: C('picked'), colors: [80, 30], tag: 'Galaxy S24', gauge: { hz: 30, high: 80 }, pan: 296, phone: dash({ mode: 'adaptive', twoRates: null, picked: [80, 30] }), note: C('pickNote') })],

  [17, 'saving', () => ({ bg: 'night', title: C('saving'), gauge: { hz: 60, clock: '9:40 PM', battery: 26 }, phone: { body: v.reader(0), time: '9:40', battery: 26, status: CREAM }, note: C('savingNote') })],
  [17, 'slowed', () => ({ bg: 'night', title: C('slowed'), gauge: { hz: 60 }, phone: { ...feed(150), time: '9:41', battery: 26 } })],
  [18, 'supported', () => ({ title: C('willIt'), art: supported() })],
  [19, 'community', () => ({ title: [C('one'), C('people')], small: true, art: community() })],
  [19, 'send-result', () => ({ title: C('try'), sub: C('tryPath'), pan: 140, phone: { title: S.support_title, back: true, scroll: 330, body: v.support(), over: finger('device', [.84, .5]) } })],
  [20, 'app', () => ({ title: '', art: appCard() })],
  [21, 'studio', () => ({ bg: 'studio', title: '', art: studio() })],
];

export function html(i) {
  const f = FRAMES[i][2](), head = f.step ? 306 : 220;
  const top = f.step ? (f.sub ? 640 : 580) : f.gauge ? 690 : 520;
  return `<div class="stage ${f.bg || ''}">${f.step ? steps(f.step) : ''}${f.title ? caption(f, head) : ''}${f.gauge ? gauge(f.gauge) : ''}
    ${f.phone ? camera(f.top || top, f.pan || 0, f.phone) : ''}${f.art || ''}${f.tag ? `<div class="tagname">${esc(f.tag)}</div>` : ''}${f.note ? `<div class="legal">${esc(f.note)}</div>` : ''}</div>`;
}
