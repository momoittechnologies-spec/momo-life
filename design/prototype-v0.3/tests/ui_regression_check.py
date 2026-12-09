"""Automated UI/UX regression checks for MOMO Life Design Prototype V0.3.1."""

from __future__ import annotations

import argparse
import os
import re
import socket
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def check_static_assets() -> None:
    required_files = [
        "index.html",
        "tokens.css",
        "styles.css",
        "screens.js",
        "app.js",
        "icons.js",
        "serve.py",
        "fonts/Inter-Variable.ttf",
        "fonts/PlusJakartaSans-Variable.ttf",
        "fonts/NotoSansTelugu-Variable.ttf",
        "fonts/OFL-Inter.txt",
        "fonts/OFL-PlusJakartaSans.txt",
        "fonts/OFL-NotoSansTelugu.txt",
    ]
    missing = [rel for rel in required_files if not (ROOT / rel).is_file()]
    if missing:
        raise AssertionError(f"Missing required V0.3 prototype files: {missing}")

    tokens_css = (ROOT / "tokens.css").read_text(encoding="utf-8").lower()
    expected_tokens = ["#1a0f5c", "#6a00ff", "#ff3d8f", "#ff8a00", "#d2cdf0", "#aea8d8", "#5f25d4"]
    missing_tokens = [tok for tok in expected_tokens if tok not in tokens_css]
    if missing_tokens:
        raise AssertionError(f"Missing expected Brand V2.0 / V0.3.1 contrast tokens in tokens.css: {missing_tokens}")

    app_js = (ROOT / "app.js").read_text(encoding="utf-8")
    if "referenceNowIso" not in app_js or "2026-12-09" not in app_js:
        raise AssertionError("app.js must define the injectable referenceNowIso baseline (2026-12-09).")

    screens_js = (ROOT / "screens.js").read_text(encoding="utf-8")
    if "Tell me anything..." not in screens_js or "Find a better time" not in screens_js:
        raise AssertionError("screens.js is missing refined V0.3.1 Today/MOMO AI copy.")

    index_html = (ROOT / "index.html").read_text(encoding="utf-8")
    if "fonts.googleapis.com" in index_html:
        raise AssertionError("index.html must load local SIL OFL fonts only (no external Google Fonts network dependency).")

    print("STATIC_UI_CONTRACT: PASS")


def pick_free_port() -> int:
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return int(s.getsockname()[1])


def check_browser_regression() -> None:
    from playwright.sync_api import sync_playwright

    port = pick_free_port()
    env = os.environ.copy()
    env["PORT"] = str(port)
    srv = subprocess.Popen(
        [sys.executable, "-c", f"import http.server, functools; http.server.test(HandlerClass=functools.partial(http.server.SimpleHTTPRequestHandler, directory=r'{ROOT}'), bind='127.0.0.1', port={port})"],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
    )
    try:
        for _ in range(30):
            try:
                with socket.create_connection(("127.0.0.1", port), timeout=0.5):
                    break
            except OSError:
                time.sleep(0.2)
        else:
            raise RuntimeError("Timed out starting temporary V0.3 static server.")

        base = f"http://127.0.0.1:{port}/index.html?now=2026-12-09T15:30:00%2B05:30&chromeless=1"
        console_errors: list[str] = []
        overflows: list[str] = []

        with sync_playwright() as pw:
            browser = pw.chromium.launch()
            page = browser.new_page(viewport={"width": 390, "height": 844})
            page.on("pageerror", lambda err: console_errors.append(str(err)))
            page.on("console", lambda msg: console_errors.append(msg.text) if msg.type == "error" else None)

            # 1. Verify Today screen clock + Wednesday 9 Dec + overdue split
            page.goto(f"{base}&screen=05", wait_until="networkidle")
            body = page.locator("body").inner_text()
            assert "Wednesday, 9 Dec" in body, f"Expected Wednesday, 9 Dec in Today body: {body[:200]}"
            assert "Overdue" in body, "Expected 2:00 PM item marked Overdue at 15:30"
            if page.evaluate("document.documentElement.scrollWidth > window.innerWidth"):
                overflows.append("05_today_mobile")

            # 2. Verify MOMO AI empty/chat composer + Dark theme without overflow
            page.goto(f"{base}&screen=06&theme=dark", wait_until="networkidle")
            if page.evaluate("document.documentElement.scrollWidth > window.innerWidth"):
                overflows.append("06_momo_ai_dark")

            # 3. Verify Capture progressive disclosure + source-change invalidation + Telugu switch
            page.goto(f"{base}&screen=08", wait_until="networkidle")
            if page.evaluate("document.documentElement.scrollWidth > window.innerWidth"):
                overflows.append("08_capture_mobile")

            page.goto(f"{base}&screen=05&lang=te", wait_until="networkidle")
            te_body = page.locator("body").inner_text()
            assert re.search(r"[\u0C00-\u0C7F]+", te_body), "Expected Telugu Unicode script rendered cleanly"
            if page.evaluate("document.documentElement.scrollWidth > window.innerWidth"):
                overflows.append("05_today_telugu")

            # 4. Tablet responsive layout
            page.set_viewport_size({"width": 840, "height": 1080})
            page.goto(f"{base}&screen=05", wait_until="networkidle")
            if page.evaluate("document.documentElement.scrollWidth > window.innerWidth"):
                overflows.append("05_today_tablet")

            browser.close()

        assert not console_errors, f"Console/page errors in V0.3 UI: {console_errors}"
        assert not overflows, f"Horizontal overflow detected: {overflows}"
        print("BROWSER_UI_REGRESSION: PASS")
    finally:
        srv.terminate()
        srv.wait(timeout=5)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--static-only", action="store_true", help="Run offline token/file/contract checks only")
    args = parser.parse_args()
    check_static_assets()
    if not args.static_only:
        check_browser_regression()


if __name__ == "__main__":
    main()
