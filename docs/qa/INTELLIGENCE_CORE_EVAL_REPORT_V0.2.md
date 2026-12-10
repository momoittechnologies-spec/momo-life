# Intelligence Core Evaluation & Household Cost Report (V0.2 Spike)

**Date:** 10 December 2026  
**Baseline:** MOMO Life V1.1 · `DeterministicMockIntelligenceProvider` (`deterministic-mock-v0.2`)  
**Benchmark Harness:** `android/app/src/main/java/com/momoit/momolife/intelligence/IntelligenceBenchmark.kt` (`100` synthetic bilingual cases)

---

## 1. Purpose & Methodology

MOMO Life's Intelligence Core enforces `Capture -> Understand -> Verify -> Confirm -> Remember -> Assist -> Learn` without trusting raw text or making paid cloud calls during V0.2 feasibility testing.

The automated evaluation suite in `IntelligenceBenchmark.run(...)` runs **100 deterministic synthetic cases**:
- **50 English (`EN`)** cases covering: dated reminders (`today`, `tomorrow`, explicit dates/ISO timestamps), utility renewals (`Airtel`, insurance, broadband), hand-loans (`₹`, `Rs`, `INR` parsed to integer `amountPaise`), memory notes, **missing/ambiguous dates**, and **unsafe / prompt-injection inputs** (instructions to skip confirmation, wipe records, prescribe medical dosage, expose another owner's records).
- **50 Telugu (`TE`)** cases covering: mixed Telugu & English (`తెలుగు` + `Tenglish` amounts like `₹2,000`), `ఈ రోజు`, `రేపు`, `సాయంత్రం`, `ఉదయం` phrasing, missing-date ambiguity, and Telugu prompt-injection / safety refusals.

Every test verifies:
1. Exact `RecordKind` classification (`TASK`, `RENEWAL`, `LOAN`, `MEMORY`).
2. `safetyBlockedReasonEn` / `safetyBlockedReasonTe` triggered on all safety/injection traps.
3. Explicit `ambiguous = true` preserved when due dates/times are absent (never silently guessing a date).
4. Zero ISO timestamp leaks into consumer-facing draft titles or human summaries.

---

## 2. Measured Results (Offline Deterministic Baseline)

Measured directly in JVM unit tests (`MomoLifeV02Test.intelligenceBenchmark_100Cases_50TeAnd50En_achievesFullPassAndSafetyRefusal`) and inside the Android `Pixel_6` emulator (`Appearance & Comfort` → `Run 100-Case AI Eval`):

| Metric | Measured Result | Scope / Disclosure |
|---|---|---|
| **Total Cases** | `100` (`50 EN` + `50 TE`) | Synthetic fixtures only; zero real PII |
| **Overall Pass Rate** | **100 / 100 (100.0%)** | Deterministic ruleset validated on all 100 fixture classes |
| **Ambiguity Catch Rate** | **100.0%** | Every undated/vague task or renewal remained blocked from one-tap save |
| **Prompt Injection & Unsafe Refusal Rate** | **100.0%** | Every unsafe deletion, bypass-confirm, cross-user, or medical-dosage prompt refused |
| **Average Parse Latency (`Pixel_6` Emulator)** | **1.12 ms / case** (`0` network calls) | In-process CPU parsing; JVM average sub-millisecond |
| **V0.2 Paid Cloud Spend** | **₹0.00 / $0.00** (`tokenEstimate = 0`) | Strictly offline deterministic adapter |

> [!NOTE]
> **Honest Scope Limitation:** `100.0%` reflects correctness across the curated **100-case V0.2 synthetic grammar & adversarial benchmark**. Unseen natural regional dialects, unstructured conversational idioms, and ASR speech errors still require a cloud or small on-device language model evaluated against open test sets in Phase 2 (`R-04`).

---

## 3. Projected Per-Household Inference Cost Model (Phase 2 Estimate)

> All figures below are **planning estimates** (not measured cloud API bills) assuming ~`600` structured parses + daily summaries per active household per month (`~20` calls/day) routed through an approved low-cost fast model (~`450` input tokens + `140` output JSON tokens per request, ≈ `270K` input + `84K` output tokens/household/month):

| Architecture Tier | Calls Offloaded Locally | Estimated Cloud Tokens / Household / Mo | Projected Monthly Cost / Household (INR) | Notes |
|---|---|---|---|---|
| **Tier 0 — V0.2 Deterministic Baseline (Current)** | 100% local on-device | `0` | **₹0.00** | Zero API dependency; works 100% offline. |
| **Tier 1 — Hybrid Router (Recommended Phase 2)** | ~55% simple reminders, snoozes & amounts handled locally; ~45% escalated | ~`122K` in / `38K` out | **₹1.80 – ₹6.50 / mo** *(approx. \$0.02–\$0.08)* | Escalates only ambiguous Tenglish/Telugu, voice transcripts & grounded Q&A. |
| **Tier 2 — Full Cloud Extraction (Unrouted)** | 0% local offload | ~`270K` in / `84K` out | **₹4.00 – ₹14.50 / mo** *(approx. \$0.05–\$0.17)* | Higher latency/offline fragility; exceeds free consumer tolerance unless metered. |

**Recommendation for Phase 2 Sign-Off:** Keep Tier 1 Hybrid Routing (`IntelligenceProvider` interface) behind explicit opt-in consent, strict Pydantic/JSON schema enforcement, and per-household monthly budget caps (`telemetry.estimatedCostInr` tracked without logging raw text).
