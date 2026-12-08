'use strict';

window.MOMO_ASSETS = {
  logoLight: '../../assets/brand/v2.0/02_Logo_PNG/Horizontal_With_Tagline_Transparent.png',
  logoLightHeader: '../../assets/brand/v2.0/02_Logo_PNG/Horizontal_Without_Tagline_Transparent.png',
  logoDark: '../../assets/brand/v2.0/02_Logo_PNG/Horizontal_With_Tagline_Dark.png',
  stackedLight: '../../assets/brand/v2.0/02_Logo_PNG/Stacked_With_Tagline_Transparent.png',
  stackedDark: '../../assets/brand/v2.0/02_Logo_PNG/Stacked_With_Tagline_Dark.png',
  symbolColor: '../../assets/brand/v2.0/03_Symbol/Symbol_Color_512.png',
  symbolIndigoSvg: '../../assets/brand/v2.0/06_Monochrome/Symbol_Indigo_Traced.svg',
  symbolWhiteSvg: '../../assets/brand/v2.0/06_Monochrome/Symbol_White_Traced.svg'
};

/* Exact 20 High-Fidelity Screens per Master Directive Section 26 + 5-Destination Nav (Section 9) */
window.MOMO_SCREENS = [
  { id: 1, group: 'Onboarding (01–04)', en: 'Splash Screen', te: 'స్ప్లాష్ స్క్రీన్', nav: 'none', desc: 'Clean Numeral-1 brand moment with brief auto-transition to Welcome (new) or Today (returning).' },
  { id: 2, group: 'Onboarding (01–04)', en: 'Welcome Screen', te: 'స్వాగత స్క్రీన్', nav: 'none', desc: 'Calm private companion positioning with primary Get Started CTA (no bottom nav).' },
  { id: 3, group: 'Onboarding (01–04)', en: 'Language Selection', te: 'భాష ఎంపిక', nav: 'none', desc: 'English (India) and Telugu (తెలుగు) selector with clear typography preview (no bottom nav).' },
  { id: 4, group: 'Onboarding (01–04)', en: 'Onboarding', te: 'పరిచయ సెటప్', nav: 'none', desc: 'Preferred name, focus priorities, AI style, and zero-permission-spam pledge (no bottom nav).' },
  { id: 5, group: 'Core Experience (05–08)', en: 'Today Dashboard', te: 'ఈ రోజు (Today)', nav: 'today', desc: 'Personal greeting, daily AI brief, confirmed vs suggested separation, calm empty state.' },
  { id: 6, group: 'Core Experience (05–08)', en: 'MOMO AI Chat', te: 'MOMO AI చాట్', nav: 'ai', desc: 'Text/voice/attachment entry points (labelled demo), grounded replies & confirmation cards.' },
  { id: 7, group: 'Core Experience (05–08)', en: 'Voice Interaction Concept', te: 'వాయిస్ సహచర కాన్సెప్ట్', nav: 'ai', desc: 'Restrained Numeral-1 intelligence symbol (no robot avatar) + bilingual voice concept.' },
  { id: 8, group: 'Core Experience (05–08)', en: 'Capture & Confirmation', te: 'నమోదు & నిర్ధారణ', nav: 'ai', desc: 'Capture -> Understand -> Verify -> Confirm flow; ambiguity warning on relative dates.' },
  { id: 9, group: 'Memory & Reminders (09–13)', en: 'Memory Overview', te: 'మెమరీ అవలోకనం', nav: 'memory', desc: 'Search, categories, confirmed vs unconfirmed, historical vs current, private vs family.' },
  { id: 10, group: 'Memory & Reminders (09–13)', en: 'Memory Detail', te: 'మెమరీ వివరాలు', nav: 'memory', desc: 'Source text, edit/delete lifecycle, optimistic version & private-by-default lock.' },
  { id: 11, group: 'Memory & Reminders (09–13)', en: 'Reminder Detail', te: 'రిమైండర్ వివరాలు', nav: 'today', desc: 'Full lifecycle: schedule, complete, snooze, reschedule, cancel & IST/UTC explanation.' },
  { id: 12, group: 'Memory & Reminders (09–13)', en: 'Adaptive Replanning', te: 'వాయిదా రీప్లానింగ్', nav: 'today', desc: 'Missed reminder replanning respecting quiet hours; AI never reschedules silently.' },
  { id: 13, group: 'Memory & Reminders (09–13)', en: 'Action Centre', te: 'యాక్షన్ సెంటర్', nav: 'today', desc: 'Prioritised pending drafts, due items & suggested actions without notification spam.' },
  { id: 14, group: 'Family & Me (14–17)', en: 'Family Concept (P1 Preview)', te: 'కుటుంబం (P1 ప్రివ్యూ)', nav: 'family', desc: 'Free private family messaging, shared groceries, calendar, photos & opt-in AI.' },
  { id: 15, group: 'Family & Me (14–17)', en: 'Personal Profile', te: 'వ్యక్తిగత ప్రొఫైల్', nav: 'me', desc: 'Preferred name, AI communication style, memory summary & plan info.' },
  { id: 16, group: 'Family & Me (14–17)', en: 'Privacy Controls', te: 'గోప్యతా నియంత్రణలు', nav: 'me', desc: 'Understandable permissions, AI consent toggles, data export & permanent deletion.' },
  { id: 17, group: 'Family & Me (14–17)', en: 'Settings', te: 'సెట్టింగ్స్', nav: 'me', desc: 'Language, Theme, Notifications, Elderly Accessibility, Device Guard & Recovery.' },
  { id: 18, group: 'Adaptive & States (18–20)', en: 'Dark Mode', te: 'డార్క్ మోడ్', nav: 'today', desc: 'Midnight surface (#100B35 / #0B0724) with WCAG-checked contrast & calm restraint.' },
  { id: 19, group: 'Adaptive & States (18–20)', en: 'Tablet / Foldable Layout', te: 'ట్యాబ్లెట్ / ఫోల్డబుల్', nav: 'today', desc: 'WindowSizeClass adaptive dual-pane pairing Today/Memory with MOMO AI.' },
  { id: 20, group: 'Adaptive & States (18–20)', en: 'Offline & Error States', te: 'ఆఫ్‌లైన్ & ఎర్రర్ స్థితులు', nav: 'me', desc: 'All 10 mandatory Section 24 states: loading, empty, error/retry, offline, denied, partial.' }
];

window.MOMO_COPY = {
  en: {
    nav: ['Today', 'Memory', 'MOMO AI', 'Family', 'Me'],
    samples: [
      { label: 'Bike insurance (EN)', text: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30', kind: 'renewal', title: 'Renew bike insurance', due: '2027-01-10 10:00 IST', amount: null, ambiguous: false },
      { label: 'Hand loan (TE)', text: 'స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను', kind: 'loan', title: 'Hand loan to friend (₹2,000)', due: null, amount: '₹2,000.00', ambiguous: false },
      { label: 'Ambiguous date', text: 'Remind me tomorrow evening to pay Amma mobile recharge ₹299', kind: 'renewal', title: 'Amma mobile recharge', due: 'Exact date required', amount: '₹299.00', ambiguous: true }
    ]
  },
  te: {
    nav: ['ఈ రోజు', 'మెమరీ', 'MOMO AI', 'కుటుంబం', 'నేను'],
    samples: [
      { label: 'బైక్ బీమా (EN)', text: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30', kind: 'renewal', title: 'బైక్ బీమా రెన్యూవల్', due: '2027-01-10 10:00 IST', amount: null, ambiguous: false },
      { label: 'అప్పు నమోదు (TE)', text: 'స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను', kind: 'loan', title: 'స్నేహితుడికి ఇచ్చిన అప్పు', due: null, amount: '₹2,000.00', ambiguous: false },
      { label: 'అస్పష్ట తేదీ', text: 'రేపు సాయంత్రం అమ్మ మొబైల్ రీచార్జ్ ₹299 గుర్తు చేయి', kind: 'renewal', title: 'అమ్మ మొబైల్ రీచార్జ్', due: 'ఖచ్చితమైన తేదీని నిర్ధారించండి', amount: '₹299.00', ambiguous: true }
    ]
  }
};
