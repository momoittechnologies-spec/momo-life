'use strict';

const params = new URLSearchParams(window.location.search);

const state = {
  mode: params.get('mode') || 'interactive',
  screenId: Number(params.get('screen')) || 5,
  lang: params.get('lang') || 'en',
  theme: params.get('theme') || 'light',
  device: params.get('device') || 'phone',
  chromeless: params.get('chromeless') === '1',
  pauseSplash: params.get('pauseSplash') === '1',
  onboarded: params.get('onboarded') === 'true',
  listening: false,
  consentChatAi: false,
  aiTone: 'Calm & Concise',
  replanned: false,
  searchQuery: '',
  memCategory: 'all',
  sysState: params.get('sys') || 'offline',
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
    { id: 'r2', kind: 'loan', en: 'Lent to Ramesh', te: 'రమేష్‌కు ఇచ్చిన అప్పు', due: 'Due date unset', amount: '₹2,000.00', status: 'active', hist: false },
    { id: 'r3', kind: 'task', en: 'Amma BP medicine refill', te: 'అమ్మ బిపి మందుల రీఫిల్', due: 'Today · 18:30 IST', amount: null, status: 'active', hist: false },
    { id: 'r4', kind: 'memory', en: 'House Wi-Fi router PIN: 4820', te: 'ఇంటి వై-ఫై రూటర్ పిన్: 4820', due: null, amount: null, status: 'completed', hist: true }
  ],
  toast: ''
};

let splashTimer = null;

function esc(str) {
  return String(str)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;');
}

function brandLockupHtml(theme, compact = false) {
  if (!compact && theme === 'light') {
    return `<img src="${MOMO_ASSETS.logoLightHeader}" alt="MOMO Life" class="app-lockup-light">`;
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
  const isWide = deviceKind === 'tablet' || deviceKind === 'foldable';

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
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:16px;padding-top:12px;">
          <div style="display:flex;flex-direction:column;gap:14px;">
            <div class="app-brand-row">${brandLockupHtml(theme, false)}</div>
            <h2 class="h-display ${te ? 't-telugu' : ''}" style="margin-top:8px;">${te ? 'MOMO Life కు స్వాగతం' : 'Welcome to MOMO Life'}</h2>
            <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీ జ్ఞాపకాలు, బాధ్యతలు మరియు కుటుంబ సమన్వయం కోసం ప్రశాంతమైన ప్రైవేట్ సహచరుడు.' : 'Your quiet, private personal and family companion—built for everyday clarity, never social noise.'}</p>
            <div class="surface-panel divider-list">
              <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'మీ నిర్ధారణతోనే సేవ్' : 'Always Under Your Control'}</div><div class="row-meta ${te ? 't-telugu' : ''}">${te ? 'సూచనలను మీరు పరిశీలించి నిర్ధారించిన తర్వాతే సేవ్ అవుతాయి.' : 'Suggestions remain drafts until you review and confirm.'}</div></div></div>
              <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'పూర్తి గోప్యత' : 'Private by Default'}</div><div class="row-meta ${te ? 't-telugu' : ''}">${te ? 'పబ్లిక్ ఫీడ్‌లు లేదా అనవసర షేరింగ్ ఉండవు.' : 'Your personal vault stays strictly yours, even offline.'}</div></div></div>
            </div>
          </div>
          <div style="display:flex;flex-direction:column;gap:8px;padding-bottom:8px;">
            <button class="momo-btn primary full" data-goto="3">${te ? 'ప్రారంభించండి' : 'Continue'}</button>
          </div>
        </div>`;

    case 3:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:16px;padding-top:8px;">
          <div style="display:flex;flex-direction:column;gap:14px;">
            <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'దశ 1 / 2' : 'Step 1 of 2'}</span></div>
            <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మీ ప్రాధాన్య భాష' : 'Choose Your Language'}</h2>
            <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీరు ఎప్పుడైనా తెలుగు మరియు ఇంగ్లీష్ మధ్య మారవచ్చు.' : 'Use MOMO Life naturally in English, Telugu, or both.'}</p>
            <div class="surface-panel divider-list">
              <div class="list-row">
                <div><div class="row-title">English (India)</div><div class="row-meta">IST time · ₹ INR currency</div></div>
                <button class="momo-btn ${lang === 'en' ? 'primary' : 'secondary'}" data-set-lang="en">${lang === 'en' ? 'Selected' : 'Select'}</button>
              </div>
              <div class="list-row">
                <div><div class="row-title t-telugu">తెలుగు (Telugu)</div><div class="row-meta t-telugu">సహజ తెలుగు లిపి &amp; వాయిస్</div></div>
                <button class="momo-btn ${lang === 'te' ? 'primary' : 'secondary'}" data-set-lang="te">${lang === 'te' ? 'ఎంచుకోబడింది' : 'ఎంచుకోండి'}</button>
              </div>
            </div>
          </div>
          <button class="momo-btn primary full" data-goto="4">${te ? 'తర్వాత' : 'Continue'}</button>
        </div>`;

    case 4:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;gap:14px;padding-top:8px;">
          <div style="display:flex;flex-direction:column;gap:12px;">
            <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'దశ 2 / 2' : 'Step 2 of 2'}</span></div>
            <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మీకు తగినట్లుగా మార్చుకోండి' : 'Make It Yours'}</h2>
            <div class="surface-panel" style="display:flex;flex-direction:column;gap:10px;">
              <label class="row-meta" style="margin:0;">${te ? 'మిమ్మల్ని ఏమని పిలవాలి?' : 'PREFERRED NAME'}</label>
              <input class="momo-input" value="${te ? 'మోహన్' : 'Mohan'}" readonly>
              <label class="row-meta" style="margin:4px 0 0;">${te ? 'ముఖ్యమైనవి' : 'WHAT MATTERS MOST'}</label>
              <div class="btn-row">
                <span class="space-chip">${te ? 'బీమా &amp; రీచార్జ్' : 'Renewals'}</span>
                <span class="space-chip">${te ? 'అప్పుల జ్ఞాపకాలు' : 'Loans (₹)'}</span>
                <span class="space-chip">${te ? 'కుటుంబ పనులు' : 'Family Tasks'}</span>
              </div>
              <label class="row-meta" style="margin:4px 0 0;">${te ? 'సహచర శైలి' : 'COMPANION STYLE'}</label>
              <div class="btn-row">
                <button class="momo-btn ${state.aiTone === 'Calm & Concise' ? 'primary' : 'secondary'}" data-tone="Calm & Concise">${te ? 'సంక్షిప్తం' : 'Calm & Concise'}</button>
                <button class="momo-btn ${state.aiTone === 'Warm & Detailed' ? 'primary' : 'secondary'}" data-tone="Warm & Detailed">${te ? 'వివరంగా' : 'Warm & Detailed'}</button>
              </div>
            </div>
            <div class="banner-note ok"><span>●</span><span>${te ? 'మీ అనుమతి లేకుండా ఎలాంటి యాక్సెస్ కోరబడదు.' : 'You stay in complete control of reminders and privacy.'}</span></div>
          </div>
          <button class="momo-btn gradient full" data-action="finish-onboarding">${te ? 'ప్రారంభించండి' : 'Start Using MOMO Life'}</button>
        </div>`;

    case 5:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, false)}<span class="space-chip">${te ? 'వ్యక్తిగతం' : 'Private'}</span></div>
        <div>
          <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'శుభోదయం, మోహన్' : 'Good morning, Mohan'}</h2>
          <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'బుధవారం, 9 డిసెంబర్ · ప్రశాంతమైన దినచర్య' : 'Wednesday, 9 Dec · Calm brief for your day'}</p>
        </div>
        <div class="ai-focus-panel">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:6px;">
            <span class="space-chip ai">${te ? 'ఉదయపు సారాంశం' : 'Morning Brief'}</span>
          </div>
          <div class="row-title ${te ? 't-telugu' : ''}">
            ${te ? 'ఈ సాయంత్రం 6:30 కి అమ్మ బిపి మందుల రీఫిల్ ఉంది. రమేష్ ₹2,000 అప్పుకు తేదీ సెట్ చేయవచ్చు.' : 'Amma BP medicine refill is due at 6:30 PM. You can also set a check-in date for Ramesh’s ₹2,000 loan.'}
          </div>
          <div class="btn-row" style="margin-top:12px;">
            <button class="momo-btn primary" data-goto="8">${te ? '+ నమోదు చేయి' : '+ Quick Capture'}</button>
            <button class="momo-btn secondary" data-goto="6">${te ? 'MOMO AI' : 'Ask MOMO AI'}</button>
          </div>
        </div>
        <div class="surface-panel">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;">
            <h3 class="h-section">${te ? 'నేటి బాధ్యతలు' : 'Today & Upcoming'}</h3>
            <button class="momo-btn ghost" style="padding:8px 12px;font-size:12.5px;" data-goto="13">${te ? 'యాక్షన్ సెంటర్' : 'Action Centre'}</button>
          </div>
          <div class="divider-list">
            ${state.records.filter(r => !r.hist).slice(0, 3).map(r => `
              <div class="list-row" style="cursor:pointer;" data-goto="${r.kind === 'renewal' || r.kind === 'task' ? 11 : 10}">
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
            <div><div class="row-title">MOMO AI</div><div class="row-meta" style="margin:0;">${te ? 'వ్యక్తిగత సహచరుడు' : 'Personal Companion'}</div></div>
          </div>
          <span class="space-chip ai">${te ? 'ప్రైవేట్' : 'Private'}</span>
        </div>
        <div class="chat-stack">
          <div class="chat-bubble outgoing ${te ? 't-telugu' : ''}">${te ? 'నా బైక్ బీమా మరియు అప్పుల వివరాలు చూపించు' : 'Check my bike insurance and lent money records'}</div>
          <div class="chat-bubble incoming ${te ? 't-telugu' : ''}">
            <div class="chat-sender">${te ? 'మీ నిర్ధారిత రికార్డుల ఆధారంగా (2)' : 'From your confirmed records (2)'}</div>
            ${te ? '1) బైక్ బీమా రెన్యూవల్: 10 Jan, 10:00 AM. 2) రమేష్ ₹2,000 అప్పు (తేదీ లేదు).' : '1) Bike insurance renewal: 10 Jan at 10:00 AM. 2) Lent ₹2,000 to Ramesh (no due date set).'}
          </div>
        </div>
        <div class="surface-subtle" style="margin-top:auto;">
          <div class="btn-row">
            <button class="momo-btn secondary" style="flex:1;" data-goto="8">${te ? 'డ్రాఫ్ట్ సవరించు' : 'Review Draft'}</button>
            <button class="momo-btn secondary" data-goto="7">${te ? '🎙 వాయిస్' : '🎙 Voice'}</button>
            <button class="momo-btn ghost" data-goto="20" title="Preview">${te ? '📎 జతచేయి' : '📎 Attach'}</button>
          </div>
        </div>`;

    case 7:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'వాయిస్ ప్రివ్యూ' : 'Voice Preview'}</span></div>
        <div class="voice-orb-wrap">
          <button class="voice-orb ${state.listening ? 'listening' : ''}" data-action="toggle-voice" aria-label="Voice capture preview">
            <img src="${A.symbolColor}" alt="MOMO Life Voice Symbol">
          </button>
          <div class="row-title ${te ? 't-telugu' : ''}">${state.listening ? (te ? 'వింటోంది...' : 'Listening (Telugu / English)...') : (te ? 'మాట్లాడటానికి ట్యాప్ చేయండి' : 'Tap to speak in Telugu or English')}</div>
          <div class="surface-panel" style="width:100%;">
            <div class="row-meta" style="margin:0;">${te ? 'నమూనా మాట' : 'TRANSCRIPT PREVIEW'}</div>
            <div class="row-title t-telugu" style="margin-top:4px;">“స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను”</div>
          </div>
          <button class="momo-btn primary full" data-goto="8">${te ? 'డ్రాఫ్ట్‌గా సిద్ధం చేయి' : 'Review as Draft'}</button>
        </div>`;

    case 8:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'నిర్ధారణ అవసరం' : 'Draft Review'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'నమోదు &amp; నిర్ధారణ' : 'Capture &amp; Confirm'}</h2>
        <textarea class="momo-textarea ${te ? 't-telugu' : ''}" rows="2" id="protoCaptureInput">${esc(state.draft.source)}</textarea>
        <div class="btn-row">
          ${copy.samples.map((s, idx) => `<button class="momo-btn secondary" style="padding:8px 12px;font-size:12px;" data-sample="${idx}">${esc(s.label)}</button>`).join('')}
        </div>
        ${state.draft.ambiguous ? `<div class="banner-note warn"><span>⚠</span><span>${te ? 'అస్పష్ట తేదీ: ఖచ్చితమైన తేదీని నిర్ధారించండి.' : 'Ambiguous date: confirm exact date and time before saving.'}</span></div>` : ''}
        <div class="ai-focus-panel divider-list">
          <div class="list-row"><div><div class="row-meta">${te ? 'రకం &amp; శీర్షిక' : 'PROPOSED RECORD'}</div><div class="row-title ${te ? 't-telugu' : ''}">${esc(state.draft.kind.toUpperCase())} · ${esc(te ? state.draft.titleTe : state.draft.titleEn)}</div></div></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'తేదీ / మొత్తం' : 'DUE TIME / AMOUNT'}</div><div class="row-title">${esc(state.draft.due || 'None')}${state.draft.amount ? ' · ' + esc(state.draft.amount) : ''}</div></div></div>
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
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'వ్యక్తిగతం' : 'Private'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మెమరీ' : 'Memory'}</h2>
        <input class="momo-input" id="protoSearchInput" placeholder="${te ? 'వెతకండి (బీమా, అప్పు, Wi-Fi)...' : 'Search notes, loans, renewals...'}" value="${esc(state.searchQuery)}">
        <div class="btn-row">
          ${['all', 'renewal', 'loan', 'task', 'memory'].map(c => `<button class="momo-btn ${state.memCategory === c ? 'primary' : 'secondary'}" style="padding:8px 12px;font-size:12px;" data-cat="${c}">${c[0].toUpperCase() + c.slice(1)}</button>`).join('')}
        </div>
        <div class="surface-panel divider-list">
          ${filtered.map(r => `
            <div class="list-row" style="cursor:pointer;" data-goto="${r.kind === 'renewal' || r.kind === 'task' ? 11 : 10}">
              <div>
                <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                <div class="row-meta">${r.hist ? (te ? 'చారిత్రకం' : 'Historical') : (te ? 'నిర్ధారితం' : 'Confirmed')} · ${te ? 'ప్రైవేట్' : 'Only You'}</div>
              </div>
              <span class="space-chip">${esc(r.kind)}</span>
            </div>
          `).join('') || `<div class="row-meta">${te ? 'రికార్డులు లేవు.' : 'No matching memories.'}</div>`}
        </div>`;
    }

    case 10:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'ప్రైవేట్' : 'Only You'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మెమరీ వివరాలు' : 'Memory Detail'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-meta">${te ? 'నిర్ధారిత అంశం' : 'CONFIRMED RECORD'}</div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'రమేష్‌కు ₹2,000 అప్పు' : 'Lent to Ramesh'}</div></div><span class="space-chip">Loan</span></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'మొత్తం' : 'AMOUNT'}</div><div class="row-title">₹2,000.00</div></div></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'మూల వాక్యం' : 'SOURCE NOTE'}</div><div class="row-title t-telugu">“స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను”</div></div></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'గోప్యత' : 'VISIBILITY'}</div><div class="row-title">${te ? 'మీకు మాత్రమే' : 'Private · Never shared automatically'}</div></div></div>
        </div>
        <div class="btn-row"><button class="momo-btn secondary" style="flex:1;" data-goto="9">${te ? 'సవరించు' : 'Edit'}</button><button class="momo-btn ghost" style="color:var(--status-danger);" data-goto="16">${te ? 'తొలగించు' : 'Delete'}</button></div>`;

    case 11:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? 'రిమైండర్' : 'Reminder'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'రిమైండర్ వివరాలు' : 'Reminder Detail'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-meta">${te ? 'రెన్యూవల్' : 'RENEWAL'}</div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'బైక్ బీమా రెన్యూవల్' : 'Bike insurance renewal'}</div></div></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'సమయం' : 'SCHEDULED TIME'}</div><div class="row-title">10 Jan 2027 · 10:00 AM IST</div><div class="row-meta">${te ? 'మీ స్థానిక సమయ మండలి ప్రకారం' : 'Adjusted to India Standard Time'}</div></div></div>
        </div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-goto="5">${te ? 'పూర్తయింది' : 'Complete'}</button>
          <button class="momo-btn secondary" data-goto="12">${te ? 'స్నూజ్ / మార్చు' : 'Snooze / Replan'}</button>
        </div>`;

    case 12:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? 'నిశ్శబ్ద వేళలు గౌరవింపబడ్డాయి' : 'Quiet Hours Respected'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'వాయిదా రీప్లానింగ్' : 'Adaptive Replanning'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీ అనుమతి లేకుండా ఏ సమయమూ మారదు.' : 'Missed reminders are never shifted silently without your confirmation.'}</p>
        <div class="ai-focus-panel">
          <div class="row-meta" style="margin:0;">${te ? 'తప్పిపోయిన సమయం · 9:00 AM' : 'MISSED · 9:00 AM · AMMA BP MEDICINE'}</div>
          <div class="banner-note ${state.replanned ? 'ok' : 'warn'}" style="margin-top:10px;">
            <span>${state.replanned ? '✓' : '◷'}</span>
            <span>${state.replanned ? (te ? 'ఈ రోజు 7:00 PM కు నిర్ధారించబడింది.' : 'Rescheduled to Today, 7:00 PM.') : (te ? 'సూచన: ఈ రోజు సాయంత్రం 7:00 PM' : 'Suggested calm slot: Today at 7:00 PM')}</span>
          </div>
          <div class="btn-row" style="margin-top:12px;">
            <button class="momo-btn primary" style="flex:1;" data-action="replan">${te ? '7:00 PM కు నిర్ధారించు' : 'Confirm 7:00 PM'}</button>
            <button class="momo-btn secondary" data-goto="13">${te ? 'యాక్షన్ సెంటర్' : 'Action Centre'}</button>
          </div>
        </div>`;

    case 13:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'ప్రాధాన్య క్రమం' : 'Prioritised'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'యాక్షన్ సెంటర్' : 'Action Centre'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? '1. నిర్ధారణ అవసరం' : '1. Draft Waiting for Review'}</div><div class="row-meta">${te ? 'అమ్మ మొబైల్ రీచార్జ్ తేదీని నిర్ధారించండి' : 'Amma mobile recharge needs exact date'}</div></div><button class="momo-btn secondary" data-goto="8">Review</button></div>
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? '2. ఈ రోజు సాయంత్రం 6:30' : '2. Due Today at 6:30 PM'}</div><div class="row-meta">${te ? 'అమ్మ బిపి మందుల రీఫిల్' : 'Amma BP medicine refill'}</div></div><button class="momo-btn primary" data-goto="11">Open</button></div>
        </div>`;

    case 14:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip family">${te ? 'భవిష్యత్ ప్రివ్యూ' : 'Upcoming Preview'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'కుటుంబ స్పేస్' : 'Private Family Space'}</h2>
        <div class="banner-note warn"><span>ℹ</span><span>${te ? 'ఇది భవిష్యత్ కుటుంబ స్పేస్ ప్రివ్యూ మాత్రమే. బయటి ఫీడ్‌లు ఉండవు.' : 'Concept preview: isolated to your household only—no public feeds or external circles.'}</span></div>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'ఉచిత ప్రైవేట్ కుటుంబ చాట్' : 'Free Private Family Chat'}</div><div class="row-meta t-telugu">Amma: “సాయంత్రం పాలు తీసుకురా నాన్న”</div></div><span class="space-chip family">Free</span></div>
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'సమ్మతితో AI సూచనలు' : 'Consent-Based Chat Suggestions'}</div><div class="row-meta">${state.consentChatAi ? 'Participant opt-in ON' : 'OFF by default · opt-in only'}</div></div><button class="toggle-switch ${state.consentChatAi ? 'on' : ''}" data-action="toggle-consent" aria-label="Toggle family chat consent"></button></div>
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'కిరాణా, క్యాలెండర్ &amp; ఫోటోలు' : 'Shared Groceries, Photos &amp; Goals'}</div><div class="row-meta">Sona Masoori Rice (25 kg) · Household only</div></div></div>
        </div>`;

    case 15:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'నేను' : 'Me'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'వ్యక్తిగత ప్రొఫైల్' : 'Personal Profile'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-meta">${te ? 'పేరు &amp; ప్రాంతం' : 'PROFILE'}</div><div class="row-title">Mohan · India (IST)</div></div></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'సహచర శైలి' : 'AI PERSONALITY'}</div><div class="row-title">${esc(state.aiTone)}</div></div></div>
          <div class="list-row"><div><div class="row-meta">${te ? 'జ్ఞాపకాలు' : 'SAVED MEMORY'}</div><div class="row-title">${state.records.length} Confirmed Records</div></div></div>
        </div>
        <div class="btn-row"><button class="momo-btn secondary" style="flex:1;" data-goto="16">${te ? 'గోప్యత' : 'Privacy'}</button><button class="momo-btn secondary" style="flex:1;" data-goto="17">${te ? 'సెట్టింగ్స్' : 'Settings'}</button></div>`;

    case 16:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'పూర్తి నియంత్రణ' : 'Your Control'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'గోప్యతా నియంత్రణలు' : 'Privacy Controls'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">${te ? 'పరికరంలోనే భద్రత' : 'On-Device Protection'}</div><div class="row-meta">${te ? 'మీ డేటా మీ నియంత్రణలోనే ఉంటుంది' : 'Encrypted local storage with hardware key protection'}</div></div><span class="space-chip">Protected</span></div>
          <div class="list-row"><div><div class="row-title">${te ? 'డేటా ఎక్స్‌పోర్ట్' : 'Export Your Data'}</div><div class="row-meta">${te ? 'ఎప్పుడైనా డౌన్‌లోడ్ చేసుకోండి' : 'Download a readable &amp; JSON copy'}</div></div><button class="momo-btn secondary">Export</button></div>
          <div class="list-row"><div><div class="row-title" style="color:var(--status-danger);">${te ? 'శాశ్వత తొలగింపు' : 'Delete Permanently'}</div><div class="row-meta">${te ? 'ఎంచుకున్న రికార్డులను శాశ్వతంగా తొలగించండి' : 'Remove records completely from this device'}</div></div><button class="momo-btn ghost" style="color:var(--status-danger);">Delete</button></div>
        </div>`;

    case 17:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'సెట్టింగ్స్' : 'Settings'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'సెట్టింగ్స్ &amp; సౌలభ్యం' : 'Settings &amp; Comfort'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">${te ? 'పెద్దవారి సౌలభ్య మోడ్' : 'Elderly Comfort Mode'}</div><div class="row-meta">${te ? 'పెద్ద అక్షరాలు &amp; సులభ బటన్లు' : 'Larger text &amp; 54dp touch targets'}</div></div><button class="toggle-switch ${state.device === 'elderly' ? 'on' : ''}" data-action="toggle-elderly" aria-label="Toggle elderly mode"></button></div>
          <div class="list-row"><div><div class="row-title">${te ? 'థీమ్' : 'Appearance'}</div><div class="row-meta">${theme === 'dark' ? 'Dark' : 'Light'}</div></div><button class="momo-btn secondary" data-goto="18">Dark Preview</button></div>
          <div class="list-row"><div><div class="row-title">${te ? 'భాష &amp; రికవరీ' : 'Language &amp; Recovery'}</div><div class="row-meta">English / తెలుగు</div></div><button class="momo-btn secondary" data-goto="3">Change</button></div>
        </div>`;

    case 18:
      return `
        <div class="app-brand-row">${brandLockupHtml('dark', false)}<span class="space-chip">${te ? 'డార్క్ మోడ్' : 'Night Theme'}</span></div>
        <div class="surface-panel" style="background:#100B35;border-color:#2A2262;color:#F7F6FF;">
          <h2 class="h-display" style="color:#FFFFFF;margin-top:4px;">${te ? 'రాత్రి వేళలో ప్రశాంత అనుభవం' : 'Calm Evening Clarity'}</h2>
          <p class="t-body" style="color:#C5C0EA;margin-top:8px;">${te ? 'తక్కువ కంటి అలసటతో స్పష్టమైన తెలుగు &amp; ఆంగ్ల పఠనం.' : 'Deep Midnight Indigo surfaces crafted for comfortable night reading and accessible contrast.'}</p>
          <button class="momo-btn gradient full" style="margin-top:14px;" data-goto="5">${te ? 'ఈ రోజు స్క్రీన్‌కు వెళ్ళండి' : 'View Today in Dark Mode'}</button>
        </div>`;

    case 19:
      if (isWide) {
        return `<div class="dual-pane">
          <div style="display:flex;flex-direction:column;gap:12px;">${renderScreenContent(5, lang, theme, 'phone')}</div>
          <div style="display:flex;flex-direction:column;gap:12px;border-left:1px solid var(--border-subtle);padding-left:14px;">${renderScreenContent(6, lang, theme, 'phone')}</div>
        </div>`;
      }
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'పెద్ద స్క్రీన్' : 'Adaptive'}</span></div>
        <h2 class="h-display">${te ? 'ట్యాబ్లెట్ / ఫోల్డబుల్ లేఅవుట్' : 'Tablet &amp; Foldable Workspace'}</h2>
        <p class="t-body">${te ? 'పెద్ద స్క్రీన్‌లపై Today మరియు MOMO AI పక్కపక్కనే కనిపిస్తాయి.' : 'Automatically adapts into a calm dual-pane workspace on tablets and unfolded devices.'}</p>
        <button class="momo-btn gradient full" data-action="set-tablet">${te ? 'ట్యాబ్లెట్ లేఅవుట్ చూడు' : 'Preview Tablet Layout'}</button>`;

    case 20:
    default: {
      const statesMap = {
        loading: ['⏳ Opening Your Vault...', 'Preparing your encrypted personal records.'],
        empty: ['✨ All Clear for Today', 'Nothing urgent right now. Capture a thought whenever you like.'],
        success: ['✓ Saved Safely', 'Your reminder is confirmed and stored on this device.'],
        error: ['⚠ Could Not Sync Just Now', 'No worries—your entry is saved locally and ready to retry.'],
        offline: ['● Working Offline', 'You can capture, search, and complete tasks without internet.'],
        denied: ['🔕 Notifications Are Off', 'Enable notifications in Settings so reminders arrive on time.'],
        disabled: ['ℹ Preview Feature', 'Voice and attachment capture are previewed here and coming soon.'],
        partial: ['⚠ Exact Date Needed', '“Tomorrow evening” needs a confirmed date and time before saving.'],
        confirm: ['✋ Waiting for Your Confirm', 'Review the proposed fields above before saving to memory.']
      };
      const [sTitle, sMsg] = statesMap[state.sysState] || statesMap.offline;
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'స్థితి' : 'App States'}</span></div>
        <h2 class="h-display" style="font-size:20px;">${te ? 'ఆఫ్‌లైన్ &amp; ఎర్రర్ స్థితులు' : 'Offline &amp; Helpful States'}</h2>
        <div class="btn-row">
          ${Object.keys(statesMap).map(k => `<button class="momo-btn ${state.sysState === k ? 'primary' : 'secondary'}" style="padding:8px 11px;font-size:12px;" data-sys="${k}">${k[0].toUpperCase() + k.slice(1)}</button>`).join('')}
        </div>
        <div class="surface-panel">
          <div class="row-title">${esc(sTitle)}</div>
          <p class="t-body" style="margin-top:6px;">${esc(sMsg)}</p>
          ${state.sysState === 'error' ? `<button class="momo-btn primary" style="margin-top:12px;" data-sys="success">Retry</button>` : ''}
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
  const isSplash = screenId === 1;
  const showBottomNav = ![1, 2, 3, 4].includes(screenId);

  const contentHtml = (deviceKind === 'tablet' || deviceKind === 'foldable') && screenId !== 19
    ? `<div class="dual-pane">
         <div style="display:flex;flex-direction:column;gap:12px;">${renderScreenContent(screenId, lang, theme, 'phone')}</div>
         <div style="display:flex;flex-direction:column;gap:12px;border-left:1px solid var(--border-subtle);padding-left:14px;">${renderScreenContent(screenId === 6 ? 8 : 6, lang, theme, 'phone')}</div>
       </div>`
    : renderScreenContent(screenId, lang, theme, deviceKind);

  const navTargets = [5, 9, 6, 14, 15];
  const navKeys = ['today', 'memory', 'ai', 'family', 'me'];
  const navIcons = ['◉', '◈', '', '⌂', '○'];

  const statusbarBg = isSplash ? (theme === 'dark' ? '#100B35' : '#FFFFFF') : '';

  return `
    <div class="device-frame ${devClass} ${themeClass} ${scaleClass}">
      <div class="device-statusbar" style="${statusbarBg ? `background:${statusbarBg};` : ''}">
        <span>9:41</span>
        <span class="status-pill-mini">5G · 88%</span>
      </div>
      <div class="device-content" style="${isSplash ? 'padding:0;' : ''}">${contentHtml}</div>
      ${showBottomNav ? `
        <nav class="device-bottom-nav" aria-label="Primary navigation">
          ${copy.nav.map((label, idx) => {
            const isAi = navKeys[idx] === 'ai';
            return `<button class="bnav-item ${isAi ? 'bnav-ai' : ''} ${screenMeta.nav === navKeys[idx] ? 'active' : ''}" data-goto="${navTargets[idx]}">
              ${isAi ? `<span class="bnav-ai-pill"><img src="${MOMO_ASSETS.symbolColor}" alt=""></span>` : `<span>${navIcons[idx]}</span>`}
              <span>${esc(label)}</span>
            </button>`;
          }).join('')}
        </nav>` : ''}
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
        <h2>MOMO Life Design System V1 — Brand &amp; WCAG AA/AAA Colour Tokens</h2>
        <div class="swatch-grid">
          <div class="swatch"><div class="swatch-color" style="background:#1A0F5C;"></div><div class="swatch-info"><strong>Midnight Indigo</strong><br><code>#1A0F5C</code> · Primary anchor</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#6A00FF;"></div><div class="swatch-info"><strong>Intelligence Violet</strong><br><code>#6A00FF</code> · Primary AI identity</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#FF3D8F;"></div><div class="swatch-info"><strong>Humanity Pink</strong><br><code>#FF3D8F</code> · Selective Family/Care</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#FF8A00;"></div><div class="swatch-info"><strong>Energy Orange</strong><br><code>#FF8A00</code> · Selective Due/Action</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#964600;"></div><div class="swatch-info"><strong>Due Text Safe (Light)</strong><br><code>#964600</code> · &gt;5.5:1 WCAG AA</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#100B35;"></div><div class="swatch-info"><strong>Dark Surface</strong><br><code>#100B35</code> · Night canvas</div></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>5-Destination Navigation &amp; SIL OFL 1.1 Bilingual Typography</h2>
        <p style="font-family:var(--font-display);font-size:21px;margin:0 0 8px;">Today · Memory · MOMO AI · Family (Preview) · Me</p>
        <p style="color:var(--studio-muted);line-height:1.6;margin:0;">One Life. Live It Better. — ఒకే జీవితం. మరింత మెరుగ్గా జీవించండి. (Plus Jakarta Sans, Inter, Noto Sans Telugu — SIL OFL 1.1)</p>
      </div>
    </div>`;
}

function scheduleSplashIfNeeded() {
  if (splashTimer) {
    clearTimeout(splashTimer);
    splashTimer = null;
  }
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

document.addEventListener('click', e => {
  if (e.target.id === 'replaySplashBtn') {
    state.mode = 'interactive';
    state.pauseSplash = false;
    state.screenId = 1;
    renderAll();
    return;
  }
  const onbBtn = e.target.closest('[data-onboarded]');
  if (onbBtn) { state.onboarded = onbBtn.dataset.onboarded === 'true'; renderAll(); return; }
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
    state.pauseSplash = false;
    state.toast = '';
    renderAll();
    return;
  }

  const openCard = e.target.closest('[data-open-screen]');
  if (openCard) {
    state.screenId = Number(openCard.dataset.openScreen);
    state.mode = 'interactive';
    state.pauseSplash = false;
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
    if (act === 'finish-onboarding') {
      state.onboarded = true;
      state.screenId = 5;
    } else if (act === 'confirm-draft') {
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
      state.toast = state.lang === 'te' ? 'నిర్ధారించబడింది మరియు స్థానికంగా సేవ్ చేయబడింది.' : 'Confirmed & stored on this device.';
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
