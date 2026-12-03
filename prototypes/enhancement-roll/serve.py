"""Serve the enhancement roll prototype on http://127.0.0.1:<port>/ (default 8137).

Binds to the loopback address only, so nothing outside this machine can reach
it. The bind address is fixed on purpose; there is no option to widen it.

    python serve.py            # port 8137
    python serve.py 9000       # another port
"""

import functools
import http.server
import os
import sys

HOST = "127.0.0.1"
DEFAULT_PORT = 8137
ROOT = os.path.dirname(os.path.abspath(__file__))

CSP = (
    "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data: blob:; "
    "media-src 'self' data: blob:; connect-src 'self' data: blob:; font-src 'self'; "
    "object-src 'none'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'"
)


class Handler(http.server.SimpleHTTPRequestHandler):
    # Fixed types: on Windows the registry can map .js to text/plain.
    extensions_map = {
        "": "application/octet-stream",
        ".html": "text/html; charset=utf-8",
        ".js": "text/javascript; charset=utf-8",
        ".mjs": "text/javascript; charset=utf-8",
        ".css": "text/css; charset=utf-8",
        ".png": "image/png",
        ".ogg": "audio/ogg",
        ".json": "application/json",
        ".md": "text/plain; charset=utf-8",
        ".txt": "text/plain; charset=utf-8",
    }

    def end_headers(self):
        self.send_header("Cache-Control", "no-store")
        self.send_header("Content-Security-Policy", CSP)
        self.send_header("X-Content-Type-Options", "nosniff")
        super().end_headers()


class Server(http.server.ThreadingHTTPServer):
    # Phaser requests up to 32 files at once. With the default listen backlog of 5,
    # Windows refuses some of those connections (net::ERR_CONNECTION_REFUSED).
    request_queue_size = 64


def main():
    port = int(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_PORT
    handler = functools.partial(Handler, directory=ROOT)
    with Server((HOST, port), handler) as httpd:
        print(f"Enhancement roll prototype: http://{HOST}:{port}/  (loopback only, Ctrl+C to stop)")
        try:
            httpd.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == "__main__":
    main()
