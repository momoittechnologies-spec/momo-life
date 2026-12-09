# ADR-004: Provider-Agnostic Intelligence Core & Consent-First Telemetry

**Status:** Proposed (V0.2 Engineering Feasibility)  
**Date:** 9 December 2026

## Context
MOMO Life requires Telugu and English capture/suggestions, strict human confirmation before saving, zero paid AI API spend in V0.2 without approval, and consent-based family chat analysis (`ML-07`).

## Decision
Implement **MOMO Life Intelligence Core** behind a strict provider-agnostic interface (`IntelligenceProvider`) using a **deterministic local mock adapter** in V0.2, with:
- Structured JSON schema output (`kind`, `title`, `due_at`, `amount_paise`, `source_snippet`, `ambiguity_flags`, `confidence`).
- Zero autonomous state writes; user confirmation always required.
- Telemetry recording only `provider`, `latency_ms`, `token_estimate`, `estimated_cost_inr`, `language`, and `parse_outcome` — **never raw diary/chat/financial payloads**.

## Reasoning
1. Prevents LLM vendor lock-in and protects against unexpected API bills.
2. Enables objective benchmarking across 50 Telugu + 50 English synthetic cases before approving any external model provider.
3. Enforces prompt-injection containment and consent boundaries architecturally.

## Alternatives Considered
- **Direct OpenAI/Gemini SDK calls inside Android app:** Exposes keys, locks in one vendor, violates zero-cost V0.2 rule, and breaks offline behavior.

## Limitations & Licensing
- **Limitations:** Deterministic mock cannot generalize to unseen natural-language Telugu idioms (precisely why the 100-case eval harness measures the gap honestly before any paid provider gate).
- **Licensing:** Internal abstraction; future external models must be evaluated for data-retention/no-training terms.
- **Expected Operating Cost:** **\$0.00 in V0.2** (100% local mock/deterministic). External LLM pilot cost will be modeled from V0.2 token telemetry prior to Phase 2 approval.
