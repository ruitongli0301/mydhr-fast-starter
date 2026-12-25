#!/usr/bin/env python3
"""一键重置本地 SQLite 数据库 data/mydhr_fde.db 到培训初始态。"""
import sqlite3
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DB_PATH = ROOT / "data" / "mydhr_fde.db"
SCHEMA = ROOT / "sql" / "schema.sql"
SEED = ROOT / "sql" / "seed_data.sql"


def main():
    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    if DB_PATH.exists():
        DB_PATH.unlink()
    conn = sqlite3.connect(DB_PATH)
    conn.executescript(SCHEMA.read_text(encoding="utf-8"))
    conn.executescript(SEED.read_text(encoding="utf-8"))
    conn.commit()
    tables = [r[0] for r in conn.execute("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name").fetchall()]
    conn.close()
    print(f"✅ 已重置数据库: {DB_PATH}")
    print(f"📊 共初始化 {len(tables)} 张表: {', '.join(tables)}")


if __name__ == "__main__":
    main()
