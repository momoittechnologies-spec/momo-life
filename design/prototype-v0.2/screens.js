'use strict';

window.MOMO_ASSETS = {
  logoLight: '../../assets/brand/v2.0/02_Logo_PNG/Horizontal_With_Tagline_Transparent.png',
  logoDark: '../../assets/brand/v2.0/02_Logo_PNG/Horizontal_With_Tagline_Dark.png',
  stackedLight: '../../assets/brand/v2.0/02_Logo_PNG/Stacked_With_Tagline_Transparent.png',
  stackedDark: '../../assets/brand/v2.0/02_Logo_PNG/Stacked_With_Tagline_Dark.png',
  symbolColor: '../../assets/brand/v2.0/03_Symbol/Symbol_Color_512.png',
  symbolIndigoSvg: '../../assets/brand/v2.0/06_Monochrome/Symbol_Indigo_Traced.svg',
  symbolWhiteSvg: '../../assets/brand/v2.0/06_Monochrome/Symbol_White_Traced.svg',
  iconAndroid: '../../assets/brand/v2.0/04_App_Icons/Android/Icon_Dark_192.png',
  iconLightMaster: '../../assets/brand/v2.0/04_App_Icons/Icon_Light_Master_1024.png'
};

window.MOMO_SCREENS = [
  { id: 1, group: 'Onboarding & Trust', en: 'Brand Splash & Privacy Pledge', te: 'బ్రాండ్ పరిచయం & గోప్యత', nav: 'today', desc: 'Numeral-1 Brand V2.0 identity with local-first pledge and zero-social positioning.' },
  { id: 2, group: 'Onboarding & Trust', en: 'Language & Comfort Setup', te: 'భాష & సౌలభ్యం సెటప్', nav: 'settings', desc: 'Bilingual English/Telugu selection, Elderly Comfort Mode, and offline-first mode.' },
  { id: 3, group: 'Onboarding & Trust', en: 'Passkey & Vault Unlock', te: 'పాస్‌కీ & వాల్ట్ అన్‌లాక్', nav: 'settings', desc: 'Biometric passkey unlock protecting SQLCipher local encrypted storage.' },
  { id: 4, group: 'Daily Intelligence', en: 'Today — Companion Home', te: 'ఈ రోజు — జీవిత సహచరుడు', nav: 'today', desc: 'Calm single-focus daily brief without card clutter or generic dashboard noise.' },
  { id: 5, group: 'Daily Intelligence', en: 'Natural Capture & Share Intake', te: 'సహజ నమోదు & షేర్ ఇన్‌టేక్', nav: 'capture', desc: 'Text, Telugu/English voice trigger, and Android Share-Sheet capture into drafts.' },
  { id: 6, group: 'Daily Intelligence', en: 'Intelligence Core Draft Review', te: 'డ్రాఫ్ట్ సమీక్ష & నిర్ధారణ', nav: 'capture', desc: 'Mandatory human-in-the-loop review with source text, ambiguity warning & confirm.' },
  { id: 7, group: 'Daily Intelligence', en: 'AI Companion Conversation', te: 'AI సహచర సంభాషణ', nav: 'today', desc: 'Grounded assistant citing confirmed personal memories only—zero external leaks.' },
  { id: 8, group: 'Daily Intelligence', en: 'Voice Companion Live Sheet', te: 'వాయిస్ సహచర మోడ్', nav: 'capture', desc: 'Tactile Numeral-1 voice orb for hands-free Telugu and English capture.' },
  { id: 9, group: 'Obligations & Memory', en: 'Obligations, Loans & Renewals', te: 'బాధ్యతలు, అప్పులు & రెన్యూవల్స్', nav: 'vault', desc: 'Bike/health insurance, recharges, and hand-loans in integer ₹ INR paise.' },
  { id: 10, group: 'Obligations & Memory', en: 'Missed Reminder Replanning', te: 'వాయిదా రిమైండర్ రీప్లాన్', nav: 'today', desc: 'Gentle non-judgmental rescheduling respecting quiet hours and IST time.' },
  { id: 11, group: 'Obligations & Memory', en: 'Private Memory Vault & Search', te: 'వ్యక్తిగత మెమరీ వాల్ట్', nav: 'vault', desc: 'Private diary and instant bilingual search across confirmed memories.' },
  { id: 12, group: 'Reliability & Devices', en: 'Offline Sync & Outbox Queue', te: 'ఆఫ్‌లైన్ సింక్ & క్యూ', nav: 'settings', desc: 'Idempotent operation-ID outbox guaranteeing zero duplicates across flaky networks.' },
  { id: 13, group: 'Reliability & Devices', en: 'Android Reminder & OEM Guard', te: 'ఆండ్రాయిడ్ రిమైండర్ రక్షణ', nav: 'settings', desc: 'Doze, reboot, and Indian OEM battery guidance with explicit test verification.' },
  { id: 14, group: 'Family Boundary (P1)', en: 'Personal vs. Family Boundary', te: 'వ్యక్తిగత & కుటుంబ సరిహద్దు', nav: 'spaces', desc: 'Explicit separation between Private Vault and Family Space—no accidental sharing.' },
  { id: 15, group: 'Family Boundary (P1)', en: 'Family Hub & Shared Lists (P1)', te: 'కుటుంబ పనులు & జాబితాలు', nav: 'spaces', desc: 'P1 preview: scoped household groceries/tasks with member timestamps.' },
  { id: 16, group: 'Family Boundary (P1)', en: 'Free Private Family Chat (P1)', te: 'ఉచిత ప్రైవేట్ కుటుంబ చాట్', nav: 'spaces', desc: 'P1 preview: ad-free private household messaging—no cross-family links or feeds.' },
  { id: 17, group: 'Family Boundary (P1)', en: 'Consent-Based Chat AI (P1)', te: 'సమ్మతి ఆధారిత చాట్ AI', nav: 'spaces', desc: 'P1 preview: explicit per-participant opt-in for Intelligence Core suggestions.' },
  { id: 18, group: 'Accessibility & Adaptive', en: 'Elderly Comfort Mode', te: 'పెద్దవారి సౌలభ్య మోడ్', nav: 'today', desc: 'High-contrast 56dp controls, 1.24x typography, and one-tap spoken summaries.' },
  { id: 19, group: 'Accessibility & Adaptive', en: 'Privacy Vault, Export & Erasure', te: 'గోప్యత, ఎక్స్‌పోర్ట్ & తొలగింపు', nav: 'settings', desc: 'SQLCipher key status, portable export, and permanent deletion beyond tombstones.' },
  { id: 20, group: 'Accessibility & Adaptive', en: 'Tablet & Foldable Dual-Pane', te: 'ట్యాబ్లెట్ & ఫోల్డబుల్ లేఅవుట్', nav: 'today', desc: 'Adaptive WindowSizeClass workspace pairing Today timeline with Draft/AI review.' }
];

window.MOMO_COPY = {
  en: {
    brandHeaderSub: 'Private Personal Space',
    nav: ['Today', 'Capture', 'Vault', 'Spaces'],
    samples: [
      { label: 'Bike insurance (EN)', text: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30', kind: 'renewal', title: 'Renew bike insurance', due: '2027-01-10 10:00 IST', amount: null, ambiguous: false },
      { label: 'Hand loan (TE)', text: 'స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను', kind: 'loan', title: 'Hand loan to friend (₹2,000)', due: null, amount: '₹2,000.00', ambiguous: false },
      { label: 'Ambiguous date', text: 'Remind me tomorrow evening to pay Amma mobile recharge ₹299', kind: 'renewal', title: 'Pay Amma mobile recharge', due: 'Needs exact date & time', amount: '₹299.00', ambiguous: true }
    ]
  },
  te: {
    brandHeaderSub: 'వ్యక్తిగత ప్రైవేట్ స్పేస్',
    nav: ['ఈ రోజు', 'నమోదు', 'వాల్ట్', 'కుటుంబం'],
    samples: [
      { label: 'బైక్ బీమా (EN)', text: 'Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30', kind: 'renewal', title: 'బైక్ బీమా రెన్యూవల్', due: '2027-01-10 10:00 IST', amount: null, ambiguous: false },
      { label: 'అప్పు నమోదు (TE)', text: 'స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను', kind: 'loan', title: 'స్నేహితుడికి ఇచ్చిన అప్పు', due: null, amount: '₹2,000.00', ambiguous: false },
      { label: 'అస్పష్ట తేదీ', text: 'రేపు సాయంత్రం అమ్మ మొబైల్ రీచార్జ్ ₹299 గుర్తు చేయి', kind: 'renewal', title: 'అమ్మ మొబైల్ రీచార్జ్', due: 'ఖచ్చితమైన తేదీని నిర్ధారించండి', amount: '₹299.00', ambiguous: true }
    ]
  }
};
