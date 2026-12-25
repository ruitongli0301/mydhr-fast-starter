#!/usr/bin/env python3
"""db_probe.py - SQLite 轻量级数据库与五位一体元数据探针"""
import argparse
import json
import sqlite3
from pathlib import Path

DB_PATH = Path(__file__).resolve().parent.parent.parent / "data" / "mydhr_fde.db"


def get_conn():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn


def inspect_tables(pattern: str):
    with get_conn() as conn:
        rows = conn.execute(
            "SELECT name FROM sqlite_master WHERE type='table' AND name LIKE ? ORDER BY name",
            (pattern.replace("*", "%"),),
        ).fetchall()
        print(f"🔍 匹配表 ({len(rows)}): {[r['name'] for r in rows]}")


def inspect_entity(entity_code: str):
    with get_conn() as conn:
        ent = conn.execute("SELECT * FROM sys_entity WHERE entity_code = ?", (entity_code,)).fetchone()
        if not ent:
            print(f"❌ 未找到实体: {entity_code}")
            return
        fields = conn.execute(
            """SELECT f.prop_name, f.field_tablename, f.control_type, f.dict_code, f.field_is_null,
                      f.encrypted, COUNT(DISTINCT i.lang) AS i18n_count, COUNT(DISTINCT r.role_id) AS role_count
               FROM sys_field f
               LEFT JOIN field_i18n i ON i.field_id = f.field_id
               LEFT JOIN sys_field_role r ON r.field_id = f.field_id
               WHERE f.entity_id = ?
               GROUP BY f.field_id
               ORDER BY f.sort_order""",
            (ent["entity_id"],),
        ).fetchall()
        print(f"✅ 实体: {ent['entity_code']} ({ent['entity_name']}) -> 表 {ent['entity_tablename']}")
        print(json.dumps([dict(r) for r in fields], ensure_ascii=False, indent=2))


def grant_admin(entity_code: str):
    with get_conn() as conn:
        ent = conn.execute("SELECT entity_id, tenant_id FROM sys_entity WHERE entity_code = ?", (entity_code,)).fetchone()
        if not ent:
            raise SystemExit(f"❌ 未找到实体: {entity_code}")
        fields = conn.execute("SELECT field_id FROM sys_field WHERE entity_id = ?", (ent["entity_id"],)).fetchall()
        for idx, f in enumerate(fields, 1):
            conn.execute(
                """INSERT OR IGNORE INTO sys_field_role (id, tenant_id, role_id, entity_id, field_id, form_column_type)
                   VALUES (?, ?, 1, ?, ?, 1)""",
                (ent["entity_id"] * 10000 + idx, ent["tenant_id"], ent["entity_id"], f["field_id"]),
            )
        conn.commit()
        print(f"✅ 已为超级管理员 (role_id=1) 赋权实体 {entity_code} 共 {len(fields)} 个字段")


def main():
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="cmd", required=True)
    p_t = sub.add_parser("table")
    p_t.add_argument("--pattern", default="%")
    p_e = sub.add_parser("entity")
    p_e.add_argument("--code", required=True)
    p_g = sub.add_parser("grant")
    p_g.add_argument("--entity", required=True)
    args = parser.parse_args()
    if args.cmd == "table":
        inspect_tables(args.pattern)
    elif args.cmd == "entity":
        inspect_entity(args.code)
    elif args.cmd == "grant":
        grant_admin(args.entity)


if __name__ == "__main__":
    main()
