// The app's screens, redrawn from the Compose code in app/src/main/java/.../ui.
// Sizes are dp. App texts come from the app's own strings.xml, so they always match the app.
import { ICONS } from './icons.js';

export let S = {};   // app strings
export let T = {};   // texts of the video
export function setTexts(app, video) { S = app; T = video; }

export const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
export const icon = (n, size = 24, style = '') =>
  `<svg viewBox="0 0 24 24" width="${size}" height="${size}" style="${style}">` +
  ICONS[n].map(([d, eo]) => `<path d="${d}"${eo ? ' fill-rule="evenodd"' : ''}/>`).join('') + '</svg>';
export const t = (cls, text, style = '') => `<span class="t ${cls}" style="${style}">${esc(text)}</span>`;
export const mix = (a, b, p) => `color-mix(in srgb, ${b} ${Math.round(p * 100)}%, ${a})`;
export const gap = h => `<div style="height:${h}px;flex:none"></div>`;

/* ---------- small Material parts ---------- */
export function sw(on) {            // on: 0..1
  const d = 16 + 8 * on, x = 6 + (24 - 6) * on - 2 - (on ? 0 : 0);
  return `<div class="sw" style="background:${mix('var(--highest)', 'var(--primary)', on)};border-color:${mix('var(--outline)', 'var(--primary)', on)}">
    <i style="width:${d}px;height:${d}px;left:${x}px;top:${14 - d / 2}px;background:${mix('var(--outline)', 'var(--onPrimary)', on)}"></i></div>`;
}
export const tile = (ic, size, r, bg, fg, is) =>
  `<div class="tile" style="width:${size}px;height:${size}px;border-radius:${r}px;background:${bg};color:${fg}">${icon(ic, is)}</div>`;
const pill = (text, sel) =>
  `<div class="pill ${sel ? 'sel' : ''}">${t('ll', text)}${icon('keyboard_arrow_right', 18)}</div>`;

const APPS = {
  game: ['sports_esports', '#6d4bd8'], reader: ['menu_book', '#c2662d'], music: ['music_note', '#c03a72'],
  notes: ['notes', '#2f8f6b'], gallery: ['photo', '#2b7fb8'],
  browser: ['public', '#2b7fb8'], mail: ['email', '#b3372e'], shop: ['storefront', '#2f8f6b'],
  feed: ['dynamic_feed', '#2563c9'], video: ['smart_display', '#b3372e'],
};
export const appIcon = (id, size = 44) =>
  `<div class="tile" style="width:${size}px;height:${size}px;border-radius:50%;background:${APPS[id][1]};color:#fff">${icon(APPS[id][0], size * .56)}</div>`;
const profileText = (p, long) => S[{ def: 'profile_mode_default', min: 'profile_mode_minimum', max: 'profile_mode_maximum',
  sys: long ? 'profile_mode_respect_app' : 'profile_mode_respect' }[p]];

/* ---------- phone ---------- */
export function phone({ x, y, scale, title, back, settings, body = '', scroll = 0, over = '', bottom = '', time = T.phone.time, battery, status = '' }) {
  const bar = title == null ? '' : `<div class="bar" style="background:var(--surface);${back ? 'padding-left:4px' : ''}">
      ${back ? `<div class="ib">${icon('arrow_back')}</div><div style="width:4px"></div>` : ''}
      <div class="title">${t('tl', title)}</div>
      ${settings ? `<div class="ib v" id="settings" style="margin-right:4px">${icon('settings')}</div>` : ''}</div>`;
  return `<div class="phone" style="left:${x}px;top:${y}px;transform:scale(${scale})">
    <div class="bezel"></div>
    <div class="screen">
      <div class="status"${status ? ` style="${status}"` : ''}><span>${esc(time)}</span>${icon('wifi_fill', 16)}${icon('signal_cellular_4_bar_fill', 14)}<div style="width:4px"></div>${battery ? `<b style="font-weight:600;margin-right:3px">${battery}%</b>` : ''}${battery ? `<span style="flex:none;position:relative;color:inherit"><span style="opacity:.35;display:block">${icon('battery_full_fill', 15)}</span><span style="position:absolute;inset:0;clip-path:inset(${95 - battery * .85}% 0 0 0)">${icon('battery_full_fill', 15)}</span></span>` : icon('battery_full_fill', 15)}</div>
      ${bar}
      <div class="body" style="${title == null ? 'top:24px;' : ''}${bottom ? `bottom:${bottom.h + 48}px` : ''}"><div class="scroll" style="top:${-scroll}px">${body}</div></div>
      ${bottom ? `<div style="position:absolute;left:0;right:0;bottom:48px;height:${bottom.h}px">${bottom.html}</div>` : ''}
      ${over}
      <div class="nav"><svg width="411.43" height="48" viewBox="0 0 411.43 48" fill="#44464f"><path d="M93 17.5v13a1.4 1.4 0 0 1-2.2 1.2l-10.6-6.5a1.4 1.4 0 0 1 0-2.4l10.6-6.5a1.4 1.4 0 0 1 2.2 1.2z"/><circle cx="205.5" cy="24" r="8.5"/><rect x="316" y="16.5" width="15.2" height="15.2" rx="1.6"/></svg></div>
    </div></div>`;
}

export const dialog = (html, p = 1) =>
  `<div class="scrim" style="background:rgba(0,0,0,${.32 * p})"></div>
   <div class="dialog" style="opacity:${p};transform:translateY(-50%) scale(${.92 + .08 * p})">${html}</div>`;
export const toast = (text, p = 1) => p <= 0 ? '' : `<div class="toast" style="opacity:${p}">${t('bm', text)}</div>`;

/* ---------- dashboard (DashboardContent.kt) ---------- */
function appRow(id, p) {
  return `<div class="row" style="padding:8px 0">${appIcon(id)}
    <div class="col grow" style="margin-left:14px;gap:1px">${t('ts one', T.phone[id])}${t('bs v one', 'com.example.' + id)}</div>
    <div style="margin-left:8px" id="row-${id}">${pill(profileText(p), p !== 'def')}</div></div>`;
}
function modeButton(id, ic, text, on) {
  return `<div id="mode-${id}" class="col" style="flex:1;align-items:center;gap:5px;padding:12px 6px;border-radius:24px;background:${mix('var(--high)', 'var(--primary)', on)};color:${mix('var(--onVariant)', 'var(--onPrimary)', on)}">
    ${icon(ic, 20)}${t('lm', text)}</div>`;
}
export function picker(label, value, id = '') {
  return `<div class="row"${id ? ` id="${id}"` : ''} style="border-radius:24px;background:var(--high);padding:13px 14px"><div class="col grow">${t('lm v', label)}<div style="height:2.5px"></div>${t('tm', value)}</div>
    <span style="color:var(--primary)">${icon('expand_more')}</span></div>`;
}
// mode: 'adaptive' | 'min' | 'max'; sel: weights for the three buttons while they cross-fade
// twoRates: 'rates' of a phone without custom rates, e.g. '60 / 90'; picked: [touch, idle] in Hz
export function dashboard({ mode, sel, apps, vendor = 'SAMSUNG', twoRates, picked = [] }) {
  const hz = r => r ? r + ' Hz' : S.custom_refresh_rate_default;
  const w = sel || { adaptive: +(mode === 'adaptive'), min: +(mode === 'min'), max: +(mode === 'max') };
  const label = mode === 'adaptive' ? S.mode_adaptive : S.mode_manual;
  const target = { adaptive: S.label_target_max_on_touch, min: S.label_target_minimum, max: S.label_target_maximum }[mode];
  const chip = (ic, text) => `<div class="row" style="flex:1;gap:8px;padding:8px 12px;border-radius:24px;background:color-mix(in srgb,var(--surface) 42%,transparent)">${icon(ic, 18)}${t('lm', text)}</div>`;
  return `<div class="col" style="padding:16px 20px">
    <div class="col" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);border-radius:28px;padding:16px;gap:10px">
      <div class="row">${tile('speed', 48, 16, 'var(--primary)', 'var(--onPrimary)', 28)}
        <div class="col grow" style="margin-left:14px;gap:2px">${t('tm', S.adaptive_hz_enabled)}${t('bs', `${label} · ${target}`)}</div>${sw(1)}</div>
      <div class="row" style="gap:8px;padding-top:6px">${chip('bolt', mode === 'adaptive' ? S.label_active : S.label_idle)}${chip('factory', vendor)}</div>
    </div>${gap(20)}
    <div class="col" style="gap:8px"><div style="padding:0 4px">${t('ts v', S.status_mode, 'font-weight:500')}</div>
      <div class="row" style="gap:8px">${modeButton('adaptive', 'speed', S.mode_adaptive, w.adaptive)}${modeButton('min', 'eco', S.minimum, w.min)}${modeButton('max', 'bolt', S.maximum, w.max)}</div>
      ${gap(12 - 0)}
      <div class="col card" style="border-radius:28px;padding:16px;gap:12px${twoRates ? ';background:#e1e2ec' : ''}">
        <div class="row" style="gap:12px">${twoRates ? tile('tune', 48, 16, 'var(--high)', 'var(--onVariant)', 28) : tile('tune', 48, 16, 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', 28)}
          <div class="col grow" style="gap:2px">${t('ts', S.custom_refresh_rate_title)}${t('bs v', twoRates ? S.custom_refresh_rate_only_standard.replace('%1$s', twoRates) : S.custom_refresh_rate_description)}</div></div>
        ${twoRates ? `<div style="height:48px;display:grid;align-items:center;padding:0 12px;color:var(--primary)">${t('ll', S.support_report_rates)}</div>` : mode === 'adaptive'
          ? picker(S.custom_adaptive_target_label, hz(picked[0]), 'rate-touch') + picker(S.custom_adaptive_idle_label, hz(picked[1]), 'rate-idle')
          : picker(S.custom_refresh_rate_label, S.custom_refresh_rate_default)}
      </div></div>${gap(20)}
    <div class="col card" style="border-radius:28px;padding:16px;gap:12px">
      <div class="row">${tile('grid_view', 48, 16, 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', 28)}
        <div class="col grow" style="margin-left:14px;gap:4px">${t('tm', S.per_app_title)}${t('bs v', S.per_app_desc)}</div></div>
      ${apps.map(([id, p]) => appRow(id, p)).join('')}
      <div class="row" id="all-apps" style="justify-content:center;padding:10px 0;color:var(--primary)">${t('ts', S.view_all_apps)}</div>
    </div>${gap(12)}</div>`;
}

/* ---------- per-app profiles (PerAppRefreshScreen.kt) ---------- */
export function perApp({ apps }) {
  const chips = [['all', 1], ['profile_mode_default'], ['profile_mode_respect_app'], ['profile_mode_minimum'], ['profile_mode_maximum']]
    .map(([k, on]) => `<div class="chip ${on ? 'sel' : ''}">${t('ll', S[k])}</div>`).join('');
  return `<div class="col" style="padding:8px 16px;gap:8px">
    <div class="col card" style="border-radius:28px;padding:16px;gap:10px">
      <div class="row" style="height:56px;border:1px solid var(--outline);border-radius:24px;padding:0 12px;gap:16px"><span class="v">${icon('search')}</span>${t('bl v', S.search_apps)}</div>
      <div class="row" style="gap:8px;height:48px;overflow:hidden">${chips}</div>
      <div class="row"><div class="col grow" style="gap:2px">${t('ts', S.show_system_apps)}${t('bs v', S.show_system_apps_description)}</div><div style="width:12px"></div>${sw(0)}</div>
    </div>
    <div class="col" style="border-radius:24px;padding:14px;background:var(--secondaryContainer);color:var(--onSurface)">
      <div class="row">${tile('layers', 44, 14, 'var(--secondary)', '#fff', 24)}<div style="width:14px"></div>
        <div class="col" style="gap:2px">${t('ts', S.all_listed_apps)}${t('bs v', S.user_app_count.replace('%1$d', apps.length))}</div></div>
      ${gap(12)}<div class="fbtn" style="gap:4px">${t('ll', S.apply_profile)}${icon('keyboard_arrow_right', 18)}</div></div>
    ${apps.map(([id, p]) => `<div class="row card" id="app-${id}" style="border-radius:24px;padding:14px">${appIcon(id)}<div style="width:14px"></div>
      <div class="col grow" style="gap:2px">${t('ts one', T.phone[id])}${t('bs v one', 'com.example.' + id)}</div><div style="width:8px"></div>${pill(profileText(p, true), p !== 'def')}</div>`).join('')}
  </div>`;
}
export function profileDialog(app, selected, p, twoRates) {
  const opt = (id, ic, title, desc) => {
    const on = id === selected;
    return `<div class="row" id="opt-${id}" style="border-radius:24px;padding:11px 12px;background:${on ? 'var(--secondaryContainer)' : 'var(--low)'};${on ? 'box-shadow:inset 0 0 0 1px color-mix(in srgb,var(--primary) 45%,transparent)' : ''}">
      ${tile(ic, 40, 14, on ? 'var(--primary)' : 'var(--high)', on ? '#fff' : 'var(--onVariant)', 21)}
      <div class="col grow" style="margin-left:12px;gap:2px">${t('ts', title)}${t('bs v', desc)}</div><div class="radio ${on ? 'sel' : ''}"></div></div>`;
  };
  const rate = selected === 'min' || selected === 'max'
    ? twoRates ? t('bs v', S.custom_refresh_rate_only_standard.replace('%1$s', twoRates)) : `<div class="col" style="padding-top:4px;gap:5px">${t('ll v', S.custom_refresh_rate_label)}<div class="row" style="flex-wrap:wrap;gap:16px 6px;padding:8px 0">
        <div class="chip sel">${t('ll', S.custom_refresh_rate_default)}</div>${[10, 24, 30, 48, 60, 80, 120].map(r => `<div class="chip">${t('ll', r + ' Hz')}</div>`).join('')}</div></div>` : '';
  return dialog(`<div class="col" style="gap:2px">${t('hs', T.phone[app])}${t('bm v', S.custom_refresh_profile_title)}</div>${gap(16)}
    <div class="col" style="gap:8px">
      ${opt('def', 'settings_suggest', S.profile_mode_default, S.profile_mode_default_description)}
      ${opt('sys', 'apps', S.profile_mode_respect_app, S.profile_mode_respect_app_description)}
      ${opt('min', 'eco', S.profile_mode_minimum, S.profile_mode_minimum_description)}
      ${opt('max', 'bolt', S.profile_mode_maximum, S.profile_mode_maximum_description)}${rate}</div>${gap(24)}
    <div class="row" style="justify-content:flex-end;gap:8px"><div style="padding:0 12px;color:var(--primary)">${t('ll', S.action_cancel)}</div>
      <div class="fbtn" id="apply" style="padding:0 24px">${t('ll', S.apply_profile)}</div></div>`, p);
}

/* ---------- setup (SetupContent.kt) ---------- */
export function setupCard({ id, ic, title, desc, ok, button, success, tag, extra = '' }) {
  return `<div class="col card" id="${id}" style="border-radius:24px;padding:16px;gap:10px">
    <div class="row"><div class="tile" style="width:52px;height:48px;border-radius:16px;background:color-mix(in srgb,var(--primaryContainer) 55%,transparent);color:var(--primary)">${icon(ic)}</div>
      <div class="col grow" style="margin-left:14px;gap:2px">${t('ts', title)}${t('bs v', desc)}</div>
      ${ok ? `<div class="tile" style="width:48px;height:48px;color:var(--primary)">${icon('check_circle')}</div>` : ''}</div>
    ${ok ? t('bs', success, 'color:var(--primary)') : `<div class="tag ${tag ? '' : 'crit'}">${t('lm', tag || S.label_missing, 'font-weight:700')}</div>`}
    ${ok ? '' : extra}
    ${ok ? '' : `<div class="obtn" id="${id}-btn" style="border-radius:18px">${t('ll', button)}</div>`}</div>`;
}
export const COMMAND = 'adb shell pm grant com.mahmutalperenunal.adaptivehz android.permission.WRITE_SECURE_SETTINGS';
export function setup({ acc, adb, shizuku }) {
  const code = `<div class="col" style="gap:6px">${t('bs v', S.setup_adb_instruction)}
    <div class="row" style="background:var(--high);border-radius:14px;padding:8px 4px 8px 12px"><div class="grow">${t('bs', COMMAND)}</div>
    <div class="tile" id="copy" style="width:48px;height:48px">${icon('content_copy')}</div></div></div>`;
  return `<div class="col" style="padding:16px 20px;gap:16px">
    <div class="col" style="background:var(--primaryContainer);color:var(--onPrimaryContainer);border-radius:28px;padding:20px;gap:8px">${t('tl', S.setup_title, 'font-weight:700')}${t('bm', S.setup_description)}</div>
    ${setupCard({ id: 'acc', ic: 'accessibility', title: S.setup_accessibility_title, desc: S.setup_accessibility_desc, ok: acc, button: S.setup_accessibility_button, success: S.setup_accessibility_enabled_message })}
    ${setupCard({ id: 'adb', ic: 'terminal', title: S.setup_adb_title, desc: S.setup_adb_desc, ok: adb, button: S.setup_adb_verify, success: S.setup_adb_granted_message, extra: code })}
    ${setupCard({ id: 'shizuku', ic: 'touch_app', title: S.setup_shizuku_title, desc: S.setup_shizuku_desc, ok: shizuku, button: S.shizuku_grant_permission, success: S.setup_shizuku_ready_message, tag: S.label_recommended })}
    ${setupCard({ id: 'bat', ic: 'battery_saver', title: S.setup_battery_title, desc: S.setup_battery_desc, ok: false, button: S.open_battery_settings, tag: S.label_recommended })}
    ${setupCard({ id: 'usage', ic: 'history', title: S.setup_usage_access_title, desc: S.setup_usage_access_desc, ok: false, button: S.setup_usage_access_button, tag: S.label_recommended })}
  </div>`;
}
export function setupBottom(ready) {
  const btn = ready ? 'background:var(--secondaryContainer);color:var(--onSecondaryContainer)' : 'background:#dfdde4;color:#1a1b2061';
  return { h: ready ? 120 : 162, html: `<div class="col" style="padding:12px 20px;gap:8px;align-items:center">
    <div class="fbtn" id="continue" style="width:100%;margin:4px 0;${btn}">${t('ll', S.setup_continue_button)}</div>
    ${ready ? '' : t('bs', S.setup_continue_required_hint, 'color:var(--error);text-align:center;width:100%')}
    <div style="height:48px;display:grid;place-items:center;color:var(--primary)">${t('ll', S.support_setup_help)}</div></div>` };
}

/* ---------- settings (SettingsScreen.kt) ---------- */
export function settings({ shizuku, battery, stability, delay, more }) {
  const lead = ic => tile(ic, 40, 16, 'var(--secondaryContainer)', 'var(--onSecondaryContainer)', 22);
  const row = (id, ic, title, sub, on) => `<div class="row card" id="${id}" style="border-radius:16px;padding:12px 14px">${lead(ic)}<div style="width:14px"></div>
    <div class="col grow" style="gap:4px">${t('ts', title)}${t('bs v', sub)}</div>${on == null ? '' : `<div style="width:12px"></div>${sw(on)}`}</div>`;
  const opts = [250, 500, 750, 1000, 1500, 2000, 2500, 3000, 3500, 4000, 4500], n = opts.length - 1;
  const fmt = ms => ms < 1000 ? ms + 'ms' : ms / 1000 + 's';
  const i = Math.min(n, Math.max(0, delay)), W = 411.43 - 32 - 28, hx = 2 + (W - 4) * i / n, cur = fmt(opts[Math.floor(i + 1e-6)]);
  const ticks = opts.map((_, k) => { const x = 8 + (W - 16) * k / n; return Math.abs(x - hx) < 9 ? '' : `<circle cx="${x}" cy="22" r="2" fill="${k < i ? 'var(--secondaryContainer)' : 'var(--primary)'}"/>`; }).join('');
  return `<div class="col" style="padding:0 16px;gap:8px">
    <div style="padding:14px 0 2px 4px;color:var(--primary)">${t('lm', S.settings_section_behavior, 'font-weight:700')}</div>
    ${row('s-acc', 'accessibility', S.setup_accessibility_title, S.settings_accessibility_working_summary)}
    ${row('s-adb', 'terminal', S.setup_adb_title, S.settings_adb_granted_summary)}
    ${row('s-usage', 'history', S.setup_usage_access_title, S.settings_usage_access_granted_summary)}
    ${row('s-shizuku', 'touch_app', S.setup_shizuku_title, shizuku ? S.settings_shizuku_ready_summary : S.settings_shizuku_recommended_summary)}
    ${row('s-battery', 'battery_saver', S.settings_item_battery_optimization, battery ? S.settings_battery_optimizations_disabled_summary : S.settings_battery_optimization_recommended_summary)}
    ${row('s-notif', 'notifications', S.settings_item_notification_permission, S.settings_notifications_enabled_summary)}
    ${row('s-stability', 'sync', S.settings_item_stability_mode, S.settings_value_stability_mode_summary, stability)}
    ${row('s-saver', 'battery_saver', S.settings_item_keep_active_during_battery_saver, S.settings_value_keep_active_during_battery_saver_summary, 0)}
    <div class="col card" id="s-delay" style="border-radius:16px;padding:14px;gap:12px"><div class="row">${lead('speed')}<div style="width:14px"></div>
      <div class="col grow" style="gap:4px">${t('ts', S.settings_item_drop_delay)}${t('bs v', S.settings_value_drop_delay_summary.replace('%1$s', cur))}</div></div>
      <svg id="slider" width="${W}" height="44" viewBox="0 0 ${W} 44"><path fill="var(--primary)" d="M8 14H${Math.max(8, hx - 10)}a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H8a8 8 0 0 1 0-16z"/>
        <path fill="var(--secondaryContainer)" d="M${W - 8} 14H${hx + 10}a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2H${W - 8}a8 8 0 0 0 0-16z"/>${ticks}<rect id="handle" x="${hx - 2}" y="0" width="4" height="44" rx="2" fill="var(--primary)"/></svg>
      <div style="position:relative;height:16.4px"><div style="position:absolute;left:${i / n * 100}%;transform:translateX(${-i / n * 100}%);color:var(--primary)">${t('ll', cur, 'font-weight:700')}</div></div></div>
    <div style="padding:14px 0 2px 4px;color:var(--primary)">${t('lm', S.settings_section_appearance, 'font-weight:700')}</div>
    ${row('s-theme', more ? 'dark_mode' : 'settings', S.settings_item_theme, S.settings_value_theme_system)}${more ? row('s-language', 'language', S.settings_item_language, S.settings_value_language_system)
      + `<div style="padding:14px 0 2px 4px;color:var(--primary)">${t('lm', S.usage_reporting_section, 'font-weight:700')}</div>` + row('s-usage-report', 'insights', S.usage_reporting_title, S.usage_reporting_summary, 1)
      + `<div style="padding:14px 0 2px 4px;color:var(--primary)">${t('lm', S.support_section, 'font-weight:700')}</div>` + row('s-support', 'email', S.support_title, S.support_summary) : ''}
  </div>`;
}

/* ---------- generic screens that do not belong to the app ---------- */
export function feed() {
  const c = ['#8fb2ea', '#e7b98a', '#9ccfb4', '#c9a9e0', '#e59aa8', '#9fc6d8', '#d8cc8c'];
  const line = (w, h = 9, o = .13) => `<div style="width:${w}%;height:${h}px;border-radius:5px;background:rgba(26,27,32,${o})"></div>`;
  return `<div class="col" style="padding:8px 16px;gap:14px">${Array.from({ length: 14 }, (_, i) => `
    <div class="card col" style="border-radius:24px;overflow:hidden"><div style="height:120px;background:linear-gradient(135deg,${c[i % 7]},${c[(i + 3) % 7]})"></div>
      <div class="col" style="padding:16px;gap:10px">${line(56 + i * 7 % 30, 12, .34)}${line(94)}${line(70 + i * 11 % 24)}</div></div>`).join('')}</div>`;
}
export function releasePage({ pressed }) {
  const p = T.phone;
  return `<div class="col" style="background:#fff;min-height:880px">
    <div style="padding:10px 14px;background:var(--high)"><div class="row" style="height:44px;border-radius:22px;background:#fff;padding:0 16px;gap:10px"><span class="v">${icon('lock', 16)}</span>${t('bm one', 'github.com/mahmutaunal/Adaptive-Hz/releases')}</div></div>
    <div class="col" style="padding:22px 20px;gap:14px">
      <div class="col" style="gap:6px">${t('bm', 'mahmutaunal / Adaptive-Hz', 'color:#2a5db0;font-weight:500')}${t('hs', p.releases)}</div>
      <div class="col" style="border:1px solid #d5d8e0;border-radius:14px;padding:18px;gap:14px">
        <div class="col" style="gap:12px">${t('tl', S.app_name, 'font-weight:700')}<div class="row" style="gap:10px"><div style="border:1px solid #1a7f37;color:#1a7f37;border-radius:12px;padding:5px 10px">${t('lm', p.latest)}</div></div></div>
        ${[92, 98, 74].map(w => `<div style="height:9px;width:${w}%;border-radius:5px;background:#1a1b201c"></div>`).join('')}
        <div style="height:1px;background:#d5d8e0"></div>${t('tm', p.assets)}
        <div class="row" id="apk" style="border:1px solid #d5d8e0;border-radius:12px;padding:14px 12px;gap:10px;background:${pressed ? '#dfe9fb' : '#fff'}"><span class="v">${icon('folder_zip', 22)}</span>
          <div class="col grow" style="gap:5px">${t('bm one', 'AdaptiveHz.apk', 'color:#2a5db0;font-weight:600')}</div></div>
      </div></div></div>`;
}
// Android's own screens, drawn simply: they look different on each phone.
export const snack = p => p <= 0 ? '' : `<div class="snack" style="opacity:${p};transform:translateY(${14 * (1 - p)}px)"><div class="grow">${t('bm', T.phone.downloaded)}</div><div id="snack-open" style="color:#adc6ff;padding:4px 6px">${t('ll', T.phone.open)}</div></div>`;
export const answer = (no, yes, id) => `<div class="row" style="justify-content:flex-end;gap:28px;color:var(--primary)">${no ? t('ll', no) : ''}<div id="${id}">${t('ll', yes)}</div></div>`;
export function installDialog(p, done) {
  return p <= 0 ? '' : dialog(`<div class="row" style="gap:14px"><img src="/logo.png" width="40" height="40">${t('tl', S.app_name)}</div>${gap(20)}${t('bl', done ? T.phone.installed : T.phone.installQuestion)}${gap(30)}
    ${done ? answer(T.phone.done, T.phone.open, 'install') : answer(T.phone.cancel, T.phone.install, 'install')}`, p);
}
export const allowDialog = p => p <= 0 ? '' : dialog(`${t('tl', T.phone.allowQuestion)}${gap(30)}${answer(T.phone.deny, T.phone.allow, 'allow-service')}`, p);
export const restrictedDialog = p => p <= 0 ? '' : dialog(`${t('tl', T.phone.restrictedTitle)}${gap(16)}${t('bm v', T.phone.restrictedBody)}${gap(28)}${answer('', T.phone.ok, 'restricted-ok')}`, p);
export function servicesPage() {
  return `<div class="col" style="padding:8px 20px"><div class="row" id="app-entry" style="border-radius:28px;background:var(--low);gap:16px;padding:16px 18px"><img src="/logo.png" width="44" height="44">
    <div class="col grow" style="gap:4px">${t('tm', S.app_name)}${t('bs v', T.phone.off)}</div></div></div>`;
}
export function accessibilityPage(on) {
  return `<div class="col" style="padding:8px 20px;gap:18px">
    <div class="row" id="service" style="border-radius:28px;background:var(--primaryContainer);color:var(--onPrimaryContainer);padding:20px 22px"><div class="grow">${t('tm', T.phone.useService)}</div>${sw(on)}</div>
    <div class="row" style="gap:14px;padding:4px 6px"><img src="/logo.png" width="44" height="44"><div class="grow">${t('bm v', T.phone.serviceAbout)}</div></div></div>`;
}
export function appInfoPage() {
  const p = T.phone, r = (ic, a) => `<div class="row" style="gap:18px;padding:15px 6px"><span class="v">${icon(ic)}</span>${t('bl', a)}</div>`;
  return `<div class="col" style="padding:8px 20px;gap:14px"><div class="col" style="align-items:center;gap:14px;padding:44px 0 14px"><img src="/logo.png" width="72" height="72">${t('hs', S.app_name)}</div>
      <div class="row" style="gap:10px">${[p.open, p.uninstall, p.forceStop].map(x => `<div class="fbtn grow">${t('ll', x)}</div>`).join('')}</div>
      <div class="col">${r('notifications', p.notifications)}${r('lock', p.permissions)}${r('battery_saver', p.battery)}${r('description', p.storage)}</div></div>`;
}
export const overflow = open => `<div class="tile" id="more" style="position:absolute;z-index:6;right:4px;top:32px;width:48px;height:48px">${icon('more_vert')}</div>
  ${open > 0 ? `<div id="allow" style="position:absolute;z-index:7;right:14px;top:78px;background:#fff;border-radius:12px;padding:17px ${T.phone.allowRestricted.length > 26 ? 52 : 20}px 17px 20px;box-shadow:0 4px 16px #0004;opacity:${open}">${t('bl', T.phone.allowRestricted)}</div>` : ''}`;
