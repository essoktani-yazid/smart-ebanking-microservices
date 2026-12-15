#!/usr/bin/env python3
"""Serveur Bot API local pour exercer le vrai transport Telegram du bot E-Bank."""

import json
import time
from collections import deque
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from threading import Condition
from urllib.parse import parse_qs, urlsplit

USERS = {
    61001: {"id": 61001, "first_name": "Nadia", "is_bot": False},
    61002: {"id": 61002, "first_name": "Youssef", "is_bot": False},
}
BOT = {"id": 100000, "first_name": "E-Bank Crédit", "username": "EbankCreditDemoBot", "is_bot": True}
UPDATES = deque(maxlen=200)
MESSAGES = {user_id: deque(maxlen=50) for user_id in USERS}
EVENT = Condition()
HTML = Path(__file__).with_name("telegram-demo.html")


class TelegramDemo(BaseHTTPRequestHandler):
    def reply(self, result, status=200):
        payload = json.dumps(result, ensure_ascii=False).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(payload)

    def body(self):
        raw = self.rfile.read(int(self.headers.get("Content-Length", "0")))
        if not raw:
            return {}
        if "application/json" in self.headers.get("Content-Type", ""):
            return json.loads(raw)
        return {key: values[-1] for key, values in parse_qs(raw.decode()).items()}

    def do_GET(self):
        route = urlsplit(self.path)
        if route.path == "/":
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.end_headers()
            self.wfile.write(HTML.read_bytes())
        elif route.path == "/messages":
            user = int(parse_qs(route.query).get("user", [61001])[0])
            with EVENT:
                self.reply(list(MESSAGES.get(user, [])))
        else:
            self.bot_api(route.path, {key: values[-1] for key, values in parse_qs(route.query).items()})

    def do_POST(self):
        route = urlsplit(self.path)
        body = self.body()
        if route.path == "/messages":
            expected_origin = "http://" + self.headers["Host"]
            if self.headers.get("Origin") != expected_origin:
                return self.reply({"error": "Origine différente"}, 403)
            user_id, text = int(body["user"]), str(body["text"]).strip()
            if user_id not in USERS or not 0 < len(text) <= 4096:
                return self.reply({"error": "Message invalide"}, 400)
            with EVENT:
                update_id = UPDATES[-1]["update_id"] + 1 if UPDATES else 1
                update = self.message(user_id, USERS[user_id], text, update_id)
                UPDATES.append({"update_id": update_id, "message": update})
                display = "/lier [code masqué]" if text.lower().startswith("/lier ") else text
                MESSAGES[user_id].append({"sender": "Vous", "text": display})
                EVENT.notify_all()
            return self.reply({"ok": True})
        self.bot_api(route.path, body)

    def bot_api(self, path, params):
        if not path.startswith("/bot100000:local-demo/"):
            return self.reply({"ok": False, "description": "Route inconnue"}, 404)
        method = path.rsplit("/", 1)[-1].lower()
        if method == "getupdates":
            offset = int(params.get("offset", 0))
            with EVENT:
                EVENT.wait_for(lambda: UPDATES and UPDATES[-1]["update_id"] >= offset, timeout=2)
                result = [update for update in UPDATES if update["update_id"] >= offset]
        elif method == "sendmessage":
            user_id, text = int(params["chat_id"]), str(params["text"])
            with EVENT:
                MESSAGES[user_id].append({"sender": "Bot E-Bank", "text": text})
                result = self.message(user_id, BOT, text, len(MESSAGES[user_id]))
        elif method == "getme":
            result = BOT
        elif method in {"deletewebhook", "sendchataction"}:
            result = True
        else:
            return self.reply({"ok": False, "description": "Méthode inconnue"}, 404)
        self.reply({"ok": True, "result": result})

    @staticmethod
    def message(chat_id, sender, text, message_id):
        return {
            "message_id": message_id, "date": int(time.time()), "from": sender, "text": text,
            "chat": {"id": chat_id, "type": "private", "first_name": USERS[chat_id]["first_name"]},
        }

    def log_message(self, _format, *_args):
        pass


if __name__ == "__main__":
    print("Simulateur Telegram local sur http://localhost:8078")
    ThreadingHTTPServer(("127.0.0.1", 8078), TelegramDemo).serve_forever()
