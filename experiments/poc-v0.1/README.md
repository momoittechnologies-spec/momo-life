# MOMO Life — Engineering Proof of Concept v0.1
**Internal R&D / synthetic data only / V1.1 planning baseline**

This executable local reference demonstrates capture → draft → human confirmation → SQLite record → due queue → record lifecycle. It is not production software, an AI model, a mobile app, or a commercial release. No Trusted Circles, public networking or cross-family messaging.

## Start on Windows
1. Extract this ZIP to a new folder, e.g. `D:\antigravity projects\MOMO Life Engineering POC` (example path, not created remotely).
2. Install Python 3.10+ if necessary. Open PowerShell in the extracted project folder (the folder containing `app` and `tests`).
3. Run `py -3 -m unittest discover -s tests -v`.
4. Run `py -3 app/server.py` and open `http://127.0.0.1:8765/` in Chrome or Edge. Leave the terminal running. Ctrl+C stops the server.

Linux/macOS: replace `py -3` with `python3`. No pip dependencies for the server or API tests. If port 8765 is occupied use `py -3 app/server.py --port 8766` and the corresponding URL. The server binds only to loopback. Do not expose it over a tunnel, LAN or public hosting.

## Try the demo
Select Demo A and use one of these fictional inputs. Review the proposed fields and correct them before confirming. Dates use explicit ISO 8601 offsets; relative phrases remain unresolved.

| Input | Expected draft |
|---|---|
| Remind me to renew bike insurance on 2027-01-10T10:00:00+05:30 | Renewal, explicit date |
| Wedding on 2027-01-17T18:00:00+05:30 | Task |
| స్నేహితుడికి ₹2,000 అప్పు ఇచ్చాను | Loan, 200000 paise, no inferred repayment date |
| Remind me tomorrow | Task, missing date; manually confirm exact date |
| My favourite colour is teal | Memory |

Select Demo B to demonstrate separate record queries. Return to A to edit, complete, cancel, reschedule or hide a record. Due now shows active records whose confirmed dates are at or before current server time; it does **not** deliver notifications. The page displays timestamps in IST and the API stores UTC. Refreshing preserves confirmed records. Repeated confirmation of the same draft returns its existing record; separately submitted captures are not deduplicated.

## Data and safety
`demo.sqlite3` is created locally. Both fictional tokens are intentionally public. The database is unencrypted. Access checks demonstrate application logic only; anyone using the machine can select either demo. Draft source text is retained, and delete uses a tombstone (not permanent erasure). Stop the server and delete `demo.sqlite3` to reset the sample workspace. Do not use any actual personal, family, medical, financial or credential information. No API keys or external calls are required.

## Evidence
- 20 HTTP integration tests passed (Python 3.13.5, local temporary SQLite files).
- JavaScript syntax check passed.
- Browser smoke test supplied but **blocked by this environment's browser administrator policy**; actual rendered UI interaction is not verified here. To run optionally: `py -3 -m pip install playwright`, `py -3 -m playwright install chromium`, `py -3 tests/browser_smoke.py`. This is not required for API tests.
- Native Android, notification delivery, encrypted persistence, AI quality, sync, real authentication, consent, family collaboration and user adoption remain untested/unimplemented.

## Read next
`docs/architecture-and-api.md`, `docs/ANTIGRAVITY_HANDOFF.md`, `docs/test-results.txt`, `docs/browser-results.txt`. The full product PRD v1.1 remains authoritative; this disposable POC is only a subset.
