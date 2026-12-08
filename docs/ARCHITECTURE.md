# Proposed architecture (not approved stack)

## Logical design
Client (mobile-first web/PWA or native/hybrid candidate) -> authenticated application API -> identity and membership authorization -> domain services (notes, reminders, lists, collaboration) -> transactional store and event log. A separate notification scheduler handles reminders; a permission-aware AI service proposes structured actions; optional media storage and later partner integrations are isolated.

## Core data model
User, Household, Membership, Space, Item, Reminder, Recurrence, SharedList, ListEntry, ConsentGrant, DeviceSession, SyncOperation, AuditEvent, AIProposal. Every shared object belongs to a space; private objects have an explicit owner and no implicit household visibility. Later add Message, MediaAsset, HealthRecord and Goal only after their respective gates.

## Offline synchronization
Encrypted local persistence where supported; client-generated operation IDs, idempotent server writes, revision checks and explicit conflict policy. Use tombstones and revocation handling; do not pretend deleted or revoked data can be remotely erased from a permanently offline device. Test clock skew, simultaneous edits, interrupted sync and revoked membership.

## AI boundaries
Retrieve only authorized context at request time; minimize fields sent to models, redact unnecessary identifiers, treat documents/chat as untrusted input. Structured outputs validated against allowlisted actions. No direct database writes, external messages, transactions or autonomous feature deployment. User approval for state-changing proposals. Keep model traces free of raw sensitive content where possible. Evaluate hallucination, prompt injection, cross-tenant leakage and multilingual accuracy. Chat end-to-end encryption and server-side AI analysis are conflicting goals: choose an explicit consented processing model or on-device approach before chat launch.

## Technology decision process
Evaluate TypeScript/React, PWA or native/hybrid clients, managed relational data store, Cloudflare/Vercel or other hosting, and model providers against offline requirements, privacy, reliability, cost, portability and India pilot needs. No vendor or framework is selected. Record architecture decisions (ADRs), conduct threat modeling and build small spikes before locking choices.

## Environments and operations
Separate dev/staging/production, synthetic fixtures, secret manager, least privilege CI, dependency scanning, backups and restore drills, observability without sensitive payloads, reviewed migrations and rollback. Establish SLIs for reminder delivery, sync success, authorization errors and AI proposal quality. No production deployment exists yet.
