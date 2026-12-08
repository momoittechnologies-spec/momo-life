"""Loopback-only preview server for MOMO Life V0.3 refined visual prototype."""
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import argparse

REPO_ROOT = Path(__file__).resolve().parents[2]


class PrototypeHandler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(REPO_ROOT), **kwargs)

    def end_headers(self):
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        super().end_headers()

    def log_message(self, fmt, *args):
        pass


def main():
    parser = argparse.ArgumentParser(description="Serve MOMO Life V0.3 visual prototype locally.")
    parser.add_argument("--port", type=int, default=8781)
    args = parser.parse_args()
    server = ThreadingHTTPServer(("127.0.0.1", args.port), PrototypeHandler)
    url = f"http://127.0.0.1:{server.server_port}/design/prototype-v0.3/index.html"
    print(f"MOMO Life V0.3 Visual Prototype (loopback only): {url}", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
