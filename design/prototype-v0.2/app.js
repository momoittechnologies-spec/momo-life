'use strict';

const state = {
  mode: 'interactive', // 'interactive' | 'compare' | 'gallery' | 'design-system'
  screenId: 5,         // Start on 05 Today Dashboard
  lang: 'en',          // 'en' | 'te'
  theme: 'light',      // 'light' | 'dark'
  device: 'phone',     // 'phone' | 'elderly' | 'foldable' | 'tablet'
  listening: false,
  consentChatAi: false,
  aiTone: 'Calm & Concise',
  replanned: false,
  searchQuery: '',
  memCategory: 'all',
  sysState: 'offline', // 'loading' | 'empty' | 'success' | 'error' | 'offline' | 'denied' | 'disabled' | 'partial' | 'confirm'
  draft: {
    source: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30',
    kind: 'renewal',
    titleEn: 'Renew bike insurance',
    titleTe: 'బైక్ బీమా రెన్యూవల్',
    due: '2027-01-10 10:00 IST',
    amount: '',
    ambiguous: false
  },
  records: [
    { id: 'r1', kind: 'renewal', en: 'Bike insurance renewal', te: 'బైక్ బీమా రెన్యూవల్', due: '10 Jan · 10:00 IST', amount: '₹1,450.00', status: 'active', hist: false },
    { id: 'r2', kind: 'loan', en: 'Lent to Ramesh (synthetic)', te: 'రమేష్‌కు ఇచ్చిన అప్పు', due: 'Due date unset', amount: '₹2,000.00', status: 'active', hist: false },
    { id: 'r3', kind: 'task', en: 'Amma BP medicine refill', te: 'అమ్మ బిపి మందుల రీఫిల్', due: 'Today · 18:30 IST', amount: null, status: 'active', hist: false },
    { id: 'r4', kind: 'memory', en: 'House Wi-Fi router PIN: 4820 (sample)', te: 'ఇంటి వై-ఫై రూటర్ పిన్: 4820 (నమూనా)', due: null, amount: null, status: 'completed', hist: true }
  ],
  toast: ''
};

function esc(str) {
  return String(str)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}

function brandLockupHtml(theme, compact = false) {
  if (!compact && theme === 'light') {
    return `<img src="${MOMO_ASSETS.logoLight}" alt="MOMO Life — One Life. Live It Better." class="app-lockup-light">`;
  }
  return `<div class="app-lockup-dark-wrap">
    <img src="${MOMO_ASSETS.symbolColor}" alt="MOMO Life" class="app-lockup-symbol">
    <div class="app-wordmark">MOMO <span>Life</span></div>
  </div>`;
}

function renderScreenContent(screenId, lang, theme, deviceKind) {
  const te = lang === 'te';
  const A = MOMO_ASSETS;
  const copy = MOMO_COPY[lang];
  const isWide = deviceKind === 'tablet' || deviceKind === 'foldable' || screenId === 19;

  switch (screenId) {
    case 1:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;padding:32px 10px 16px;text-align:center;">
          <div style="display:flex;justify-content:center;"><span class="space-chip">${te ? 'వేగవంతమైన ప్రవేశం' : 'Fast Launch · Reduced Motion Safe'}</span></div>
          <div style="display:flex;flex-direction:column;align-items:center;gap:14px;">
            <img src="${theme === 'light' ? A.stackedLight : A.stackedDark}" alt="MOMO Life Numeral 1" style="width:205px;border-radius:16px;">
            <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'ఒకే జీవితం. మరింత మెరుగ్గా జీవించండి.' : 'One Life. Live It Better.'}</p>
          </div>
          <button class="momo-btn primary full" data-goto="2">${te ? 'కొనసాగండి' : 'Continue'}</button>
        </div>`;

    case 2:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, false)}<span class="space-chip">${te ? 'ప్రైవేట్' : 'Private'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'MOMO Life కు స్వాగతం' : 'Welcome to MOMO Life'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'ఇది సోషల్ మీడియా కాదు. మీ జ్ఞాపకాలు, బాధ్యతలు మరియు కుటుంబ సమన్వయం కోసం ప్రైవేట్ సహచరుడు.' : 'Your private personal & family life companion—built for calm clarity, offline trust, and zero social clutter.'}</p>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">${te ? 'సమ్మతితోనే సేవ్' : 'User-Confirmed Memory'}</div><div class="row-meta">${te ? 'AI డ్రాఫ్ట్ మాత్రమే ఇస్తుంది; మీ అనుమతితోనే సేవ్ అవుతుంది.' : 'MOMO AI drafts cleanly; nothing saves until you confirm.'}</div></div></div>
          <div class="list-row"><div><div class="row-title">${te ? 'వ్యక్తిగత గోప్యత' : 'Private by Default'}</div><div class="row-meta">${te ? 'పబ్లిక్ ఫీడ్‌లు, ఫాలోవర్లు లేదా ఇతర కుటుంబాల నెట్‌వర్క్ ఉండదు.' : 'No public feeds, followers, or cross-family networking.'}</div></div></div>
        </div>
        <button class="momo-btn primary full" data-goto="3">${te ? 'భాష ఎంచుకోండి' : 'Choose Your Language'}</button>`;

    case 3:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'భాష' : 'Language'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మీ ప్రాధాన్య భాష' : 'Preferred Language'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'తెలుగు మరియు ఆంగ్లంలో ఎప్పుడైనా మార్చుకోవచ్చు.' : 'Switch effortlessly between English (India) and Telugu at any time.'}</p>
        <div class="surface-panel divider-list">
          <div class="list-row">
            <div><div class="row-title">English (India)</div><div class="row-meta">IST timezone · ₹ INR formatting</div></div>
            <button class="momo-btn ${lang === 'en' ? 'primary' : 'secondary'}" data-set-lang="en">${lang === 'en' ? 'Selected' : 'Select'}</button>
          </div>
          <div class="list-row">
            <div><div class="row-title t-telugu">తెలుగు (Telugu)</div><div class="row-meta t-telugu">స్పష్టమైన తెలుగు లిపి & వాయిస్ సహాయం</div></div>
            <button class="momo-btn ${lang === 'te' ? 'primary' : 'secondary'}" data-set-lang="te">${lang === 'te' ? 'ఎంచుకోబడింది' : 'ఎంచుకోండి'}</button>
          </div>
        </div>
        <button class="momo-btn primary full" data-goto="4">${te ? 'పరిచయ సెటప్‌కు వెళ్ళండి' : 'Continue to Onboarding'}</button>`;

    case 4:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? '1 నిమిషం సెటప్' : 'Quick Setup'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మీకు ముఖ్యమైనవి ఏమిటి?' : 'Personalise Your Companion'}</h2>
        <div class="surface-panel" style="display:flex;flex-direction:column;gap:10px;">
          <label class="row-meta" style="margin:0;">${te ? 'మిమ్మల్ని ఏమని పిలవాలి?' : 'PREFERRED NAME (SYNTHETIC DEMO)'}</label>
          <input class="momo-input" value="${te ? 'మోహన్ (నమూనా)' : 'Mohan (Demo Profile)'}" readonly>
          <label class="row-meta" style="margin:4px 0 0;">${te ? 'ప్రధాన అవసరాలు' : 'WHAT MATTERS MOST'}</label>
          <div class="btn-row">
            <span class="space-chip">${te ? 'బీమా & రీచార్జ్' : 'Renewals'}</span>
            <span class="space-chip">${te ? 'అప్పుల లెడ్జర్' : 'Hand-Loans (₹)'}</span>
            <span class="space-chip">${te ? 'కుటుంబ పనులు' : 'Family Tasks'}</span>
          </div>
          <label class="row-meta" style="margin:4px 0 0;">${te ? 'AI సంభాషణ శైలి' : 'AI COMMUNICATION STYLE'}</label>
          <div class="btn-row">
            <button class="momo-btn ${state.aiTone === 'Calm & Concise' ? 'primary' : 'secondary'}" style="min-height:36px;" data-tone="Calm & Concise">${te ? 'సంక్షిప్తం' : 'Calm & Concise'}</button>
            <button class="momo-btn ${state.aiTone === 'Warm & Detailed' ? 'primary' : 'secondary'}" style="min-height:36px;" data-tone="Warm & Detailed">${te ? 'వివరంగా' : 'Warm & Detailed'}</button>
          </div>
        </div>
        <div class="banner-note ok"><span>●</span><span>${te ? 'అనవసర అనుమతులు అడగబడవు. మీరు కోరుకున్నప్పుడే నోటిఫికేషన్లు.' : 'Zero unnecessary permissions requested during onboarding.'}</span></div>
        <button class="momo-btn gradient full" data-goto="5">${te ? 'మొదటి రోజు ప్రారంభించండి' : 'Open Today Dashboard'}</button>`;

    case 5:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, false)}<span class="space-chip">${te ? 'వ్యక్తిగతం' : 'Private'}</span></div>
        <div>
          <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'శుభోదయం, మోహన్' : 'Good morning, Demo Profile'}</h2>
          <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'బుధవారం, 9 డిసెంబర్ · 1 రిమైండర్ తనిఖీ కోసం ఉంది' : 'Wednesday, 9 Dec (IST) · Calm brief for your day'}</p>
        </div>
        <div class="ai-focus-panel">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:6px;">
            <span class="space-chip ai">${te ? 'MOMO AI · రోజువారీ సారాంశం' : 'Daily AI Briefing · Deterministic Demo'}</span>
          </div>
          <div class="row-title ${te ? 't-telugu' : ''}">
            ${te ? 'ఈ సాయంత్రం 18:30 IST కి అమ్మ బిపి మందుల రీఫిల్ ఉంది. రమేష్ ₹2,000 అప్పుకు తేదీ సెట్ కాలేదు.' : 'Amma BP medicine refill is confirmed for 18:30 IST. Suggest setting a check-in date for Ramesh’s ₹2,000 loan.'}
          </div>
          <div class="btn-row" style="margin-top:10px;">
            <button class="momo-btn primary" data-goto="8">${te ? '+ త్వరిత నమోదు' : '+ Quick Capture'}</button>
            <button class="momo-btn secondary" data-goto="6">${te ? 'MOMO AI అడుగు' : 'Ask MOMO AI'}</button>
          </div>
        </div>
        <div class="surface-panel">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;">
            <h3 class="h-section">${te ? 'నేటి బాధ్యతలు (Confirmed)' : 'Confirmed Responsibilities'}</h3>
            <button class="momo-btn ghost" style="min-height:30px;padding:3px 9px;font-size:11.5px;" data-goto="13">${te ? 'యాక్షన్ సెంటర్' : 'Action Centre'}</button>
          </div>
          <div class="divider-list">
            ${state.records.filter(r => !r.hist).slice(0, 3).map(r => `
              <div class="list-row">
                <div>
                  <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                  <div class="row-meta">${esc(r.kind.toUpperCase())} · ${esc(r.due || '')}${r.amount ? ' · ' + esc(r.amount) : ''}</div>
                </div>
                <span class="space-chip ${r.kind === 'renewal' ? 'due' : ''}">${te ? 'నిర్ధారితం' : 'Confirmed'}</span>
              </div>
            `).join('')}
          </div>
        </div>`;

    case 6:
      return `
        <div class="app-brand-row">
          <div class="app-lockup-dark-wrap">
            <img src="${A.symbolColor}" alt="MOMO AI" class="app-lockup-symbol">
            <div><div class="row-title">MOMO AI</div><div class="row-meta" style="margin:0;">Deterministic Demo Oracle · Offline Ready</div></div>
          </div>
          <span class="space-chip ai">${te ? 'ప్రైవేట్' : 'Scoped'}</span>
        </div>
        <div class="chat-stack">
          <div class="chat-bubble outgoing ${te ? 't-telugu' : ''}">${te ? 'నా బైక్ బీమా మరియు అప్పుల వివరాలు చూపించు' : 'Check my bike insurance and lent money records'}</div>
          <div class="chat-bubble incoming ${te ? 't-telugu' : ''}">
            <div class="chat-sender">MOMO Intelligence Core · Source: 2 Confirmed Records</div>
            ${te ? '1) బైక్ బీమా రెన్యూవల్: 10 Jan 10:00 IST. 2) రమేష్ ₹2,000 అప్పు (తేదీ లేదు).' : '1) Bike insurance renewal: 10 Jan 10:00 IST. 2) Lent ₹2,000 to Ramesh (no due date set).'}
          </div>
        </div>
        <div class="surface-subtle">
          <div class="row-meta" style="margin:0;">${te ? 'సూచించిన చర్యలు' : 'SUGGESTED ACTIONS · DEMO ATTACHMENT ENTRY POINTS'}</div>
          <div class="btn-row" style="margin-top:8px;">
            <button class="momo-btn secondary" style="min-height:36px;font-size:12px;" data-goto="8">${te ? 'డ్రాఫ్ట్ సవరించు' : 'Review Draft'}</button>
            <button class="momo-btn secondary" style="min-height:36px;font-size:12px;" data-goto="7">${te ? '🎙 వాయిస్ (Demo)' : '🎙 Voice (Demo)'}</button>
            <button class="momo-btn ghost" style="min-height:36px;font-size:12px;" data-goto="20">${te ? '📎 డాక్యుమెంట్ (P1)' : '📎 Doc/Img (Soon)'}</button>
          </div>
        </div>`;

    case 7:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'కాన్సెప్ట్ ప్రివ్యూ' : 'Voice Concept Only'}</span></div>
        <div class="voice-orb-wrap">
          <button class="voice-orb ${state.listening ? 'listening' : ''}" data-action="toggle-voice" aria-label="Simulate voice capture">
            <img src="${A.symbolColor}" alt="Numeral-1 Intelligence Symbol">
          </button>
          <div class="row-title ${te ? 't-telugu' : ''}">${state.listening ? (te ? 'నమూనా వింటోంది...' : 'Simulated Voice Listening (TE/EN)...') : (te ? 'వాయిస్ కాన్సెప్ట్ పరీక్షించండి' : 'Tap Numeral-1 emblem for voice UX concept')}</div>
          <div class="banner-note warn" style="width:100%;"><span>ℹ</span><span>${te ? 'ఇది UI కాన్సెప్ట్ మాత్రమే; రియల్ మైక్రోఫోన్ ASR V0.2 స్పైక్ తర్వాత వస్తుంది.' : 'Visual concept only: live microphone speech model is not claimed as active.'}</span></div>
          <div class="surface-panel" style="width:100%;">
            <div class="row-meta" style="margin:0;">SAMPLE TRANSCRIPT</div>
            <div class="row-title t-telugu" style="margin-top:4px;">“స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను”</div>
          </div>
          <button class="momo-btn primary full" data-goto="8">${te ? 'డ్రాఫ్ట్ నిర్ధారణకు వెళ్ళండి' : 'Inspect Draft Confirmation'}</button>
        </div>`;

    case 8:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'మానవ నిర్ధారణ తప్పనిసరి' : 'Unconfirmed Draft'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'నమోదు & నిర్ధారణ' : 'Capture & Confirm'}</h2>
        <textarea class="momo-textarea ${te ? 't-telugu' : ''}" rows="2" id="protoCaptureInput">${esc(state.draft.source)}</textarea>
        <div class="btn-row">
          ${copy.samples.map((s, idx) => `<button class="momo-btn secondary" style="min-height:34px;padding:5px 9px;font-size:11.5px;" data-sample="${idx}">${esc(s.label)}</button>`).join('')}
        </div>
        ${state.draft.ambiguous ? `<div class="banner-note warn"><span>⚠</span><span>${te ? 'అస్పష్ట తేదీ: ఖచ్చితమైన తేదీని నిర్ధారించండి.' : 'Ambiguous relative date: exact date & offset required.'}</span></div>` : ''}
        <div class="ai-focus-panel divider-list">
          <div class="list-row"><div><div class="row-meta">PROPOSED TYPE &amp; TITLE</div><div class="row-title ${te ? 't-telugu' : ''}">${esc(state.draft.kind.toUpperCase())} · ${esc(te ? state.draft.titleTe : state.draft.titleEn)}</div></div></div>
          <div class="list-row"><div><div class="row-meta">DUE (IST) / AMOUNT</div><div class="row-title">${esc(state.draft.due || 'None')}${state.draft.amount ? ' · ' + esc(state.draft.amount) : ''}</div></div></div>
        </div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-action="confirm-draft">${te ? 'నిర్ధారించి సేవ్ చేయి' : 'Confirm & Save'}</button>
          <button class="momo-btn secondary" data-goto="5">${te ? 'రద్దు' : 'Cancel'}</button>
        </div>
        ${state.toast ? `<div class="banner-note ok"><span>✓</span><span>${esc(state.toast)}</span></div>` : ''}`;

    case 9: {
      const q = state.searchQuery.toLowerCase();
      const filtered = state.records.filter(r => (state.memCategory === 'all' || r.kind === state.memCategory) && (!q || r.en.toLowerCase().includes(q) || r.te.toLowerCase().includes(q)));
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'వ్యక్తిగతం మాత్రమే' : 'Private Vault'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మెమరీ అవలోకనం' : 'Memory Overview'}</h2>
        <input class="momo-input" id="protoSearchInput" placeholder="${te ? 'వెతకండి (బీమా, అప్పు, Wi-Fi)...' : 'Search notes, loans, renewals...'}" value="${esc(state.searchQuery)}">
        <div class="btn-row">
          ${['all', 'renewal', 'loan', 'task', 'memory'].map(c => `<button class="momo-btn ${state.memCategory === c ? 'primary' : 'secondary'}" style="min-height:32px;padding:4px 10px;font-size:11.5px;" data-cat="${c}">${c.toUpperCase()}</button>`).join('')}
        </div>
        <div class="surface-panel divider-list">
          ${filtered.map(r => `
            <div class="list-row" style="cursor:pointer;" data-goto="${r.kind === 'renewal' || r.kind === 'task' ? 11 : 10}">
              <div>
                <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                <div class="row-meta">${r.hist ? (te ? 'చారిత్రకం' : 'Historical') : (te ? 'నిర్ధారిత వాస్తవం' : 'Confirmed Fact')} · ${te ? 'ప్రైవేట్' : 'Private Only'}</div>
              </div>
              <span class="space-chip">${esc(r.kind)}</span>
            </div>
          `).join('') || `<div class="row-meta">${te ? 'రికార్డులు లేవు.' : 'No matching memories.'}</div>`}
        </div>`;
    }

    case 10:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'ప్రైవేట్ రికార్డ్ · v2' : 'Private · v2'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మెమరీ వివరాలు' : 'Memory Detail'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-meta">CONFIRMED RECORD</div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'రమేష్‌కు ₹2,000 అప్పు (నమూనా)' : 'Lent to Ramesh (synthetic)'}</div></div><span class="space-chip">Loan</span></div>
          <div class="list-row"><div><div class="row-meta">AMOUNT (INTEGER PAISE)</div><div class="row-title">₹2,000.00 (200000 paise)</div></div></div>
          <div class="list-row"><div><div class="row-meta">ORIGINAL SOURCE TEXT</div><div class="row-title t-telugu">“స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను”</div></div></div>
          <div class="list-row"><div><div class="row-meta">VISIBILITY</div><div class="row-title">${te ? 'మీకు మాత్రమే (కుటుంబానికి కనిపించదు)' : 'Only You (Never auto-shared to Family)'}</div></div></div>
        </div>
        <div class="btn-row"><button class="momo-btn secondary" style="flex:1;" data-goto="9">${te ? 'సవరించు' : 'Edit'}</button><button class="momo-btn ghost" style="color:var(--status-danger);" data-goto="16">${te ? 'తొలగించు' : 'Delete'}</button></div>`;

    case 11:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? 'షెడ్యూల్డ్ రిమైండర్' : 'Scheduled · IST'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'రిమైండర్ వివరాలు' : 'Reminder Detail'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-meta">RENEWAL</div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'బైక్ బీమా రెన్యూవల్' : 'Bike insurance renewal'}</div></div></div>
          <div class="list-row"><div><div class="row-meta">LOCAL TIME / STORAGE</div><div class="row-title">2027-01-10 10:00 IST</div><div class="row-meta">Stored UTC: 2027-01-10T04:30:00+00:00</div></div></div>
        </div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-goto="5">${te ? 'పూర్తయింది' : 'Complete'}</button>
          <button class="momo-btn secondary" data-goto="12">${te ? 'స్నూజ్ / రీప్లాన్' : 'Snooze / Replan'}</button>
          <button class="momo-btn ghost" data-goto="5">${te ? 'రద్దు' : 'Cancel'}</button>
        </div>`;

    case 12:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? 'నిశ్శబ్ద వేళలు: 22:00–07:00' : 'Quiet Hours: 22:00–07:00'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'వాయిదా రీప్లానింగ్' : 'Adaptive Replanning'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీ అనుమతి లేకుండా ఏ సమయమూ మారదు.' : 'Missed reminders are never shifted silently without your confirmation.'}</p>
        <div class="ai-focus-panel">
          <div class="row-meta" style="margin:0;">MISSED · 09:00 IST · AMMA BP MEDICINE</div>
          <div class="banner-note ${state.replanned ? 'ok' : 'warn'}" style="margin-top:10px;">
            <span>${state.replanned ? '✓' : '◷'}</span>
            <span>${state.replanned ? (te ? '19:00 IST కు నిర్ధారించబడింది.' : 'Rescheduled to Today 19:00 IST.') : (te ? 'సూచన: ఈ రోజు 19:00 IST (నిశ్శబ్ద వేళల బయట)' : 'Suggested slot: Today 19:00 IST (outside quiet hours)')}</span>
          </div>
          <div class="btn-row" style="margin-top:12px;">
            <button class="momo-btn primary" style="flex:1;" data-action="replan">${te ? '19:00 కు నిర్ధారించు' : 'Confirm 19:00 IST'}</button>
            <button class="momo-btn secondary" data-goto="13">${te ? 'యాక్షన్ సెంటర్' : 'Action Centre'}</button>
          </div>
        </div>`;

    case 13:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'ప్రాధాన్య క్రమం' : 'Prioritised Queue'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'యాక్షన్ సెంటర్' : 'Action Centre'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">${te ? '1. నిర్ధారణ అవసరం (డ్రాఫ్ట్)' : '1. Needs Confirmation (Draft)'}</div><div class="row-meta">${te ? 'అమ్మ మొబైల్ రీచార్జ్ తేదీని నిర్ధారించండి' : 'Amma mobile recharge missing exact due time'}</div></div><button class="momo-btn secondary" style="min-height:34px;font-size:12px;" data-goto="8">Review</button></div>
          <div class="list-row"><div><div class="row-title">${te ? '2. ఈ రోజు 18:30 IST' : '2. Due Today 18:30 IST'}</div><div class="row-meta">${te ? 'అమ్మ బిపి మందుల రీఫిల్' : 'Amma BP medicine refill'}</div></div><button class="momo-btn primary" style="min-height:34px;font-size:12px;" data-goto="11">Open</button></div>
        </div>`;

    case 14:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip family">${te ? 'భవిష్యత్ P1 ప్రివ్యూ' : 'Future P1 Preview'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'కుటుంబ స్పేస్ (Family)' : 'Private Family Space'}</h2>
        <div class="banner-note warn"><span>ℹ</span><span>${te ? 'P1 రోడ్‌మ్యాప్ ప్రివ్యూ మాత్రమే — వ్యక్తిగత MVP లో బ్యాకెండ్ లేదు.' : 'Design preview only (P1 roadmap). No Trusted Circles, public feeds, or cross-family links.'}</span></div>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">${te ? 'ఉచిత ప్రైవేట్ కుటుంబ చాట్' : 'Free Private Family Chat'}</div><div class="row-meta">Amma: “సాయంత్రం పాలు తీసుకురా నాన్న”</div></div><span class="space-chip family">Free</span></div>
          <div class="list-row"><div><div class="row-title">${te ? 'సమ్మతితో AI సూచనలు (ML-07)' : 'Consent-Based Chat AI'}</div><div class="row-meta">${state.consentChatAi ? 'Participant opt-in ON' : 'OFF by default · opt-in required'}</div></div><button class="toggle-switch ${state.consentChatAi ? 'on' : ''}" data-action="toggle-consent" aria-label="Toggle family chat consent"></button></div>
          <div class="list-row"><div><div class="row-title">${te ? 'కిరాణా & కుటుంబ క్యాలెండర్' : 'Shared Groceries, Photos & Goals'}</div><div class="row-meta">Sona Masoori Rice (25 kg) · Private household only</div></div></div>
        </div>`;

    case 15:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'నేను (Me)' : 'Me'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'వ్యక్తిగత ప్రొఫైల్' : 'Personal Profile'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-meta">SYNTHETIC PROFILE</div><div class="row-title">Mohan (Demo A) · India (IST)</div></div></div>
          <div class="list-row"><div><div class="row-meta">AI PERSONALITY</div><div class="row-title">${esc(state.aiTone)}</div></div></div>
          <div class="list-row"><div><div class="row-meta">MEMORY &amp; PLAN</div><div class="row-title">${state.records.length} Confirmed Records · Personal POC</div></div></div>
        </div>
        <div class="btn-row"><button class="momo-btn secondary" style="flex:1;" data-goto="16">${te ? 'గోప్యత' : 'Privacy Controls'}</button><button class="momo-btn secondary" style="flex:1;" data-goto="17">${te ? 'సెట్టింగ్స్' : 'Settings'}</button></div>`;

    case 16:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'పూర్తి నియంత్రణ' : 'User Control'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'గోప్యతా నియంత్రణలు' : 'Privacy Controls'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">Local Storage Evaluation</div><div class="row-meta">V0.2 Target: SQLCipher + Android Keystore (ADR-002)</div></div><span class="space-chip">Planned</span></div>
          <div class="list-row"><div><div class="row-title">${te ? 'డేటా ఎక్స్‌పోర్ట్' : 'Export All Personal Data'}</div><div class="row-meta">Portable JSON + readable summary</div></div><button class="momo-btn secondary" style="min-height:34px;">Export</button></div>
          <div class="list-row"><div><div class="row-title" style="color:var(--status-danger);">${te ? 'శాశ్వత తొలగింపు' : 'Permanent Deletion'}</div><div class="row-meta">Hard purge beyond V0.1 tombstones</div></div><button class="momo-btn ghost" style="min-height:34px;color:var(--status-danger);">Purge</button></div>
        </div>`;

    case 17:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'సెట్టింగ్స్' : 'Settings'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'సెట్టింగ్స్ & సౌలభ్యం' : 'Settings & Accessibility'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">${te ? 'పెద్దవారి సౌలభ్య మోడ్' : 'Elderly Comfort Mode (1.24x)'}</div><div class="row-meta">54–56dp touch targets · high contrast</div></div><button class="toggle-switch ${state.device === 'elderly' ? 'on' : ''}" data-action="toggle-elderly" aria-label="Toggle elderly mode"></button></div>
          <div class="list-row"><div><div class="row-title">${te ? 'థీమ్' : 'Appearance'}</div><div class="row-meta">Current: ${theme.toUpperCase()}</div></div><button class="momo-btn secondary" style="min-height:34px;" data-goto="18">Dark Preview</button></div>
          <div class="list-row"><div><div class="row-title">${te ? 'భాష & రికవరీ' : 'Language & Secure Recovery'}</div><div class="row-meta">TE / EN · Offline-safe key guidance</div></div><button class="momo-btn secondary" style="min-height:34px;" data-goto="3">Change</button></div>
        </div>`;

    case 18:
      return `
        <div class="app-brand-row">${brandLockupHtml('dark', false)}<span class="space-chip">${te ? 'డార్క్ మోడ్' : 'Dark Mode'}</span></div>
        <div class="surface-panel" style="background:#100B35;border-color:#2A2262;color:#F7F6FF;">
          <div class="row-meta" style="color:#BDB7E3;margin-top:0;">MIDNIGHT SURFACE (#100B35) · WCAG AAA TEXT</div>
          <h2 class="h-display" style="color:#FFFFFF;margin-top:6px;">${te ? 'రాత్రి వేళలో ప్రశాంత అనుభవం' : 'Calm Evening Clarity'}</h2>
          <p class="t-body" style="color:#C5C0EA;margin-top:6px;">${te ? 'తక్కువ కంటి అలసటతో స్పష్టమైన తెలుగు & ఆంగ్ల పఠనం.' : 'Switch the top toolbar to Light vs Dark to inspect every screen side-by-side in both themes.'}</p>
          <button class="momo-btn gradient full" style="margin-top:12px;" data-action="open-compare">${te ? 'లైట్ vs డార్క్ పోల్చండి' : 'Open Side-by-Side Light vs Dark'}</button>
        </div>`;

    case 19:
      if (isWide) {
        return `<div class="dual-pane">
          <div style="display:flex;flex-direction:column;gap:12px;">${renderScreenContent(5, lang, theme, 'phone')}</div>
          <div style="display:flex;flex-direction:column;gap:12px;border-left:1px solid var(--border-subtle);padding-left:14px;">${renderScreenContent(6, lang, theme, 'phone')}</div>
        </div>`;
      }
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">WindowSizeClass</span></div>
        <h2 class="h-display">${te ? 'ట్యాబ్లెట్ / ఫోల్డబుల్ లేఅవుట్' : 'Adaptive Dual-Pane Layout'}</h2>
        <p class="t-body">${te ? 'పెద్ద స్క్రీన్‌లపై Today మరియు MOMO AI పక్కపక్కనే కనిపిస్తాయి.' : 'Switch the top device bar to Foldable or Tablet to inspect the adaptive dual-pane workspace.'}</p>
        <button class="momo-btn gradient full" data-action="set-tablet">${te ? 'ట్యాబ్లెట్ లేఅవుట్ చూడు' : 'Preview Tablet Dual-Pane'}</button>`;

    case 20:
    default: {
      const statesMap = {
        loading: ['⏳ Loading Local Vault...', 'Decrypting SQLCipher handle (0ms simulation).'],
        empty: ['✨ Calm & Clear Today', 'No urgent reminders right now. Tap + to capture a thought or memory.'],
        success: ['✓ Synced & Confirmed', 'Record saved locally with optimistic v2 and queued op_id.'],
        error: ['⚠ Sync Timeout (Retry)', 'Could not reach sync peer. Your draft stays safely queued offline.'],
        offline: ['● Offline Mode Active', '100% functional locally. 2 operations queued idempotently for reconnect.'],
        denied: ['🔕 Notification Permission Denied', 'Reminders cannot alert in background. Open Android Settings to enable.'],
        disabled: ['🔒 Demo-Only Control', 'Live cloud LLM & attachment OCR are disabled in V0.2 mock mode.'],
        partial: ['⚠ Ambiguous Date (Partial Data)', '“Tomorrow evening” needs an explicit IST date & time before saving.'],
        confirm: ['✋ Confirmation Required', 'AI interpretations never overwrite confirmed records without your tap.']
      };
      const [sTitle, sMsg] = statesMap[state.sysState] || statesMap.offline;
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">Section 24 States</span></div>
        <h2 class="h-display" style="font-size:20px;">${te ? 'ఆఫ్‌లైన్ & ఎర్రర్ స్థితులు' : 'Mandatory Screen States'}</h2>
        <div class="btn-row">
          ${Object.keys(statesMap).map(k => `<button class="momo-btn ${state.sysState === k ? 'primary' : 'secondary'}" style="min-height:30px;padding:4px 8px;font-size:11px;" data-sys="${k}">${k}</button>`).join('')}
        </div>
        <div class="surface-panel">
          <div class="row-title">${esc(sTitle)}</div>
          <p class="t-body" style="margin-top:6px;">${esc(sMsg)}</p>
          ${state.sysState === 'error' ? `<button class="momo-btn primary" style="margin-top:10px;min-height:36px;" data-sys="success">Retry Sync</button>` : ''}
        </div>`;
    }
  }
}

function renderDeviceFrame(screenId, lang, theme, deviceKind) {
  const copy = MOMO_COPY[lang];
  const screenMeta = MOMO_SCREENS.find(s => s.id === screenId);
  const scaleClass = deviceKind === 'elderly' ? 'elderly-scale' : 'normal-scale';
  const themeClass = theme === 'dark' ? 'theme-dark' : 'theme-light';
  const devClass = `device-${deviceKind}`;
  const contentHtml = (deviceKind === 'tablet' || deviceKind === 'foldable') && screenId !== 19
    ? `<div class="dual-pane">
         <div style="display:flex;flex-direction:column;gap:12px;">${renderScreenContent(screenId, lang, theme, 'phone')}</div>
         <div style="display:flex;flex-direction:column;gap:12px;border-left:1px solid var(--border-subtle);padding-left:14px;">${renderScreenContent(screenId === 6 ? 8 : 6, lang, theme, 'phone')}</div>
       </div>`
    : renderScreenContent(screenId, lang, theme, deviceKind);

  const navTargets = [5, 9, 6, 14, 15];
  const navKeys = ['today', 'memory', 'ai', 'family', 'me'];
  const navIcons = ['◉', '◈', '', '⌂', '○'];

  return `
    <div class="device-frame ${devClass} ${themeClass} ${scaleClass}">
      <div class="device-statusbar">
        <span>09:41 IST</span>
        <span class="status-pill-mini"><span class="status-dot"></span>Offline Ready · V1.1</span>
      </div>
      <div class="device-content">${contentHtml}</div>
      <nav class="device-bottom-nav" aria-label="Five-destination app navigation">
        ${copy.nav.map((label, idx) => {
          const isAi = navKeys[idx] === 'ai';
          return `<button class="bnav-item ${isAi ? 'bnav-ai' : ''} ${screenMeta.nav === navKeys[idx] ? 'active' : ''}" data-goto="${navTargets[idx]}">
            ${isAi ? `<span class="bnav-ai-pill"><img src="${MOMO_ASSETS.symbolColor}" alt=""></span>` : `<span>${navIcons[idx]}</span>`}
            <span>${esc(label)}</span>
          </button>`;
        }).join('')}
      </nav>
    </div>`;
}

function renderDesignSystemView() {
  const A = MOMO_ASSETS;
  return `
    <div class="ds-container">
      <div class="ds-card">
        <h2>Brand Identity V2.0 — Approved Numeral-1 Lockups</h2>
        <div class="lockup-grid">
          <div class="lockup-box light"><img src="${A.logoLight}" alt="Light Horizontal Lockup"><small>Light surface · Horizontal_With_Tagline_Transparent.png</small></div>
          <div class="lockup-box dark"><img src="${A.logoDark}" alt="Dark Horizontal Lockup"><small>Dark surface (#100B35) · Horizontal_With_Tagline_Dark.png</small></div>
          <div class="lockup-box light"><img src="${A.symbolIndigoSvg}" alt="Monochrome Indigo SVG" style="height:60px;"><small>Small sizes (16–48px) · Symbol_Indigo_Traced.svg</small></div>
          <div class="lockup-box dark"><img src="${A.symbolWhiteSvg}" alt="Monochrome White SVG" style="height:60px;"><small>Dark monochrome · Symbol_White_Traced.svg</small></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>MOMO Life Design System V1 — Brand &amp; Semantic Colour Discipline</h2>
        <div class="swatch-grid">
          <div class="swatch"><div class="swatch-color" style="background:#1A0F5C;"></div><div class="swatch-info"><strong>Midnight Indigo</strong><br><code>#1A0F5C</code> · Primary anchor</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#6A00FF;"></div><div class="swatch-info"><strong>Intelligence Violet</strong><br><code>#6A00FF</code> · Primary AI identity</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#FF3D8F;"></div><div class="swatch-info"><strong>Humanity Pink</strong><br><code>#FF3D8F</code> · Selective Family/Care</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#FF8A00;"></div><div class="swatch-info"><strong>Energy Orange</strong><br><code>#FF8A00</code> · Selective Due/Action</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#100B35;"></div><div class="swatch-info"><strong>Dark Surface</strong><br><code>#100B35</code> · Night canvas</div></div>
          <div class="swatch"><div class="swatch-color" style="background:linear-gradient(135deg,#6A00FF,#FF3D8F,#FF8A00);"></div><div class="swatch-info"><strong>Signature Accent</strong><br><code>Emblem / MOMO AI Orb only</code></div></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>5-Destination Navigation &amp; SIL OFL 1.1 Bilingual Typography</h2>
        <p style="font-family:var(--font-display);font-size:21px;margin:0 0 8px;">Today · Memory · MOMO AI · Family (P1) · Me</p>
        <p style="color:var(--studio-muted);line-height:1.6;margin:0;">One Life. Live It Better. — ఒకే జీవితం. మరింత మెరుగ్గా జీవించండి. (Plus Jakarta Sans, Inter, Noto Sans Telugu — SIL OFL 1.1)</p>
      </div>
    </div>`;
}

function renderRail() {
  const list = document.getElementById('screenList');
  let lastGroup = '';
  list.innerHTML = MOMO_SCREENS.map(s => {
    const groupHdr = s.group !== lastGroup ? `<div class="rail-group-label">${esc(s.group)}</div>` : '';
    lastGroup = s.group;
    const title = state.lang === 'te' ? s.te : s.en;
    return `${groupHdr}<button class="screen-item ${s.id === state.screenId ? 'active' : ''}" data-screen="${s.id}">
      <span class="screen-num">${String(s.id).padStart(2, '0')}</span>
      <span>${esc(title)}</span>
    </button>`;
  }).join('');
  document.getElementById('railProgress').textContent = `${String(state.screenId).padStart(2, '0')} / 20`;
}

function renderStage() {
  const stage = document.getElementById('studioStage');
  const meta = MOMO_SCREENS.find(s => s.id === state.screenId);
  const title = state.lang === 'te' ? meta.te : meta.en;

  if (state.mode === 'design-system') {
    stage.innerHTML = renderDesignSystemView();
    return;
  }

  if (state.mode === 'gallery') {
    stage.innerHTML = `
      <div class="stage-header-bar"><div class="stage-meta"><h1>All 20 High-Fidelity Screen Concepts</h1><p>Click any screen to inspect interactively. Theme: ${state.theme.toUpperCase()} · Language: ${state.lang.toUpperCase()}</p></div></div>
      <div class="gallery-grid">
        ${MOMO_SCREENS.map(s => `
          <div class="gallery-card" data-open-screen="${s.id}">
            <div class="gallery-thumb ${state.theme === 'dark' ? 'theme-dark' : 'theme-light'}">
              <div class="gallery-thumb-inner">${renderDeviceFrame(s.id, state.lang, state.theme, 'phone')}</div>
            </div>
            <div class="gallery-card-foot">
              <strong>${String(s.id).padStart(2, '0')} · ${esc(state.lang === 'te' ? s.te : s.en)}</strong>
              <span>${esc(s.group)}</span>
            </div>
          </div>
        `).join('')}
      </div>`;
    return;
  }

  const headerBar = `
    <div class="stage-header-bar">
      <div class="stage-meta">
        <h1>${String(meta.id).padStart(2, '0')} · ${esc(title)}</h1>
        <p>${esc(meta.desc)}</p>
      </div>
      <div class="stage-nav-btns">
        <button id="prevScreenBtn">← Prev</button>
        <button id="nextScreenBtn">Next →</button>
      </div>
    </div>`;

  if (state.mode === 'compare') {
    stage.innerHTML = `${headerBar}
      <div class="compare-grid">
        <div class="compare-col"><div class="compare-label">Light Theme</div>${renderDeviceFrame(state.screenId, state.lang, 'light', 'phone')}</div>
        <div class="compare-col"><div class="compare-label">Dark Theme (#100B35)</div>${renderDeviceFrame(state.screenId, state.lang, 'dark', 'phone')}</div>
      </div>`;
    return;
  }

  stage.innerHTML = `${headerBar}<div class="device-stage-center">${renderDeviceFrame(state.screenId, state.lang, state.theme, state.device)}</div>`;
}

function syncTopControls() {
  document.querySelectorAll('.mode-btn').forEach(b => b.classList.toggle('active', b.dataset.mode === state.mode));
  document.querySelectorAll('[data-lang]').forEach(b => b.classList.toggle('active', b.dataset.lang === state.lang));
  document.querySelectorAll('[data-theme]').forEach(b => b.classList.toggle('active', b.dataset.theme === state.theme));
  document.querySelectorAll('[data-device]').forEach(b => b.classList.toggle('active', b.dataset.device === state.device));
}

function renderAll() {
  syncTopControls();
  renderRail();
  renderStage();
}

document.addEventListener('click', e => {
  const modeBtn = e.target.closest('[data-mode]');
  if (modeBtn) { state.mode = modeBtn.dataset.mode; renderAll(); return; }
  const langBtn = e.target.closest('[data-lang]');
  if (langBtn) { state.lang = langBtn.dataset.lang; renderAll(); return; }
  const setLangBtn = e.target.closest('[data-set-lang]');
  if (setLangBtn) { state.lang = setLangBtn.dataset.setLang; renderAll(); return; }
  const themeBtn = e.target.closest('[data-theme]');
  if (themeBtn) { state.theme = themeBtn.dataset.theme; renderAll(); return; }
  const devBtn = e.target.closest('[data-device]');
  if (devBtn) { state.device = devBtn.dataset.device; renderAll(); return; }
  const catBtn = e.target.closest('[data-cat]');
  if (catBtn) { state.memCategory = catBtn.dataset.cat; renderAll(); return; }
  const sysBtn = e.target.closest('[data-sys]');
  if (sysBtn) { state.sysState = sysBtn.dataset.sys; renderAll(); return; }
  const toneBtn = e.target.closest('[data-tone]');
  if (toneBtn) { state.aiTone = toneBtn.dataset.tone; renderAll(); return; }

  const screenBtn = e.target.closest('[data-screen]');
  if (screenBtn) {
    state.screenId = Number(screenBtn.dataset.screen);
    if (state.mode === 'gallery' || state.mode === 'design-system') state.mode = 'interactive';
    state.toast = '';
    renderAll();
    return;
  }

  const openCard = e.target.closest('[data-open-screen]');
  if (openCard) {
    state.screenId = Number(openCard.dataset.openScreen);
    state.mode = 'interactive';
    renderAll();
    return;
  }

  const gotoBtn = e.target.closest('[data-goto]');
  if (gotoBtn) { state.screenId = Number(gotoBtn.dataset.goto); state.toast = ''; renderAll(); return; }

  const sampleBtn = e.target.closest('[data-sample]');
  if (sampleBtn) {
    const s = MOMO_COPY[state.lang].samples[Number(sampleBtn.dataset.sample)];
    state.draft.source = s.text;
    state.draft.kind = s.kind;
    state.draft.titleEn = s.title;
    state.draft.titleTe = s.title;
    state.draft.due = s.due;
    state.draft.amount = s.amount || '';
    state.draft.ambiguous = s.ambiguous;
    renderAll();
    return;
  }

  if (e.target.id === 'prevScreenBtn') { state.screenId = state.screenId > 1 ? state.screenId - 1 : 20; renderAll(); return; }
  if (e.target.id === 'nextScreenBtn') { state.screenId = state.screenId < 20 ? state.screenId + 1 : 1; renderAll(); return; }

  const actionEl = e.target.closest('[data-action]');
  if (actionEl) {
    const act = actionEl.dataset.action;
    if (act === 'confirm-draft') {
      const inp = document.getElementById('protoCaptureInput');
      if (inp && inp.value.trim()) state.draft.source = inp.value.trim();
      state.records.unshift({
        id: 'r' + Date.now(),
        kind: state.draft.kind,
        en: state.draft.titleEn,
        te: state.draft.titleTe,
        due: state.draft.due || 'Confirmed',
        amount: state.draft.amount || null,
        status: 'active',
        hist: false
      });
      state.toast = state.lang === 'te' ? 'నిర్ధారించబడింది మరియు స్థానికంగా సేవ్ చేయబడింది.' : 'Confirmed & stored in local vault.';
    } else if (act === 'toggle-voice') {
      state.listening = !state.listening;
    } else if (act === 'toggle-consent') {
      state.consentChatAi = !state.consentChatAi;
    } else if (act === 'toggle-elderly') {
      state.device = state.device === 'elderly' ? 'phone' : 'elderly';
    } else if (act === 'replan') {
      state.replanned = true;
    } else if (act === 'set-tablet') {
      state.device = 'tablet';
    } else if (act === 'open-compare') {
      state.mode = 'compare';
    }
    renderAll();
  }
});

document.addEventListener('input', e => {
  if (e.target.id === 'protoSearchInput') {
    state.searchQuery = e.target.value;
    renderStage();
    const focused = document.getElementById('protoSearchInput');
    if (focused) {
      focused.focus();
      focused.setSelectionRange(focused.value.length, focused.value.length);
    }
  }
});

renderAll();
