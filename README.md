# MyDHR FDE 培训工程脚手架 (`mydhr-fde-starter`)

本脚手架专为 **FDE 现场培训演示** 设计：**零外部重中间件依赖（内嵌 SQLite 文件库 + 本地内存 Sa-Token）**，完整保留 MyDHR 的前后端架构、真实 CRUD 持久化、五位一体元数据权限（字段隐藏/脱敏）与组织数据范围隔离。

---

## 一、 3 分钟快速启动

### 1. 环境要求
- JDK 17+ & Maven 3.8+
- Node.js 18+ & pnpm
- Python 3.9+（用于数据库一键重置与 `.ai-coding` 元数据探针）

### 2. 启动后端（端口 `8080`）
```bash
cd backend
mvn spring-boot:run
```
> 首次启动会自动读取 `sql/schema.sql` 与 `sql/seed_data.sql` 初始化 `data/mydhr_fde.db`。如需重置数据到初始状态：
> ```bash
> python3 scripts/reset_db.py
> ```

### 3. 启动前端（端口 `5173`）
```bash
cd frontend
pnpm install
pnpm run dev
```
浏览器访问 `http://localhost:5173` 即可打开系统。

---

## 二、 预置测试账号与权限隔离矩阵

登录页提供以下 3 个账号的一键切换登录（密码均为 `123456`）：

| 账号 | 角色 | 组织数据范围 | 菜单/按钮权限 | 字段权限（`emp_certificate`） |
| :--- | :--- | :--- | :--- | :--- |
| `admin` | 集团超管 | 全行 3 家机构（5 条记录） | 查询、新增、编辑、删除 | 全字段可读写 |
| `bj_hrbp` | 分支机构 HRBP | 仅滨江分行（2 条记录） | 查询、新增、编辑（**无删除**） | `certNo` 脱敏只读、`remark` 隐藏 |
| `auditor` | 只读审计员 | 全行 3 家机构（5 条记录） | 仅列表与详情（**禁增删改**） | 全字段只读 |

---

## 三、 现场培训演示剧本（WorkBuddy + AICoding）

1. **演示一：权限隔离实操验证**
   - 分别用 `admin`、`bj_hrbp`、`auditor` 登录，打开「员工技能证书」，通过浏览器 DevTools Network 面板观察 `/hr/certificate/list` 的返回行数与字段裁剪（`bj_hrbp` 仅能看到滨江分行员工，且 `certNo` 已脱敏、`remark` 为 `null`）。
   - 用 `bj_hrbp` 在界面或 `curl` 执行真实的**新增 / 编辑**操作，刷新页面验证 SQLite 持久化；尝试越权删除或越权修改南湖分行记录，验证后端返回 `403`。
2. **演示二：现场用 WorkBuddy + AICoding 扩展新功能**
   - 在本工程目录运行内置探针检查底座状态：
     ```bash
     python3 .ai-coding/scripts/db_probe.py entity --code emp_certificate
     python3 .ai-coding/scripts/smoke_verifier.py --entity emp_certificate
     ```
   - 向 WorkBuddy 下达新需求（例如：*“基于当前工程和 `.ai-coding` 规范，新增‘员工培训记录’模块，包含培训名称、培训类型字典、培训日期、学时，要求 HRBP 仅管理本机构员工且审计员只读”*），演示 AI 自动完成建表、元数据登记、后端四层 CRUD 与前端 `useListPageInit` / `useFormPageInit` 页面落地。
