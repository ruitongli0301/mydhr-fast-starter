"""Offline example only. No network or production credentials."""
import argparse
import json
import re
import shutil
import sys
from datetime import date
from pathlib import Path

ASSETS = Path(__file__).resolve().parent.parent / "assets"


def ensure(condition, message):
    if not condition:
        raise ValueError(message)


def identifier(value):
    return isinstance(value, str) and re.fullmatch(r"[A-Za-z][A-Za-z0-9_]*", value)


def check(path):
    data = json.loads(path.read_text(encoding="utf-8"))
    ensure(isinstance(data, dict), "需要 JSON 对象")
    entity = data["entity"]
    ensure(identifier(entity) and "_" not in entity, "本示例要求单段实体编码")
    ensure(identifier(data["table"]), "表名无效")
    for k in ("source", "version"):
        ensure(isinstance(data[k], str) and data[k].strip(), "缺少 " + k)
    ensure(isinstance(data["dictionaries"], dict), "字典清单无效")
    ensure(isinstance(data["fields"], list) and data["fields"], "字段清单为空")
    seen, cols, rows = set(), set(), []
    pairs = {"reference": "id", "select": "string", "text": "string",
             "date": "date", "number": "decimal"}
    for i, f in enumerate(data["fields"], 1):
        def require(ok, reason):
            ensure(ok, f"字段 {i} {reason}")
        require(isinstance(f, dict), "格式错误")
        require(identifier(f["fieldTablename"]), "编码无效")
        prefix, sep, column = f["fieldTablename"].partition("_")
        require(prefix == entity and sep and identifier(column), "前缀或列名错误")
        require(column == f["column"] and column.lower() not in cols, "列名冲突或不匹配")
        name = f["entityField"]
        require(identifier(name) and name.lower() not in seen, "重复或无效属性")
        require(all(f[k] == name for k in ("bo", "vo", "ts")), "层间名称不一致")
        require(isinstance(f["fieldChinaName"], str) and f["fieldChinaName"].strip(), "缺少标签")
        require(type(f["fieldIsNull"]) is int and f["fieldIsNull"] in (0, 1), "可空标志错误")
        require(f["controlType"] in pairs and pairs[f["controlType"]] == f["type"], "控件类型不符")
        if f["controlType"] == "select" or f["dictCode"] is not None:
            require(identifier(f["dictCode"]), "字典编码无效")
            opts = data["dictionaries"].get(f["dictCode"])
            require(isinstance(opts, list) and opts and all(isinstance(x, str) and x.strip() for x in opts)
                    and len(opts) == len(set(opts)), "字典缺失或值无效")
        require(f["encrypted"] in ("Y", "N") and f["exposure"] in ("plain", "masked", "hidden"), "敏感策略未定义")
        require(f["encrypted"] != "Y" or f["exposure"] != "plain", "敏感字段不得明文输出")
        seen.add(name.lower())
        cols.add(column.lower())
        rows.append(f"{column} -> {name} ({f['type']}, {f['exposure']})")
    print("\n".join(rows))
    print(f"PASS 业务字段静态核对 {len(rows)} 项，未连接实际元数据服务")


def sample():
    # Tenant, assignment, employee, org, position, inclusive start, exclusive end.
    return [
        ("T1", "A1", "E1", "O1", "P1", "2026-01-01", None),
        ("T1", "A2", "E1", "O2", "P2", "2026-02-01", None),
        ("T1", "A3", "E2", "O1", "P1", "2026-01-01", "2026-06-30"),
        ("T1", "A4", "E3", "O1", "P1", "2026-07-01", None),
        ("T2", "A5", "E4", "O1", "P1", "2026-02-01", None),
    ]


def allowed(session, decision, action, day, requested=None):
    # Simplified synthetic decision, scoped to one subject and one action.
    if not session or not decision or session.get("active") is not True:
        return []
    uid, tenant = session.get("user"), session.get("tenant")
    if not uid or not tenant or decision.get("subject") != (tenant, uid):
        return []
    if decision.get("action") != action or decision.get("allow") is not True:
        return []
    if not isinstance(decision.get("scope"), list) or not isinstance(decision.get("read"), list):
        return []
    if "assignmentId" not in decision["read"]:
        return []
    scope = set(decision["scope"])
    if requested is not None:
        scope.intersection_update(requested)
    positions = {("T1", "P1"): "O1", ("T1", "P2"): "O2", ("T2", "P1"): "O1"}
    rows = []
    for t, aid, eid, org, pos, start, end in sample():
        if t != tenant or org not in scope or positions.get((t, pos)) != org:
            continue
        if date.fromisoformat(start) <= day and (end is None or day < date.fromisoformat(end)):
            kind = {"A1": "primary", "A2": "secondary", "A3": "primary", "A4": "primary", "A5": "primary"}
            row = dict(assignmentId=aid, employeeId=eid, orgId=org, positionId=pos, kind=kind[aid])
            rows.append({k: v for k, v in row.items() if k in decision.get("read", ())})
    return rows


def reviewed(user, policy, day, store):
    rows = allowed(user, policy, "list", day)
    if rows and "resultCode" in policy["read"]:
        for row in rows:
            key = (user["tenant"], row["assignmentId"], day.isoformat())
            row["resultCode"] = store.get(key)
    return rows


def register(session, policy, body, store, request_id):
    keys = {"assignmentId", "asOf", "resultCode"}
    if not request_id or not policy or not isinstance(policy.get("write"), list) or set(body) != keys or not keys.issubset(policy.get("write", ())):
        return "deny"
    if body["resultCode"] not in ("OK", "CHECK"):
        return "deny"
    rows = allowed(session, policy, "add", date.fromisoformat(body["asOf"]))
    if not any(r.get("assignmentId") == body["assignmentId"] for r in rows):
        return "deny"
    key = (session["tenant"], body["assignmentId"], body["asOf"])
    replay = ("request", session["tenant"], session["user"], request_id)
    payload = (key, body["resultCode"])
    if replay in store:
        return "repeat" if store[replay] == payload else "conflict"
    if key in store:
        return "conflict"
    store[replay] = payload
    store[key] = body["resultCode"]
    return "created"


def demo():
    user = dict(tenant="T1", user="U1", active=True)
    grant = dict(subject=("T1", "U1"), action="list", allow=True, scope=["O1"],
                 read=["assignmentId", "employeeId", "orgId", "positionId", "kind"])
    day = date(2026, 6, 30)
    def query(p=grant, who=user, action="list", scope=None, when=day):
        return allowed(who, p, action, when, scope)
    both = query(dict(grant, scope=["O1", "O2"]))
    rows = query()
    body = dict(assignmentId="A1", asOf=day.isoformat(), resultCode="OK")
    add = dict(grant, action="add", write=list(body))
    store = {}
    cases = [
        ("仅 O1 可见，职位匹配", rows == [dict(assignmentId="A1", employeeId="E1", orgId="O1", positionId="P1", kind="primary")]),
        ("只管兼职组织", [r["kind"] for r in query(dict(grant, scope=["O2"]))] == ["secondary"]),
        ("两条任职一名员工", len(both) == 2 and len({r["employeeId"] for r in both}) == 1),
        ("同组织编号隔离租户", all(r["assignmentId"] != "A5" for r in both)),
        ("截止日不含，开始日含", len(query(when=date(2026,6,29))) == 2 and
         {r["assignmentId"] for r in query(when=date(2026,7,1))} == {"A1", "A4"}),
        ("显式筛选不扩大权限", not query(scope=["O2"])),
        ("空范围", not query(dict(grant, scope=[]))),
        ("停用用户", not query(who=dict(user, active=False))),
        ("决策缺失", not query(None)),
        ("状态类型错误", not query(who=dict(user, active="false"))),
        ("字段决策缺失", not query({k:v for k,v in grant.items() if k != "read"})),
        ("身份不匹配", not query(who=dict(user, user="U2"))),
        ("无导出授权", not query(action="export")),
        ("字段裁剪", query(dict(grant, read=["assignmentId"])) == [{"assignmentId":"A1"}]),
        ("只读不可写", register(user, grant, body, store, "REQ1") == "deny"),
        ("跨组织写入", register(user, add, dict(body, assignmentId="A2"), store, "REQ1") == "deny"),
        ("失效任职", register(user, add, dict(body, assignmentId="A3"), store, "REQ1") == "deny"),
        ("禁止多余字段", register(user, add, dict(body, tenantId="T2"), store, "REQ1") == "deny"),
        ("写字段受限", register(user, dict(add, write=[]), body, store, "REQ1") == "deny"),
        ("登记", register(user, add, body, store, "REQ1") == "created"),
        ("防重复", register(user, add, body, store, "REQ1") == "repeat" and len(store) == 2),
        ("撤权后重放", register(user, dict(add, allow=False), body, store, "REQ1") == "deny"),
        ("新键重复登记", register(user, add, body, store, "REQ2") == "conflict"),
        ("授权回显", reviewed(user, dict(grant, read=grant["read"] + ["resultCode"]), day, store)[0]["resultCode"] == "OK"),
        ("无权不回显", "resultCode" not in reviewed(user, grant, day, store)[0]),
        ("同日不同结果冲突", register(user, add, dict(body, resultCode="CHECK"), store, "REQ1") == "conflict"),
    ]
    print("合成沙箱 | 2026-06-30 | O1", json.dumps(rows, ensure_ascii=False))
    for title, ok in cases:
        print("PASS" if ok else "FAIL", title)
    ensure(all(ok for _, ok in cases), "演练失败")
    print(f"PASS {len(cases)} 个沙箱断言。未调用正式服务。")


def init(dest):
    targets = {"case.md": "docs/需求与方案.md", "spec.md": "docs/工作单.md",
               "review.json": "contracts/review.json", "bindings.json": "contracts/bindings.json"}
    dest.mkdir(parents=True, exist_ok=False)
    for src, dst in targets.items():
        (dest / dst).parent.mkdir(exist_ok=True)
        shutil.copyfile(ASSETS / src, dest / dst)
    (dest / "tasks").mkdir()
    tasks = [("映射与沙箱", [], "R1"), ("授权列表", ["T01"], "R1"),
             ("登记核验", ["T02"], "R2"), ("门户与验收", ["T02", "T03"], "R3"),
             ("问数契约", ["T02"], "R4")]
    records = [dict(id=f"T{i:02}", title=name, depends=deps, requirement=req,
                    status="pending" if i == 1 else "blocked", evidence=[])
               for i, (name, deps, req) in enumerate(tasks, 1)]
    (dest / "tasks/state.json").write_text(json.dumps(records, ensure_ascii=False, indent=2), encoding="utf-8")
    print("已创建演练工程（文档、契约、任务），实际接口待核对。")


def main():
    parser = argparse.ArgumentParser(description="HR CCPM 离线演练")
    sub = parser.add_subparsers(dest="cmd", required=True)
    sub.add_parser("check").add_argument("file", type=Path)
    sub.add_parser("demo")
    sub.add_parser("init").add_argument("dest", type=Path)
    args = parser.parse_args()
    if args.cmd == "demo":
        demo()
    elif args.cmd == "init":
        init(args.dest)
    else:
        check(args.file)


if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, KeyError, TypeError) as exc:
        print("BLOCKED", exc, file=sys.stderr)
        sys.exit(1)
