"""Capture synthetic demo emails locally. This server never relays mail."""

import argparse
from email import policy
from email.parser import BytesParser
from pathlib import Path
import socketserver
import tempfile
import uuid


class CaptureHandler(socketserver.StreamRequestHandler):
    def reply(self, message):
        self.wfile.write((message + "\r\n").encode("ascii"))
        self.wfile.flush()

    def handle(self):
        self.connection.settimeout(30)
        self.reply("220 localhost demo SMTP")
        sender = False
        recipient = False
        while True:
            raw = self.rfile.readline(8192)
            if not raw:
                return
            command = raw.decode("ascii", errors="replace").strip()
            verb = command.split(" ", 1)[0].upper()
            if verb in ("EHLO", "HELO"):
                self.reply("250 localhost")
            elif verb == "MAIL" and command.upper().startswith("MAIL FROM:"):
                sender = True
                recipient = False
                self.reply("250 OK")
            elif verb == "RCPT" and sender:
                address = command.partition(":")[2].split(" ", 1)[0].strip("<>")
                if not address.lower().endswith(".test"):
                    self.reply("550 Only synthetic .test recipients are accepted")
                else:
                    recipient = True
                    self.reply("250 OK")
            elif verb == "DATA" and recipient:
                self.reply("354 End with a single dot")
                lines = []
                size = 0
                while True:
                    line = self.rfile.readline(65536)
                    if not line:
                        return
                    if line == b".\r\n":
                        break
                    if line.startswith(b".."):
                        line = line[1:]
                    size += len(line)
                    if size > 20 * 1024 * 1024:
                        self.reply("552 Message too large")
                        return
                    lines.append(line)
                data = b"".join(lines)
                message = BytesParser(policy=policy.default).parsebytes(data)
                path = self.server.output_dir / (str(uuid.uuid4()) + ".eml")
                path.write_bytes(data)
                print(f"Captured message with {len(list(message.iter_attachments()))} attachment(s): {path}", flush=True)
                sender = recipient = False
                self.reply("250 Message captured locally")
            elif verb == "RSET":
                sender = recipient = False
                self.reply("250 OK")
            elif verb == "NOOP":
                self.reply("250 OK")
            elif verb == "QUIT":
                self.reply("221 Bye")
                return
            else:
                self.reply("502 Command not supported")


class CaptureServer(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=1025)
    parser.add_argument("--out", type=Path, default=Path(tempfile.gettempdir()) / "feedback-demo-mail")
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=True)
    with CaptureServer(("127.0.0.1", args.port), CaptureHandler) as server:
        server.output_dir = args.out
        print(f"Local demo SMTP listening on 127.0.0.1:{args.port}. Captures: {args.out}", flush=True)
        server.serve_forever()


if __name__ == "__main__":
    main()
