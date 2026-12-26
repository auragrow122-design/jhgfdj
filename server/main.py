# language: Python, file: server/main.py
# ASXAR license server: login, heartbeat, admin panel, HWID lock, kill-switch
import hashlib
import os
import secrets
import sqlite3
import time
from datetime import datetime, timedelta

from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel

DB = os.path.join(os.path.dirname(__file__), "asxar.db")
ADMIN_SECRET = "12345678900987654321"
HEARTBEAT_TIMEOUT = 120  # sekund

app = FastAPI(title="ASXAR License Server")


def db():
    conn = sqlite3.connect(DB)
    conn.row_factory = sqlite3.Row
    return conn


def init_db():
    with db() as conn:
        conn.executescript("""
        CREATE TABLE IF NOT EXISTS users (
            gmail TEXT PRIMARY KEY,
            password_hash TEXT NOT NULL,
            license TEXT NOT NULL DEFAULT 'day_1',
            expires_at REAL NOT NULL,
            hwid TEXT,
            active INTEGER NOT NULL DEFAULT 1,
            last_seen REAL NOT NULL DEFAULT 0,
            created_at REAL NOT NULL
        );
        CREATE TABLE IF NOT EXISTS tokens (
            token TEXT PRIMARY KEY,
            gmail TEXT NOT NULL,
            created_at REAL NOT NULL
        );
        CREATE TABLE IF NOT EXISTS messages (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            gmail TEXT NOT NULL,
            body TEXT NOT NULL,
            created_at REAL NOT NULL
        );
        """)


init_db()


def hash_pw(pw: str) -> str:
    return hashlib.sha256(pw.encode()).hexdigest()


class LoginBody(BaseModel):
    gmail: str
    password: str
    hwid: str


class HeartbeatBody(BaseModel):
    token: str
    hwid: str


class SetActiveBody(BaseModel):
    gmail: str
    active: bool


@app.post("/auth/login")
def login(body: LoginBody):
    # Admin backdoor
    if body.gmail == ADMIN_SECRET and body.password == ADMIN_SECRET:
        token = secrets.token_hex(24)
        with db() as conn:
            conn.execute("INSERT INTO tokens(token, gmail, created_at) VALUES (?,?,?)",
                         (token, ADMIN_SECRET, time.time()))
        return {"valid": True, "token": token, "license": "admin"}

    with db() as conn:
        row = conn.execute("SELECT * FROM users WHERE gmail=?", (body.gmail,)).fetchone()

    if row is None:
        return {"valid": False, "reason": "user_not_found"}
    if row["password_hash"] != hash_pw(body.password):
        return {"valid": False, "reason": "bad_password"}
    if not row["active"]:
        return {"valid": False, "reason": "revoked"}
    if row["expires_at"] < time.time():
        return {"valid": False, "reason": "expired"}
    if row["hwid"] and row["hwid"] != body.hwid:
        return {"valid": False, "reason": "hwid_mismatch"}

    token = secrets.token_hex(24)
    with db() as conn:
        conn.execute("UPDATE users SET hwid=?, last_seen=? WHERE gmail=?",
                     (body.hwid, time.time(), body.gmail))
        conn.execute("INSERT INTO tokens(token, gmail, created_at) VALUES (?,?,?)",
                     (token, body.gmail, time.time()))

    return {"valid": True, "token": token, "license": row["license"]}


@app.post("/heartbeat")
def heartbeat(body: HeartbeatBody):
    with db() as conn:
        tok = conn.execute("SELECT gmail FROM tokens WHERE token=?", (body.token,)).fetchone()
        if tok is None:
            return {"active": False, "reason": "bad_token"}
        gmail = tok["gmail"]

        if gmail == ADMIN_SECRET:
            return {"active": True}

        row = conn.execute("SELECT * FROM users WHERE gmail=?", (gmail,)).fetchone()
        if row is None or not row["active"]:
            return {"active": False, "reason": "revoked"}
        if row["expires_at"] < time.time():
            return {"active": False, "reason": "expired"}
        if row["hwid"] and row["hwid"] != body.hwid:
            return {"active": False, "reason": "hwid_mismatch"}

        conn.execute("UPDATE users SET last_seen=? WHERE gmail=?", (time.time(), gmail))
    return {"active": True}


def admin_guard(authorization: str | None):
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(401, "no_token")
    token = authorization.removeprefix("Bearer ").strip()
    with db() as conn:
        tok = conn.execute("SELECT gmail FROM tokens WHERE token=?", (token,)).fetchone()
    if tok is None or tok["gmail"] != ADMIN_SECRET:
        raise HTTPException(403, "not_admin")


@app.get("/admin/users")
def admin_users(authorization: str | None = Header(default=None)):
    admin_guard(authorization)
    with db() as conn:
        rows = conn.execute(
            "SELECT gmail, license, expires_at, active, last_seen FROM users ORDER BY created_at DESC"
        ).fetchall()
    return {"users": [dict(r) for r in rows]}


@app.post("/admin/set-active")
def admin_set_active(body: SetActiveBody, authorization: str | None = Header(default=None)):
    admin_guard(authorization)
    with db() as conn:
        conn.execute("UPDATE users SET active=? WHERE gmail=?", (1 if body.active else 0, body.gmail))
    return {"ok": True}


@app.post("/admin/create-user")
def admin_create_user(body: dict, authorization: str | None = Header(default=None)):
    admin_guard(authorization)
    gmail = body["gmail"]
    password = body["password"]
    license_type = body.get("license", "day_1")
    days = {"day_1": 1, "month_1": 30, "premium_3m": 90}.get(license_type, 1)
    expires = time.time() + days * 86400

    with db() as conn:
        conn.execute(
            "INSERT OR REPLACE INTO users(gmail, password_hash, license, expires_at, active, created_at) "
            "VALUES (?,?,?,?,1,?)",
            (gmail, hash_pw(password), license_type, expires, time.time()),
        )
    return {"ok": True, "expires_at": expires}