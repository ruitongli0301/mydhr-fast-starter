---
id: CAP-SYS-FIELD-META
name: 字段元数据与动态权限底座 (Field Metadata & Role Permission)
category: metadata / security
update: 2026-09-01
tags: [字段元数据, 字段权限, 动态控件, sys_entity, sys_field, sys_field_role, system/field/batch, Redis权限缓存]
---

# 能力名称: 字段元数据与动态权限底座

## 1. 核心定位与适用场景
- **解决什么问题**：统一管理实体的列级权限（隐藏/只读/编辑）、多语言标签和动态控件类型。
- **何时使用**：业务页面需要列级权限隔离、动态脱敏或由元数据驱动表单时。

---

## 2. 核心调用契约 (Contract)

- **前端批量请求**：`POST /system/field/batch` (入参: `string[]` 实体编码数组)
- **权限缓存键规范**：`000000:field_role_{roleId}_{entityId}` (存储在 Redis DB 0)

---

## 3. 黄金最小示例与赋权命令

```sql
-- 1. 注册实体
INSERT INTO sys_entity (entity_code, entity_name, tenant_id) VALUES ('cert_compliance_rule', '合规检测规则', '000000');

-- 2. 赋予超级管理员 (roleId: 1) 读写权限 (FORM_COLUMN_TYPE=1)
INSERT INTO sys_field_role (ROLE_ID, ENTITY_ID, FIELD_ID, FORM_COLUMN_TYPE, TENANT_ID)
SELECT '1', e.entity_id, f.field_id, 1, '000000'
FROM sys_entity e JOIN sys_field f ON e.entity_id = f.entity_id
WHERE e.entity_code = 'cert_compliance_rule';
```

```bash
# 3. 使用自动化探针工具一键赋权并清理 Redis 缓存:
python .ai-coding/scripts/db_probe.py grant --entity "cert_compliance_rule"
```
