-- ============================================================
-- MyDHR FDE 培训轻量级全栈脚手架 - 标准数据库 Schema (SQLite / MySQL 通用)
-- 包含：系统权限与菜单、组织与人员主数据、五位一体元数据、字典中心、示范业务表
-- ============================================================

-- 0. 租户表 (sys_tenant)
CREATE TABLE IF NOT EXISTS sys_tenant (
  tenant_id VARCHAR(20) NOT NULL PRIMARY KEY,
  tenant_name VARCHAR(100) NOT NULL,
  status CHAR(1) DEFAULT '0',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 1. 组织部门表 (sys_dept)
CREATE TABLE IF NOT EXISTS sys_dept (
  dept_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  parent_id BIGINT NOT NULL DEFAULT 0,
  ancestors VARCHAR(500) DEFAULT '0',
  dept_name VARCHAR(100) NOT NULL,
  dept_code VARCHAR(50) NOT NULL,
  order_num INT DEFAULT 0,
  status CHAR(1) DEFAULT '0',
  del_flag CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. 用户表 (sys_user)
CREATE TABLE IF NOT EXISTS sys_user (
  user_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  dept_id BIGINT NOT NULL,
  user_name VARCHAR(50) NOT NULL,
  nick_name VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL,
  status CHAR(1) DEFAULT '0',
  del_flag CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 3. 角色表 (sys_role)
-- data_scope: 1=全部数据权限, 2=自定义数据权限, 3=本部门数据权限, 4=本部门及以下数据权限, 5=仅本人数据权限
CREATE TABLE IF NOT EXISTS sys_role (
  role_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  role_name VARCHAR(50) NOT NULL,
  role_key VARCHAR(50) NOT NULL,
  data_scope CHAR(1) NOT NULL DEFAULT '4',
  status CHAR(1) DEFAULT '0',
  del_flag CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 4. 用户和角色关联表 (sys_user_role)
CREATE TABLE IF NOT EXISTS sys_user_role (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id)
);

-- 5. 角色和部门关联表 (sys_role_dept，用于自定义数据权限)
CREATE TABLE IF NOT EXISTS sys_role_dept (
  role_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, dept_id)
);

-- 6. 菜单权限表 (sys_menu)
CREATE TABLE IF NOT EXISTS sys_menu (
  menu_id BIGINT NOT NULL PRIMARY KEY,
  menu_name VARCHAR(50) NOT NULL,
  parent_id BIGINT DEFAULT 0,
  order_num INT DEFAULT 0,
  path VARCHAR(200) DEFAULT '',
  component VARCHAR(255) DEFAULT NULL,
  menu_type CHAR(1) DEFAULT 'C', -- M目录 C菜单 F按钮
  visible CHAR(1) DEFAULT '0',
  status CHAR(1) DEFAULT '0',
  perms VARCHAR(100) DEFAULT NULL,
  icon VARCHAR(100) DEFAULT 'tabler-file',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 7. 角色和菜单关联表 (sys_role_menu)
CREATE TABLE IF NOT EXISTS sys_role_menu (
  role_id BIGINT NOT NULL,
  menu_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, menu_id)
);

-- 8. 人员主数据表 (org_person - PEO/EMP 核心主表)
CREATE TABLE IF NOT EXISTS org_person (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_no VARCHAR(50) NOT NULL,
  emp_name VARCHAR(100) NOT NULL,
  dept_id BIGINT NOT NULL,
  position_name VARCHAR(100) DEFAULT '',
  status CHAR(1) DEFAULT '0',
  del_flag CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 8.1 职位主数据表 (org_position)
CREATE TABLE IF NOT EXISTS org_position (
  position_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  dept_id BIGINT NOT NULL,
  position_code VARCHAR(50) NOT NULL,
  position_name VARCHAR(100) NOT NULL,
  business_line VARCHAR(50) DEFAULT '',
  important_post CHAR(1) DEFAULT '0', -- 1=重要岗位 0=一般岗位
  status CHAR(1) DEFAULT '0',
  del_flag CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 8.2 员工任职关系表 (emp_assignment - 支持一人多岗、主兼职、生效起止日)
CREATE TABLE IF NOT EXISTS emp_assignment (
  assignment_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  position_id BIGINT NOT NULL,
  assignment_kind VARCHAR(20) NOT NULL DEFAULT 'PRIMARY', -- PRIMARY=主职, SECONDARY=兼职
  start_date VARCHAR(20) NOT NULL,
  end_date VARCHAR(20) DEFAULT NULL,
  status CHAR(1) DEFAULT '0', -- 0=在任 1=离任
  del_flag CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 9. 五位一体元数据：实体登记表 (sys_entity)
CREATE TABLE IF NOT EXISTS sys_entity (
  entity_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  entity_code VARCHAR(100) NOT NULL,
  entity_name VARCHAR(100) NOT NULL,
  entity_tablename VARCHAR(100) NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 10. 五位一体元数据：字段定义表 (sys_field)
CREATE TABLE IF NOT EXISTS sys_field (
  field_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  entity_id BIGINT NOT NULL,
  field_tablename VARCHAR(100) NOT NULL,
  field_china_name VARCHAR(100) NOT NULL,
  prop_name VARCHAR(100) NOT NULL,
  control_type VARCHAR(50) NOT NULL DEFAULT 'text', -- text, select, date, datetime, number, textarea
  dict_code VARCHAR(100) DEFAULT NULL,
  field_is_null INT NOT NULL DEFAULT 1, -- 0必填 1可空
  encrypted CHAR(1) NOT NULL DEFAULT 'N',
  sort_order INT DEFAULT 0
);

-- 11. 五位一体元数据：字段多语言表 (field_i18n)
CREATE TABLE IF NOT EXISTS field_i18n (
  id BIGINT NOT NULL PRIMARY KEY,
  field_id BIGINT NOT NULL,
  lang VARCHAR(20) NOT NULL, -- zh_CN, en_US
  label VARCHAR(200) NOT NULL
);

-- 12. 五位一体元数据：字段角色权限表 (sys_field_role)
-- form_column_type: 0=隐藏(HIDDEN), 1=读写(EDIT), 2=只读(READONLY), 3=脱敏只读(MASKED)
CREATE TABLE IF NOT EXISTS sys_field_role (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  role_id BIGINT NOT NULL,
  entity_id BIGINT NOT NULL,
  field_id BIGINT NOT NULL,
  form_column_type INT NOT NULL DEFAULT 1
);

-- 13. 数据字典类型表 (sys_dict_type)
CREATE TABLE IF NOT EXISTS sys_dict_type (
  dict_id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  dict_name VARCHAR(100) NOT NULL,
  dict_type VARCHAR(100) NOT NULL,
  status CHAR(1) DEFAULT '0'
);

-- 14. 数据字典数据表 (sys_dict_data)
CREATE TABLE IF NOT EXISTS sys_dict_data (
  dict_code BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  dict_sort INT DEFAULT 0,
  dict_label VARCHAR(100) NOT NULL,
  dict_value VARCHAR(100) NOT NULL,
  dict_type VARCHAR(100) NOT NULL,
  list_class VARCHAR(50) DEFAULT 'primary',
  status CHAR(1) DEFAULT '0'
);

-- 15. 示范业务表：员工技能证书台账 (emp_certificate)
CREATE TABLE IF NOT EXISTS emp_certificate (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  cert_name VARCHAR(120) NOT NULL,
  cert_type VARCHAR(50) NOT NULL,
  cert_no VARCHAR(80) NOT NULL,
  issue_date VARCHAR(20) NOT NULL,
  expire_date VARCHAR(20) DEFAULT NULL,
  cert_status VARCHAR(20) NOT NULL DEFAULT 'VALID',
  remark VARCHAR(500) DEFAULT NULL,
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);

-- ============================================================
-- 16. 考勤模块：考勤规则配置表 (att_rule)
-- ============================================================
CREATE TABLE IF NOT EXISTS att_rule (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  dept_id BIGINT NOT NULL,
  rule_name VARCHAR(100) NOT NULL,
  work_start_time VARCHAR(10) NOT NULL,
  work_end_time VARCHAR(10) NOT NULL,
  late_grace_minutes INT DEFAULT 5,
  early_grace_minutes INT DEFAULT 5,
  status CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);

-- 17. 考勤模块：打卡记录表 (att_clock_record)
CREATE TABLE IF NOT EXISTS att_clock_record (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  work_date VARCHAR(20) NOT NULL,
  clock_time VARCHAR(30) NOT NULL,
  clock_type VARCHAR(20) NOT NULL,
  clock_status VARCHAR(20) NOT NULL,
  device_name VARCHAR(80) DEFAULT '',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);

-- 18. 考勤模块：请假/加班申请表 (att_apply_record)
CREATE TABLE IF NOT EXISTS att_apply_record (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  apply_type VARCHAR(20) NOT NULL,
  start_time VARCHAR(30) NOT NULL,
  end_time VARCHAR(30) NOT NULL,
  duration_hours REAL NOT NULL,
  approval_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  reason VARCHAR(300) DEFAULT '',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);

-- ============================================================
-- 19. 薪酬模块：薪资项目字典表 (pay_salary_item)
-- ============================================================
CREATE TABLE IF NOT EXISTS pay_salary_item (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  item_code VARCHAR(50) NOT NULL,
  item_name VARCHAR(100) NOT NULL,
  item_category VARCHAR(30) NOT NULL,
  taxable CHAR(1) NOT NULL DEFAULT 'Y',
  sort_order INT DEFAULT 0,
  status CHAR(1) DEFAULT '0',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);

-- 20. 薪酬模块：员工基础薪资档案表 (pay_emp_profile)
CREATE TABLE IF NOT EXISTS pay_emp_profile (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  base_salary REAL NOT NULL,
  post_allowance REAL DEFAULT 0,
  effective_date VARCHAR(20) NOT NULL,
  pay_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  remark VARCHAR(300) DEFAULT '',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);

-- 21. 薪酬模块：定调薪记录台账表 (pay_adjust_record)
CREATE TABLE IF NOT EXISTS pay_adjust_record (
  id BIGINT NOT NULL PRIMARY KEY,
  tenant_id VARCHAR(20) NOT NULL DEFAULT '000000',
  emp_id BIGINT NOT NULL,
  dept_id BIGINT NOT NULL,
  adjust_type VARCHAR(30) NOT NULL,
  before_amount REAL NOT NULL,
  after_amount REAL NOT NULL,
  effective_date VARCHAR(20) NOT NULL,
  approval_status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
  reason VARCHAR(300) DEFAULT '',
  create_dept BIGINT DEFAULT 100,
  create_by BIGINT DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_by BIGINT DEFAULT 1,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  del_flag CHAR(1) DEFAULT '0'
);
