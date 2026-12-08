# MOMO Life V0.3 — Refined Interactive Visual Prototype

Refined consumer UI/UX prototype addressing the V0.2 review feedback:
- Locally bundled SIL OFL 1.1 variable fonts (`Plus Jakarta Sans`, `Inter`, `Noto Sans Telugu`) — zero network CDN calls.
- Editorial consumer layout (eliminated repeated internal logos, generic card clutter, and developer badges).
- Custom 24dp vector SVG iconography across 5-destination navigation (`Today`, `Memory`, `MOMO AI`, `Family`, `Me`) and Adaptive Navigation Rail.
- Working Capture -> Invalidate on Source Change -> Re-interpret -> Editable Fields -> Ambiguous Date Guard -> Idempotent Confirm flow.
- Working MOMO AI text composer, grounded source citations, 4-state Voice preview, dynamic Memory/Reminder Edit & Delete Confirmation dialogs, safe non-medical task replanning, multi-participant Family consent preview, and honest Privacy accuracy.

## Launch locally
```powershell
py -3 design/prototype-v0.3/serve.py
```
Open: `http://127.0.0.1:8781/design/prototype-v0.3/index.html`
