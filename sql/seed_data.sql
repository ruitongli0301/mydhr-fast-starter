-- ============================================================
-- MyDHR FDE 培训轻量级全栈脚手架 - 初始种子数据
-- ============================================================

-- 0. 租户初始化（工作台问候语将动态读取此处租户名称）
INSERT OR IGNORE INTO sys_tenant (tenant_id, tenant_name, status) VALUES
('000000', '亚派家人', '0');

-- 1. 组织部门 (总行 100 -> 滨江分行 101, 南湖分行 102)
INSERT OR IGNORE INTO sys_dept (dept_id, tenant_id, parent_id, ancestors, dept_name, dept_code, order_num, status) VALUES
(100, '000000', 0, '0', '总行人力资源部', 'O_HQ', 1, '0'),
(101, '000000', 100, '0,100', '滨江分行', 'O_BJ', 2, '0'),
(102, '000000', 100, '0,100', '南湖分行', 'O_NH', 3, '0');

-- 2. 测试账号 (明文演示密码均为 123456，生产环境应加密存储)
-- user_id=1: admin (集团超管，全部数据权限，全字段可读写)
-- user_id=2: bj_hrbp (滨江分行HRBP，仅滨江分行数据权限，证书编号脱敏/只读)
-- user_id=3: auditor (只读审计员，全部机构只读，无新增/修改/删除权限)
INSERT OR IGNORE INTO sys_user (user_id, tenant_id, dept_id, user_name, nick_name, password, status) VALUES
(1, '000000', 100, 'admin', '集团超管(陈总)', '123456', '0'),
(2, '000000', 101, 'bj_hrbp', '滨江HRBP(郭敏)', '123456', '0'),
(3, '000000', 100, 'auditor', '合规审计员(周亮)', '123456', '0');

-- 3. 角色定义
INSERT OR IGNORE INTO sys_role (role_id, tenant_id, role_name, role_key, data_scope, status) VALUES
(1, '000000', '超级管理员', 'admin', '1', '0'),
(2, '000000', '分支机构HRBP', 'branch_hrbp', '4', '0'),
(3, '000000', '只读审计员', 'readonly_auditor', '1', '0');

INSERT OR IGNORE INTO sys_user_role (user_id, role_id) VALUES
(1, 1),
(2, 2),
(3, 3);

-- 4. 菜单与按钮权限（初始化状态下保持空菜单，由现场 AI 按需挂载业务菜单）

-- 5. 人员主数据 (org_person)
INSERT OR IGNORE INTO org_person (id, tenant_id, emp_no, emp_name, dept_id, position_name, status) VALUES
(10001, '000000', 'EMP001', '林知远', 101, '授信审批经理', '0'),
(10002, '000000', 'EMP002', '沈思宁', 101, '风控合规专员', '0'),
(10003, '000000', 'EMP003', '顾清扬', 102, '零售客户经理', '0'),
(10004, '000000', 'EMP004', '陆明哲', 102, '反洗钱主管', '0'),
(10005, '000000', 'EMP005', '苏婉晴', 100, '总行合规总监', '0');

-- 5.1 职位主数据 (org_position)
INSERT OR IGNORE INTO org_position (position_id, tenant_id, dept_id, position_code, position_name, business_line, important_post, status) VALUES
(2001, '000000', 100, 'POS_HQ_CCO', '总行合规总监', '风险管理', '1', '0'),
(2002, '000000', 101, 'POS_BJ_CREDIT', '授信审批经理', '风险管理', '1', '0'),
(2003, '000000', 101, 'POS_BJ_RISK', '风控合规专员', '风险管理', '0', '0'),
(2004, '000000', 102, 'POS_NH_RETAIL', '零售客户经理', '零售金融', '0', '0'),
(2005, '000000', 102, 'POS_NH_AML', '反洗钱主管', '风险管理', '1', '0');

-- 5.2 员工任职关系 (emp_assignment: 林知远 10001 在滨江 101 任主职，在南湖 102 兼任反洗钱主管)
INSERT OR IGNORE INTO emp_assignment (assignment_id, tenant_id, emp_id, dept_id, position_id, assignment_kind, start_date, end_date, status) VALUES
(3001, '000000', 10001, 101, 2002, 'PRIMARY', '2024-01-01', NULL, '0'),
(3002, '000000', 10001, 102, 2005, 'SECONDARY', '2025-02-01', NULL, '0'),
(3003, '000000', 10002, 101, 2003, 'PRIMARY', '2023-05-15', NULL, '0'),
(3004, '000000', 10003, 102, 2004, 'PRIMARY', '2024-03-01', NULL, '0'),
(3005, '000000', 10004, 102, 2005, 'PRIMARY', '2022-08-01', '2025-12-31', '0'),
(3006, '000000', 10005, 100, 2001, 'PRIMARY', '2021-01-01', NULL, '0');

-- 6. 数据字典
INSERT OR IGNORE INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type) VALUES
(1, '000000', '证书类别', 'emp_cert_type'),
(2, '000000', '证书状态', 'emp_cert_status');

INSERT OR IGNORE INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, list_class) VALUES
(101, '000000', 1, '金融风控类', 'RISK', 'emp_cert_type', 'primary'),
(102, '000000', 2, '反洗钱合规类', 'AML', 'emp_cert_type', 'warning'),
(103, '000000', 3, '信息科技类', 'IT', 'emp_cert_type', 'info'),
(201, '000000', 1, '有效', 'VALID', 'emp_cert_status', 'success'),
(202, '000000', 2, '即将到期', 'EXPIRING', 'emp_cert_status', 'warning'),
(203, '000000', 3, '已失效', 'EXPIRED', 'emp_cert_status', 'error');

-- 7. 五位一体元数据：emp_certificate
INSERT OR IGNORE INTO sys_entity (entity_id, tenant_id, entity_code, entity_name, entity_tablename) VALUES
(1, '000000', 'emp_certificate', '员工技能证书', 'emp_certificate');

INSERT OR IGNORE INTO sys_field (field_id, tenant_id, entity_id, field_tablename, field_china_name, prop_name, control_type, dict_code, field_is_null, encrypted, sort_order) VALUES
(11, '000000', 1, 'cert_emp_id', '持证员工', 'empId', 'select', NULL, 0, 'N', 1),
(12, '000000', 1, 'cert_cert_name', '证书名称', 'certName', 'text', NULL, 0, 'N', 2),
(13, '000000', 1, 'cert_cert_type', '证书类别', 'certType', 'select', 'emp_cert_type', 0, 'N', 3),
(14, '000000', 1, 'cert_cert_no', '证书编号', 'certNo', 'text', NULL, 0, 'Y', 4),
(15, '000000', 1, 'cert_issue_date', '发证日期', 'issueDate', 'date', NULL, 0, 'N', 5),
(16, '000000', 1, 'cert_expire_date', '到期日期', 'expireDate', 'date', NULL, 1, 'N', 6),
(17, '000000', 1, 'cert_cert_status', '证书状态', 'certStatus', 'select', 'emp_cert_status', 0, 'N', 7),
(18, '000000', 1, 'cert_remark', '备注说明', 'remark', 'textarea', NULL, 1, 'N', 8);

INSERT OR IGNORE INTO field_i18n (id, field_id, lang, label) VALUES
(111, 11, 'zh_CN', '持证员工'), (112, 11, 'en_US', 'Employee'),
(121, 12, 'zh_CN', '证书名称'), (122, 12, 'en_US', 'Certificate Name'),
(131, 13, 'zh_CN', '证书类别'), (132, 13, 'en_US', 'Category'),
(141, 14, 'zh_CN', '证书编号'), (142, 14, 'en_US', 'Certificate No.'),
(151, 15, 'zh_CN', '发证日期'), (152, 15, 'en_US', 'Issue Date'),
(161, 16, 'zh_CN', '到期日期'), (162, 16, 'en_US', 'Expire Date'),
(171, 17, 'zh_CN', '证书状态'), (172, 17, 'en_US', 'Status'),
(181, 18, 'zh_CN', '备注说明'), (182, 18, 'en_US', 'Remark');

-- 字段角色权限 (1=读写, 2=只读, 3=脱敏只读, 0=隐藏)
-- 角色 1 (超管): 全字段读写 (1)
INSERT OR IGNORE INTO sys_field_role (id, tenant_id, role_id, entity_id, field_id, form_column_type) VALUES
(1001, '000000', 1, 1, 11, 1), (1002, '000000', 1, 1, 12, 1), (1003, '000000', 1, 1, 13, 1), (1004, '000000', 1, 1, 14, 1),
(1005, '000000', 1, 1, 15, 1), (1006, '000000', 1, 1, 16, 1), (1007, '000000', 1, 1, 17, 1), (1008, '000000', 1, 1, 18, 1),
-- 角色 2 (滨江HRBP): 证书编号脱敏只读 (3), 备注隐藏 (0), 其余可读写 (1)
(2001, '000000', 2, 1, 11, 1), (2002, '000000', 2, 1, 12, 1), (2003, '000000', 2, 1, 13, 1), (2004, '000000', 2, 1, 14, 3),
(2005, '000000', 2, 1, 15, 1), (2006, '000000', 2, 1, 16, 1), (2007, '000000', 2, 1, 17, 1), (2008, '000000', 2, 1, 18, 0),
-- 角色 3 (只读审计员): 全字段只读 (2)
(3001, '000000', 3, 1, 11, 2), (3002, '000000', 3, 1, 12, 2), (3003, '000000', 3, 1, 13, 2), (3004, '000000', 3, 1, 14, 2),
(3005, '000000', 3, 1, 15, 2), (3006, '000000', 3, 1, 16, 2), (3007, '000000', 3, 1, 17, 2), (3008, '000000', 3, 1, 18, 2);

-- 8. 示范业务数据 (跨越总行 100、滨江 101、南湖 102 三个机构)
INSERT OR IGNORE INTO emp_certificate (id, tenant_id, emp_id, dept_id, cert_name, cert_type, cert_no, issue_date, expire_date, cert_status, remark) VALUES
(9001, '000000', 10001, 101, 'FRM 金融风险管理师', 'RISK', 'FRM-2024-889012', '2024-03-15', '2027-03-15', 'VALID', '滨江分行核心授信岗位持证'),
(9002, '000000', 10002, 101, 'CAMS 公认反洗钱师', 'AML', 'CAMS-2023-441029', '2023-06-01', '2026-06-01', 'EXPIRING', '需在到期前完成续期学分'),
(9003, '000000', 10003, 102, 'AFP 金融理财师', 'RISK', 'AFP-2024-773210', '2024-01-10', '2027-01-10', 'VALID', '南湖分行零售骨干'),
(9004, '000000', 10004, 102, 'ISO27001 信息安全内审员', 'IT', 'ISO-2022-119834', '2022-09-01', '2025-09-01', 'EXPIRED', '南湖分行待复审'),
(9005, '000000', 10005, 100, '注册合规官(CCO)', 'AML', 'CCO-2025-001088', '2025-01-20', '2028-01-20', 'VALID', '总行合规负责人');

-- 9. 考勤与薪酬配套数据字典
INSERT OR IGNORE INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type) VALUES
(3, '000000', '打卡类型', 'att_clock_type'),
(4, '000000', '打卡状态', 'att_clock_status'),
(5, '000000', '考勤申请类型', 'att_apply_type'),
(6, '000000', '审批状态', 'att_approval_status'),
(7, '000000', '薪资项目分类', 'pay_item_category'),
(8, '000000', '定调薪类型', 'pay_adjust_type');

INSERT OR IGNORE INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, list_class) VALUES
(301, '000000', 1, '上班打卡', 'IN', 'att_clock_type', 'primary'),
(302, '000000', 2, '下班打卡', 'OUT', 'att_clock_type', 'info'),
(401, '000000', 1, '正常', 'NORMAL', 'att_clock_status', 'success'),
(402, '000000', 2, '迟到', 'LATE', 'att_clock_status', 'warning'),
(403, '000000', 3, '早退', 'EARLY', 'att_clock_status', 'warning'),
(404, '000000', 4, '缺卡', 'ABSENT', 'att_clock_status', 'error'),
(501, '000000', 1, '年假', 'ANNUAL', 'att_apply_type', 'primary'),
(502, '000000', 2, '病假', 'SICK', 'att_apply_type', 'warning'),
(503, '000000', 3, '加班', 'OVERTIME', 'att_apply_type', 'info'),
(601, '000000', 1, '待审批', 'PENDING', 'att_approval_status', 'warning'),
(602, '000000', 2, '已通过', 'APPROVED', 'att_approval_status', 'success'),
(603, '000000', 3, '已驳回', 'REJECTED', 'att_approval_status', 'error'),
(701, '000000', 1, '固定工资', 'FIXED', 'pay_item_category', 'primary'),
(702, '000000', 2, '津贴补贴', 'ALLOWANCE', 'pay_item_category', 'info'),
(703, '000000', 3, '绩效奖金', 'BONUS', 'pay_item_category', 'success'),
(704, '000000', 4, '扣减项', 'DEDUCTION', 'pay_item_category', 'error'),
(801, '000000', 1, '入职定薪', 'ENTRY', 'pay_adjust_type', 'info'),
(802, '000000', 2, '晋升调薪', 'PROMOTION', 'pay_adjust_type', 'success'),
(803, '000000', 3, '年度调薪', 'ANNUAL_REVIEW', 'pay_adjust_type', 'primary');

-- 10. 考勤模块业务种子数据
INSERT OR IGNORE INTO att_rule (id, tenant_id, dept_id, rule_name, work_start_time, work_end_time, late_grace_minutes, early_grace_minutes, status) VALUES
(4001, '000000', 100, '总行机关弹性班次', '09:00', '18:00', 15, 10, '0'),
(4002, '000000', 101, '滨江分行网点标准班', '08:30', '17:30', 5, 5, '0'),
(4003, '000000', 102, '南湖分行网点标准班', '08:30', '17:30', 5, 5, '0');

INSERT OR IGNORE INTO att_clock_record (id, tenant_id, emp_id, dept_id, work_date, clock_time, clock_type, clock_status, device_name) VALUES
(4101, '000000', 10001, 101, '2026-12-24', '2026-12-24 08:26:12', 'IN', 'NORMAL', '滨江大楼1F闸机'),
(4102, '000000', 10001, 101, '2026-12-24', '2026-12-24 17:42:05', 'OUT', 'NORMAL', '滨江大楼1F闸机'),
(4103, '000000', 10002, 101, '2026-12-24', '2026-12-24 08:41:30', 'IN', 'LATE', '滨江大楼1F闸机'),
(4104, '000000', 10002, 101, '2026-12-24', '2026-12-24 17:35:18', 'OUT', 'NORMAL', '滨江大楼1F闸机'),
(4105, '000000', 10003, 102, '2026-12-24', '2026-12-24 08:22:09', 'IN', 'NORMAL', '南湖网点人脸考勤机'),
(4106, '000000', 10003, 102, '2026-12-24', '2026-12-24 17:15:00', 'OUT', 'EARLY', '南湖网点人脸考勤机'),
(4107, '000000', 10004, 102, '2026-12-24', '2026-12-24 08:29:44', 'IN', 'NORMAL', '南湖网点人脸考勤机'),
(4108, '000000', 10005, 100, '2026-12-24', '2026-12-24 09:08:11', 'IN', 'NORMAL', '总行总部大厅闸机'),
(4109, '000000', 10005, 100, '2026-12-24', '2026-12-24 18:19:50', 'OUT', 'NORMAL', '总行总部大厅闸机');

INSERT OR IGNORE INTO att_apply_record (id, tenant_id, emp_id, dept_id, apply_type, start_time, end_time, duration_hours, approval_status, reason) VALUES
(4201, '000000', 10001, 101, 'OVERTIME', '2026-12-20 09:00', '2026-12-20 17:00', 8.0, 'APPROVED', '年底重点授信项目尽调加班'),
(4202, '000000', 10002, 101, 'ANNUAL', '2026-12-28 08:30', '2026-12-29 17:30', 16.0, 'PENDING', '元旦前家庭事务休年假'),
(4203, '000000', 10003, 102, 'SICK', '2026-12-22 13:30', '2026-12-22 17:30', 4.0, 'APPROVED', '感冒就医休病假半天'),
(4204, '000000', 10004, 102, 'OVERTIME', '2026-12-21 18:00', '2026-12-21 21:00', 3.0, 'REJECTED', '非紧急例会未提前报备'),
(4205, '000000', 10005, 100, 'ANNUAL', '2026-12-30 09:00', '2026-12-30 18:00', 8.0, 'APPROVED', '年度带薪休假');

-- 11. 薪酬模块业务种子数据
INSERT OR IGNORE INTO pay_salary_item (id, tenant_id, item_code, item_name, item_category, taxable, sort_order, status) VALUES
(5001, '000000', 'BASE_SALARY', '基本工资', 'FIXED', 'Y', 1, '0'),
(5002, '000000', 'POST_ALLOWANCE', '岗位津贴', 'ALLOWANCE', 'Y', 2, '0'),
(5003, '000000', 'PERF_BONUS', '绩效奖金', 'BONUS', 'Y', 3, '0'),
(5004, '000000', 'SOCIAL_INSURANCE', '社保个人缴纳', 'DEDUCTION', 'N', 4, '0'),
(5005, '000000', 'INCOME_TAX', '个人所得税', 'DEDUCTION', 'N', 5, '0');

INSERT OR IGNORE INTO pay_emp_profile (id, tenant_id, emp_id, dept_id, base_salary, post_allowance, effective_date, pay_status, remark) VALUES
(5101, '000000', 10001, 101, 22000.00, 3500.00, '2025-01-01', 'ACTIVE', '授信审批核心骨干职级'),
(5102, '000000', 10002, 101, 14500.00, 1800.00, '2025-01-01', 'ACTIVE', '滨江风控合规岗位'),
(5103, '000000', 10003, 102, 13000.00, 1500.00, '2024-03-01', 'ACTIVE', '南湖零售客户经理'),
(5104, '000000', 10004, 102, 18500.00, 2600.00, '2025-01-01', 'ACTIVE', '南湖反洗钱主管'),
(5105, '000000', 10005, 100, 32000.00, 5000.00, '2024-01-01', 'ACTIVE', '总行合规总监');

INSERT OR IGNORE INTO pay_adjust_record (id, tenant_id, emp_id, dept_id, adjust_type, before_amount, after_amount, effective_date, approval_status, reason) VALUES
(5201, '000000', 10001, 101, 'PROMOTION', 19000.00, 22000.00, '2025-01-01', 'APPROVED', '晋升授信审批经理定级调薪'),
(5202, '000000', 10002, 101, 'ANNUAL_REVIEW', 13500.00, 14500.00, '2025-01-01', 'APPROVED', '2024年度绩效优秀调薪'),
(5203, '000000', 10003, 102, 'ENTRY', 0.00, 13000.00, '2024-03-01', 'APPROVED', '社招入职定薪'),
(5204, '000000', 10004, 102, 'ANNUAL_REVIEW', 17500.00, 18500.00, '2025-01-01', 'APPROVED', '2024年度合规绩效普调'),
(5205, '000000', 10002, 101, 'PROMOTION', 14500.00, 16500.00, '2026-01-01', 'PENDING', '拟晋升高级合规专员调薪申请');
