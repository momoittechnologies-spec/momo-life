# Security, privacy and responsible AI

## Baseline
Private repository; proprietary product. Use data minimization, purpose limitation, consent, least privilege and defense in depth. This is a proposed control baseline, not a legal opinion or certification. Obtain India privacy/legal review (including applicable data protection, child safety and health rules) before pilot expansion or commercialization.

## Threat model and controls
- Identity: strong authentication, session expiry, device management, revocation, secure recovery; review MFA and passkeys.
- Authorization: server-side object-level checks, household isolation, private-by-default spaces, explicit grants, tests for cross-tenant access and role changes.
- Data: TLS, encryption at rest, secure keys, minimal local cache, restricted backups and retention; define and verify export/deletion including backup lifecycle.
- AI: scoped consent, permission-aware retrieval, injection defense, output validation and explicit confirmation. No provider training on private content unless separately and knowingly authorized; verify provider terms and retention before selection.
- Chat/media: granular sharing, participant consent, abuse reporting, private notification previews, secure uploads and restricted URLs. Do not promise end-to-end encryption until architecture is verified.
- Lost device: revoke sessions, guide users to OS-supported recovery, protect local storage; never promise tracking or retrieval of a stolen device.
- Sensitive areas: isolate health and financial data, no diagnosis or autonomous medical/financial actions, no custody, no covert surveillance of relatives or children.
- Engineering: no credentials or real records in Git, review dependencies and changes, separate environments, code review and security testing. Never log passwords, raw health records or personal messages.

## Release gates
Threat model, access-control test suite, secure recovery tests, consent and deletion tests, offline/revocation scenarios, AI safety evaluation, incident response runbook, backup restore drill, independent security assessment and remediation of critical/high findings. Legal and privacy review required before commercial launch.

Report vulnerabilities privately to authorized MOMO management; establish a dedicated disclosure contact before public release. Never include sensitive details in public issues.
