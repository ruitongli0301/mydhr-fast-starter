---
type: rule
description: 测试数据库连接配置与真实库探针规范。
update: 2026-08-31
---

# 测试数据库连接与探测规范 (Database Connection & Probe)

## 1. 测试库连接信息

```yaml
spring:
  datasource:
    url: jdbc:mysql://192.168.3.163:9896/dhr-ai?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&autoReconnect=true&rewriteBatchedStatements=true
    username: root
    password: myDHR2023.COM
    driverClassName: com.mysql.cj.jdbc.Driver
    type: com.alibaba.druid.pool.DruidDataSource
```

## 2. 数据库设计与建表前置检查 SOP
在进行任何新表设计、修改 DDL 或排查字段前，必须执行以下前置检查：
1. **真实库探针 (Live DB Probe)**：主动连接 `192.168.3.163:9896/dhr-ai`，执行 `SHOW TABLES LIKE 'xxx_%'` 查询相关表是否已存在。
2. **表结构与字段比对**：查询现有表 `DESCRIBE table_name;`，避免重复定义字段或类型不兼容。
3. **实体元数据查询**：查询 `sys_entity` 和 `sys_entity_field` 表中是否已注册对应实体（如 `cert_template`, `cert_application`, `emp_salary` 等），提取 `entity_code` 和字段元数据配置。
