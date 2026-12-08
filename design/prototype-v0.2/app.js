'use strict';

const state = {
  mode: 'interactive', // 'interactive' | 'compare' | 'gallery' | 'design-system'
  screenId: 4,         // Start on Today Companion Home so founder immediately sees live UI
  lang: 'en',          // 'en' | 'te'
  theme: 'light',      // 'light' | 'dark'
  device: 'phone',     // 'phone' | 'elderly' | 'foldable' | 'tablet'
  listening: false,
  consentChatAi: false,
  activeSpace: 'personal', // 'personal' | 'family'
  replanned: false,
  searchQuery: '',
  draft: {
    source: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30',
    kind: 'renewal',
    titleEn: 'Renew bike insurance',
    titleTe: 'బైక్ బీమా రెన్యూవల్',
    due: '2027-01-10 10:00 IST',
    amount: '',
    ambiguous: false,
    status: 'pending'
  },
  records: [
    { id: 'r1', kind: 'renewal', en: 'Bike insurance renewal', te: 'బైక్ బీమా రెన్యూవల్', due: '10 Jan · 10:00 IST', amount: '₹1,450.00', status: 'active' },
    { id: 'r2', kind: 'loan', en: 'Lent to Ramesh (synthetic)', te: 'రమేష్‌కు ఇచ్చిన అప్పు', due: 'Due date unset', amount: '₹2,000.00', status: 'active' },
    { id: 'r3', kind: 'task', en: 'Amma BP medicine refill', te: 'అమ్మ బిపి మందుల రీఫిల్', due: 'Today · 18:30 IST', amount: null, status: 'active' },
    { id: 'r4', kind: 'memory', en: 'House Wi-Fi router PIN: 4820 (sample)', te: 'ఇంటి వై-ఫై రూటర్ పిన్: 4820 (నమూనా)', due: null, amount: null, status: 'active' }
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
  if (compact) {
    return `<div class="app-lockup-dark-wrap">
      <img src="${MOMO_ASSETS.symbolColor}" alt="MOMO Life" class="app-lockup-symbol">
      <div class="app-wordmark">MOMO <span>Life</span></div>
    </div>`;
  }
  if (theme === 'light') {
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
  const isWide = deviceKind === 'tablet' || deviceKind === 'foldable' || screenId === 20;

  switch (screenId) {
    case 1:
      return `
        <div style="display:flex;flex-direction:column;justify-content:space-between;min-height:100%;padding:24px 6px 8px;text-align:center;">
          <div style="display:flex;justify-content:center;">
            <span class="space-chip">${te ? 'ప్రైవేట్ · ఆఫ్‌లైన్ ఫస్ట్' : 'Private · Offline-First'}</span>
          </div>
          <div style="display:flex;flex-direction:column;align-items:center;gap:14px;">
            <img src="${theme === 'light' ? A.stackedLight : A.stackedDark}" alt="MOMO Life" style="width:210px;border-radius:18px;">
            <p class="t-body ${te ? 't-telugu' : ''}" style="max-width:290px;">
              ${te ? 'మీ వ్యక్తిగత మరియు కుటుంబ జీవితానికి ప్రైవేట్ AI సహచరుడు. సోషల్ ఫీడ్‌లు లేవు. మీ సమ్మతితోనే సేవ్ అవుతుంది.'
                   : 'Your private personal & family life companion. No social feeds, no followers, no silent AI writes.'}
            </p>
          </div>
          <div style="display:flex;flex-direction:column;gap:10px;">
            <button class="momo-btn gradient full" data-goto="2">${te ? 'ప్రారంభించండి · భాష ఎంచుకోండి' : 'Begin · Choose Language & Comfort'}</button>
            <button class="momo-btn secondary full" data-goto="4">${te ? 'హోమ్‌కు వెళ్ళండి' : 'Skip to Today Companion'}</button>
          </div>
        </div>`;

    case 2:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'దశ 1 / 2' : 'Step 1 of 2'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మీ భాష & సౌలభ్యం' : 'Language & Comfort'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'తెలుగు మరియు ఆంగ్లంలో సహజంగా మాట్లాడండి లేదా టైప్ చేయండి.' : 'Capture naturally in Telugu, English, or mixed everyday phrasing.'}</p>
        <div class="surface-panel divider-list">
          <div class="list-row">
            <div><div class="row-title">English (India)</div><div class="row-meta">IST timezone · ₹ INR paise precision</div></div>
            <button class="momo-btn ${lang === 'en' ? 'primary' : 'secondary'}" data-set-lang="en">${lang === 'en' ? 'Selected' : 'Use'}</button>
          </div>
          <div class="list-row">
            <div><div class="row-title t-telugu">తెలుగు (Telugu)</div><div class="row-meta t-telugu">తెలుగు వాయిస్ & టెక్స్ట్ ప్రాసెసింగ్</div></div>
            <button class="momo-btn ${lang === 'te' ? 'primary' : 'secondary'}" data-set-lang="te">${lang === 'te' ? 'ఎంచుకోబడింది' : 'ఎంచుకోండి'}</button>
          </div>
        </div>
        <div class="surface-panel">
          <div class="toggle-row">
            <div>
              <div class="row-title ${te ? 't-telugu' : ''}">${te ? 'పెద్దవారి సౌలభ్య మోడ్ (Elderly Comfort)' : 'Elderly Comfort Mode'}</div>
              <div class="row-meta ${te ? 't-telugu' : ''}">${te ? 'పెద్ద అక్షరాలు (1.24x), 56dp బటన్లు & వాయిస్ సహాయం' : '1.24x type scale, 56dp touch targets & spoken briefs'}</div>
            </div>
            <button class="toggle-switch ${state.device === 'elderly' ? 'on' : ''}" data-action="toggle-elderly" aria-label="Elderly Comfort Mode"></button>
          </div>
        </div>
        <button class="momo-btn primary full" data-goto="3">${te ? 'పాస్‌కీ సెటప్‌కు వెళ్ళండి' : 'Continue to Passkey Vault'}</button>`;

    case 3:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'SQLCipher ఎన్క్రిప్షన్' : 'SQLCipher Keystore'}</span></div>
        <div class="surface-panel" style="text-align:center;padding:24px 18px;">
          <img src="${A.symbolColor}" alt="MOMO Life Symbol" style="width:68px;height:68px;margin-bottom:10px;">
          <h2 class="h-display ${te ? 't-telugu' : ''}" style="font-size:21px;">${te ? 'వ్యక్తిగత వాల్ట్ లాక్ చేయబడింది' : 'Personal Vault Locked'}</h2>
          <p class="t-body ${te ? 't-telugu' : ''}" style="margin-top:6px;">
            ${te ? 'మీ డైరీ, అప్పులు మరియు రిమైండర్లు ఈ ఫోన్‌లోనే Android Keystore ద్వారా ఎన్క్రిప్ట్ చేయబడ్డాయి.'
                 : 'Your diary, loans, and reminders are encrypted locally via Android Keystore + SQLCipher.'}
          </p>
          <div class="banner-note ok" style="margin:14px 0;text-align:left;">
            <span>●</span>
            <span>${te ? 'పాస్‌వర్డ్ రహిత పాస్‌కీ సిద్ధంగా ఉంది · ఆఫ్‌లైన్ అన్‌లాక్' : 'Passkey + Biometric ready · Works 100% offline'}</span>
          </div>
          <button class="momo-btn gradient full" data-goto="4">${te ? 'ఫింగర్‌ప్రింట్ / పాస్‌కీతో తెరవండి' : 'Unlock with Biometric / Passkey'}</button>
        </div>
        <div class="surface-subtle">
          <div class="row-title">${te ? 'సురక్షిత రికవరీ' : 'No silent cloud recovery'}</div>
          <div class="row-meta">${te ? 'మీ రికవరీ కీ మీ వద్దే ఉంటుంది (V0.2 ADR-002).' : 'Auto-Backup excluded for unencrypted files (ADR-002).'}</div>
        </div>`;

    case 4:
      return `
        <div class="app-brand-row">
          ${brandLockupHtml(theme, false)}
          <span class="space-chip">${te ? 'వ్యక్తిగతం మాత్రమే' : 'Only You'}</span>
        </div>
        <div>
          <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'శుభోదయం, మోహన్ (నమూనా)' : 'Good morning, Demo Profile'}</h2>
          <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'ఈ రోజు మీకు 1 ముఖ్యమైన రిమైండర్ మరియు 2 యాక్టివ్ బాధ్యతలు ఉన్నాయి.' : 'One calm brief for today: 1 due item and 1 pending draft waiting for your check.'}</p>
        </div>
        <div class="ai-focus-panel">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:8px;">
            <span class="space-chip ai">${te ? 'ఇంటెలిజెన్స్ కోర్ · సలహా' : 'Intelligence Core · Brief'}</span>
            <span class="row-meta" style="margin:0;">IST · Offline OK</span>
          </div>
          <div class="row-title ${te ? 't-telugu' : ''}">
            ${te ? 'సాయంత్రం 6:30 కి అమ్మ బిపి మందుల రీఫిల్, మరియు రమేష్ ₹2,000 అప్పు ఫాలో-అప్.' : 'Amma BP medicine refill at 18:30 IST, plus bike insurance renewal queued for 10 Jan.'}
          </div>
          <div class="btn-row" style="margin-top:12px;">
            <button class="momo-btn primary" data-goto="5">${te ? '+ కొత్తది నమోదు చేయి' : '+ Capture Thought'}</button>
            <button class="momo-btn secondary" data-goto="7">${te ? 'సహచరుడిని అడుగు' : 'Ask Companion'}</button>
          </div>
        </div>
        <div class="surface-panel">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
            <h3 class="h-section">${te ? 'ఈ రోజు క్రమం (Today)' : "Today's Rhythm"}</h3>
            <button class="momo-btn ghost" style="min-height:32px;padding:4px 10px;font-size:12px;" data-goto="9">${te ? 'అన్నీ చూడు' : 'View All'}</button>
          </div>
          <div class="divider-list">
            ${state.records.slice(0, 3).map(r => `
              <div class="list-row">
                <div>
                  <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                  <div class="row-meta">${esc(r.kind.toUpperCase())} · ${esc(r.due || '')}${r.amount ? ' · ' + esc(r.amount) : ''}</div>
                </div>
                <span class="space-chip ${r.kind === 'renewal' ? 'due' : ''}">${r.status}</span>
              </div>
            `).join('')}
          </div>
        </div>`;

    case 5:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'డ్రాఫ్ట్ మోడ్' : 'Draft Only'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'సహజ నమోదు (Capture)' : 'Natural Capture'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీరు నిర్ధారించే వరకు ఏదీ మెమరీలో సేవ్ అవ్వదు.' : 'Type, speak in Telugu/English, or send from Android Share Sheet. Nothing saves until confirmed.'}</p>
        <div class="surface-panel" style="display:flex;flex-direction:column;gap:10px;">
          <textarea class="momo-textarea ${te ? 't-telugu' : ''}" rows="3" id="protoCaptureInput">${esc(state.draft.source)}</textarea>
          <div class="btn-row">
            ${copy.samples.map((s, idx) => `<button class="momo-btn secondary" style="min-height:36px;padding:6px 10px;font-size:11.5px;" data-sample="${idx}">${esc(s.label)}</button>`).join('')}
          </div>
          <div class="btn-row">
            <button class="momo-btn gradient" style="flex:1;" data-action="prepare-draft">${te ? 'డ్రాఫ్ట్ సిద్ధం చేయి' : 'Prepare Draft'}</button>
            <button class="momo-btn secondary" data-goto="8">${te ? '🎙 వాయిస్' : '🎙 Voice'}</button>
          </div>
        </div>
        <div class="surface-subtle">
          <div class="row-title">${te ? 'Android షేర్ షీట్ ఇన్‌టేక్ (V0.2)' : 'Android Share-Sheet Intake'}</div>
          <div class="row-meta">${te ? 'WhatsApp లేదా SMS సందేశాన్ని ఇక్కడకు షేర్ చేసి సురక్షితంగా డ్రాఫ్ట్ చేయండి.' : 'Shared text enters only as an unconfirmed pending draft—zero background phone scraping.'}</div>
        </div>`;

    case 6:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'మానవ నిర్ధారణ అవసరం' : 'Needs Your Confirm'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'డ్రాఫ్ట్ సమీక్ష' : 'Review & Confirm'}</h2>
        <div class="surface-subtle">
          <div class="row-meta" style="margin-top:0;">${te ? 'మూల వాక్యం (Source)' : 'ORIGINAL CAPTURE'}</div>
          <div class="row-title ${te ? 't-telugu' : ''}" style="margin-top:4px;">“${esc(state.draft.source)}”</div>
        </div>
        ${state.draft.ambiguous ? `<div class="banner-note warn"><span>⚠</span><span>${te ? 'అస్పష్ట తేదీ: ఖచ్చితమైన తేదీ మరియు సమయాన్ని నిర్ధారించండి.' : 'Ambiguous relative date detected. Intelligence Core never guesses exact reminder times.'}</span></div>` : ''}
        <div class="ai-focus-panel divider-list">
          <div class="list-row"><div><div class="row-meta">KIND</div><div class="row-title">${esc(state.draft.kind.toUpperCase())}</div></div><span class="space-chip ai">Mock Parser v0.2</span></div>
          <div class="list-row"><div><div class="row-meta">TITLE</div><div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? state.draft.titleTe : state.draft.titleEn)}</div></div></div>
          <div class="list-row"><div><div class="row-meta">DUE TIME (IST)</div><div class="row-title">${esc(state.draft.due || (te ? 'తేదీ లేదు' : 'None'))}</div></div></div>
          ${state.draft.amount ? `<div class="list-row"><div><div class="row-meta">AMOUNT (INR PAISE SAFE)</div><div class="row-title">${esc(state.draft.amount)}</div></div></div>` : ''}
        </div>
        <div class="btn-row">
          <button class="momo-btn primary" style="flex:1;" data-action="confirm-draft">${te ? 'నిర్ధారించి సేవ్ చేయి' : 'Confirm & Save'}</button>
          <button class="momo-btn secondary" data-goto="5">${te ? 'సవరించు' : 'Edit'}</button>
        </div>
        ${state.toast ? `<div class="banner-note ok"><span>✓</span><span>${esc(state.toast)}</span></div>` : ''}`;

    case 7:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'మీ డేటా ఆధారంగానే' : 'Grounded in Vault'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'AI సహచర సంభాషణ' : 'Companion Dialogue'}</h2>
        <div class="chat-stack">
          <div class="chat-bubble outgoing ${te ? 't-telugu' : ''}">
            ${te ? 'ఈ నెల నా బీమా మరియు అప్పుల వివరాలు ఏమిటి?' : 'What renewals or money lent records do I have coming up?'}
          </div>
          <div class="chat-bubble incoming ${te ? 't-telugu' : ''}">
            <div class="chat-sender">MOMO Intelligence Core · Local Context Only</div>
            ${te ? 'మీరు నిర్ధారించిన రికార్డుల ప్రకారం: 1) బైక్ బీమా రెన్యూవల్ 10 Jan 10:00 IST కి ఉంది. 2) రమేష్‌కు ₹2,000 అప్పు తేదీ సెట్ కాలేదు.'
                 : 'From your confirmed vault: 1) Bike insurance renewal on 10 Jan at 10:00 IST. 2) ₹2,000 hand-loan to Ramesh (due date unset).'}
          </div>
          <div class="surface-subtle" style="margin-top:4px;">
            <div class="row-meta" style="margin:0;">${te ? 'మూలం: 2 నిర్ధారిత రికార్డులు · బాహ్య AI కాల్స్ లేవు' : 'Sources: 2 confirmed records · $0 external API calls (mock adapter)'}</div>
          </div>
        </div>
        <div class="btn-row" style="margin-top:auto;">
          <button class="momo-btn secondary" style="flex:1;" data-goto="9">${te ? 'లెడ్జర్ తెరువు' : 'Open Obligations'}</button>
          <button class="momo-btn gradient" data-goto="8">${te ? 'మాట్లాడండి' : 'Speak'}</button>
        </div>`;

    case 8:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'తెలుగు / EN వాయిస్' : 'TE / EN Voice'}</span></div>
        <div class="voice-orb-wrap">
          <button class="voice-orb ${state.listening ? 'listening' : ''}" data-action="toggle-voice" aria-label="Toggle voice listening">
            <img src="${A.symbolColor}" alt="Voice Orb">
          </button>
          <div class="row-title ${te ? 't-telugu' : ''}">${state.listening ? (te ? 'వింటోంది... మాట్లాడండి' : 'Listening (Telugu / English)...') : (te ? 'మాట్లాడటానికి ట్యాప్ చేయండి' : 'Tap orb to simulate voice capture')}</div>
          <div class="surface-panel ${te ? 't-telugu' : ''}" style="width:100%;">
            <div class="row-meta" style="margin-top:0;">${te ? 'వాయిస్ ట్రాన్స్‌క్రిప్ట్' : 'LIVE TRANSCRIPT'}</div>
            <div class="row-title ${te ? 't-telugu' : ''}" style="margin-top:4px;">
              ${state.listening ? (te ? '“స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను”' : '“స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను” (Telugu detected)') : (te ? 'బైక్ బీమా లేదా అప్పు గురించి మాట్లాడండి.' : 'Tap the Numeral-1 orb to test bilingual voice capture.')}
            </div>
          </div>
          <button class="momo-btn primary full" data-goto="6">${te ? 'డ్రాఫ్ట్ సమీక్షకు పంపండి' : 'Send Transcript to Draft Review'}</button>
        </div>`;

    case 9:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? '₹ INR ఖచ్చితత్వం' : 'Integer Paise'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'బాధ్యతలు, అప్పులు & బీమా' : 'Obligations & Renewals'}</h2>
        <div class="surface-panel divider-list">
          ${state.records.filter(r => r.kind !== 'memory').map(r => `
            <div class="list-row">
              <div>
                <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                <div class="row-meta">${esc(r.kind.toUpperCase())} · ${esc(r.due || '')}</div>
              </div>
              <div style="text-align:right;">
                <div class="row-title" style="color:var(--accent-due);">${esc(r.amount || '—')}</div>
                <div class="row-meta">${esc(r.status)}</div>
              </div>
            </div>
          `).join('')}
        </div>
        <button class="momo-btn secondary full" data-goto="5">${te ? '+ కొత్త బాధ్యత చేర్చు' : '+ Add New Obligation'}</button>`;

    case 10:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? 'నిశ్శబ్ద వేళలు: 22:00–07:00' : 'Quiet Hours: 22:00–07:00'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'వాయిదా రిమైండర్ రీప్లాన్' : 'Gentle Replanning'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీ అనుమతి లేకుండా ఏ తేదీ మారదు. నిశ్శబ్ద వేళలను గౌరవించి కొత్త సమయాన్ని సూచిస్తాము.' : 'Missed reminders are never silently shifted. Pick a calm slot outside quiet hours.'}</p>
        <div class="ai-focus-panel">
          <div class="row-meta" style="margin-top:0;">MISSED SLOT · 09:00 IST</div>
          <div class="row-title ${te ? 't-telugu' : ''}">${te ? 'అమ్మ బిపి మందుల రీఫిల్' : 'Amma BP medicine refill'}</div>
          <div class="banner-note ${state.replanned ? 'ok' : 'warn'}" style="margin-top:10px;">
            <span>${state.replanned ? '✓' : '◷'}</span>
            <span>${state.replanned ? (te ? 'ఈ రోజు సాయంత్రం 7:00 PM IST కి మార్చబడింది.' : 'Rescheduled cleanly to Today, 19:00 IST (optimistic v2).') : (te ? 'సూచన: ఈ రోజు సాయంత్రం 7:00 PM IST' : 'Suggested calm slot: Today at 19:00 IST')}</span>
          </div>
          <div class="btn-row" style="margin-top:12px;">
            <button class="momo-btn primary" style="flex:1;" data-action="replan">${te ? '19:00 IST కు నిర్ధారించు' : 'Confirm 19:00 IST'}</button>
            <button class="momo-btn secondary" data-goto="4">${te ? 'తర్వాత' : 'Later'}</button>
          </div>
        </div>`;

    case 11:
      const q = state.searchQuery.toLowerCase();
      const filtered = state.records.filter(r => !q || r.en.toLowerCase().includes(q) || r.te.toLowerCase().includes(q));
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'ప్రైవేట్ వాల్ట్' : 'Private Vault'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'మెమరీ వాల్ట్ & సెర్చ్' : 'Memory Vault'}</h2>
        <input class="momo-input" id="protoSearchInput" placeholder="${te ? 'మెమరీలు వెతకండి (ఉదా: బీమా, Wi-Fi)...' : 'Search confirmed records (e.g. bike, Wi-Fi)...'}" value="${esc(state.searchQuery)}">
        <div class="surface-panel divider-list">
          ${filtered.map(r => `
            <div class="list-row">
              <div>
                <div class="row-title ${te ? 't-telugu' : ''}">${esc(te ? r.te : r.en)}</div>
                <div class="row-meta">${esc(r.kind)} · ${te ? 'ప్రైవేట్ (కుటుంబానికి కనిపించదు)' : 'Private (hidden from Family space)'}</div>
              </div>
            </div>
          `).join('') || `<div class="row-meta">${te ? 'రికార్డులు లేవు.' : 'No matching records.'}</div>`}
        </div>`;

    case 12:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'ఆఫ్‌లైన్ సిద్ధం' : 'Offline Durable'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'ఆఫ్‌లైన్ సింక్ & అవుట్‌బాక్స్' : 'Offline Sync Queue'}</h2>
        <div class="banner-note ok"><span>●</span><span>${te ? '2 స్థానిక మార్పులు SQLCipher లో సురక్షితంగా ఉన్నాయి.' : '2 local operations durable in encrypted outbox (op_id idempotent).'}</span></div>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">op_91f2 · Confirm record v1</div><div class="row-meta">Queued offline · UUID idempotency key</div></div><span class="space-chip">Queued</span></div>
          <div class="list-row"><div><div class="row-title">op_91f3 · Reschedule 19:00 IST</div><div class="row-meta">Base version v1 · Conflict-safe</div></div><span class="space-chip">Queued</span></div>
        </div>
        <div class="surface-subtle">
          <div class="row-title">${te ? 'కనెక్షన్ రాగానే ఆటో-సింక్' : 'Zero duplicate writes on reconnect'}</div>
          <div class="row-meta">${te ? 'V0.2 ఫాస్ట్‌ఏపీఐ + పోస్ట్‌గ్రెస్ సింక్ (ADR-003)' : 'Verified against FastAPI + PostgreSQL unique (owner_id, op_id) contract.'}</div>
        </div>`;

    case 13:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip due">${te ? 'భారతీయ OEM పరీక్ష' : 'Device Guard'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'ఆండ్రాయిడ్ రిమైండర్ రక్షణ' : 'Reminder Reliability'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'Doze మోడ్ & OEM బ్యాటరీ ఆదా వలన రిమైండర్లు ఆలస్యం కాకుండా చూసుకోండి.' : 'Honest OS checks for Doze, reboot recovery, and Indian OEM battery policies.'}</p>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">POST_NOTIFICATIONS</div><div class="row-meta">Android 13+ notification channel</div></div><span class="space-chip">Granted</span></div>
          <div class="list-row"><div><div class="row-title">WorkManager + Boot Receiver</div><div class="row-meta">Re-schedules after device reboot</div></div><span class="space-chip">Ready</span></div>
          <div class="list-row"><div><div class="row-title">OEM Battery Optimization</div><div class="row-meta">Physical hardware test pending smartphone connection</div></div><span class="space-chip due">Check OEM</span></div>
        </div>`;

    case 14:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ${state.activeSpace === 'family' ? 'family' : ''}">${state.activeSpace === 'family' ? (te ? 'కుటుంబ స్పేస్ (P1)' : 'Family Space (P1)') : (te ? 'వ్యక్తిగతం మాత్రమే' : 'Private Vault')}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'వ్యక్తిగత & కుటుంబ సరిహద్దు' : 'Clear Space Boundary'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'మీ వ్యక్తిగత అప్పులు, డైరీ ఎప్పటికీ కుటుంబానికి ఆటోమేటిక్‌గా కనిపించవు.' : 'Personal items never become family-visible automatically. Trusted Circles & cross-family feeds are excluded.'}</p>
        <div class="surface-panel" style="display:flex;flex-direction:column;gap:10px;">
          <button class="momo-btn ${state.activeSpace === 'personal' ? 'primary' : 'secondary'} full" data-action="space-personal">
            🔒 ${te ? 'వ్యక్తిగత ప్రైవేట్ వాల్ట్ (Active)' : 'Personal Vault · Only You'}
          </button>
          <button class="momo-btn ${state.activeSpace === 'family' ? 'gradient' : 'secondary'} full" data-action="space-family">
            🏠 ${te ? 'నా కుటుంబ స్పేస్ (P1 ప్రివ్యూ)' : 'My Household Space (P1 Preview)'}
          </button>
        </div>
        <div class="btn-row">
          <button class="momo-btn secondary" style="flex:1;" data-goto="15">${te ? 'కుటుంబ జాబితాలు' : 'Shared Lists'}</button>
          <button class="momo-btn secondary" style="flex:1;" data-goto="16">${te ? 'కుటుంబ చాట్' : 'Family Chat'}</button>
        </div>`;

    case 15:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip family">${te ? 'P1 ప్రివ్యూ · కుటుంబం' : 'P1 Preview · Household'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'కుటుంబ కిరాణా & పనులు' : 'Household Shared Lists'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'సోనా మసూరి బియ్యం (25 kg)' : 'Sona Masoori Rice (25 kg)'}</div><div class="row-meta">Added by Member A · 09:15 IST</div></div><span class="space-chip family">Open</span></div>
          <div class="list-row"><div><div class="row-title ${te ? 't-telugu' : ''}">${te ? 'గ్యాస్ సిలిండర్ బుకింగ్' : 'LPG cylinder booking check'}</div><div class="row-meta">Confirmed by Member B · Yesterday</div></div><span class="space-chip">Done</span></div>
        </div>
        <div class="surface-subtle"><div class="row-meta" style="margin:0;">${te ? 'ఇంటి సభ్యుల మధ్య మాత్రమే — ఇతర కుటుంబాలతో కలవదు.' : 'Strict single-household isolation. No cross-family discovery.'}</div></div>`;

    case 16:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip family">${te ? 'ఉచిత ప్రైవేట్ చాట్ (P1)' : 'Free Family Chat (P1)'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'కుటుంబ సందేశాలు' : 'Private Family Chat'}</h2>
        <div class="chat-stack">
          <div class="chat-bubble incoming ${te ? 't-telugu' : ''}"><div class="chat-sender">Amma (Sample)</div>${te ? 'సాయంత్రం పాలు మరియు కూరగాయలు తీసుకురా నాన్న.' : 'Please pick up milk and curry leaves on your way home.'}</div>
          <div class="chat-bubble outgoing ${te ? 't-telugu' : ''}">${te ? 'సరే అమ్మా, 7 గంటలకు తీసుకొస్తాను.' : 'Sure Amma, added to our evening grocery list.'}</div>
        </div>
        <div class="banner-note ${state.consentChatAi ? 'ok' : 'warn'}" style="margin-top:auto;">
          <span>${state.consentChatAi ? '✓' : '🔒'}</span>
          <span>${state.consentChatAi ? (te ? 'సమ్మతితో AI సూచనలు ఆన్ చేయబడ్డాయి.' : 'AI chat suggestions ON (consented).') : (te ? 'AI చాట్ విశ్లేషణ ఆఫ్‌లో ఉంది (మీరు ఆన్ చేస్తేనే పనిచేస్తుంది).' : 'AI chat analysis OFF by default. Zero silent reading.')}</span>
        </div>
        <button class="momo-btn secondary full" data-goto="17">${te ? 'AI చాట్ సమ్మతి సెట్టింగ్స్' : 'Manage AI Chat Consent'}</button>`;

    case 17:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">${te ? 'ML-07 · సమ్మతి నియంత్రణ' : 'ML-07 · Opt-In Only'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'సమ్మతి ఆధారిత చాట్ AI' : 'Consent-Based Chat AI'}</h2>
        <p class="t-body ${te ? 't-telugu' : ''}">${te ? 'కుటుంబ చాట్ నుండి రిమైండర్ సూచనలు రావాలంటే ప్రతి సభ్యుడి స్పష్టమైన అనుమతి తప్పనిసరి.' : 'Intelligence Core reads zero family messages unless every participant explicitly opts in.'}</p>
        <div class="surface-panel">
          <div class="toggle-row">
            <div>
              <div class="row-title ${te ? 't-telugu' : ''}">${te ? 'చాట్ సూచనలను అనుమతించు' : 'Allow Task Suggestions in Chat'}</div>
              <div class="row-meta">${te ? 'ఎప్పుడైనా ఆపివేయవచ్చు · డ్రాఫ్ట్ నిర్ధారణ తప్పనిసరి' : 'Revocable anytime · Never auto-saves without confirmation'}</div>
            </div>
            <button class="toggle-switch ${state.consentChatAi ? 'on' : ''}" data-action="toggle-consent" aria-label="Toggle AI Chat Consent"></button>
          </div>
        </div>`;

    case 18:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'పెద్దవారి మోడ్' : 'Elderly Comfort'}</span></div>
        <div class="surface-panel" style="padding:20px;">
          <h2 class="h-display ${te ? 't-telugu' : ''}" style="font-size:26px;">${te ? 'నమస్కారం! ఈ రోజు ముఖ్యమైనవి:' : 'Today’s Simple View'}</h2>
          <p class="t-body ${te ? 't-telugu' : ''}" style="font-size:17px;margin-top:8px;">
            ${te ? '1. సాయంత్రం 6:30 — అమ్మ బిపి మందులు' : '1. 18:30 IST — Amma BP medicine refill'}
          </p>
          <div style="display:flex;flex-direction:column;gap:12px;margin-top:18px;">
            <button class="momo-btn gradient full" style="min-height:58px;font-size:16px;" data-goto="8">🎙 ${te ? 'తెలుగులో మాట్లాడండి' : 'Speak in Telugu / English'}</button>
            <button class="momo-btn primary full" style="min-height:58px;font-size:16px;" data-action="replan">🔊 ${te ? 'ఈ రోజు వివరాలు చదివి వినిపించు' : 'Read Today Summary Aloud'}</button>
            <button class="momo-btn secondary full" style="min-height:56px;font-size:16px;" data-goto="9">✓ ${te ? 'రిమైండర్లు చూడండి' : 'See My Reminders'}</button>
          </div>
        </div>`;

    case 19:
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip">${te ? 'పూర్తి నియంత్రణ' : 'DPDP Controls'}</span></div>
        <h2 class="h-display ${te ? 't-telugu' : ''}">${te ? 'గోప్యత, ఎక్స్‌పోర్ట్ & తొలగింపు' : 'Privacy, Export & Erasure'}</h2>
        <div class="surface-panel divider-list">
          <div class="list-row"><div><div class="row-title">SQLCipher AES-256 Local DB</div><div class="row-meta">Android Keystore key · Auto-backup OFF</div></div><span class="space-chip">Active</span></div>
          <div class="list-row"><div><div class="row-title">${te ? 'డేటా ఎక్స్‌పోర్ట్ (JSON)' : 'Export All Personal Data'}</div><div class="row-meta">${te ? 'మీ రికార్డులను ఎప్పుడైనా డౌన్‌లోడ్ చేయండి' : 'Portable human-readable + JSON archive'}</div></div><button class="momo-btn secondary" style="min-height:36px;">Export</button></div>
          <div class="list-row"><div><div class="row-title" style="color:var(--status-danger);">${te ? 'శాశ్వత తొలగింపు (Hard Purge)' : 'Permanent Erasure'}</div><div class="row-meta">${te ? 'కేవలం టూంబ్‌స్టోన్ కాకుండా పూర్తిగా తొలగిస్తుంది' : 'True record purge + VACUUM beyond V0.1 tombstones'}</div></div><button class="momo-btn ghost" style="min-height:36px;color:var(--status-danger);">Purge</button></div>
        </div>`;

    case 20:
    default:
      if (isWide) {
        return `
          <div class="dual-pane">
            <div style="display:flex;flex-direction:column;gap:12px;">
              ${renderScreenContent(4, lang, theme, 'phone')}
            </div>
            <div style="display:flex;flex-direction:column;gap:12px;border-left:1px solid var(--border-subtle);padding-left:14px;">
              ${renderScreenContent(6, lang, theme, 'phone')}
            </div>
          </div>`;
      }
      return `
        <div class="app-brand-row">${brandLockupHtml(theme, true)}<span class="space-chip ai">Foldable / Tablet</span></div>
        <h2 class="h-display">${te ? 'అడాప్టివ్ 2-పేన్ లేఅవుట్' : 'Adaptive Dual-Pane Workspace'}</h2>
        <p class="t-body">${te ? 'ట్యాబ్లెట్ లేదా ఫోల్డబుల్ ఎంచుకోండి — Today మరియు డ్రాఫ్ట్ సమీక్ష పక్కపక్కనే కనిపిస్తాయి.' : 'Switch the top form-factor control to Foldable or Tablet to inspect the live side-by-side WindowSizeClass layout.'}</p>
        <button class="momo-btn gradient full" data-action="set-tablet">${te ? 'ట్యాబ్లెట్ మోడ్‌లో చూడండి' : 'Switch Preview to Tablet Layout'}</button>`;
  }
}

function renderDeviceFrame(screenId, lang, theme, deviceKind) {
  const copy = MOMO_COPY[lang];
  const screenMeta = MOMO_SCREENS.find(s => s.id === screenId);
  const scaleClass = deviceKind === 'elderly' ? 'elderly-scale' : 'normal-scale';
  const themeClass = theme === 'dark' ? 'theme-dark' : 'theme-light';
  const devClass = `device-${deviceKind}`;
  const contentHtml = (deviceKind === 'tablet' || deviceKind === 'foldable') && screenId !== 20
    ? `<div class="dual-pane">
         <div style="display:flex;flex-direction:column;gap:12px;">${renderScreenContent(screenId, lang, theme, 'phone')}</div>
         <div style="display:flex;flex-direction:column;gap:12px;border-left:1px solid var(--border-subtle);padding-left:14px;">${renderScreenContent(screenId === 6 ? 7 : 6, lang, theme, 'phone')}</div>
       </div>`
    : renderScreenContent(screenId, lang, theme, deviceKind);

  const navTargets = [4, 5, 11, 14];
  return `
    <div class="device-frame ${devClass} ${themeClass} ${scaleClass}">
      <div class="device-statusbar">
        <span>09:41 IST</span>
        <span class="status-pill-mini"><span class="status-dot"></span>Encrypted · Offline OK</span>
      </div>
      <div class="device-content">${contentHtml}</div>
      <nav class="device-bottom-nav" aria-label="App navigation">
        ${copy.nav.map((label, idx) => `
          <button class="bnav-item ${screenMeta.nav === ['today','capture','vault','spaces'][idx] ? 'active' : ''}" data-goto="${navTargets[idx]}">
            <span>${['◉','＋','◈','⌂'][idx]}</span>
            <span>${esc(label)}</span>
          </button>
        `).join('')}
      </nav>
    </div>`;
}

function renderDesignSystemView() {
  const A = MOMO_ASSETS;
  return `
    <div class="ds-container">
      <div class="ds-card">
        <h2>Brand Identity V2.0 — Approved Lockups &amp; Numeral-1 Mark</h2>
        <div class="lockup-grid">
          <div class="lockup-box light"><img src="${A.logoLight}" alt="Light Horizontal Lockup"><small>Light surface · Horizontal_With_Tagline_Transparent.png</small></div>
          <div class="lockup-box dark"><img src="${A.logoDark}" alt="Dark Horizontal Lockup"><small>Dark surface (#100B35) · Horizontal_With_Tagline_Dark.png</small></div>
          <div class="lockup-box light"><img src="${A.symbolIndigoSvg}" alt="Monochrome Indigo SVG" style="height:60px;"><small>Small sizes (16–48px) · Symbol_Indigo_Traced.svg</small></div>
          <div class="lockup-box dark"><img src="${A.symbolWhiteSvg}" alt="Monochrome White SVG" style="height:60px;"><small>Dark monochrome · Symbol_White_Traced.svg</small></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>Brand Color Tokens (colors.json) &amp; WCAG Contrast Discipline</h2>
        <div class="swatch-grid">
          <div class="swatch"><div class="swatch-color" style="background:#1A0F5C;"></div><div class="swatch-info"><strong>Primary Indigo</strong><br><code>#1A0F5C</code> · AAA on white</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#6A00FF;"></div><div class="swatch-info"><strong>Intelligence Violet</strong><br><code>#6A00FF</code> · AI accent</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#FF3D8F;"></div><div class="swatch-info"><strong>Humanity Pink</strong><br><code>#FF3D8F</code> · Family/Care accent</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#FF8A00;"></div><div class="swatch-info"><strong>Energy Orange</strong><br><code>#FF8A00</code> · Due/Action accent</div></div>
          <div class="swatch"><div class="swatch-color" style="background:#100B35;"></div><div class="swatch-info"><strong>Dark Surface</strong><br><code>#100B35</code> · Night canvas</div></div>
          <div class="swatch"><div class="swatch-color" style="background:linear-gradient(135deg,#6A00FF,#FF3D8F,#FF8A00);"></div><div class="swatch-info"><strong>Signature Gradient</strong><br><code>Emblem / Voice Orb only</code></div></div>
        </div>
      </div>
      <div class="ds-card">
        <h2>Bilingual Typography (Plus Jakarta Sans / Inter + Noto Sans Telugu)</h2>
        <p style="font-family:var(--font-display);font-size:22px;margin:0 0 8px;">One Life. Live It Better. — ఒకే జీవితం. మరింత మెరుగ్గా జీవించండి.</p>
        <p style="color:var(--studio-muted);line-height:1.6;margin:0;">Sample Telugu capture: “స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను” · Line-height >= 1.5 prevents Telugu vowel/conjunct clipping across affordable Android displays.</p>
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
    if (act === 'prepare-draft') {
      const inp = document.getElementById('protoCaptureInput');
      if (inp && inp.value.trim()) state.draft.source = inp.value.trim();
      state.screenId = 6;
      state.toast = '';
    } else if (act === 'confirm-draft') {
      state.records.unshift({
        id: 'r' + Date.now(),
        kind: state.draft.kind,
        en: state.draft.titleEn,
        te: state.draft.titleTe,
        due: state.draft.due || 'Confirmed',
        amount: state.draft.amount || null,
        status: 'active'
      });
      state.toast = state.lang === 'te' ? 'నిర్ధారించబడింది మరియు స్థానికంగా సేవ్ చేయబడింది.' : 'Confirmed & stored in encrypted local vault.';
    } else if (act === 'toggle-voice') {
      state.listening = !state.listening;
    } else if (act === 'toggle-consent') {
      state.consentChatAi = !state.consentChatAi;
    } else if (act === 'toggle-elderly') {
      state.device = state.device === 'elderly' ? 'phone' : 'elderly';
    } else if (act === 'space-personal') {
      state.activeSpace = 'personal';
    } else if (act === 'space-family') {
      state.activeSpace = 'family';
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
