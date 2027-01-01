// Screens that only the vertical video needs. App screens follow the Compose code, all others are plain drawings.
import { S, T, t, esc, icon, gap, tile, sw, dialog, answer, appIcon, setupCard, COMMAND, toast } from './ui.js';

const col = (html, style = '') => `<div class="col" style="${style}">${html}</div>`;
const row = (html, style = '', id = '') => `<div class="row"${id ? ` id="${id}"` : ''} style="${style}">${html}</div>`;
const grow = (html, g = 2) => `<div class="col grow" style="gap:${g}px">${html}</div>`;
const sp = w => `<div style="width:${w}px;flex:none"></div>`;

/* ================= Adaptive Hz ================= */
/* ---------- setup on Android 13 or newer (SetupContent.kt) ---------- */
export function setup({ acc, adb, shizuku, bat, usage, stab }) {
  const button = (id, text) => `<div class="fbtn" id="${id}" style="margin:4px 0;border-radius:18px;background:var(--primary);color:#fff">${t('ll', text)}</div>`;
  const code = col(`${t('bs v', shizuku ? S.setup_adb_instruction_alternative : S.setup_adb_instruction)}
    ${row(`<div class="grow">${t('bs', COMMAND)}</div><div class="tile" id="copy" style="width:48px;height:48px">${icon('content_copy')}</div>`, 'background:var(--high);border-radius:14px;padding:8px 4px 8px 12px')}`, 'gap:6px');
  const restricted = t('bs v', S.setup_restricted_hint) + `<div id="app-info" style="height:48px;display:grid;align-items:center;align-self:flex-start;padding:0 12px;color:var(--primary)">${t('ll', S.setup_open_app_info)}</div>`;
  const R = S.label_recommended;
  return col(`
    <div class="col" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);border-radius:28px;padding:20px;gap:8px">${t('tl', S.setup_title, 'font-weight:700')}${t('bm', S.setup_description)}</div>
    ${setupCard({ id: 'acc', ic: 'accessibility', title: S.setup_accessibility_title, desc: S.setup_accessibility_desc, ok: acc, button: S.setup_accessibility_button, success: S.setup_accessibility_enabled_message, extra: restricted })}
    ${setupCard({ id: 'adb', ic: 'terminal', title: S.setup_adb_title, desc: shizuku ? S.setup_adb_desc_with_shizuku : S.setup_adb_desc, ok: adb, button: S.setup_adb_verify, success: S.setup_adb_granted_message, extra: (shizuku ? button('grant', S.setup_shizuku_grant_button) : t('bs v', S.setup_no_computer_hint)) + code })}
    ${setupCard({ id: 'shizuku', ic: 'touch_app', title: S.setup_shizuku_title, desc: S.setup_shizuku_desc, ok: shizuku, button: S.shizuku_grant_permission, success: adb ? S.setup_shizuku_ready_message : S.setup_shizuku_ready_next_message, tag: R })}
    ${setupCard({ id: 'bat', ic: 'battery_saver', title: S.setup_battery_title, desc: S.setup_battery_desc, ok: bat, button: S.open_battery_settings, success: S.setup_battery_ok_message, tag: R })}
    ${setupCard({ id: 'usage', ic: 'history', title: S.setup_usage_access_title, desc: S.setup_usage_access_desc, ok: usage, button: S.setup_usage_access_button, success: S.setup_usage_access_ok_message, tag: R })}
    ${stabilityCard(stab)}`, 'padding:16px 20px;gap:16px');
}
function stabilityCard(on) {
  return `<div class="col card" id="stab" style="border-radius:24px;padding:16px;gap:10px">
    ${row(`<div class="tile" style="width:52px;height:48px;border-radius:16px;background:color-mix(in srgb,var(--primaryContainer) 55%,transparent);color:var(--primary)">${icon('notifications')}</div>${sp(14)}${grow(t('ts', S.setup_stability_title) + t('bs v', S.setup_stability_desc))}`)}
    <div class="tag ${on ? 'pos' : ''}">${t('lm', on ? S.label_on : S.label_off, 'font-weight:700')}</div>
    ${t('bs v', S.label_notifications_status.replace('%1$s', S.label_granted), 'padding-left:62px')}
    <div class="obtn" id="stab-btn" style="border-radius:18px">${t('ll', on ? S.disable : S.enable)}</div></div>`;
}

/* ---------- quick access sheet (SettingsComponents.kt) ---------- */
export function quickAccess({ tileAdded, widgetAdded }) {
  const option = (id, ic, title, desc, added) => `<div class="col" style="border-radius:24px;background:var(--low);padding:14px;gap:12px">
    ${row(tile(ic, 44, 16, 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', 24) + sp(12) + grow(t('ts', title) + t('bs v', desc)))}
    ${added ? row(icon('check_circle') + sp(8) + t('ll', S.quick_access_status_added), 'justify-content:center;border-radius:24px;padding:10px 16px;background:var(--primaryContainer);color:var(--onPrimaryContainer)', id)
      : `<div class="fbtn" id="${id}" style="margin:4px 0">${icon('add')}${t('ll', S.quick_access_action_add)}</div>`}</div>`;
  const any = tileAdded || widgetAdded;
  return `<div class="scrim" style="background:rgba(0,0,0,.32)"></div><div id="sheet" style="position:absolute;z-index:9;left:0;right:0;bottom:0;background:var(--low);border-radius:28px 28px 0 0;padding:0 20px 72px">
    <div style="height:48px;display:grid;place-items:center"><div style="width:32px;height:4px;border-radius:2px;background:var(--onVariant)"></div></div>
    ${col(`${t('hs', S.quick_access_discovery_title)}${t('bm v', S.quick_access_discovery_description)}
      ${col(option('add-tile', 'dashboard_customize', S.quick_access_tile_title, S.quick_access_tile_description, tileAdded) + option('add-widget', 'widgets', S.quick_access_widget_title, S.quick_access_widget_description, widgetAdded), 'gap:10px')}
      <div class="fbtn" id="sheet-done" style="margin:4px 0;${any ? 'background:var(--primary);color:#fff' : 'background:none;color:var(--primary)'}">${t('ll', any ? S.quick_access_action_done : S.quick_access_action_not_now)}</div>`, 'gap:12px')}</div>`;
}

/* ---------- rate list (RefreshRatePickerRow in DashboardContent.kt) ---------- */
export function rateDialog(label, rates, selected) {
  const option = r => { const on = r === selected; return row(`<div class="radio ${on ? 'sel' : ''}"></div>${sp(4)}${t('bl', r ? r + ' Hz' : S.custom_refresh_rate_default, on ? 'font-weight:600' : '')}`,
    `border-radius:24px;padding:7px 10px;background:${on ? 'var(--secondaryContainer)' : 'var(--low)'}`, 'rate-' + (r || 'default')); };
  return dialog(`<div style="display:grid;place-items:center;color:var(--secondary)">${icon('speed')}</div>${gap(16)}${t('hs', label, 'text-align:center')}${gap(16)}
    ${col([null, ...rates].map(option).join(''), 'gap:6px')}${gap(24)}<div style="display:grid;justify-content:end;padding:0 12px;color:var(--primary)">${t('ll', S.close)}</div>`);
}

/* ---------- write to the developer (SupportScreen.kt) ---------- */
export function support() {
  const topic = (id, ic, k) => row(tile(ic, 40, 16, 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', 22) + sp(14) + grow(t('ts', S[`support_topic_${k}_title`]) + t('bs v', S[`support_topic_${k}_summary`]), 4),
    'border-radius:16px;padding:12px 14px;background:var(--low)', id);
  const section = text => `<div style="padding:14px 0 2px 4px;color:var(--primary)">${t('lm', text, 'font-weight:700')}</div>`;
  return col(`<div class="col" style="border-radius:28px;background:var(--primaryContainer);color:var(--onPrimaryContainer);padding:16px;gap:8px">${t('bl', S.support_intro)}${t('bs', S.support_privacy)}</div>
    ${section(S.support_section_problem)}${topic('', 'bug_report', 'error')}${topic('', 'speed', 'rates')}${topic('', 'sync_problem', 'switching')}${topic('', 'help_outline', 'setup')}
    ${section(S.support_section_feedback)}${topic('device', 'phone_android', 'device')}${topic('', 'lightbulb', 'idea')}${topic('', 'translate', 'translation')}${topic('', 'email', 'other')}`, 'padding:0 16px;gap:8px');
}

/* ---------- widget (widget_adaptive_hz.xml) ---------- */
const WIDGET = {
  off: 'M451.5,468.5Q440,457 440,440v-320q0,-17 11.5,-28.5T480,80q17,0 28.5,11.5T520,120v320q0,17 -11.5,28.5T480,480q-17,0 -28.5,-11.5ZM339.5,811.5q-65.5,-28.5 -114,-77t-77,-114Q120,555 120,480q0,-61 20,-118.5T198,256q11,-14 28,-13.5t30,13.5q11,11 10,27t-11,30q-27,36 -41,79t-14,88q0,117 81.5,198.5T480,760q117,0 198.5,-81.5T760,480q0,-46 -13.5,-89.5T704,311q-10,-13 -11,-28.5t10,-26.5q12,-12 29,-12.5t28,12.5q39,48 59.5,105T840,480q0,75 -28.5,140.5t-77,114q-48.5,48.5 -114,77T480,840q-75,0 -140.5,-28.5Z',
  min: 'M480,643.5q-38,-0.5 -56,-27.5L200,280l336,224q27,18 28.5,55t-22.5,61q-24,24 -62,23.5ZM480,160q-59,0 -113.5,16.5T264,226l76,48q33,-17 68.5,-25.5T480,240q133,0 226.5,93.5T800,560q0,42 -11.5,83t-32.5,77H204q-23,-38 -33.5,-79T160,560q0,-36 8.5,-70T194,420l-48,-76q-30,47 -47.5,100T80,554q-1,57 13,109t41,99q11,18 30,28t40,10h552q21,0 40,-10t30,-28q26,-45 40,-95.5T880,560q0,-83 -31.5,-155.5t-86,-127Q708,223 635,191.5T480,160ZM473,473Z',
  adaptive: 'M276,680h76l40,-112h176l40,112h76L520,240h-80L276,680ZM414,504 L478,322h4l64,182L414,504ZM480,880q-83,0 -156,-31.5T197,763q-54,-54 -85.5,-127T80,480q0,-83 31.5,-156T197,197q54,-54 127,-85.5T480,80q83,0 156,31.5T763,197q54,54 85.5,127T880,480q0,83 -31.5,156T763,763q-54,54 -127,85.5T480,880ZM480,480ZM706.5,706.5Q800,613 800,480t-93.5,-226.5Q613,160 480,160t-226.5,93.5Q160,347 160,480t93.5,226.5Q347,800 480,800t226.5,-93.5Z',
  max: 'M480,643.5q38,-0.5 56,-27.5l224,-336 -336,224q-27,18 -28.5,55t22.5,61q24,24 62,23.5ZM480,160q59,0 113.5,16.5T696,226l-76,48q-33,-17 -68.5,-25.5T480,240q-133,0 -226.5,93.5T160,560q0,42 11.5,83t32.5,77h552q23,-38 33.5,-79t10.5,-85q0,-36 -8.5,-70T766,420l48,-76q30,47 47.5,100T880,554q1,57 -13,109t-41,99q-11,18 -30,28t-40,10L204,800q-21,0 -40,-10t-30,-28q-26,-45 -40,-95.5T80,560q0,-83 31.5,-155.5t86,-127Q252,223 325,191.5T480,160ZM487,473Z',
};
export function widget(mode) {
  const b = (id, text, i) => { const on = id === mode; return `<div class="col" id="w-${id}" style="flex:1;height:56px;${i ? 'margin-left:8px;' : ''}align-items:center;justify-content:center;gap:6px;border-radius:18px;background:${on ? '#dcebff' : '#fff'};border:1px solid ${on ? '#5b9dff' : '#00000012'}">
    <svg viewBox="0 0 960 960" width="18" height="18"><path d="${WIDGET[id]}"/></svg>${t('', text, 'font-size:11px;line-height:13px;font-weight:700')}</div>`; };
  const names = { off: S.widget_off, min: S.widget_min, adaptive: S.widget_adaptive, max: S.widget_max };
  return `<div class="col" style="background:#f4f6f8;border:1px solid #00000014;border-radius:24px;padding:14px;gap:14px;color:#111418">
    ${row(`<div class="grow">${t('', S.widget_title, 'font-size:13px;line-height:15px;font-weight:700')}</div><div style="border-radius:99px;background:#e9eef5;border:1px solid #00000012;padding:6px 8px;color:#5f6b7a">${t('', names[mode], 'font-size:10px;line-height:12px;font-weight:700')}</div>`)}
    <div class="row">${Object.entries(names).map(([id, x], i) => b(id, x, i)).join('')}</div></div>`;
}

/* ================= everything else: plain drawings ================= */
/* ---------- home screen ---------- */
export function home({ withWidget, mode = 'adaptive' } = {}) {
  const app = (id, name, own) => `<div class="col" id="h-${id}" style="align-items:center;gap:9px">${own ? '<div class="tile" style="width:58px;height:58px;border-radius:50%;background:#fff"><img src="/logo.png" width="46" height="46"></div>' : appIcon(id, 58)}${t('', name, 'font-size:12.5px;line-height:15px;font-weight:500;color:#fff;white-space:nowrap')}</div>`;
  const P = T.phone, g = list => `<div style="display:grid;grid-template-columns:repeat(4,1fr);gap:24px 8px">${list.join('')}</div>`;
  return `<div class="wall"></div><div class="col" style="position:relative;padding:20px 18px;gap:28px">
    ${withWidget ? widget(mode) : `<div class="col" style="align-items:center;gap:14px;color:#fff;padding:26px 0 14px">${t('', P.clock || P.time, 'font-size:72px;line-height:76px;font-weight:300;letter-spacing:-2px')}${t('bm', P.date, 'font-size:15px')}</div>`}
    ${g([app('feed', P.feed), app('reader', P.reader), app('game', P.game), app('video', P.video), app('music', P.music), app('notes', P.notes), app('gallery', P.gallery), app('own', S.app_name, true)])}</div>`;
}

/* ---------- example apps ---------- */
export const reader = (page = 0) => `<div class="col" style="background:#fbf6ea;min-height:842px;padding:26px 30px;gap:26px;color:#2d261b;font-family:Georgia,serif">
  <div style="font-size:26px;line-height:32px;font-weight:700">${esc(T.vertical.reader.title)}</div>
  ${T.vertical.reader.pages[page].map(x => `<p style="font-size:18px;line-height:31px">${esc(x)}</p>`).join('')}</div>`;
export function video(subtitle, seen = 42) {
  return `<div style="position:relative;height:231px;overflow:hidden"><svg viewBox="0 0 411 231" width="411.43" height="231.4">
      <defs><linearGradient id="sky" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#f0a873"/><stop offset=".6" stop-color="#f7d6a4"/></linearGradient></defs>
      <rect width="411" height="231" fill="url(#sky)"/><circle cx="292" cy="104" r="26" fill="#fff3d9"/><path d="M0 128L70 82l52 34 66-52 84 62 50-26 89 44v60H0z" fill="#9c6f78"/><path d="M0 150h411v81H0z" fill="#3c5a72"/><path d="M262 158h62M250 172h86M268 188h50" stroke="#f4cfa0" stroke-width="3" stroke-linecap="round" opacity=".7"/>
      <g transform="translate(-44 -30)"><path d="M96 176h96l-14 20h-66z" fill="#2a2430"/><path d="M142 172V112l40 52z" fill="#f5ead9"/><path d="M138 172v-48l-26 42z" fill="#d9c8b4"/></g></svg>
    <div style="position:absolute;left:0;right:0;bottom:16px;text-align:center"><span style="display:inline-block;background:#000a;color:#fff;border-radius:6px;padding:7px 12px;font-size:17px;line-height:22px">${esc(subtitle)}</span></div>
    <div style="position:absolute;left:0;right:0;bottom:0;height:4px;background:#ffffff55"><div style="height:100%;width:${seen}%;background:#e2483a"></div></div></div>
  <div class="col" style="padding:22px 18px;gap:18px">${t('tl', T.vertical.videoApp.title)}${t('bm v', T.vertical.videoApp.meta)}
    ${[['#8fb2ea', '#9ccfb4'], ['#e7b98a', '#e59aa8'], ['#c9a9e0', '#9fc6d8'], ['#9ccfb4', '#d8cc8c']].map(([a, b], i) => row(`<div style="width:150px;height:84px;border-radius:14px;background:linear-gradient(135deg,${a},${b})"></div>${sp(14)}<div class="col grow" style="gap:11px"><div style="height:11px;width:${88 - i * 7}%;border-radius:6px;background:#1a1b2052"></div><div style="height:9px;width:${52 + i * 6}%;border-radius:5px;background:#1a1b2021"></div></div>`)).join('')}</div>`;
}
// drive: how far the road has moved, in dp; x: the rocket
export function game(drive = 0, x = 205) {
  const lane = [[86, 120], [205, 210], [205, 330], [324, 60], [324, 160], [86, 430]].map(([x, y]) => [x, (y + drive) % 842]).map(([x, y]) => `<circle cx="${x}" cy="${y}" r="13" fill="#ffd25e"/><circle cx="${x}" cy="${y}" r="7" fill="#f0b02c"/>`).join('');
  return `<svg viewBox="0 0 411.43 842" width="411.43" height="842" style="background:#33217a"><path d="M60 0h292l60 842H0z" fill="#4a31a6"/><path d="M156 0L134 842M256 0l22 842" stroke="#7a60dc" stroke-width="5" stroke-dasharray="34 26" stroke-dashoffset="${-drive % 60}"/>
    <rect x="52" y="${(226 + drive) % 842}" width="78" height="52" rx="14" fill="#e2567a"/><rect x="284" y="${(300 + drive) % 842}" width="84" height="56" rx="14" fill="#e2567a"/>${lane}
    <g transform="translate(${x} ${drive ? 400 : 520})"><path d="M0-58L38 42 0 24-38 42z" fill="#fff"/><path d="M0-58L0 24-38 42z" fill="#cfd6f5"/><path d="M-13 44L0 84l13-40-13-7z" fill="#ffa23e"/></g>
    <rect x="18" y="18" width="128" height="42" rx="21" fill="#1c1150"/><text x="82" y="46" fill="#fff" font-size="21" font-weight="700" text-anchor="middle" font-family="Roboto">${(12480 + Math.floor(drive / 40) * 10).toLocaleString('en').replace(',', ' ')}</text></svg>`;
}

/* ---------- Android settings ---------- */
const page = html => col(html, 'padding:8px 16px;gap:12px');
const item = (id, title, sub = '', end = '') => row(grow(t('bl', title) + (sub ? t('bm v', sub) : ''), 6) + end, 'padding:18px 20px;border-radius:24px;background:var(--low)', id);
const choice = (id, title, sub, on) => row(`<div class="radio ${on ? 'sel' : ''}"></div>${sp(16)}${grow(t('tm', title, 'font-size:18px') + t('bm v', sub), 7)}`, `padding:22px 20px;border-radius:24px;background:${on ? 'var(--secondaryContainer)' : 'var(--low)'}`, id);
export const displayRates = sel => page(choice('high', T.vertical.display.high, T.vertical.display.highBody, sel === 'high') + choice('standard', T.vertical.display.standard, T.vertical.display.standardBody, sel === 'standard'));
export const unknownApps = on => page(row(`${tile('public', 44, 22, '#2b7fb8', '#fff', 24)}${sp(16)}${grow(t('tm', T.vertical.sources.browser))}`, 'padding:12px 6px') +
  row(`<div class="grow">${t('tm', T.vertical.sources.allow)}</div>${sw(+on)}`, 'padding:20px 22px;border-radius:28px;background:var(--primaryContainer);color:var(--onPrimaryContainer)', 'source') + t('bm v', T.vertical.sources.about, 'padding:6px 8px'));
export const softwareInfo = () => page(T.vertical.software.map(([a, b], i) => item(i === 3 ? 'build' : '', a, b)).join(''));
export const wirelessDebugging = (on = 1) => page(row(`<div class="grow">${t('tm', T.vertical.wireless.use)}</div>${sw(on)}`, 'padding:20px 22px;border-radius:28px;background:var(--primaryContainer);color:var(--onPrimaryContainer)', 'wireless') +
  row(`<span class="v">${icon('wifi')}</span>${sp(16)}${grow(t('bl', T.vertical.wireless.network) + t('bm v', T.vertical.wireless.connected), 6)}`, 'padding:16px 20px;border-radius:24px;background:var(--low)') +
  item('', T.vertical.wireless.device, 'Galaxy A52') + item('pair', T.vertical.wireless.pair, T.vertical.wireless.pairBody) );
export const pairCode = () => dialog(`${t('tl', T.vertical.wireless.dialog)}${gap(22)}${t('bm v', T.vertical.wireless.code)}${gap(14)}<div id="code">${t('', T.vertical.wireless.digits, 'font-size:44px;line-height:50px;font-weight:600;letter-spacing:5px')}</div>${gap(22)}${t('bm v', T.vertical.wireless.address)}${gap(26)}${answer('', T.phone.cancel, 'pair-cancel')}`);

/* ---------- notification panel with the pairing reply ---------- */
export function notification(code) {
  return `<div style="position:absolute;inset:0;z-index:8;background:#10131c;color:#fff;padding:44px 14px 0">
    <div style="display:grid;grid-template-columns:repeat(4,1fr);gap:12px;padding:0 6px 22px">${['wifi', 'phone_android', 'dark_mode', 'battery_saver'].map((x, i) => `<div style="display:grid;place-items:center"><div class="tile" style="width:58px;height:58px;border-radius:50%;background:${i ? '#ffffff22' : '#6fa0ff'};color:${i ? '#fff' : '#0b1838'}">${icon(x, 26)}</div></div>`).join('')}</div>
    <div class="col" style="background:#fff;color:var(--onSurface);border-radius:26px;padding:18px;gap:16px">
      ${row(shizukuIcon(34) + sp(12) + grow(t('ts', T.vertical.shizuku.name) + t('bm v', T.vertical.shizuku.found), 5))}
      ${row(`<div class="grow">${code ? t('', code, 'font-size:22px;line-height:28px;font-weight:600;letter-spacing:3px') : t('bl v', T.vertical.shizuku.enter)}</div><div id="send" style="color:var(--primary)">${icon('check')}</div>`, 'height:56px;border:2px solid var(--primary);border-radius:18px;padding:0 16px', 'reply')}</div></div>`;
}
// The phone is cropped, so the keypad sits right below the notification.
export function keypad(pressed) {
  return `<div id="keys" style="position:absolute;z-index:9;left:0;right:0;top:282px;background:#dfe2ea;color:#1a1b20;padding:10px 8px 58px;display:grid;grid-template-columns:repeat(3,1fr);gap:8px">${['1', '2', '3', '4', '5', '6', '7', '8', '9', '', '0', 'ok'].map(k =>
    `<div id="k-${k}" style="height:54px;border-radius:14px;display:grid;place-items:center;font-size:24px;background:${k === '' ? 'none' : k === 'ok' ? 'var(--primary)' : k === pressed ? '#c5cbe0' : '#fff'};color:${k === 'ok' ? '#fff' : 'inherit'}">${k === 'ok' ? icon('check') : k}</div>`).join('')}</div>`;
}

/* ---------- app store and Shizuku ---------- */
export const shizukuIcon = (size = 48) => `<div class="tile" style="width:${size}px;height:${size}px;border-radius:${size * .28}px;background:#3f51b5;color:#fff;font-size:${size * .5}px;font-weight:700;line-height:1">S</div>`;
export const store = () => page(row(shizukuIcon(76) + sp(18) + grow(t('hs', T.vertical.shizuku.name) + t('bm v', T.vertical.shizuku.by), 10), 'padding:18px 6px 8px') +
  `<div class="fbtn" id="store-install" style="height:48px;border-radius:24px;background:var(--primary);color:#fff">${t('tm', T.phone.install)}</div>` +
  `<div class="row" style="gap:12px;padding:10px 0">${['#8fb2ea', '#9ccfb4', '#c9a9e0'].map(c => `<div style="flex:1;height:200px;border-radius:20px;background:linear-gradient(160deg,${c},${c}88);padding:16px;display:flex;flex-direction:column;gap:9px">${[70, 90, 54].map(w => `<i style="height:8px;width:${w}%;border-radius:4px;background:#ffffffc4"></i>`).join('')}</div>`).join('')}</div>` +
  col([94, 88, 62].map(w => `<div style="height:10px;width:${w}%;border-radius:5px;background:#1a1b201f"></div>`).join(''), 'gap:13px;padding:6px'));
export function shizukuApp(running) {
  return page(row(`${tile(running ? 'check_circle' : 'help_outline', 48, 24, running ? '#2f8f6b' : '#757780', '#fff', 28)}${sp(16)}${grow(t('tm', running ? T.vertical.shizuku.running : T.vertical.shizuku.notRunning, 'font-size:18px') + t('bm v', running ? T.vertical.shizuku.viaAdb : T.vertical.shizuku.tapStart), 7)}`, 'padding:20px;border-radius:24px;background:var(--low)', 'shizuku-state') +
    col(`${row(`<span style="color:var(--primary)">${icon('wifi')}</span>${sp(16)}${grow(t('tm', T.vertical.shizuku.wireless))}`)}${t('bm v', T.vertical.shizuku.wirelessBody)}
      <div class="row" style="gap:10px"><div class="fbtn grow" id="pairing" style="height:44px">${t('ll', T.vertical.shizuku.pairing)}</div><div class="fbtn grow" id="start" style="height:44px;background:var(--primary);color:#fff">${t('ll', T.vertical.shizuku.start)}</div></div>`, 'padding:20px;gap:18px;border-radius:24px;background:var(--low)') +
    row(`<span class="v">${icon('apps')}</span>${sp(16)}${grow(t('tm', T.vertical.shizuku.authorized))}`, 'padding:20px;border-radius:24px;background:var(--low)'));
}
export const shizukuAllow = () => dialog(`<div style="display:grid;place-items:center">${shizukuIcon(44)}</div>${gap(20)}${t('tl', T.vertical.shizuku.allow, 'text-align:center')}${gap(24)}
  <div class="col" style="gap:8px"><div class="fbtn" id="always" style="height:48px;border-radius:24px">${t('ll', T.vertical.shizuku.always)}</div><div class="fbtn" style="height:48px;border-radius:24px;background:var(--low)">${t('ll', T.phone.deny)}</div></div>`);
export const notifyAllow = () => dialog(`<div style="display:grid;place-items:center;color:var(--primary)">${icon('notifications')}</div>${gap(20)}${t('tl', T.vertical.shizuku.notify, 'text-align:center')}${gap(24)}
  <div class="col" style="gap:8px"><div class="fbtn" id="notify" style="height:48px;border-radius:24px">${t('ll', T.phone.allow)}</div><div class="fbtn" style="height:48px;border-radius:24px;background:var(--low)">${t('ll', T.vertical.shizuku.dont)}</div></div>`);
export const wideToast = (text, top) => toast(text).replace('style="', `style="top:${top}px;`);
