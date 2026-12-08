'use strict';

const params = new URLSearchParams(window.location.search);

const INITIAL_RECORDS = [
  {
    id: 'r1',
    kind: 'renewal',
    bucket: 'overdue',
    en: 'Airtel prepaid recharge',
    te: 'ఎయిర్‌టెల్ ప్రీపెయిడ్ రీచార్జ్',
    dueDate: '2026-12-09',
    dueTime: '14:00',
    dueEn: 'Today · 2:00 PM (Overdue)',
    dueTe: 'ఈ రోజు · మధ్యాహ్నం 2:00 (గడువు దాటింది)',
    amountPaise: 29900,
    notesEn: '28-day family number plan renewal.',
    notesTe: '28 రోజుల ప్లాన్ రెన్యూవల్.',
    source: 'Airtel prepaid recharge ₹299 on 2026-12-09T14:00:00+05:30',
    confirmedAt: '2026-12-08 09:15 IST',
    version: 1,
    status: 'active',
    reminderPref: '15m'
  },
  {
    id: 'r2',
    kind: 'task',
    bucket: 'today',
    en: 'Honda Activa periodic service',
    te: 'హోండా యాక్టివా సర్వీసింగ్',
    dueDate: '2026-12-09',
    dueTime: '17:30',
    dueEn: 'Today · 5:30 PM',
    dueTe: 'ఈ రోజు · సాయంత్రం 5:30',
    amountPaise: null,
    notesEn: 'Engine oil check and brake pad adjustment at local workshop.',
    notesTe: 'ఇంజిన్ ఆయిల్ మరియు బ్రేక్ ప్యాడ్ తనిఖీ.',
    source: 'Honda Activa periodic service on 2026-12-09T17:30:00+05:30',
    confirmedAt: '2026-12-08 18:40 IST',
    version: 1,
    status: 'active',
    reminderPref: '1h'
  },
  {
    id: 'r3',
    kind: 'task',
    bucket: 'upcoming',
    en: 'Monthly groceries (rice & cooking oil)',
    te: 'నెలవారీ కిరాణా (బియ్యం & నూనె)',
    dueDate: '2026-12-10',
    dueTime: '10:00',
    dueEn: 'Tomorrow · 10:00 AM',
    dueTe: 'రేపు · ఉదయం 10:00',
    amountPaise: 185000,
    notesEn: 'Sona Masoori 25 kg bag and sunflower oil.',
    notesTe: 'సోనా మసూరి బియ్యం 25 కేజీలు మరియు వంట నూనె.',
    source: 'Monthly groceries ₹1,850 on 2026-12-10T10:00:00+05:30',
    confirmedAt: '2026-12-08 20:10 IST',
    version: 1,
    status: 'active',
    reminderPref: '1h'
  },
  {
    id: 'r4',
    kind: 'renewal',
    bucket: 'upcoming',
    en: 'Two-wheeler third-party insurance',
    te: 'బైక్ థర్డ్-పార్టీ బీమా రెన్యూవల్',
    dueDate: '2027-01-10',
    dueTime: '10:00',
    dueEn: '10 Jan 2027 · 10:00 AM',
    dueTe: '10 జనవరి 2027 · ఉదయం 10:00',
    amountPaise: 145000,
    notesEn: 'Annual policy renewal checklist.',
    notesTe: 'వార్షిక పాలసీ రెన్యూవల్.',
    source: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30',
    confirmedAt: '2026-12-07 11:00 IST',
    version: 1,
    status: 'active',
    reminderPref: '1d'
  },
  {
    id: 'r5',
    kind: 'loan',
    bucket: 'upcoming',
    en: 'Hand-loan to Ramesh (sample)',
    te: 'రమేష్‌కు ఇచ్చిన అప్పు (నమూనా)',
    dueDate: '',
    dueTime: '',
    dueEn: 'No repayment date set',
    dueTe: 'తిరిగి ఇచ్చే తేదీ నిర్ణయించలేదు',
    amountPaise: 200000,
    notesEn: 'Friendly cash help; check in gently next month.',
    notesTe: 'స్నేహితుడికి ఇచ్చిన మొత్తం.',
    source: 'స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను',
    confirmedAt: '2026-12-06 16:20 IST',
    version: 1,
    status: 'active',
    reminderPref: 'none'
  },
  {
    id: 'r6',
    kind: 'memory',
    bucket: 'historical',
    en: 'Passport Seva Kendra appointment centre: Madhapur',
    te: 'పాస్‌పోర్ట్ సేవా కేంద్రం: మాదాపూర్',
    dueDate: '',
    dueTime: '',
    dueEn: 'Saved note · Personal',
    dueTe: 'సేవ్ చేసిన నోట్ · వ్యక్తిగతం',
    amountPaise: null,
    notesEn: 'Counter B document verification reference.',
    notesTe: 'కౌంటర్ B డాక్యుమెంట్ తనిఖీ వివరాలు.',
    source: 'Passport Seva Kendra Madhapur',
    confirmedAt: '2026-11-28 14:15 IST',
    version: 1,
    status: 'active',
    reminderPref: 'none',
    maskedPreview: null
  },
  {
    id: 'r7',
    kind: 'memory',
    bucket: 'historical',
    en: 'Family Health Policy Number (sample)',
    te: 'కుటుంబ ఆరోగ్య బీమా పాలసీ నంబర్ (నమూనా)',
    dueDate: '',
    dueTime: '',
    dueEn: 'Saved note · Masked',
    dueTe: 'సేవ్ చేసిన నోట్ · మాస్క్ చేయబడింది',
    amountPaise: null,
    notesEn: 'Provider customer helpline saved for emergencies.',
    notesTe: 'అత్యవసర సహాయం కోసం పాలసీ వివరాలు.',
    source: 'Health policy reference MH-9021-4829',
    confirmedAt: '2026-11-20 09:00 IST',
    version: 1,
    status: 'completed',
    maskedPreview: '•••• •••• 4829',
    unmaskedValue: 'MH-9021-4829'
  }
];

function parseDeterministic(source) {
  const s = (source || '').trim();
  const low = s.toLowerCase();
  let kind = 'memory';
  if (/lent|loan|అప్పు|ఇచ్చాను/.test(low)) kind = 'loan';
  else if (/renew|insurance|recharge|బీమా|రీచార్జ్/.test(low)) kind = 'renewal';
  else if (/remind|service|grocer|bill|book|buy|గుర్తు|కొనాలి|బుక్|బిల్లు/.test(low)) kind = 'task';

  let amountPaise = null;
  const mAmt = s.match(/(?:₹|rs\.?\s*|inr\s*)([0-9][0-9,]*)(?:\.([0-9]{1,2}))?/i);
  if (mAmt) {
    const whole = parseInt(mAmt[1].replaceAll(',', ''), 10);
    const frac = parseInt((mAmt[2] || '').padEnd(2, '0'), 10);
    amountPaise = whole * 100 + frac;
  }

  let dueDate = '';
  let dueTime = '';
  const mIso = s.match(/(\d{4}-\d{2}-\d{2})T(\d{2}:\d{2})/);
  if (mIso && kind !== 'memory') {
    dueDate = mIso[1];
    dueTime = mIso[2];
  }

  const hasRelativePhrase = /\b(tomorrow|tonight|next week|evening|morning)\b|రేపు|సాయంత్రం|ఉదయం/i.test(s);
  const ambiguous = (kind === 'task' || kind === 'renewal') && !dueDate && (hasRelativePhrase || true);

  return {
    draftId: 'd_' + Math.random().toString(36).slice(2, 8),
    source: s,
    kind,
    title: s.slice(0, 120),
    dueDate,
    dueTime: dueTime || (dueDate ? '10:00' : ''),
    amountStr: amountPaise !== null ? (amountPaise / 100).toFixed(2) : '',
    notes: '',
    visibility: 'private',
    reminderPref: kind === 'memory' ? 'none' : '15m',
    ambiguous: (kind === 'task' || kind === 'renewal') ? !dueDate : false,
    stale: false,
    parsedOnce: true
  };
}

const state = {
  mode: params.get('mode') || 'interactive',
  screenId: Number(params.get('screen')) || 5,
  history: [],
  lang: params.get('lang') || 'en',
  themePref: params.get('theme') || 'light', // 'system' | 'light' | 'dark'
  device: params.get('device') || 'phone',   // 'phone' | 'comfort' | 'foldable' | 'tablet'
  chromeless: params.get('chromeless') === '1',
  pauseSplash: params.get('pauseSplash') === '1',
  onboarded: params.get('onboarded') === 'true',
  userName: 'Mohan',
  aiTone: 'Calm & Concise',
  focusAreas: ['Renewals', 'Loans', 'Tasks'],
  selectedRecordId: params.get('record') || 'r6',
  selectedReminderId: params.get('reminder') || 'r1',
  revealSensitive: false,
  familyTab: 'chat', // 'chat' | 'groceries' | 'tasks' | 'memories' | 'goals'
  familyConsent: {
    mohan: true,
    lakshmi: false,
    raju: null
  },
  voiceState: 'idle', // 'idle' | 'listening' | 'processing' | 'review' | 'stopped'
  voiceTranscript: 'రేపు ఉదయం 9 గంటలకు గ్యాస్ సిలిండర్ బుక్ చేయి',
  aiInput: '',
  aiProcessing: false,
  aiError: false,
  aiMessages: [
    { role: 'user', en: "What's due today?", te: 'ఈ రోజు ఏ పనులు ఉన్నాయి?' },
    {
      role: 'ai',
      en: 'You have 2 priority items today: Airtel prepaid recharge (₹299, overdue from 2:00 PM) and Honda Activa service at 5:30 PM.',
      te: 'ఈ రోజు 2 ముఖ్యమైన పనులు ఉన్నాయి: ఎయిర్‌టెల్ రీచార్జ్ (₹299, మధ్యాహ్నం 2:00 గడువు దాటింది) మరియు సాయంత్రం 5:30 కి యాక్టివా సర్వీసింగ్.',
      sources: ['r1', 'r2'],
      proposal: null
    }
  ],
  records: INITIAL_RECORDS.map(r => ({ ...r })),
  confirmedDraftIds: new Set(),
  draft: parseDeterministic('Airtel prepaid recharge ₹299 on 2026-12-09T18:00:00+05:30'),
  searchQuery: '',
  memCategory: 'all',
  sysState: params.get('sys') || 'offline',
  replanChoice: '19:30',
  modal: null, // null | { type: 'delete', recordId } | { type: 'edit', recordId } | { type: 'export' } | { type: 'attach' } | { type: 'reschedule', recordId }
  toast: '',
  quickInput: ''
};

let splashTimer = null;

function effectiveTheme() {
  if (state.themePref === 'system') {
    return (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) ? 'dark' : 'light';
  }
  return state.themePref;
}

function esc(str) {
  return String(str ?? '')
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}

function fmtInr(paise) {
  if (paise === null || paise === undefined) return '';
  return '₹' + (paise / 100).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function navigateTo(id, push = true) {
  if (push && state.screenId !== id && ![1, 2, 3, 4].includes(state.screenId)) {
    state.history.push(state.screenId);
  }
  state.screenId = id;
  state.toast = '';
  state.modal = null;
  renderAll();
}

function goBack() {
  const prev = state.history.pop();
  state.screenId = prev || 5;
  state.toast = '';
  state.modal = null;
  renderAll();
}

function confirmCurrentDraft(draftObj) {
  if (!draftObj.parsedOnce || draftObj.stale) {
    state.toast = state.lang === 'te' ? 'సవరించిన టెక్స్ట్‌ను ముందుగా విశ్లేషించండి.' : 'Source text changed. Click Interpret Source first.';
    return false;
  }
  if ((draftObj.kind === 'task' || draftObj.kind === 'renewal') && (!draftObj.dueDate || !draftObj.dueTime)) {
    state.toast = state.lang === 'te' ? 'ఖచ్చితమైన తేదీ మరియు సమయాన్ని ఎంచుకోండి.' : 'Choose an exact date and time first—never guessed.';
    return false;
  }
  if (draftObj.kind === 'loan' && (draftObj.amountStr === '' || Number(draftObj.amountStr) < 0 || Number.isNaN(Number(draftObj.amountStr)))) {
    state.toast = state.lang === 'te' ? 'అప్పు మొత్తాన్ని (₹) సరిగ్గా నమోదు చేయండి.' : 'Enter a valid non-negative loan amount (₹).';
    return false;
  }
  if (state.confirmedDraftIds.has(draftObj.draftId)) {
    state.toast = state.lang === 'te' ? 'ఈ డ్రాఫ్ట్ ఇప్పటికే సేవ్ చేయబడింది (నకిలీ నిరోధించబడింది).' : 'Already confirmed—duplicate record prevented.';
    return false;
  }
  const amountPaise = draftObj.amountStr !== '' ? Math.round(Number(draftObj.amountStr) * 100) : null;
  const dueDisplay = draftObj.dueDate ? `${draftObj.dueDate} · ${draftObj.dueTime} IST` : (state.lang === 'te' ? 'తేదీ లేదు' : 'No due date');
  const rec = {
    id: 'r_' + Date.now(),
    kind: draftObj.kind,
    bucket: draftObj.dueDate === '2026-12-09' ? 'today' : (draftObj.kind === 'memory' ? 'historical' : 'upcoming'),
    en: draftObj.title,
    te: draftObj.title,
    dueDate: draftObj.dueDate,
    dueTime: draftObj.dueTime,
    dueEn: dueDisplay,
    dueTe: dueDisplay,
    amountPaise,
    notesEn: draftObj.notes || 'Confirmed from capture review.',
    notesTe: draftObj.notes || 'వినియోగదారు నిర్ధారణతో సేవ్ చేయబడింది.',
    source: draftObj.source,
    confirmedAt: '2026-12-09 05:25 IST',
    version: 1,
    status: 'active',
    reminderPref: draftObj.reminderPref
  };
  state.records.unshift(rec);
  state.confirmedDraftIds.add(draftObj.draftId);
  state.toast = state.lang === 'te' ? 'నిర్ధారించబడింది మరియు సేవ్ చేయబడింది.' : 'Confirmed and saved to your personal list.';
  return true;
}

function renderTopAppBar(screenId, lang) {
  if ([1, 2, 3, 4].includes(screenId)) return '';
  const I = MOMO_ICONS;
  const te = lang === 'te';
  const meta = MOMO_SCREENS.find(s => s.id === screenId);
  const isRootTab = [5, 6, 9, 14, 15].includes(screenId);
  const overdueCount = state.records.filter(r => r.status === 'active' && (r.bucket === 'overdue' || r.bucket === 'today')).length;

  const left = isRootTab
    ? `<span class="app-topbar-title ${te ? 't-telugu' : ''}">${esc(te ? meta.te : meta.en)}</span>`
    : `<button class="icon-btn" data-action="go-back" aria-label="Back">${I.back}</button><span class="app-topbar-title ${te ? 't-telugu' : ''}">${esc(te ? meta.te : meta.en)}</span>`;

  let right = '';
  if (screenId === 5) {
    right = `<button class="icon-btn" data-goto="13" aria-label="Action Centre">${I.bell}${overdueCount > 0 ? '<span class="notif-dot"></span>' : ''}</button>`;
  } else if (screenId === 6) {
    right = `<button class="momo-btn secondary" style="min-height:44px;padding:6px 12px;font-size:12.5px;" data-action="new-chat">${te ? 'కొత్త చాట్' : 'New Chat'}</button>`;
  } else if (screenId === 9) {
    right = `<button class="icon-btn" data-goto="8" aria-label="Add Memory">${I.plus}</button>`;
  }

  return `<header class="app-topbar"><div class="app-topbar-left">${left}</div><div>${right}</div></header>`;
}

function renderRecordRow(r, te, targetScreen = null) {
  const gotoId = targetScreen || ((r.kind === 'task' || r.kind === 'renewal') ? 11 : 10);
  const iconBg = r.bucket === 'overdue' ? 'due' : (r.kind === 'renewal' ? 'ai' : '');
  const statusTag = r.status === 'completed'
    ? `<span class="tag-pill ok">${te ? 'పూర్తయింది' : 'Done'}</span>`
    : (r.bucket === 'overdue'
      ? `<span class="tag-pill due">${te ? 'గడువు దాటింది' : 'Overdue'}</span>`
      : `<span class="tag-pill">${te ? 'నిర్ధారితం' : 'Confirmed'}</span>`);

  return `
    <div class="clean-row">
      <div class="row-icon-badge ${iconBg}">${kindIcon(r.kind)}</div>
      <div class="row-main" style="cursor:pointer;" data-open-record="${r.id}" data-target="${gotoId}">
        <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
        <div class="row-meta ${te ? 't-telugu' : ''}">${esc(te ? r.dueTe : r.dueEn)}${r.amountPaise !== null ? ' · ' + esc(fmtInr(r.amountPaise)) : ''}</div>
      </div>
      ${statusTag}
    </div>`;
}

function renderScreenBody(screenId, lang, theme, deviceKind) {
  const te = lang === 'te';
  const I = MOMO_ICONS;
  const T = MOMO_TRANSLATIONS[lang];
  const A = MOMO_ASSETS;
  const isAdaptive = (deviceKind === 'tablet' || deviceKind === 'foldable');

  if (isAdaptive && [5, 6, 9, 17, 19].includes(screenId)) {
    return renderAdaptiveWorkspace(screenId, lang, theme, deviceKind);
  }

  switch (screenId) {
    case 1:
      return `
        <div class="splash-canvas ${theme === 'dark' ? 'splash-dark' : 'splash-light'}">
          <div class="splash-logo-wrap">
            <img src="${theme === 'light' ? A.stackedLight : A.stackedDark}" alt="MOMO Life — One Life. Live It Better." class="splash-logo-img">
          </div>
        </div>`;

    case 2:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:18px;padding-top:14px;">
          <div style="display:flex;flex-direction:column;gap:14px;">
            <img src="${theme === 'light' ? A.logoLightHeader : A.logoDark}" alt="MOMO Life" style="height:30px;width:auto;align-self:flex-start;border-radius:6px;">
            <h1 class="h-editorial ${te ? 't-telugu' : ''}" style="margin-top:8px;">${esc(T.welcomeTitle)}</h1>
            <p class="t-body ${te ? 't-telugu' : ''}">${esc(T.welcomeSub)}</p>
            <div class="clean-list" style="margin-top:8px;">
              <div class="clean-row">
                <div class="row-icon-badge ai">${I.check}</div>
                <div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${esc(T.welcomeP1Title)}</div><div class="row-meta ${te ? 't-telugu' : ''}">${esc(T.welcomeP1Desc)}</div></div>
              </div>
              <div class="clean-row">
                <div class="row-icon-badge">${I.shield}</div>
                <div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${esc(T.welcomeP2Title)}</div><div class="row-meta ${te ? 't-telugu' : ''}">${esc(T.welcomeP2Desc)}</div></div>
              </div>
            </div>
          </div>
          <div style="padding-bottom:8px;">
            <button class="momo-btn primary full" data-goto="3">${esc(T.continueBtn)}</button>
          </div>
        </div>`;

    case 3:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:16px;">
          <div style="display:flex;flex-direction:column;gap:14px;">
            <h1 class="h-editorial ${te ? 't-telugu' : ''}">${esc(T.langTitle)}</h1>
            <p class="t-body ${te ? 't-telugu' : ''}">${esc(T.langSub)}</p>
            <div class="surface-section clean-list">
              <div class="clean-row" style="align-items:center;">
                <div class="row-main"><div class="row-title">English (India)</div><div class="row-meta">IST · ₹ INR</div></div>
                <button class="momo-btn ${lang === 'en' ? 'primary' : 'secondary'}" data-set-lang="en">${lang === 'en' ? (te ? 'ఎంచుకోబడింది' : 'Selected') : 'Select'}</button>
              </div>
              <div class="clean-row" style="align-items:center;">
                <div class="row-main"><div class="row-title t-telugu">తెలుగు (Telugu)</div><div class="row-meta t-telugu">తెలుగు లిపి &amp; సంభాషణ</div></div>
                <button class="momo-btn ${lang === 'te' ? 'primary' : 'secondary'}" data-set-lang="te">${lang === 'te' ? 'ఎంచుకోబడింది' : 'ఎంచుకోండి'}</button>
              </div>
            </div>
          </div>
          <button class="momo-btn primary full" data-goto="4">${esc(T.continueBtn)}</button>
        </div>`;

    case 4:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:16px;">
          <div style="display:flex;flex-direction:column;gap:14px;">
            <h1 class="h-editorial ${te ? 't-telugu' : ''}">${esc(T.onboardTitle)}</h1>
            <div class="field-group">
              <label class="field-label ${te ? 't-telugu' : ''}" for="onbName">${esc(T.nameLabel)}</label>
              <input class="momo-input" id="onbName" value="${esc(state.userName)}">
            </div>
            <div class="field-group">
              <span class="field-label ${te ? 't-telugu' : ''}">${esc(T.focusLabel)}</span>
              <div class="btn-row">
                ${['Renewals', 'Loans', 'Tasks', 'Family'].map(f => {
                  const active = state.focusAreas.includes(f);
                  const lbl = te ? ({ Renewals: 'రెన్యూవల్స్', Loans: 'అప్పులు', Tasks: 'పనులు', Family: 'కుటుంబం' }[f]) : f;
                  return `<button class="momo-btn ${active ? 'primary' : 'secondary'}" data-toggle-focus="${f}">${esc(lbl)}</button>`;
                }).join('')}
              </div>
            </div>
            <div class="field-group">
              <span class="field-label ${te ? 't-telugu' : ''}">${esc(T.toneLabel)}</span>
              <div class="btn-row">
                ${['Calm & Concise', 'Warm & Helpful'].map(tone => {
                  const lbl = te ? (tone === 'Calm & Concise' ? 'సంక్షిప్తం' : 'వివరంగా') : tone;
                  return `<button class="momo-btn ${state.aiTone === tone ? 'primary' : 'secondary'}" data-tone="${tone}">${esc(lbl)}</button>`;
                }).join('')}
              </div>
            </div>
            <div class="banner-note ok">${I.shield}<span>${te ? 'మీ అనుమతి లేకుండా ఎలాంటి పరికర యాక్సెస్ కోరబడదు.' : 'No intrusive permissions requested. Everything stays private by default.'}</span></div>
          </div>
          <button class="momo-btn primary full" data-action="finish-onboarding">${esc(T.startBtn)}</button>
        </div>`;

    case 5: {
      const todayItems = state.records.filter(r => r.status === 'active' && (r.bucket === 'overdue' || r.bucket === 'today'));
      const upcomingItems = state.records.filter(r => r.status === 'active' && r.bucket === 'upcoming');
      const allDone = todayItems.length === 0;
      return `
        <div>
          <h1 class="h-editorial ${te ? 't-telugu' : ''}">${esc(T.todayGreeting)}, ${esc(state.userName)}</h1>
          <p class="t-body ${te ? 't-telugu' : ''}">${esc(T.todayDate)}</p>
        </div>

        <div class="editorial-brief">
          <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:6px;">
            <span class="tag-pill ai">${esc(T.briefTitle)}</span>
            <span class="row-meta" style="margin:0;">${te ? 'నమూనా సూచన' : 'Mock Brief'}</span>
          </div>
          <div class="row-title ${te ? 't-telugu' : ''}">
            ${allDone
              ? esc(T.allClearDesc)
              : (te ? `ఈ రోజు ${todayItems.length} ముఖ్యమైన పనులు ఉన్నాయి: ఎయిర్‌టెల్ రీచార్జ్ (₹299) మరియు యాక్టివా సర్వీసింగ్.`
                    : `You have ${todayItems.length} priority items today: Airtel recharge (₹299, overdue) and Honda Activa service at 5:30 PM.`)}
          </div>
          ${!allDone ? `<div class="btn-row" style="margin-top:10px;">
            <button class="momo-btn ai" data-goto="12">${te ? 'రీప్లాన్ సూచన చూడు' : 'Replan Overdue Slot'}</button>
            <button class="momo-btn secondary" data-goto="6">${te ? 'MOMO AI తో మాట్లాడు' : 'Ask MOMO AI'}</button>
          </div>` : ''}
        </div>

        <div class="composer-bar">
          <input id="quickTodayInput" placeholder="${esc(T.quickCapturePh)}" value="${esc(state.quickInput)}">
          <button class="icon-btn" data-goto="7" aria-label="Voice">${I.mic}</button>
          <button class="momo-btn primary" style="padding:8px 14px;" data-action="quick-capture">${I.plus}</button>
        </div>

        ${allDone ? `
          <div class="surface-section" style="text-align:center;padding:22px 16px;">
            <div style="color:var(--status-success);display:inline-flex;margin-bottom:6px;">${I.check}</div>
            <div class="row-title ${te ? 't-telugu' : ''}">${esc(T.allClearTitle)}</div>
            <p class="t-body ${te ? 't-telugu' : ''}" style="margin-top:4px;">${esc(T.allClearDesc)}</p>
          </div>` : `
          <div style="display:flex;flex-direction:column;gap:8px;">
            <h2 class="h-section ${te ? 't-telugu' : ''}">${esc(T.overdueSec)}</h2>
            <div class="surface-section clean-list">
              ${todayItems.map(r => `
                <div class="clean-row">
                  <div class="row-icon-badge ${r.bucket === 'overdue' ? 'due' : ''}">${kindIcon(r.kind)}</div>
                  <div class="row-main">
                    <div style="cursor:pointer;" data-open-record="${r.id}" data-target="11">
                      <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                      <div class="row-meta ${te ? 't-telugu' : ''}">${esc(te ? r.dueTe : r.dueEn)}${r.amountPaise ? ' · ' + esc(fmtInr(r.amountPaise)) : ''}</div>
                    </div>
                    <div class="btn-row" style="margin-top:8px;">
                      <button class="momo-btn primary" style="padding:7px 12px;font-size:12.5px;" data-complete-id="${r.id}">${I.check} ${esc(T.confirmAction)}</button>
                      <button class="momo-btn secondary" style="padding:7px 12px;font-size:12.5px;" data-open-reschedule="${r.id}">${I.clock} ${esc(T.rescheduleAction)}</button>
                    </div>
                  </div>
                </div>
              `).join('')}
            </div>
          </div>`}

        ${upcomingItems.length ? `
          <div style="display:flex;flex-direction:column;gap:8px;">
            <h2 class="h-section ${te ? 't-telugu' : ''}">${esc(T.upcomingSec)}</h2>
            <div class="surface-section clean-list">
              ${upcomingItems.slice(0, 2).map(r => renderRecordRow(r, te, r.kind === 'loan' ? 10 : 11)).join('')}
            </div>
          </div>` : ''}`;
    }

    case 6: {
      const hasMsgs = state.aiMessages.length > 0;
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:12px;">
          <div style="display:flex;flex-direction:column;gap:12px;">
            ${!hasMsgs ? `
              <div style="text-align:center;padding:24px 10px 8px;">
                <img src="${A.symbolColor}" alt="MOMO AI" style="width:58px;height:58px;margin-bottom:10px;">
                <h2 class="h-editorial ${te ? 't-telugu' : ''}" style="font-size:22px;">${esc(T.aiEmptyTitle)}</h2>
                <p class="t-body ${te ? 't-telugu' : ''}" style="margin-top:6px;">${esc(T.aiEmptySub)}</p>
                <div style="display:flex;flex-direction:column;gap:8px;margin-top:16px;">
                  ${T.prompts.map((pr, idx) => `<button class="momo-btn secondary full" style="justify-content:flex-start;text-align:left;" data-ai-prompt="${idx}">${esc(pr)}</button>`).join('')}
                </div>
              </div>
            ` : `
              <div class="chat-stack">
                ${state.aiMessages.map((m, idx) => m.role === 'user' ? `
                  <div class="chat-bubble outgoing ${te ? 't-telugu' : ''}">${esc(te ? (m.te || m.en) : m.en)}</div>
                ` : `
                  <div class="chat-bubble incoming ${te ? 't-telugu' : ''}">
                    <div class="chat-sender" style="display:flex;align-items:center;gap:6px;">
                      <img src="${A.symbolColor}" alt="" style="width:16px;height:16px;">
                      <span>MOMO AI · ${te ? 'నమూనా' : 'Mock Preview'}</span>
                    </div>
                    <div>${esc(te ? (m.te || m.en) : m.en)}</div>
                    ${m.sources && m.sources.length ? `
                      <div class="btn-row" style="margin-top:8px;">
                        ${m.sources.map(sid => {
                          const rec = state.records.find(x => x.id === sid);
                          return rec ? `<button class="momo-btn secondary" style="padding:6px 10px;font-size:12px;" data-open-record="${rec.id}" data-target="10">${I.note} ${esc((te ? rec.te : rec.en).slice(0, 22))}</button>` : '';
                        }).join('')}
                      </div>` : ''}
                    ${m.proposal ? `
                      <div class="proposed-draft-box" style="margin-top:10px;">
                        <div class="tag-pill ai" style="margin-bottom:6px;">${te ? 'ప్రతిపాదిత డ్రాఫ్ట్' : 'Proposed Draft'}</div>
                        <div class="row-title">${esc(m.proposal.kind.toUpperCase())} · ${esc(m.proposal.title)}</div>
                        <div class="row-meta">${esc(m.proposal.dueDate ? `${m.proposal.dueDate} ${m.proposal.dueTime} IST` : (te ? 'తేదీ లేదు' : 'Needs date'))}${m.proposal.amountStr ? ' · ₹' + esc(m.proposal.amountStr) : ''}</div>
                        <div class="btn-row" style="margin-top:8px;">
                          <button class="momo-btn ai" style="padding:6px 12px;font-size:12.5px;" data-confirm-chat-prop="${idx}">${te ? 'నిర్ధారించు' : 'Confirm'}</button>
                          <button class="momo-btn secondary" style="padding:6px 12px;font-size:12.5px;" data-edit-chat-prop="${idx}">${te ? 'సవరించు' : 'Edit Fields'}</button>
                        </div>
                      </div>` : ''}
                  </div>
                `).join('')}
                ${state.aiProcessing ? `<div class="banner-note ok">${I.clock}<span>${te ? 'సందేశాన్ని పరిశీలిస్తోంది...' : 'Thinking over your saved context...'}</span></div>` : ''}
                ${state.aiError ? `<div class="banner-note danger">${I.warn}<span>${te ? 'తాత్కాలిక లోపం (నమూనా).' : 'Simulated connection error.'}</span><button class="momo-btn secondary" style="margin-left:auto;" data-action="retry-ai">${te ? 'మళ్ళీ ప్రయత్నించు' : 'Retry'}</button></div>` : ''}
              </div>
            `}
          </div>

          <div style="display:flex;flex-direction:column;gap:6px;">
            <div class="composer-bar">
              <button class="icon-btn" data-action="open-attach" aria-label="Attach preview">${I.attach}</button>
              <input id="aiComposerInput" placeholder="${esc(T.aiComposerPh)}" value="${esc(state.aiInput)}">
              <button class="icon-btn" data-goto="7" aria-label="Voice preview">${I.mic}</button>
              <button class="momo-btn ai" style="padding:8px 12px;" data-action="send-ai" aria-label="Send">${I.send}</button>
            </div>
            <div style="display:flex;justify-content:space-between;align-items:center;padding:0 4px;">
              <span class="row-meta" style="margin:0;font-size:11px;">${te ? 'డెటర్మినిస్టిక్ నమూనా ప్రివ్యూ · లైవ్ AI లేదు' : 'Simulated preview · Mock intelligence only'}</span>
              <button class="momo-btn ghost" style="padding:6px 10px;font-size:11.5px;border:0;" data-action="toggle-ai-error">${te ? 'ఎర్రర్ పరీక్ష' : 'Test Error'}</button>
            </div>
          </div>
        </div>`;
    }

    case 7: {
      const vs = state.voiceState;
      const stateLabel = {
        idle: te ? 'మాట్లాడటానికి ట్యాప్ చేయండి (నమూనా)' : 'Tap Numeral-1 emblem to simulate speech',
        listening: te ? 'వింటోంది... ఆపడానికి ట్యాప్ చేయండి' : 'Listening (Simulated TE/EN)... Tap to finish',
        processing: te ? 'మాటను డ్రాఫ్ట్‌గా మారుస్తోంది...' : 'Processing transcript into structured draft...',
        review: te ? 'ట్రాన్స్‌క్రిప్ట్ సిద్ధంగా ఉంది — సవరించండి' : 'Transcript ready — review before drafting',
        stopped: te ? 'వాయిస్ నమూనా ఆపివేయబడింది' : 'Voice capture stopped'
      }[vs];
      return `
        <div class="banner-note warn">${I.warn}<span>${te ? 'విజువల్ ప్రివ్యూ మాత్రమే: బ్రౌజర్‌లో రియల్ మైక్రోఫోన్ ASR కనెక్ట్ చేయబడలేదు.' : 'Interactive UX concept only: no live microphone capture or external speech API is active.'}</span></div>
        <div class="voice-orb-wrap">
          <button class="voice-orb ${vs === 'listening' ? 'listening' : ''}" data-action="cycle-voice" aria-label="Cycle simulated voice state">
            <img src="${A.symbolColor}" alt="MOMO Life Voice">
          </button>
          <div class="row-title ${te ? 't-telugu' : ''}" style="text-align:center;">${esc(stateLabel)}</div>
          <div class="btn-row">
            ${['idle', 'listening', 'processing', 'review', 'stopped'].map(st => `<button class="momo-btn ${vs === st ? 'primary' : 'secondary'}" style="padding:6px 10px;font-size:12px;" data-set-voice="${st}">${st[0].toUpperCase() + st.slice(1)}</button>`).join('')}
          </div>
          ${vs === 'review' || vs === 'idle' ? `
            <div class="surface-section" style="width:100%;">
              <label class="field-label" for="voiceTransInput">${te ? 'నమూనా ట్రాన్స్‌క్రిప్ట్' : 'SIMULATED TRANSCRIPT (EDITABLE)'}</label>
              <textarea class="momo-textarea t-telugu" id="voiceTransInput" rows="2" style="margin-top:6px;">${esc(state.voiceTranscript)}</textarea>
              <div class="btn-row" style="margin-top:10px;">
                <button class="momo-btn ai" style="flex:1;" data-action="voice-to-draft">${te ? 'డ్రాఫ్ట్‌గా మార్చు' : 'Create Draft'}</button>
                <button class="momo-btn secondary" data-set-voice="stopped">${te ? 'ఆపు' : 'Stop'}</button>
              </div>
            </div>` : ''}
        </div>`;
    }

    case 8: {
      const d = state.draft;
      const canConfirm = !d.stale && !((d.kind === 'task' || d.kind === 'renewal') && (!d.dueDate || !d.dueTime));
      return `
        <div class="field-group">
          <label class="field-label ${te ? 't-telugu' : ''}" for="captureSourceInput">${te ? 'మూల వాక్యం (సవరిస్తే మళ్ళీ విశ్లేషించాలి)' : 'SOURCE TEXT (EDITING INVALIDATES PREVIOUS EXTRACTION)'}</label>
          <textarea class="momo-textarea ${te ? 't-telugu' : ''}" id="captureSourceInput" rows="2">${esc(d.source)}</textarea>
          <div class="btn-row">
            ${T.samples.map((s, i) => `<button class="momo-btn secondary" style="padding:7px 10px;font-size:12px;" data-sample="${i}">${esc(s.label)}</button>`).join('')}
          </div>
          <button class="momo-btn ${d.stale ? 'ai' : 'secondary'} full" data-action="reparse-draft">${te ? 'విశ్లేషించి డ్రాఫ్ట్ సిద్ధం చేయి' : 'Interpret Source -> Generate Draft'}</button>
        </div>

        ${d.stale ? `<div class="banner-note warn">${I.warn}<span>${te ? 'మూల వాక్యం మారింది. నిర్ధారించే ముందు దయచేసి మళ్ళీ విశ్లేషించండి.' : 'Source changed—previous draft invalidated. Click Interpret Source before confirming.'}</span></div>` : ''}
        ${!d.stale && d.ambiguous ? `<div class="banner-note warn">${I.warn}<span>${te ? 'అస్పష్ట తేదీ: ఖచ్చితమైన తేదీ మరియు సమయాన్ని ఎంచుకుంటేనే సేవ్ చేయగలరు.' : 'Unresolved relative date: select an exact Date & Time below before confirming.'}</span></div>` : ''}

        <div class="proposed-draft-box" style="display:flex;flex-direction:column;gap:10px;${d.stale ? 'opacity:0.55;' : ''}">
          <div class="field-grid-2">
            <div class="field-group">
              <label class="field-label" for="draftKind">TYPE</label>
              <select class="momo-select" id="draftKind" ${d.stale ? 'disabled' : ''}>
                ${['task', 'renewal', 'loan', 'memory'].map(k => `<option value="${k}" ${d.kind === k ? 'selected' : ''}>${k}</option>`).join('')}
              </select>
            </div>
            <div class="field-group">
              <label class="field-label" for="draftAmount">AMOUNT (₹ INR)</label>
              <input class="momo-input" id="draftAmount" type="number" step="0.01" min="0" value="${esc(d.amountStr)}" ${d.stale ? 'disabled' : ''}>
            </div>
          </div>
          <div class="field-group">
            <label class="field-label" for="draftTitle">TITLE</label>
            <input class="momo-input" id="draftTitle" value="${esc(d.title)}" ${d.stale ? 'disabled' : ''}>
          </div>
          <div class="field-grid-2">
            <div class="field-group">
              <label class="field-label" for="draftDate">DATE</label>
              <input class="momo-input" id="draftDate" type="date" value="${esc(d.dueDate)}" ${d.stale || d.kind === 'memory' ? 'disabled' : ''}>
            </div>
            <div class="field-group">
              <label class="field-label" for="draftTime">TIME (IST)</label>
              <input class="momo-input" id="draftTime" type="time" value="${esc(d.dueTime)}" ${d.stale || d.kind === 'memory' ? 'disabled' : ''}>
            </div>
          </div>
          <div class="field-grid-2">
            <div class="field-group">
              <label class="field-label" for="draftRem">REMINDER</label>
              <select class="momo-select" id="draftRem" ${d.stale ? 'disabled' : ''}>
                <option value="15m" ${d.reminderPref === '15m' ? 'selected' : ''}>15 min before</option>
                <option value="1h" ${d.reminderPref === '1h' ? 'selected' : ''}>1 hour before</option>
                <option value="none" ${d.reminderPref === 'none' ? 'selected' : ''}>None</option>
              </select>
            </div>
            <div class="field-group">
              <label class="field-label">VISIBILITY</label>
              <div class="momo-input" style="display:flex;align-items:center;gap:6px;">${I.lock} <span>${esc(T.privateLabel)}</span></div>
            </div>
          </div>
          <div class="field-group">
            <label class="field-label" for="draftNotes">NOTES</label>
            <input class="momo-input" id="draftNotes" placeholder="Optional personal notes" value="${esc(d.notes)}" ${d.stale ? 'disabled' : ''}>
          </div>
        </div>

        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" ${canConfirm ? '' : 'disabled'} data-action="confirm-draft-screen">${te ? 'నిర్ధారించి సేవ్ చేయి' : 'Confirm & Save'}</button>
          <button class="momo-btn secondary" data-goto="5">${esc(T.cancelAction)}</button>
        </div>
        ${state.toast ? `<div class="banner-note ok">${I.check}<span>${esc(state.toast)}</span></div>` : ''}`;
    }

    case 9: {
      const q = state.searchQuery.trim().toLowerCase();
      const matches = state.records.filter(r =>
        (state.memCategory === 'all' || r.kind === state.memCategory) &&
        (!q || r.en.toLowerCase().includes(q) || r.te.toLowerCase().includes(q) || (r.notesEn || '').toLowerCase().includes(q))
      );
      const current = matches.filter(r => r.bucket !== 'historical' && r.status !== 'completed');
      const historical = matches.filter(r => r.bucket === 'historical' || r.status === 'completed');
      return `
        <div class="search-bar">
          ${I.search}
          <input id="memSearchInput" placeholder="${te ? 'పేరు, అప్పు లేదా నోట్స్ వెతకండి...' : 'Search notes, renewals, loans...'}" value="${esc(state.searchQuery)}">
        </div>
        <div class="btn-row">
          ${['all', 'task', 'renewal', 'loan', 'memory'].map(c => `<button class="momo-btn ${state.memCategory === c ? 'primary' : 'secondary'}" style="padding:7px 12px;font-size:12.5px;" data-cat="${c}">${esc(T.catLabels[c])}</button>`).join('')}
        </div>
        ${current.length ? `
          <div style="display:flex;flex-direction:column;gap:6px;">
            <h2 class="h-section ${te ? 't-telugu' : ''}">${te ? 'ప్రస్తుత &amp; నిర్ధారిత అంశాలు' : 'Current & Active'}</h2>
            <div class="surface-section clean-list">${current.map(r => renderRecordRow(r, te, 10)).join('')}</div>
          </div>` : ''}
        ${historical.length ? `
          <div style="display:flex;flex-direction:column;gap:6px;">
            <h2 class="h-section ${te ? 't-telugu' : ''}">${te ? 'సేవ్ చేసిన నోట్స్ &amp; పాతవి' : 'Saved Notes & Historical'}</h2>
            <div class="surface-section clean-list">${historical.map(r => renderRecordRow(r, te, 10)).join('')}</div>
          </div>` : ''}
        ${!matches.length ? `<div class="surface-section" style="text-align:center;"><p class="t-body">${te ? 'సరిపోయే రికార్డులు లేవు.' : 'No matching memories found.'}</p></div>` : ''}`;
    }

    case 10: {
      const rec = state.records.find(r => r.id === state.selectedRecordId) || state.records[0];
      if (!rec) return `<div class="surface-section"><p class="t-body">No record selected.</p></div>`;
      return `
        <div style="display:flex;align-items:center;gap:8px;">
          <span class="tag-pill">${I.lock} ${esc(T.privateLabel)}</span>
          <span class="tag-pill ${rec.status === 'completed' ? 'ok' : ''}">${rec.status === 'completed' ? esc(T.historicalLabel) : esc(T.confirmedLabel)} · v${rec.version}</span>
        </div>
        <h1 class="h-editorial ${te ? 't-telugu' : ''}" style="font-size:23px;">${esc(te ? rec.te : rec.en)}</h1>
        <div class="surface-section clean-list">
          ${rec.amountPaise !== null ? `<div class="clean-row"><div class="row-main"><div class="row-meta">${te ? 'మొత్తం' : 'AMOUNT'}</div><div class="row-title">${esc(fmtInr(rec.amountPaise))}</div></div></div>` : ''}
          ${rec.maskedPreview ? `
            <div class="clean-row">
              <div class="row-main">
                <div class="row-meta">${te ? 'సురక్షిత విలువ (డిఫాల్ట్ మాస్క్)' : 'SENSITIVE REFERENCE (MASKED BY DEFAULT)'}</div>
                <div class="row-title" style="font-family:var(--font-mono);">${esc(state.revealSensitive ? rec.unmaskedValue : rec.maskedPreview)}</div>
              </div>
              <button class="momo-btn secondary" style="padding:6px 11px;font-size:12px;" data-action="toggle-reveal">${I.eye} ${state.revealSensitive ? (te ? 'దాచు' : 'Hide') : (te ? 'చూపు' : 'Reveal')}</button>
            </div>` : ''}
          <div class="clean-row"><div class="row-main"><div class="row-meta">${te ? 'వివరాలు' : 'NOTES'}</div><div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? rec.notesTe : rec.notesEn)}</div></div></div>
          <div class="clean-row"><div class="row-main"><div class="row-meta">${te ? 'మూల వాక్యం &amp; నిర్ధారణ' : 'SOURCE &amp; CONFIRMATION HISTORY'}</div><div class="row-title">“${esc(rec.source)}”</div><div class="row-meta">${te ? 'నిర్ధారణ సమయం:' : 'Confirmed:'} ${esc(rec.confirmedAt)}</div></div></div>
        </div>
        <div class="btn-row">
          <button class="momo-btn secondary" style="flex:1;" data-open-edit="${rec.id}">${I.edit} ${esc(T.editAction)}</button>
          <button class="momo-btn danger" data-open-delete="${rec.id}">${I.trash} ${esc(T.deleteAction)}</button>
        </div>
        ${state.toast ? `<div class="banner-note ok">${I.check}<span>${esc(state.toast)}</span></div>` : ''}`;
    }

    case 11: {
      const rem = state.records.find(r => r.id === state.selectedReminderId) || state.records.find(r => r.kind === 'task' || r.kind === 'renewal') || state.records[0];
      return `
        <span class="tag-pill ${rem.bucket === 'overdue' ? 'due' : ''}">${rem.status === 'completed' ? esc(T.confirmedLabel) : esc(te ? rem.dueTe : rem.dueEn)}</span>
        <h1 class="h-editorial ${te ? 't-telugu' : ''}" style="font-size:23px;">${esc(te ? rem.te : rem.en)}</h1>
        <div class="surface-section clean-list">
          <div class="clean-row"><div class="row-main"><div class="row-meta">${te ? 'షెడ్యూల్ సమయం (IST)' : 'SCHEDULED (IST)'}</div><div class="row-title">${esc(rem.dueDate || 'Unset')} ${esc(rem.dueTime)}</div></div></div>
          ${rem.amountPaise !== null ? `<div class="clean-row"><div class="row-main"><div class="row-meta">${te ? 'మొత్తం' : 'AMOUNT'}</div><div class="row-title">${esc(fmtInr(rem.amountPaise))}</div></div></div>` : ''}
          <div class="clean-row"><div class="row-main"><div class="row-meta">${te ? 'గమనిక' : 'NOTES'}</div><div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? rem.notesTe : rem.notesEn)}</div></div></div>
        </div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-complete-id="${rem.id}">${I.check} ${esc(T.confirmAction)}</button>
          <button class="momo-btn secondary" data-snooze-id="${rem.id}">${I.clock} ${te ? '+1 గంట వాయిదా' : 'Snooze +1h'}</button>
        </div>
        <div class="btn-row">
          <button class="momo-btn secondary" style="flex:1;" data-open-reschedule="${rem.id}">${I.calendar} ${esc(T.rescheduleAction)}</button>
          <button class="momo-btn ghost" style="color:var(--status-danger);" data-open-delete="${rem.id}">${esc(T.cancelAction)}</button>
        </div>
        ${state.toast ? `<div class="banner-note ok">${I.check}<span>${esc(state.toast)}</span></div>` : ''}`;
    }

    case 12:
      return `
        <span class="tag-pill due">${I.clock} ${te ? 'నిశ్శబ్ద వేళలు: రాత్రి 10 – ఉదయం 7' : 'Quiet Hours: 10 PM – 7 AM IST'}</span>
        <h1 class="h-editorial ${te ? 't-telugu' : ''}" style="font-size:22px;">${te ? 'గడువు దాటిన రీచార్జ్‌కు కొత్త సమయం' : 'Replan Missed Recharge'}</h1>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీ అనుమతి లేకుండా ఏ సమయమూ మారదు. మీ ఖాళీ సమయానికి తగిన ప్రత్యామ్నాయాలను ఎంచుకోండి.' : 'MOMO Life never shifts commitments silently. Pick a slot below that fits your evening.'}</p>
        <div class="surface-section clean-list">
          <div class="clean-row"><div class="row-icon-badge due">${I.renewal}</div><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'ఎయిర్‌టెల్ ప్రీపెయిడ్ రీచార్జ్ (₹299)' : 'Airtel prepaid recharge (₹299)'}</div><div class="row-meta">${te ? 'అసలు సమయం: మధ్యాహ్నం 2:00 · నిలిచిపోయింది' : 'Original slot: Today 2:00 PM'}</div></div></div>
        </div>
        <div class="clean-list">
          ${[
            ['19:30', te ? 'ఈ రోజు రాత్రి 7:30 PM' : 'Tonight · 7:30 PM', te ? 'పని తర్వాత ఖాళీ సమయం · నిశ్శబ్ద వేళలకు ముందు' : 'Free evening slot before quiet hours'],
            ['20:30', te ? 'ఈ రోజు రాత్రి 8:30 PM' : 'Tonight · 8:30 PM', te ? 'కుటుంబంతో ఉన్నప్పుడు గుర్తు చేస్తుంది' : 'Calm evening reminder window'],
            ['08:30', te ? 'రేపు ఉదయం 8:30 AM' : 'Tomorrow · 8:30 AM', te ? 'ఉదయపు సమయం · ఒత్తిడి లేకుండా' : 'Fresh morning start outside quiet hours']
          ].map(([slot, label, why]) => `
            <button class="surface-section" style="text-align:left;cursor:pointer;margin-bottom:8px;border:1.5px solid ${state.replanChoice === slot ? 'var(--accent-ai)' : 'var(--border-subtle)'};background:${state.replanChoice === slot ? 'var(--bg-ai)' : 'var(--bg-surface)'};" data-pick-slot="${slot}">
              <div class="row-title ${te ? 't-telugu' : ''}">${esc(label)}</div>
              <div class="row-meta ${te ? 't-telugu' : ''}">${esc(why)}</div>
            </button>
          `).join('')}
        </div>
        <button class="momo-btn primary full" data-action="apply-replan">${te ? 'ఎంచుకున్న సమయాన్ని నిర్ధారించు' : 'Confirm New Reminder Time'}</button>
        ${state.toast ? `<div class="banner-note ok">${I.check}<span>${esc(state.toast)}</span></div>` : ''}`;

    case 13: {
      const overdue = state.records.filter(r => r.status === 'active' && r.bucket === 'overdue');
      const today = state.records.filter(r => r.status === 'active' && r.bucket === 'today');
      const upcoming = state.records.filter(r => r.status === 'active' && r.bucket === 'upcoming');
      return `
        <div style="display:flex;flex-direction:column;gap:14px;">
          <div>
            <h2 class="h-section ${te ? 't-telugu' : ''}">${esc(T.overdueLabel)} (${overdue.length})</h2>
            <div class="surface-section clean-list" style="margin-top:6px;">${overdue.map(r => renderRecordRow(r, te, 11)).join('') || `<div class="row-meta">${te ? 'లేవు' : 'None'}</div>`}</div>
          </div>
          <div>
            <h2 class="h-section ${te ? 't-telugu' : ''}">${esc(T.dueTodayLabel)} (${today.length})</h2>
            <div class="surface-section clean-list" style="margin-top:6px;">${today.map(r => renderRecordRow(r, te, 11)).join('') || `<div class="row-meta">${te ? 'లేవు' : 'None'}</div>`}</div>
          </div>
          <div>
            <h2 class="h-section ${te ? 't-telugu' : ''}">${esc(T.proposedSec)} (1)</h2>
            <div class="proposed-draft-box" style="margin-top:6px;">
              <div class="row-title ${te ? 't-telugu' : ''}">${esc(state.draft.title)}</div>
              <div class="btn-row" style="margin-top:8px;"><button class="momo-btn ai" data-goto="8">${esc(T.reviewAction)}</button></div>
            </div>
          </div>
          <div>
            <h2 class="h-section ${te ? 't-telugu' : ''}">${esc(T.upcomingLabel)} (${upcoming.length})</h2>
            <div class="surface-section clean-list" style="margin-top:6px;">${upcoming.map(r => renderRecordRow(r, te, r.kind === 'loan' ? 10 : 11)).join('')}</div>
          </div>
        </div>`;
    }

    case 14: {
      const tabs = [
        ['chat', te ? 'చాట్' : 'Chat'],
        ['groceries', te ? 'కిరాణా' : 'Groceries'],
        ['tasks', te ? 'పనులు' : 'Tasks'],
        ['memories', te ? 'జ్ఞాపకాలు' : 'Memories'],
        ['goals', te ? 'లక్ష్యాలు' : 'Goals']
      ];
      const allConsented = state.familyConsent.mohan && state.familyConsent.lakshmi && state.familyConsent.raju;
      return `
        <div class="banner-note warn">${I.warn}<span>${te ? 'P1 కాన్సెప్ట్ ప్రివ్యూ మాత్రమే — కుటుంబ మెసేజింగ్ &amp; సమ్మతి ఇంకా అమలు కాలేదు. బయటి ఫీడ్‌లు ఉండవు.' : 'P1 concept preview only (not yet operational). Private to your household—no public feeds or external circles.'}</span></div>
        <div class="btn-row">
          ${tabs.map(([k, lbl]) => `<button class="momo-btn ${state.familyTab === k ? 'primary' : 'secondary'}" style="padding:7px 11px;font-size:12px;" data-ftab="${k}">${esc(lbl)}</button>`).join('')}
        </div>
        ${state.familyTab === 'chat' ? `
          <div class="chat-stack">
            <div class="chat-bubble incoming ${te ? 't-telugu' : ''}"><div class="chat-sender">Lakshmi (Sample)</div>${te ? 'సాయంత్రం పాలు మరియు కరివేపాకు తీసుకురా నాన్న.' : 'Please pick up milk and curry leaves on your way back.'}</div>
            <div class="chat-bubble outgoing ${te ? 't-telugu' : ''}">${te ? 'సరే అమ్మా, కుటుంబ కిరాణా జాబితాలో చేర్చాను.' : 'Sure Amma, I will pick them up at 7 PM.'}</div>
          </div>
          <div class="surface-section">
            <div class="row-title ${te ? 't-telugu' : ''}">${te ? 'బహుళ-సభ్యుల AI చాట్ సమ్మతి (ML-07)' : 'Participant-by-Participant AI Consent'}</div>
            <div class="row-meta ${te ? 't-telugu' : ''}" style="margin-bottom:8px;">${allConsented ? (te ? 'సభ్యులందరూ అంగీకరించారు (కాన్సెప్ట్)' : 'All participants opted in (preview)') : (te ? 'సభ్యులందరి సమ్మతి లేకుండా చాట్ విశ్లేషణ ఆఫ్‌లోనే ఉంటుంది.' : 'Paused until every chat participant explicitly opts in.')}</div>
            <div class="clean-list">
              ${[
                ['mohan', 'Mohan (You)', state.familyConsent.mohan ? (te ? 'అంగీకరించారు' : 'Consented') : 'Off'],
                ['lakshmi', 'Lakshmi (Sample)', state.familyConsent.lakshmi ? (te ? 'అంగీకరించారు' : 'Consented') : (te ? 'పెండింగ్‌లో ఉంది' : 'Pending opt-in')],
                ['raju', 'Raju (Sample)', state.familyConsent.raju ? (te ? 'అంగీకరించారు' : 'Consented') : (te ? 'నిరాకరించారు' : 'Declined')]
              ].map(([id, name, status]) => `
                <div class="clean-row" style="align-items:center;">
                  <div class="row-main"><div class="row-title">${name}</div><div class="row-meta">${status}</div></div>
                  <button class="toggle-switch ${state.familyConsent[id] ? 'on' : ''}" data-fconsent="${id}" aria-label="Toggle consent for ${name}"></button>
                </div>
              `).join('')}
            </div>
          </div>` : ''}
        ${state.familyTab === 'groceries' ? `<div class="surface-section clean-list">
          <div class="clean-row"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'సోనా మసూరి బియ్యం (25 kg)' : 'Sona Masoori Rice (25 kg)'}</div><div class="row-meta">Lakshmi · 09:15 IST</div></div><span class="tag-pill family">${te ? 'బాకీ' : 'Needed'}</span></div>
          <div class="clean-row"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'పాలు &amp; కరివేపాకు' : 'Milk &amp; Curry Leaves'}</div><div class="row-meta">Mohan · 17:10 IST</div></div><span class="tag-pill ok">${te ? 'జోడించబడింది' : 'Added'}</span></div>
        </div>` : ''}
        ${state.familyTab === 'tasks' ? `<div class="surface-section clean-list">
          <div class="clean-row"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'ఎల్పీజీ గ్యాస్ సిలిండర్ తనిఖీ' : 'LPG Cylinder Check'}</div><div class="row-meta">Assigned: Mohan · Saturday</div></div><span class="tag-pill">${te ? 'పని' : 'Task'}</span></div>
        </div>` : ''}
        ${state.familyTab === 'memories' ? `<div class="surface-section clean-list">
          <div class="clean-row"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'సంక్రాంతి కుటుంబ ఆల్బమ్ (నమూనా)' : 'Sankranti Family Album (Preview)'}</div><div class="row-meta">Private to household members only</div></div><span class="tag-pill family">P1</span></div>
        </div>` : ''}
        ${state.familyTab === 'goals' ? `<div class="surface-section clean-list">
          <div class="clean-row"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'అరకు కుటుంబ యాత్ర ప్రణాళిక' : 'Araku Valley Family Trip Goal'}</div><div class="row-meta">Planning ledger only · No money custody</div></div><span class="tag-pill family">Goal</span></div>
        </div>` : ''}`;
    }

    case 15:
      return `
        <div class="surface-section" style="display:flex;align-items:center;gap:14px;">
          <img src="${A.symbolColor}" alt="MOMO Life" style="width:52px;height:52px;">
          <div class="row-main">
            <h2 class="row-title" style="font-size:18px;">${esc(state.userName)}</h2>
            <div class="row-meta">${te ? 'భారతదేశం (IST) · ' : 'India (IST) · '}${esc(state.aiTone)}</div>
          </div>
        </div>
        <div class="surface-section clean-list">
          <div class="clean-row" style="cursor:pointer;" data-goto="9"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'నా జ్ఞాపకాలు' : 'Saved Records'}</div><div class="row-meta">${state.records.length} ${te ? 'నమూనా అంశాలు' : 'sample items in session'}</div></div>${I.chevron}</div>
          <div class="clean-row" style="cursor:pointer;" data-goto="16"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'గోప్యత &amp; డేటా నియంత్రణ' : 'Privacy &amp; Data Honesty'}</div><div class="row-meta">${te ? 'అమలులో ఉన్నవి vs ప్రణాళిక చేసినవి' : 'Simulated vs Planned V0.2 security'}</div></div>${I.chevron}</div>
          <div class="clean-row" style="cursor:pointer;" data-goto="17"><div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'సెట్టింగ్స్ &amp; కంఫర్ట్ మోడ్' : 'Settings &amp; Comfort Mode'}</div><div class="row-meta">${te ? 'థీమ్, భాష, పెద్ద అక్షరాలు' : 'Appearance, Language, Easy View'}</div></div>${I.chevron}</div>
        </div>`;

    case 16:
      return `
        <div class="banner-note warn">${I.warn}<span>${te ? 'ఈ బ్రౌజర్ ప్రోటోటైప్ ఇన్-మెమరీ నమూనా డేటాను మాత్రమే వాడుతుంది. రియల్ ఎన్క్రిప్షన్ ఇంకా అమలు కాలేదు.' : 'Browser prototype uses in-memory sample state only. Hardware encryption is not yet active here.'}</span></div>
        <div class="surface-section clean-list">
          <div class="clean-row">
            <div class="row-main"><div class="row-title">${te ? 'నమూనా సవరణ &amp; తొలగింపు' : 'In-Memory Sample Controls'}</div><div class="row-meta">${te ? 'ఈ సెషన్‌లో మార్పులను పరీక్షించవచ్చు' : 'Interactive edit, confirm & delete dialog in this session'}</div></div>
            <span class="tag-pill ok">${te ? 'అనుకరణ' : 'Simulated'}</span>
          </div>
          <div class="clean-row">
            <div class="row-main"><div class="row-title">${te ? 'స్థానిక SQLCipher ఎన్క్రిప్షన్' : 'SQLCipher + Keystore Persistence'}</div><div class="row-meta">${te ? 'V0.2 నేటివ్ Android దశలో పరీక్షించబడుతుంది' : 'Planned for V0.2 native Android build (ADR-002)'}</div></div>
            <span class="tag-pill ai">${te ? 'ప్రణాళిక' : 'Planned V0.2'}</span>
          </div>
          <div class="clean-row">
            <div class="row-main"><div class="row-title">${te ? 'ఆఫ్‌లైన్ సింక్ &amp; క్లౌడ్ బ్యాకప్' : 'Multi-Device Sync &amp; Recovery'}</div><div class="row-meta">${te ? 'ఈ ప్రివ్యూలో అందుబాటులో లేదు' : 'Not available in browser design prototype'}</div></div>
            <span class="tag-pill">${te ? 'అందుబాటులో లేదు' : 'Unavailable'}</span>
          </div>
        </div>
        <div class="btn-row">
          <button class="momo-btn secondary" style="flex:1;" data-action="open-export">${te ? 'నమూనా JSON ప్రివ్యూ' : 'Preview Sample Export'}</button>
          <button class="momo-btn danger" data-action="open-purge">${te ? 'నమూనా డేటా క్లియర్' : 'Reset Sample Session'}</button>
        </div>
        ${state.toast ? `<div class="banner-note ok">${I.check}<span>${esc(state.toast)}</span></div>` : ''}`;

    case 17:
      return `
        <div class="surface-section clean-list">
          <div class="clean-row" style="flex-direction:column;align-items:stretch;gap:8px;">
            <div class="row-title ${te ? 't-telugu' : ''}">${te ? 'థీమ్ ఎంపిక (Appearance)' : 'Appearance'}</div>
            <div class="btn-row">
              ${['system', 'light', 'dark'].map(th => `<button class="momo-btn ${state.themePref === th ? 'primary' : 'secondary'}" style="flex:1;" data-set-theme="${th}">${th[0].toUpperCase() + th.slice(1)}</button>`).join('')}
            </div>
          </div>
          <div class="clean-row" style="align-items:center;">
            <div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'కంఫర్ట్ మోడ్ (Easy View)' : 'Comfort Mode (Easy View)'}</div><div class="row-meta ${te ? 't-telugu' : ''}">${te ? 'పెద్ద అక్షరాలు (1.24x) &amp; 54dp బటన్లు' : 'Larger text (1.24x) &amp; 54dp touch targets'}</div></div>
            <button class="toggle-switch ${state.device === 'comfort' ? 'on' : ''}" data-action="toggle-comfort" aria-label="Toggle Comfort Mode"></button>
          </div>
          <div class="clean-row" style="align-items:center;cursor:pointer;" data-goto="3">
            <div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'భాష (Language)' : 'Language'}</div><div class="row-meta">${lang === 'te' ? 'తెలుగు' : 'English (India)'}</div></div>
            ${I.chevron}
          </div>
          <div class="clean-row" style="align-items:center;cursor:pointer;" data-goto="20">
            <div class="row-main"><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'సిస్టమ్ స్థితుల ప్రివ్యూ (Reference)' : 'App States Reference'}</div><div class="row-meta">${te ? 'డిజైన్ రివ్యూ ప్రివ్యూ మాత్రమే' : 'Design review demonstration views'}</div></div>
            ${I.chevron}
          </div>
        </div>`;

    case 18:
      return `
        <div class="tag-pill ai" style="align-self:flex-start;">Design System Reference · Dark Mode</div>
        <div class="surface-section" style="background:#100B35;border-color:#28205E;color:#F7F6FF;">
          <h2 class="h-editorial" style="color:#FFFFFF;font-size:22px;">Calm Midnight Canvas</h2>
          <p class="t-body" style="color:#C6C0EB;margin-top:8px;">Dark Mode is controlled via Settings → Appearance (System / Light / Dark) and verified at 17.46:1 primary contrast.</p>
          <div class="btn-row" style="margin-top:14px;">
            <button class="momo-btn primary" data-set-theme="dark" data-goto="5">Apply Dark to Today</button>
          </div>
        </div>`;

    case 19:
      return `
        <div class="tag-pill" style="align-self:flex-start;">Adaptive Reference</div>
        <h2 class="h-editorial" style="font-size:22px;">Foldable &amp; Tablet Workspace</h2>
        <p class="t-body">Wide form factors replace bottom tabs with a persistent Navigation Rail and hinge-safe Master-Detail panes for Today, Memory, MOMO AI, and Settings.</p>
        <div class="btn-row">
          <button class="momo-btn primary" data-set-device="foldable" data-goto="5">Preview Foldable (680×844)</button>
          <button class="momo-btn secondary" data-set-device="tablet" data-goto="9">Preview Tablet Memory</button>
        </div>`;

    case 20:
    default: {
      const statesMap = {
        loading: ['⏳ Loading Local Records...', 'Simulating opening encrypted vault handle.'],
        empty: ['✨ Clear Schedule', 'Nothing overdue or waiting for confirmation.'],
        success: ['✓ Saved in Session', 'Your sample change is reflected across Today and Memory.'],
        error: ['⚠ Sync Unavailable (Simulated)', 'Your item stays queued safely; tap Retry below to recover.'],
        offline: ['● Working Offline', 'Local capture, search, and completion work without network.'],
        denied: ['🔕 Notifications Disabled', 'Grant notification permission in Android Settings for timely alerts.']
      };
      const [sTitle, sMsg] = statesMap[state.sysState] || statesMap.offline;
      return `
        <span class="tag-pill" style="align-self:flex-start;">Design Review Reference · States</span>
        <div class="btn-row">
          ${Object.keys(statesMap).map(k => `<button class="momo-btn ${state.sysState === k ? 'primary' : 'secondary'}" style="padding:7px 10px;font-size:12px;" data-sys="${k}">${k[0].toUpperCase() + k.slice(1)}</button>`).join('')}
        </div>
        <div class="surface-section">
          <div class="row-title">${esc(sTitle)}</div>
          <p class="t-body" style="margin-top:6px;">${esc(sMsg)}</p>
          ${state.sysState === 'error' ? `<button class="momo-btn primary" style="margin-top:12px;" data-sys="success">Retry</button>` : ''}
        </div>`;
    }
  }
}

function renderAdaptiveWorkspace(screenId, lang, theme, deviceKind) {
  const te = lang === 'te';
  const hinge = deviceKind === 'foldable' ? '<div class="fold-hinge-gap" title="Foldable hinge safe zone"></div>' : '';

  if (screenId === 9 || screenId === 10) {
    return `<div class="adaptive-grid">
      <div class="adaptive-pane-left">${renderScreenBody(9, lang, theme, 'phone')}</div>
      ${hinge}
      <div class="adaptive-pane-right">${renderScreenBody(10, lang, theme, 'phone')}</div>
    </div>`;
  }
  if (screenId === 6 || screenId === 8) {
    return `<div class="adaptive-grid">
      <div class="adaptive-pane-left">${renderScreenBody(6, lang, theme, 'phone')}</div>
      ${hinge}
      <div class="adaptive-pane-right">${renderScreenBody(8, lang, theme, 'phone')}</div>
    </div>`;
  }
  if (screenId === 17 || screenId === 16) {
    return `<div class="adaptive-grid">
      <div class="adaptive-pane-left">${renderScreenBody(17, lang, theme, 'phone')}</div>
      ${hinge}
      <div class="adaptive-pane-right">${renderScreenBody(16, lang, theme, 'phone')}</div>
    </div>`;
  }
  return `<div class="adaptive-grid">
    <div class="adaptive-pane-left">${renderScreenBody(5, lang, theme, 'phone')}</div>
    ${hinge}
    <div class="adaptive-pane-right">${renderScreenBody(13, lang, theme, 'phone')}</div>
  </div>`;
}

function renderModalOverlay(te) {
  if (!state.modal) return '';
  const T = MOMO_TRANSLATIONS[te ? 'te' : 'en'];
  const m = state.modal;

  if (m.type === 'delete') {
    const rec = state.records.find(r => r.id === m.recordId);
    return `<div class="sheet-backdrop">
      <div class="bottom-sheet" role="dialog" aria-modal="true">
        <div class="sheet-handle"></div>
        <h3 class="row-title" style="font-size:18px;">${te ? 'నమూనా రికార్డును తొలగించాలా?' : 'Delete Sample Record?'}</h3>
        <p class="t-body">${esc(rec ? (te ? rec.te : rec.en) : '')}</p>
        <div class="btn-row">
          <button class="momo-btn danger" style="flex:1;" data-confirm-delete="${m.recordId}">${esc(T.deleteAction)}</button>
          <button class="momo-btn secondary" style="flex:1;" data-action="close-modal">${esc(T.cancelAction)}</button>
        </div>
      </div>
    </div>`;
  }

  if (m.type === 'edit') {
    const rec = state.records.find(r => r.id === m.recordId);
    if (!rec) return '';
    return `<div class="sheet-backdrop">
      <div class="bottom-sheet" role="dialog" aria-modal="true">
        <div class="sheet-handle"></div>
        <h3 class="row-title" style="font-size:18px;">${esc(T.editAction)} (v${rec.version})</h3>
        <div class="field-group"><label class="field-label" for="editTitleInput">TITLE</label><input class="momo-input" id="editTitleInput" value="${esc(te ? rec.te : rec.en)}"></div>
        <div class="field-group"><label class="field-label" for="editNotesInput">NOTES</label><input class="momo-input" id="editNotesInput" value="${esc(te ? rec.notesTe : rec.notesEn)}"></div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-save-edit="${rec.id}">${esc(T.saveAction)}</button>
          <button class="momo-btn secondary" data-action="close-modal">${esc(T.cancelAction)}</button>
        </div>
      </div>
    </div>`;
  }

  if (m.type === 'reschedule') {
    return `<div class="sheet-backdrop">
      <div class="bottom-sheet" role="dialog" aria-modal="true">
        <div class="sheet-handle"></div>
        <h3 class="row-title" style="font-size:18px;">${esc(T.rescheduleAction)}</h3>
        <div class="field-grid-2">
          <div class="field-group"><label class="field-label" for="resDateInput">DATE</label><input class="momo-input" id="resDateInput" type="date" value="2026-12-09"></div>
          <div class="field-group"><label class="field-label" for="resTimeInput">TIME (IST)</label><input class="momo-input" id="resTimeInput" type="time" value="19:30"></div>
        </div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-save-reschedule="${m.recordId}">${esc(T.saveAction)}</button>
          <button class="momo-btn secondary" data-action="close-modal">${esc(T.cancelAction)}</button>
        </div>
      </div>
    </div>`;
  }

  if (m.type === 'export') {
    return `<div class="sheet-backdrop">
      <div class="bottom-sheet" role="dialog" aria-modal="true">
        <div class="sheet-handle"></div>
        <h3 class="row-title" style="font-size:17px;">${te ? 'నమూనా JSON ఎక్స్‌పోర్ట్ ప్రివ్యూ' : 'Sample JSON Export Preview'}</h3>
        <pre style="font-family:var(--font-mono);font-size:11px;background:var(--bg-subtle);padding:10px;border-radius:10px;overflow:auto;max-height:180px;margin:0;">${esc(JSON.stringify(state.records.slice(0, 2), null, 2))}</pre>
        <button class="momo-btn primary full" data-action="close-modal">Close</button>
      </div>
    </div>`;
  }

  if (m.type === 'purge') {
    return `<div class="sheet-backdrop">
      <div class="bottom-sheet" role="dialog" aria-modal="true">
        <div class="sheet-handle"></div>
        <h3 class="row-title" style="font-size:18px;">${te ? 'నమూనా సెషన్ రీసెట్ చేయాలా?' : 'Reset Sample Session Data?'}</h3>
        <p class="t-body">${te ? 'ఇది బ్రౌజర్ సెషన్‌లోని నమూనా రికార్డులను మాత్రమే రీసెట్ చేస్తుంది.' : 'Restores the default synthetic fixtures for this browser session.'}</p>
        <div class="btn-row">
          <button class="momo-btn danger" style="flex:1;" data-action="confirm-purge">Reset Session</button>
          <button class="momo-btn secondary" style="flex:1;" data-action="close-modal">${esc(T.cancelAction)}</button>
        </div>
      </div>
    </div>`;
  }

  return `<div class="sheet-backdrop">
    <div class="bottom-sheet" role="dialog" aria-modal="true">
      <div class="sheet-handle"></div>
      <h3 class="row-title" style="font-size:17px;">${te ? 'ఫైల్ / ఫోటో జతచేయడం (ప్రివ్యూ)' : 'Attachment Intake (Preview Only)'}</h3>
      <p class="t-body">${te ? 'డెమో ప్రివ్యూ: రియల్ డాక్యుమెంట్ OCR V0.2 లో జతచేయబడుతుంది.' : 'Design concept only: document/image OCR parsing is not wired in this browser prototype.'}</p>
      <button class="momo-btn primary full" data-action="close-modal">OK</button>
    </div>
  </div>`;
}

function renderDeviceFrame(screenId, lang, theme, deviceKind) {
  const T = MOMO_TRANSLATIONS[lang];
  const I = MOMO_ICONS;
  const screenMeta = MOMO_SCREENS.find(s => s.id === screenId);
  const scaleClass = deviceKind === 'comfort' ? 'comfort-scale' : 'normal-scale';
  const themeClass = theme === 'dark' ? 'theme-dark' : 'theme-light';
  const devClass = `device-${deviceKind}`;
  const isSplash = screenId === 1;
  const isOnboarding = [1, 2, 3, 4].includes(screenId);
  const useRail = !isOnboarding && (deviceKind === 'foldable' || deviceKind === 'tablet');
  const showBottomNav = !isOnboarding && !useRail;
  const navTargets = [5, 9, 6, 14, 15];
  const navKeys = ['today', 'memory', 'ai', 'family', 'me'];
  const navSvg = [I.today, I.memory, null, I.family, I.me];

  const statusbarBg = isSplash ? (theme === 'dark' ? '#100B35' : '#FFFFFF') : '';

  return `
    <div class="device-frame ${devClass} ${themeClass} ${scaleClass}">
      <div class="device-statusbar" style="${statusbarBg ? `background:${statusbarBg};` : ''}">
        <span>9:41</span>
        <span>5G · 88%</span>
      </div>
      ${renderTopAppBar(screenId, lang)}
      <div class="device-main-wrap">
        ${useRail ? `
          <nav class="adaptive-rail" aria-label="Adaptive Navigation Rail">
            ${T.nav.map((lbl, idx) => `
              <button class="rail-nav-btn ${screenMeta.nav === navKeys[idx] ? 'active' : ''}" data-goto="${navTargets[idx]}">
                ${navKeys[idx] === 'ai' ? `<img src="${MOMO_ASSETS.symbolColor}" alt="">` : navSvg[idx]}
                <span>${esc(lbl)}</span>
              </button>
            `).join('')}
          </nav>` : ''}
        <div class="device-content" style="${isSplash ? 'padding:0;' : ''}">
          ${renderScreenBody(screenId, lang, theme, deviceKind)}
        </div>
      </div>
      ${showBottomNav ? `
        <nav class="device-bottom-nav" aria-label="Primary navigation">
          ${T.nav.map((lbl, idx) => {
            const isAi = navKeys[idx] === 'ai';
            return `<button class="bnav-item ${screenMeta.nav === navKeys[idx] ? 'active' : ''}" data-goto="${navTargets[idx]}">
              ${isAi ? `<span class="bnav-ai-ring"><img src="${MOMO_ASSETS.symbolColor}" alt=""></span>` : navSvg[idx]}
              <span>${esc(lbl)}</span>
            </button>`;
          }).join('')}
        </nav>` : ''}
      ${renderModalOverlay(lang === 'te')}
    </div>`;
}

function renderDesignSystemView() {
  const A = MOMO_ASSETS;
  return `
    <div class="ds-container">
      <div class="ds-card">
        <h2>Brand Identity V2.0 — Approved Numeral-1 Lockups</h2>
        <div class="lockup-grid">
          <div class="lockup-box light"><img src="${A.logoLight}" alt="Light Horizontal"><small>Splash / Stationery</small></div>
          <div class="lockup-box light"><img src="${A.logoLightHeader}" alt="Light Compact Header"><small>Welcome / Compact Lockup</small></div>
          <div class="lockup-box dark"><img src="${A.logoDark}" alt="Dark Horizontal"><small>Dark Surface (#100B35)</small></div>
          <div class="lockup-box light"><img src="${A.symbolIndigoSvg}" alt="Monochrome Indigo" style="height:56px;"><small>Monochrome Vector Trace</small></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>WCAG AA/AAA Verified Buttons &amp; Brand Colours (V0.3)</h2>
        <div class="swatch-grid">
          <div class="swatch"><div class="swatch-color" style="background:#1A0F5C;"></div><div class="swatch-info"><strong>Midnight Indigo</strong><br><code>#1A0F5C</code> · 16.58:1 Primary</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#5400CC;"></div><div class="swatch-info"><strong>AI Action Violet</strong><br><code>#5400CC</code> · 9.34:1 AAA</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#A81856;"></div><div class="swatch-info"><strong>Family Care Accent</strong><br><code>#A81856</code> · 6.50:1 AA</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#8F4200;"></div><div class="swatch-info"><strong>Due Action Accent</strong><br><code>#8F4200</code> · 6.52:1 AA</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#C6B4FF;"></div><div class="swatch-info"><strong>Dark Primary CTA</strong><br><code>#C6B4FF</code> · 10.14:1 AAA</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#100B35;"></div><div class="swatch-info"><strong>Dark Surface</strong><br><code>#100B35</code> · 17.46:1 Text</div></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>Locally Bundled SIL OFL 1.1 Variable Fonts</h2>
        <p style="font-family:var(--font-display);font-size:21px;margin:0 0 8px;">Plus Jakarta Sans · Inter · Noto Sans Telugu (Zero external CDN)</p>
        <p style="color:var(--studio-muted);line-height:1.65;margin:0;">ఒకే జీవితం. మరింత మెరుగ్గా జీవించండి. · ఎయిర్‌టెల్ ప్రీపెయిడ్ రీచార్జ్ ₹299 · Line-height 1.6 for Telugu diacritics.</p>
      </div>
    </div>`;
}

function scheduleSplashIfNeeded() {
  if (splashTimer) { clearTimeout(splashTimer); splashTimer = null; }
  if (state.screenId === 1 && state.mode === 'interactive' && !state.pauseSplash) {
    const reduced = window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    splashTimer = setTimeout(() => {
      if (state.screenId === 1 && state.mode === 'interactive') {
        state.screenId = state.onboarded ? 5 : 2;
        renderAll();
      }
    }, reduced ? 550 : 1450);
  }
}

function renderRail() {
  const list = document.getElementById('screenList');
  if (!list) return;
  let lastGroup = '';
  list.innerHTML = MOMO_SCREENS.map(s => {
    const hdr = s.group !== lastGroup ? `<div class="rail-group-label">${esc(s.group)}</div>` : '';
    lastGroup = s.group;
    return `${hdr}<button class="screen-item ${s.id === state.screenId ? 'active' : ''}" data-screen="${s.id}">
      <span class="screen-num">${String(s.id).padStart(2, '0')}</span>
      <span>${esc(state.lang === 'te' ? s.te : s.en)}</span>
    </button>`;
  }).join('');
  document.getElementById('railProgress').textContent = `${String(state.screenId).padStart(2, '0')} / 20`;
}

function renderStage() {
  const stage = document.getElementById('studioStage');
  const meta = MOMO_SCREENS.find(s => s.id === state.screenId);
  const title = state.lang === 'te' ? meta.te : meta.en;
  const theme = effectiveTheme();

  if (state.mode === 'design-system') {
    stage.innerHTML = renderDesignSystemView();
    return;
  }

  if (state.mode === 'gallery') {
    stage.innerHTML = `
      <div class="stage-header-bar"><div class="stage-meta"><h1>All 20 Refined Screens (V0.3)</h1><p>Click any screen to test live. Theme: ${theme.toUpperCase()} · Language: ${state.lang.toUpperCase()}</p></div></div>
      <div class="gallery-grid">
        ${MOMO_SCREENS.map(s => `
          <div class="gallery-card" data-open-screen="${s.id}">
            <div class="gallery-thumb ${theme === 'dark' ? 'theme-dark' : 'theme-light'}">
              <div class="gallery-thumb-inner">${renderDeviceFrame(s.id, state.lang, theme, 'phone')}</div>
            </div>
            <div class="gallery-card-foot"><strong>${String(s.id).padStart(2, '0')} · ${esc(state.lang === 'te' ? s.te : s.en)}</strong><span>${esc(s.group)}</span></div>
          </div>
        `).join('')}
      </div>`;
    return;
  }

  const headerBar = `
    <div class="stage-header-bar">
      <div class="stage-meta"><h1>${String(meta.id).padStart(2, '0')} · ${esc(title)}</h1><p>${esc(meta.desc)}</p></div>
      <div class="stage-nav-btns"><button id="prevScreenBtn">← Prev</button><button id="nextScreenBtn">Next →</button></div>
    </div>`;

  if (state.mode === 'compare') {
    stage.innerHTML = `${headerBar}<div class="compare-grid">
      <div class="compare-col"><div class="compare-label">Light Theme</div>${renderDeviceFrame(state.screenId, state.lang, 'light', 'phone')}</div>
      <div class="compare-col"><div class="compare-label">Dark Theme (#100B35)</div>${renderDeviceFrame(state.screenId, state.lang, 'dark', 'phone')}</div>
    </div>`;
    return;
  }

  stage.innerHTML = `${headerBar}<div class="device-stage-center">${renderDeviceFrame(state.screenId, state.lang, theme, state.device)}</div>`;
}

function syncTopControls() {
  document.querySelectorAll('.mode-btn').forEach(b => b.classList.toggle('active', b.dataset.mode === state.mode));
  document.querySelectorAll('[data-lang]').forEach(b => b.classList.toggle('active', b.dataset.lang === state.lang));
  document.querySelectorAll('[data-theme]').forEach(b => b.classList.toggle('active', b.dataset.theme === state.themePref));
  document.querySelectorAll('[data-device]').forEach(b => b.classList.toggle('active', b.dataset.device === state.device));
  document.querySelectorAll('[data-onboarded]').forEach(b => b.classList.toggle('active', b.dataset.onboarded === String(state.onboarded)));
}

function renderAll() {
  if (state.chromeless) {
    document.body.classList.add('chromeless-mode');
    document.body.classList.toggle('chromeless-ds', state.mode === 'design-system');
  }
  syncTopControls();
  renderRail();
  renderStage();
  scheduleSplashIfNeeded();
}

function handleAiSend(text) {
  const q = (text || '').trim();
  if (!q) return;
  state.aiMessages.push({ role: 'user', en: q, te: q });
  state.aiInput = '';
  state.aiError = false;
  state.aiProcessing = false;
  const low = q.toLowerCase();

  if (/what.?s due|due today|ఏ పనులు|ఈ రోజు/.test(low)) {
    const due = state.records.filter(r => r.status === 'active' && (r.bucket === 'overdue' || r.bucket === 'today'));
    const namesEn = due.map(r => r.en).join(', ') || 'none';
    const namesTe = due.map(r => r.te).join(', ') || 'ఏమీ లేవు';
    state.aiMessages.push({
      role: 'ai',
      en: `You have ${due.length} item(s) for today: ${namesEn}.`,
      te: `ఈ రోజు ${due.length} అంశాలు ఉన్నాయి: ${namesTe}.`,
      sources: due.slice(0, 2).map(r => r.id),
      proposal: null
    });
  } else {
    const d = parseDeterministic(q);
    state.aiMessages.push({
      role: 'ai',
      en: 'Prepared a draft from your message. Review or confirm below:',
      te: 'మీ సందేశం నుండి డ్రాఫ్ట్ సిద్ధం చేశాను. క్రింద నిర్ధారించండి:',
      sources: [],
      proposal: d
    });
  }
}

document.addEventListener('click', e => {
  const t = e.target;
  if (t.id === 'replaySplashBtn') { state.mode = 'interactive'; state.pauseSplash = false; state.screenId = 1; renderAll(); return; }
  const onb = t.closest('[data-onboarded]'); if (onb) { state.onboarded = onb.dataset.onboarded === 'true'; renderAll(); return; }
  const modeB = t.closest('[data-mode]'); if (modeB) { state.mode = modeB.dataset.mode; renderAll(); return; }
  const langB = t.closest('[data-lang],[data-set-lang]'); if (langB) { state.lang = langB.dataset.lang || langB.dataset.setLang; renderAll(); return; }
  const thB = t.closest('[data-theme],[data-set-theme]'); if (thB) { state.themePref = thB.dataset.theme || thB.dataset.setTheme; renderAll(); return; }
  const dvB = t.closest('[data-device],[data-set-device]'); if (dvB) { state.device = dvB.dataset.device || dvB.dataset.setDevice; renderAll(); return; }
  const scrB = t.closest('[data-screen],[data-open-screen]');
  if (scrB) {
    state.screenId = Number(scrB.dataset.screen || scrB.dataset.openScreen);
    if (state.mode === 'gallery' || state.mode === 'design-system') state.mode = 'interactive';
    state.pauseSplash = false; state.toast = ''; renderAll(); return;
  }
  const openRec = t.closest('[data-open-record]');
  if (openRec) {
    const rid = openRec.dataset.openRecord;
    const target = Number(openRec.dataset.target);
    if (target === 11) state.selectedReminderId = rid; else state.selectedRecordId = rid;
    navigateTo(target); return;
  }
  const gotoB = t.closest('[data-goto]'); if (gotoB) { navigateTo(Number(gotoB.dataset.goto)); return; }
  if (t.id === 'prevScreenBtn') { navigateTo(state.screenId > 1 ? state.screenId - 1 : 20, false); return; }
  if (t.id === 'nextScreenBtn') { navigateTo(state.screenId < 20 ? state.screenId + 1 : 1, false); return; }

  const focB = t.closest('[data-toggle-focus]');
  if (focB) {
    const f = focB.dataset.toggleFocus;
    state.focusAreas = state.focusAreas.includes(f) ? state.focusAreas.filter(x => x !== f) : [...state.focusAreas, f];
    renderAll(); return;
  }
  const toneB = t.closest('[data-tone]'); if (toneB) { state.aiTone = toneB.dataset.tone; renderAll(); return; }
  const catB = t.closest('[data-cat]'); if (catB) { state.memCategory = catB.dataset.cat; renderAll(); return; }
  const sysB = t.closest('[data-sys]'); if (sysB) { state.sysState = sysB.dataset.sys; renderAll(); return; }
  const ftabB = t.closest('[data-ftab]'); if (ftabB) { state.familyTab = ftabB.dataset.ftab; renderAll(); return; }
  const fconB = t.closest('[data-fconsent]'); if (fconB) { const id = fconB.dataset.fconsent; state.familyConsent[id] = !state.familyConsent[id]; renderAll(); return; }
  const slotB = t.closest('[data-pick-slot]'); if (slotB) { state.replanChoice = slotB.dataset.pickSlot; renderAll(); return; }
  const vSet = t.closest('[data-set-voice]'); if (vSet) { state.voiceState = vSet.dataset.setVoice; renderAll(); return; }

  const compB = t.closest('[data-complete-id]');
  if (compB) {
    const rec = state.records.find(r => r.id === compB.dataset.completeId);
    if (rec) {
      rec.status = 'completed';
      rec.bucket = 'historical';
      rec.version += 1;
      state.toast = state.lang === 'te' ? 'పూర్తయినట్లు గుర్తించబడింది.' : 'Marked as completed.';
    }
    renderAll(); return;
  }
  const snzB = t.closest('[data-snooze-id]');
  if (snzB) {
    const rec = state.records.find(r => r.id === snzB.dataset.snoozeId);
    if (rec) { rec.dueEn = 'Snoozed +1 hour'; rec.dueTe = '+1 గంట వాయిదా వేయబడింది'; rec.version += 1; state.toast = 'Snoozed for 1 hour.'; }
    renderAll(); return;
  }
  const resOpen = t.closest('[data-open-reschedule]');
  if (resOpen) { state.modal = { type: 'reschedule', recordId: resOpen.dataset.openReschedule }; renderAll(); return; }
  const resSave = t.closest('[data-save-reschedule]');
  if (resSave) {
    const rec = state.records.find(r => r.id === resSave.dataset.saveReschedule);
    const nd = document.getElementById('resDateInput').value;
    const nt = document.getElementById('resTimeInput').value;
    if (rec && nd) {
      rec.dueDate = nd; rec.dueTime = nt; rec.dueEn = `${nd} · ${nt} IST`; rec.dueTe = `${nd} · ${nt} IST`;
      rec.bucket = nd === '2026-12-09' ? 'today' : 'upcoming'; rec.version += 1;
      state.toast = state.lang === 'te' ? 'కొత్త సమయం సేవ్ చేయబడింది.' : 'Rescheduled cleanly.';
    }
    state.modal = null; renderAll(); return;
  }

  const edOpen = t.closest('[data-open-edit]'); if (edOpen) { state.modal = { type: 'edit', recordId: edOpen.dataset.openEdit }; renderAll(); return; }
  const edSave = t.closest('[data-save-edit]');
  if (edSave) {
    const rec = state.records.find(r => r.id === edSave.dataset.saveEdit);
    const nt = document.getElementById('editTitleInput').value.trim();
    const nn = document.getElementById('editNotesInput').value.trim();
    if (rec && nt) {
      if (state.lang === 'te') { rec.te = nt; rec.notesTe = nn; } else { rec.en = nt; rec.notesEn = nn; }
      rec.version += 1;
      state.toast = state.lang === 'te' ? 'మార్పులు సేవ్ చేయబడ్డాయి.' : 'Record updated.';
    }
    state.modal = null; renderAll(); return;
  }
  const delOpen = t.closest('[data-open-delete]'); if (delOpen) { state.modal = { type: 'delete', recordId: delOpen.dataset.openDelete }; renderAll(); return; }
  const delConf = t.closest('[data-confirm-delete]');
  if (delConf) {
    state.records = state.records.filter(r => r.id !== delConf.dataset.confirmDelete);
    state.modal = null;
    state.screenId = 9;
    state.toast = state.lang === 'te' ? 'నమూనా రికార్డు తొలగించబడింది.' : 'Sample record deleted.';
    renderAll(); return;
  }

  const sampB = t.closest('[data-sample]');
  if (sampB) {
    const txt = MOMO_TRANSLATIONS[state.lang].samples[Number(sampB.dataset.sample)].text;
    state.draft = parseDeterministic(txt);
    state.toast = ''; renderAll(); return;
  }
  const prB = t.closest('[data-ai-prompt]');
  if (prB) {
    handleAiSend(MOMO_TRANSLATIONS[state.lang].prompts[Number(prB.dataset.aiPrompt)]);
    renderAll(); return;
  }
  const confProp = t.closest('[data-confirm-chat-prop]');
  if (confProp) {
    const msg = state.aiMessages[Number(confProp.dataset.confirmChatProp)];
    if (msg && msg.proposal && confirmCurrentDraft(msg.proposal)) {
      state.aiMessages.push({ role: 'ai', en: 'Confirmed and saved to your Memory & Today list.', te: 'నిర్ధారించబడింది మరియు సేవ్ చేయబడింది.', sources: [state.records[0].id], proposal: null });
    } else if (msg && msg.proposal) {
      state.draft = { ...msg.proposal };
      navigateTo(8); return;
    }
    renderAll(); return;
  }
  const edProp = t.closest('[data-edit-chat-prop]');
  if (edProp) {
    const msg = state.aiMessages[Number(edProp.dataset.editChatProp)];
    if (msg && msg.proposal) { state.draft = { ...msg.proposal }; navigateTo(8); }
    return;
  }

  const actEl = t.closest('[data-action]');
  if (actEl) {
    const act = actEl.dataset.action;
    if (act === 'go-back') { goBack(); return; }
    if (act === 'finish-onboarding') { state.onboarded = true; navigateTo(5, false); return; }
    if (act === 'quick-capture') {
      if (state.quickInput.trim()) { state.draft = parseDeterministic(state.quickInput.trim()); state.quickInput = ''; }
      navigateTo(8); return;
    }
    if (act === 'reparse-draft') {
      const src = document.getElementById('captureSourceInput') ? document.getElementById('captureSourceInput').value : state.draft.source;
      state.draft = parseDeterministic(src); state.toast = '';
    } else if (act === 'confirm-draft-screen') {
      confirmCurrentDraft(state.draft);
    } else if (act === 'send-ai') {
      handleAiSend(state.aiInput);
    } else if (act === 'new-chat') {
      state.aiMessages = []; state.aiError = false;
    } else if (act === 'toggle-ai-error') {
      state.aiError = !state.aiError;
    } else if (act === 'retry-ai') {
      state.aiError = false;
      state.aiMessages.push({ role: 'ai', en: 'Recovered cleanly. Ready whenever you are.', te: 'పునరుద్ధరించబడింది. మీరు కొనసాగవచ్చు.', sources: [], proposal: null });
    } else if (act === 'cycle-voice') {
      const order = ['idle', 'listening', 'processing', 'review'];
      state.voiceState = order[(order.indexOf(state.voiceState) + 1) % order.length];
    } else if (act === 'voice-to-draft') {
      state.draft = parseDeterministic(state.voiceTranscript);
      navigateTo(8); return;
    } else if (act === 'toggle-reveal') {
      state.revealSensitive = !state.revealSensitive;
    } else if (act === 'apply-replan') {
      const r1 = state.records.find(r => r.id === 'r1');
      if (r1) {
        r1.dueDate = state.replanChoice === '08:30' ? '2026-12-10' : '2026-12-09';
        r1.dueTime = state.replanChoice;
        r1.dueEn = `${r1.dueDate === '2026-12-09' ? 'Today' : 'Tomorrow'} · ${state.replanChoice} IST`;
        r1.dueTe = `${r1.dueDate === '2026-12-09' ? 'ఈ రోజు' : 'రేపు'} · ${state.replanChoice} IST`;
        r1.bucket = r1.dueDate === '2026-12-09' ? 'today' : 'upcoming';
        r1.version += 1;
      }
      state.toast = state.lang === 'te' ? 'కొత్త సమయానికి మార్చబడింది.' : 'Reminder rescheduled with your confirmation.';
    } else if (act === 'toggle-comfort') {
      state.device = state.device === 'comfort' ? 'phone' : 'comfort';
    } else if (act === 'open-export') {
      state.modal = { type: 'export' };
    } else if (act === 'open-purge') {
      state.modal = { type: 'purge' };
    } else if (act === 'open-attach') {
      state.modal = { type: 'attach' };
    } else if (act === 'confirm-purge') {
      state.records = INITIAL_RECORDS.map(r => ({ ...r }));
      state.confirmedDraftIds.clear();
      state.modal = null;
      state.toast = state.lang === 'te' ? 'సెషన్ నమూనా డేటా రీసెట్ చేయబడింది.' : 'Sample session restored to defaults.';
    } else if (act === 'close-modal') {
      state.modal = null;
    }
    renderAll();
  }
});

document.addEventListener('input', e => {
  const id = e.target.id;
  if (id === 'onbName') { state.userName = e.target.value || 'Mohan'; }
  else if (id === 'quickTodayInput') { state.quickInput = e.target.value; }
  else if (id === 'aiComposerInput') { state.aiInput = e.target.value; }
  else if (id === 'voiceTransInput') { state.voiceTranscript = e.target.value; }
  else if (id === 'captureSourceInput') {
    state.draft.source = e.target.value;
    state.draft.stale = true;
    renderAll();
    const el = document.getElementById('captureSourceInput');
    if (el) { el.focus(); el.setSelectionRange(el.value.length, el.value.length); }
  }
  else if (id === 'draftTitle') { state.draft.title = e.target.value; }
  else if (id === 'draftAmount') { state.draft.amountStr = e.target.value; }
  else if (id === 'draftNotes') { state.draft.notes = e.target.value; }
  else if (id === 'memSearchInput') {
    state.searchQuery = e.target.value;
    renderStage();
    const el = document.getElementById('memSearchInput');
    if (el) { el.focus(); el.setSelectionRange(el.value.length, el.value.length); }
  }
});

document.addEventListener('change', e => {
  const id = e.target.id;
  if (id === 'draftKind') {
    state.draft.kind = e.target.value;
    if (state.draft.kind === 'memory') { state.draft.dueDate = ''; state.draft.dueTime = ''; state.draft.ambiguous = false; }
    else { state.draft.ambiguous = !state.draft.dueDate; }
    renderAll();
  } else if (id === 'draftDate') {
    state.draft.dueDate = e.target.value;
    state.draft.ambiguous = (state.draft.kind === 'task' || state.draft.kind === 'renewal') && (!state.draft.dueDate || !state.draft.dueTime);
    renderAll();
  } else if (id === 'draftTime') {
    state.draft.dueTime = e.target.value;
    state.draft.ambiguous = (state.draft.kind === 'task' || state.draft.kind === 'renewal') && (!state.draft.dueDate || !state.draft.dueTime);
    renderAll();
  } else if (id === 'draftRem') {
    state.draft.reminderPref = e.target.value;
  }
});

document.addEventListener('keydown', e => {
  if (e.key === 'Enter' && e.target.id === 'aiComposerInput') {
    e.preventDefault();
    handleAiSend(state.aiInput);
    renderAll();
  }
});

renderAll();
