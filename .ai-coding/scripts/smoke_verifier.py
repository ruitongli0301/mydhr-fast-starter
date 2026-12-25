#!/usr/bin/env python3
"""smoke_verifier.py - 五位一体元数据完整性核验（SQLite 版）"""
import argparse
import sqlite3
from pathlib import Path

DB_PATH = Path(__file__).resolve().parent.parent.parent / "data" / "mydhr_fde.db"


def verify(entity_code: str):
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    ent = conn.execute("SELECT * FROM sys_entity WHERE entity_code = ?", (entity_code,)).fetchone()
    assert ent, f"FAIL: sys_entity 缺少 {entity_code}"
    fields = conn.execute("SELECT * FROM sys_field WHERE entity_id = ?", (ent["entity_id"],)).fetchall()
    assert fields, f"FAIL: sys_field 缺少 {entity_code} 字段"

    errors = []
    for f in fields:
        langs = {r["lang"] for r in conn.execute("SELECT lang FROM field_i18n WHERE field_id = ?", (f["field_id"],))}
        if not {"zh_CN", "en_US"}.issubset(langs):
            errors.append(f"字段 {f['prop_name']} 缺少双语 field_i18n: {langs}")
        role1 = conn.execute(
            "SELECT 1 FROM sys_field_role WHERE entity_id = ? AND field_id = ? AND role_id = 1",
            (ent["entity_id"], f["field_id"]),
        ).fetchone()
        if not role1:
            errors.append(f"字段 {f['prop_name']} 未对超管赋权 (sys_field_role)")
        if f["dict_code"]:
            d = conn.execute("SELECT COUNT(*) AS cnt FROM sys_dict_data WHERE dict_type = ?", (f["dict_code"],)).fetchone()
            if d["cnt"] == 0:
                errors.append(f"字段 {f['prop_name']} 绑定的字典 {f['dict_code']} 在 sys_dict_data 中无数据")
    conn.close()
    if errors:
        raise SystemExit("❌ 五位一体核验失败:\n- " + "\n- ".join(errors))
    print(f"✅ PASS 五位一体元数据核验通过: {entity_code} ({len(fields)} 个字段，双语/权限/字典齐全)")


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--entity", required=True)
    verify(p.parse_args().entity)
