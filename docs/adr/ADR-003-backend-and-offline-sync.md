# ADR-003: FastAPI + PostgreSQL + Operation-ID Idempotent Sync

**Status:** Proposed (V0.2 Engineering Feasibility)  
**Date:** 9 December 2026

## Context
POC v0.1 validates single-node HTTP semantics in Python stdlib. V0.2 requires an idempotent multi-device sync reference implementation (`op_id`, version conflicts, tombstones) that can evolve into Controlled MVP and free private family messaging (`ML-06`) without prohibitive per-MAU vendor pricing.

## Decision
Adopt **Python FastAPI (Pydantic v2)** + **PostgreSQL** as the candidate backend & sync core, using client-generated UUIDv4/UUIDv7 `op_id` outbox replay and explicit optimistic `version` checks.

## Reasoning
1. **Oracle continuity:** Shares Python domain/test patterns with POC v0.1 (`experiments/poc-v0.1/app/core.py`) and pairs natively with Python AI/NLP evaluation tooling.
2. **Idempotent offline sync:** PostgreSQL ACID transactions + unique `(owner_id, op_id)` constraints guarantee duplicate replay safety across flaky Indian mobile networks.
3. **Free family messaging economics (P1):** Self-hosted WebSockets/SSE + PostgreSQL avoids per-MAU chat SaaS fees that would undermine keeping private family messaging free.

## Alternatives Considered
- **TypeScript (Fastify/Hono + PostgreSQL):** Strong alternative; slightly splits language tooling from Python AI evaluation harnesses.
- **Firebase / Supabase hosted BaaS:** Faster initial setup, but proprietary sync semantics/vendor lock-in and higher cost scaling for free family chat + media.

## Limitations & Licensing
- **Limitations:** Single-process dev server in V0.2; production requires connection pooling, rate limiting, TLS termination, and background worker scheduling.
- **Licensing:** FastAPI (MIT), Pydantic (MIT), Uvicorn (BSD-3), PostgreSQL (PostgreSQL License — permissive).
- **Expected Operating Cost (Pilot Estimate, Post-Approval):** \$0 during local V0.2 spike; ~\$15–\$40/month managed VM + PostgreSQL for an initial 50–100 household private pilot (no production provisioning authorized in V0.2).
