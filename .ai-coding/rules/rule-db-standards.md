---
id: RULE-DB-STANDARDS
name: 数据库建表与实体 DDL 规范
category: database / ddl
update: 2026-08-28
tags: [建表, DDL, CREATE TABLE, 字段类型, 索引, TenantEntity, PEO, EMP, 表前缀, 驼峰命名]
---

# 规范名称: 数据库建表与实体 DDL 开发规范

## 1. 核心表命名与模块前缀规范
所有数据表名必须采用 **全小写字母 + 下划线**，且必须包含对应业务模块前缀：

| 业务模块 | 对应表前缀 | 示例 |
| :--- | :--- | :--- |
| **系统管理** | `sys_` | `sys_user`, `sys_dept`, `sys_dict_data` |
| **AI 聊天/对话** | `chat_` | `chat_session`, `chat_message` |
| **工作流** | `wf_` | `wf_process_instance`, `wf_task` |
| **招聘管理** | `rec_` | `rec_candidate`, `rec_job_post` |
| **入职管理** | `onb_` | `onb_material`, `onb_flow` |
| **薪酬管理** | `pay_` | `pay_salary_item`, `pay_report` |
| **考勤管理** | `att_` | `att_clock_record`, `att_holiday` |
| **组织管理** | `org_` | `org_position`, `org_bus_unit` |

---

## 2. PEO / EMP 人事主数据表防重约束 (极其重要)
> [!CAUTION]
> 当业务需求涉及 **“自然人、员工、雇佣关系、人员档案、员工档案、在职/离职、入职、用工、劳动合同、PEO、EMP”** 时：
> 1. **严禁私自新建同类人员表**，必须优先复用系统中现有的核心主数据表（`org_person`, `sys_user` 等）。
> 2. 若业务确实需要建立扩展子表，表名必须严格以 `PEO_` 或 `EMP_` 为前缀，并以外键关联已有主表 `id`。

---

## 3. 标准公共字段与 DDL 模板 (严格对齐 BaseEntity 源码事实)
> [!CAUTION]
> **底层 BaseEntity 实体字段类型对齐铁律 (Single Source of Truth)**：
> 在 Java 底座基类 `BaseEntity.java` 与 `TenantEntity.java` 中，`createDept`、`createBy`、`updateBy` 严格定义为数字类型 **`Long`**，且包含租户编号 `tenantId`！
> 1. **字段类型绝对对齐**：建表 DDL 中 `create_dept`、`create_by`、`update_by` 必须定义为 **`BIGINT`**（严禁写成 `VARCHAR`）；
> 2. **数据初始化严禁英文字符串**：默认值建议赋予合法数字 ID（如 `create_by DEFAULT 1`，`create_dept DEFAULT 100`）。在编写 SQL 脚本或 Python ETL 迁移数据时，**严禁向这三列写入英文字符串（如 `'system_migration'`、`'admin'` 等）**，否则 MyBatis-Plus 组装实体执行 `Long.parseLong` 将直接抛出运行时致命 `NumberFormatException`；
> 3. **必含 `create_dept` 字段**：所有继承 `TenantEntity` 的表必须物理包含 `create_dept BIGINT`，缺少该字段会导致 MyBatis-Plus 查询实体时报 `SQLSyntaxErrorException: Unknown column 'create_dept'`。

所有业务表必须包含以下 8 个标准公共/审计字段：

```sql
CREATE TABLE `sys_demo_item` (
  `id` BIGINT NOT NULL COMMENT '主键ID',
  `tenant_id` VARCHAR(20) DEFAULT '000000' COMMENT '租户编号',
  `item_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `item_code` VARCHAR(64) NOT NULL COMMENT '项目编码',
  `status` CHAR(1) DEFAULT '0' COMMENT '状态(0正常 1停用)',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_dept` BIGINT DEFAULT 100 COMMENT '创建部门ID',
  `create_by` BIGINT DEFAULT 1 COMMENT '创建人ID',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` BIGINT DEFAULT 1 COMMENT '更新人ID',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `del_flag` CHAR(1) DEFAULT '0' COMMENT '删除标志(0正常 1删除)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_item_code` (`tenant_id`, `item_code`),
  KEY `idx_item_name` (`item_name`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务示例表';
```

---

## 4. 字段下划线转驼峰分词边界规则 (MyBatis-Plus 对齐)
> [!WARNING]
> MyBatis-Plus 开启了下划线转驼峰映射。**规则是：仅以 `_` 作为分词边界**，`_` 后的首字母大写，其余全部小写。

| 数据库列名 | 正确 Java 字段名 | ❌ 常见错误写法 (严禁) | 说明 |
| :--- | :--- | :--- | :--- |
| `EMPID` | `empid` | `empId` | 无下划线，全部小写 |
| `EMP_ID` | `empId` | `empid` | `_` 后 `i` 大写 |
| `DATA_SOURCE` | `dataSource` | `datasource` | 标准分词 |
| `EMPTYPE` | `emptype` | `empType` | 无下划线，全部小写 |
| `BLOOD_TYPE` | `bloodType` | `bloodtype` | `_` 后 `t` 大写 |

---

## 5. 索引命名与设计规范
- **主键索引**：`PRIMARY KEY (id)`
- **唯一索引**：`UNIQUE KEY uk_{字段名} ({字段名})`（多租户表应带上 `tenant_id`，如 `uk_code (tenant_id, code)`）
- **普通索引**：`KEY idx_{字段名} ({字段名})`

---

## 6. 实体元数据五位一体设计与控件选型规范 (sys_entity / sys_field)
> [!IMPORTANT]
> 任何数据表与业务实体的落地，必须同步完成以下元数据闭环：
> 1. **实体注册 (`sys_entity`)**：登记 `ENTITY_CODE`、`ENTITY_NAME`、`ENTITY_TABLENAME`；
> 2. **字段元数据 (`sys_field`)**：
>    - **控件选型 (`CONTROL_TYPE`)**：
>      - `date`：纯日期，对应后端 VO `@JsonFormat(pattern = "yyyy-MM-dd")`；
>      - `datetime`：日期时间，对应后端 VO `@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")`；
>      - `select` / `radio`：必须显式绑定 `DICT_CODE`（优先复用系统现有字典）；
>      - `textarea`：文本域长文本；
>      - `text` / `number`：普通文本与数值；
> 3. **字段多语言 (`field_i18n`)**：每列必须物理写入 `zh_CN` 与 `en_US` 双语记录（保证 `POST /system/field/batch` 元数据与表头不为空）；
> 4. **字段权限初始化 (`sys_field_role`)**：超级管理员 (ROLE_ID=1) 必须默认赋予所有字段读写权限 (ISPOWER=1/2)，并刷新 Redis 缓存；
> 5. **字典中心对齐 (`sys_dict_type` / `sys_dict_data`)**：非系统内置字典必须物理写入字典类型与字典数据，禁止前端出现英文字典码裸露。

