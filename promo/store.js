// Images for the store and the website (1440 × 2560). The screens come from ui.js and vertical-ui.js, the texts from texts/store.json.
import * as ui from './ui.js';
import * as v from './vertical-ui.js';
import { S, T, t, esc, icon } from './ui.js';

const W = 1440, RATES = [10, 24, 30, 48, 60, 80, 120];   // Galaxy S24
const APPS = [['game', 'max'], ['reader', 'min'], ['video', 'def'], ['feed', 'def'], ['music', 'def'], ['gallery', 'sys'], ['notes', 'min'], ['browser', 'def'], ['mail', 'def'], ['shop', 'def']];
const phone = (k, top, o, x = (W - 411.43 * k) / 2) => ui.phone({ x, y: top, scale: k, ...o }).replace('class="phone"', 'class="phone first"');
const dash = (o, more = {}) => ({ title: S.home_title, settings: true, body: ui.dashboard({ apps: APPS.slice(0, 5), ...o }), ...more });
const lift = (html, x, y, k) => `<div class="dp lift" style="left:${x}px;top:${y}px;transform:scale(${k})">${html}</div>`;
// The arc of the app's icon, as a quiet background.
const ring = (x, y, r, from = -60) => `<svg class="ring" style="left:${x - r - 90}px;top:${y - r - 90}px" width="${2 * r + 180}" height="${2 * r + 180}"><circle cx="${r + 90}" cy="${r + 90}" r="${r}" stroke="#fff" stroke-opacity=".055" stroke-width="130" stroke-linecap="round" stroke-dasharray="${r * 4.9} ${r * 9}" transform="rotate(${from} ${r + 90} ${r + 90})" fill="none"/></svg>`;

const QS_ICON = '<svg viewBox="0 0 24 24" width="24" height="24"><path d="M12,2.5C6.75,2.5 2.5,6.75 2.5,12s4.25,9.5 9.5,9.5 9.5,-4.25 9.5,-9.5c0,-1.44 -0.32,-2.8 -0.9,-4.01l-1.56,1.56c0.3,0.76 0.46,1.58 0.46,2.45 0,4.14 -3.36,7.5 -7.5,7.5S4.5,16.14 4.5,12 7.86,4.5 12,4.5c2.05,0 3.91,0.82 5.27,2.16L14.1,9.83H21V2.95l-2.32,2.32A9.42,9.42 0 0,0 12,2.5z"/><path d="M12,11.15a0.95,0.95 0 1,0 0.01,0z"/></svg>';
const tiles = () => `<div class="qs"><div class="on">${icon('wifi', 24)}<div>${t('ts', T.vertical.panel.internet)}</div></div>
  <div class="on">${QS_ICON}<div class="col" style="gap:5px">${t('ts', S.app_name)}${t('bs', S.label_on)}</div></div></div>`;
// StabilityForegroundService.kt: the title, the mode, and the actions for the other modes
const notification = () => `<div class="noti"><div class="row" style="gap:13px"><div class="tile" style="width:26px;height:26px;border-radius:50%;background:#475d92;color:#fff">${QS_ICON.replace(/width="24" height="24"/, 'width="17" height="17"')}</div>${t('bs', `${S.app_name} • ${T.vertical.panel.now}`, 'color:#44464f')}</div>
  <div class="col" style="padding:14px 0 0 39px;gap:9px">${t('bl', S.stability_notification_title)}${t('bm', S.mode_adaptive, 'color:#44464f')}
  <div class="row" style="gap:26px;padding-top:14px;color:#3b5190">${[S.disable, S.minimum, S.maximum].map(x => t('ll', x)).join('')}</div></div></div>`;

const rate = (x, hz, color, label) => `<div class="rate first" style="left:${x}px"><b style="color:${color}">${hz}<small>Hz</small></b><span>${esc(label)}</span></div>`;
const both = o => `<div class="half">${o}</div><div class="half dark" style="clip-path:polygon(62% 0,100% 0,100% 100%,38% 100%)">${o}</div>`;

export const SHOTS = [
  () => ({ top: 200, brand: true, back: ring(1180, 760, 620), art: phone(2.95, 850, dash({ mode: 'adaptive' })) }),
  () => ({ night: true, back: ring(300, 1500, 760, 20), art: rate(63, 120, '#7fabff', T.vertical.touching) + rate(757, 60, '#7fe0a3', T.vertical.idle)
      + ui.phone({ x: 44, y: 1050, scale: 1.6, body: ui.feed(), scroll: 150, over: '<div class="finger" style="left:215px;top:420px;width:64px;height:64px;margin:-32px"></div>' })
      + ui.phone({ x: 738, y: 1050, scale: 1.6, body: v.reader(0), status: 'background:#fbf6ea' }) }),
  () => ({ back: ring(1250, 1500, 700, 100), art: phone(2.95, 740, { title: S.per_app_profiles_title, back: true, scroll: 226, body: ui.perApp({ apps: APPS }) }) }),
  () => ({ night: true, back: ring(250, 900, 640, -20), art: phone(2.6, 740, dash({ mode: 'adaptive', picked: [80, 30] }, { scroll: 120, over: v.rateDialog(S.custom_adaptive_target_label, RATES, 80) })) }),
  () => ({ back: ring(1200, 1900, 720, 160), art: phone(2.95, 740, { body: v.home({ withWidget: true }), status: 'color:#fff;background:#2a4c81' })
      + lift(tiles(), 45, 1578, 3.55) + lift(notification(), 45, 1962, 3.55) }),
  () => ({ night: true, back: ring(200, 1800, 700, -100), art: phone(2.95, 740, { title: S.settings_title, back: true, scroll: 560, body: ui.settings({ shizuku: true, battery: true, stability: 1, delay: 5, more: true }) }) }),
  () => ({ back: ring(1180, 900, 640, 30), art: both(phone(2.95, 740, dash({ mode: 'adaptive' }))) }),
  () => ({ night: true, back: ring(260, 1300, 720, 60), art: phone(2.95, 740, { title: S.home_title, body: v.setup({ acc: true, shizuku: true }) }) }),
];
export function html(i) {
  const f = SHOTS[i](), [a, b, sub] = T.vertical.shots[i];
  return `<div class="shot${f.night ? ' night' : ''}">${f.back || ''}<div class="head"${f.brand ? ' style="top:120px"' : ''}>${f.brand ? `<div class="brand"><img src="/logo.png">${esc(S.app_name)}</div>` : ''}<h1>${esc(a)}</h1><h1>${esc(b)}</h1><p>${esc(sub)}</p></div>${f.art}</div>`;
}
