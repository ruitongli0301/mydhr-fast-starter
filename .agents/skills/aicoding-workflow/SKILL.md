---
name: aicoding-workflow
description: 当用户提出前后端功能开发、全栈业务重构、页面与卡片开发、代码规范检查与Review、或要求遵循 .ai-coding 规范体系时自动激活。包含“研发流（微切片状态机）”与“代码规范审计流（远程分支增量审查）”双模式，确保开发与检查完全解耦且共享最新开发规范。
---

# AICoding 通用研发流程与规范治理状态机 (Workflow Orchestrator)

本技能为全栈工程的**通用研发流程与代码规范治理体系**。
核心原则：**工作流只管流程流转，所有规范统一在 `.ai-coding/` 中可插拔维护；严禁在工作流中打入具体业务补丁，严禁凭空脑补契约，必须通过确定性工具形成验证闭环**。

---

## 🚦 模式调度器 (Dual-Mode Router)

Agent 启动时，根据用户核心意图自动分流：
- **模式 A【全栈功能研发流 (Default Development FSM)】**：
  - 触发场景：用户提出新建业务功能、页面重构、接口对接、微切片推进等编码任务；
  - 执行轨迹：进入下方的【层级一：全局宏观治理】与【层级二：子任务 JIT 原子流水线】。
- **模式 B【代码规范检查审计流 (Code Spec Audit Mode)】**：
  - 触发场景：用户提供前后端远程分支（如 `origin/feat-xxx`），要求进行代码规范检查、审查或 Review；
  - 核心保障：**只读执行，不碰 `.tasks/TASK_STATE.json` 看板，零干扰开发流；动态加载最新规范与断言脚本，规范更新后自动生效**；
  - 执行轨迹：直接进入【层级四：代码规范检查审计流 (Code Spec Audit Pipeline)】。

---

## 层级一：全局宏观治理与切片管理 (Global Governance)

### 阶段 0：断点续跑检测与资源基线锁定 (Resume Check & Baseline)
1. **跨会话断点续跑检测 (Resume Protocol)**：
   - 首先检查项目根目录下是否存在 `.tasks/TASK_STATE.json`；
   - 若存在且处于 `IN_PROGRESS` / `PENDING`，主动向用户报告：
     > *“检测到任务【xxx】正在执行中，当前处于子任务【TASK-xx: xxx】。是否接力开启该子任务？”*
   - 确认接力后，仅聚焦当前子任务，保持会话上下文轻量（< 10k Tokens）。
2. **资源基线与多人协同路径智能锁定（Resource Baseline & Multi-User Env Resolver）**：
   - **配置文件与零配置探针双轨支持（彻底解耦多人开发环境）**：
     - **开发者私有配置文件**：支持在 `.ai-coding/local-paths.json` 中配置开发者本机的绝对路径（已纳入 `.gitignore` 保证互不污染，参考模板 `.ai-coding/local-paths.template.json`）；
     - **活跃开发服务探针（零配置开箱即用）**：若未配置或切换分支，`env_resolver.py` 会优先通过端口探针（5174/5173/5050 等）100% 确定性绑定当前正在运行的前端工程，并自动同步自愈回 `local-paths.json`；
   - 统一运行 `python .ai-coding/scripts/env_resolver.py --auto-lock` 智能解析当前机器的前后端绝对路径；
   - **显式通报铁律**：阶段 0 锁定后，Agent **必须在首回合向人类用户明确通报锁定的工程基线绝对路径与识别来源**（例如：`🎯 前端工程已锁定为: [解析出的工程绝对路径] (来源: local-paths.json / 活跃DevServer: 5174)`）；
   - **中断问询门禁**：若未探测到有效工程，或存在多个同级候选分支且未启动 Dev Server，脚本将退出并输出 `NEED_INPUT`，此时 Agent **必须物理中断，使用 `ask_question` 工具要求用户确认目标前端工程**，严禁凭空盲猜！


---

### 阶段 1：全局任务微切片规划 (Scope Triage & Micro-Slicing)
- **微切片铁律（Micro-Slice Discipline - 阻断上下文衰减）**：
   - 严禁将“数据表建表 + 后端全部接口 + 前端多个页面”一次性打包为单个大任务；
   - 必须拆解为原子化的垂直切片（例如）：
     - `TASK-01`: 数据表探测与持久层实体建模（关注 DDL、Entity、VO 映射）
     - `TASK-02`: 后端服务层与标准接口（关注业务逻辑、事务与权限）
     - `TASK-03`: 前端列表页面与元数据对接（关注标准列表 Hook、多语言与字段权限）
     - `TASK-04`: 前端编辑卡片与数据交互闭环（关注表单校验与持久化联动）
   - 运行 `python .ai-coding/scripts/task_pipeline.py init --title "..." --subtasks "..."` 初始化状态机看板。

---

## 层级二：子任务 JIT 原子流水线 (Subtask JIT Pipeline)

每个子任务（`TASK-xx`）作为一个原子垂直切片，严格执行以下动作链：

### 🔍 JIT-0：真实资产与元数据探针 (Step 0 前置门禁)
> 🛑 **实体元数据五位一体前置铁律（Step 0 绝对前置，严禁未设计元数据先写前后端代码）**：
> `sys_entity`（实体登记）、`sys_field`（字段定义/控件选型/时间格式）、`field_i18n`（多语言双写）、`sys_field_role`（超管赋权）、`sys_dict`（成熟字典库检索复用与补齐）必须作为开发的第一道工序落地在数据库与规范中，杜绝运行时隐式盲猜！

根据任务性质自动分流，严禁跳过资产探测直接凭空编码：
- **分支 A【存量页面重构/改造与字段治理】**：
  1. 物理检查目标前端目录结构与既有 SFC 代码，提取功能原型与隐藏逻辑；
  2. 运行 `python .ai-coding/scripts/db_probe.py table --pattern "..."` 探测已有表结构与字段；
  3. 运行 `python .ai-coding/scripts/smoke_verifier.py --entity "实体编码"` 静态核验五位一体元数据是否存在断链（如缺少多语言、未赋权、字典缺失）；
  4. 若发现元数据缺失，先补全元数据再进入方案设计。
- **分支 B【0-1 独立全新开发】**：
  1. 运行 `python .ai-coding/scripts/asset_bootstrap.py scan --module "模块" --table "表名"` 自动对齐后端 20 个子模块，检索系统现有成熟字典推荐复用；
  2. 运行 `python .ai-coding/scripts/asset_bootstrap.py propose ...` 生成标准资产提案（含 7 大审计字段与 000000 租户 DDL、智能推导 CONTROL_TYPE、字典检索复用与补齐、field_i18n 字段多语言双写、5 大权限字符声明）；
  3. 呈报用户确认后，运行 `python .ai-coding/scripts/asset_bootstrap.py apply ...` 物理执行入库、超管赋权与前后端脚手架先行打桩。

---

### 📦 JIT-1：底座语义选型与一手契约提取 (Contract Extraction)
> 🛑 **严禁死板匹配，严禁凭空脑补（Semantic Decision + Deterministic Extraction）**：
> 1. **全量底座遍历表态**：运行 `python .ai-coding/scripts/capability_resolver.py matrix-template` 动态获取当前 `.ai-coding/capabilities/` 资源包中已注册的所有底座清单，逐项审视并明确【🟢 采纳】或【⚪ 排除及理由】；
> 2. **提取一手真实契约**：针对确认采纳的底座与规则，运行 `python .ai-coding/scripts/capability_resolver.py extract --caps "命中能力标识/规则名"`；
> 3. 脚本纯代码提取规范文档中的**全限定类名、核心 Hook 签名、黄金代码范例与避坑禁令**，作为当前子任务的唯一实现依据；
> 4. **同源成熟类真实符号探针（Sibling Code Grounding Protocol - 阻断包名凭空脑补）**：
>    - 严禁单纯依赖 Markdown 规则盲写 `import`；编写 Controller/Service/BO/VO 前，必须先查看同模块已有成熟类（如 `EmpRosterController.java`、`PeoAttachment.java`）的真实 `import` 语句，以源码事实为单一真理（Single Source of Truth）；
>    - **第三方库最小公倍数原则**：`@AutoMapper` 仅声明 `target = Xxx.class`，严禁添加 `reverse` 等非跨版本参数；继承基类的实体或 BO 必须显式标注 `@EqualsAndHashCode(callSuper = true)`。

---

### 📝 JIT-3：架构对齐与方案落盘（一站式审批与契约验真）
> 🛑 **方案契约验真门禁（Contract Verification Gate - 阻断偷懒与空方案）**：
> 1. Agent 编写实施方案（必须包含：资产全貌、数据事实、全量底座决策矩阵、所选底座一手契约与前后端接口）；
> 2. **场景化代码蓝图与模板必须落盘**（禁止只写抽象名称或'待制定'）：
>    - **表单/卡片类子任务**：方案中必须包含：1) 从 `sys_field` 提取的字段与控件映射表；2) `useFormPageInit` 初始 Script 代码块；3) `FormPageSkeleton` 互斥模板骨架；4) 真实的保存接口 URL（通用保存底座或后端 Controller）；
>    - **列表类子任务**：方案中必须包含：1) `useListPageInit` 配置（`fields`, `dictionaries`, `url`）；2) `allColumns` 表格列定义（显式注明每列 `minWidth`）；
>    - **高密度工作台类子任务**：方案中必须对照【原型 E】进行版心与密度裁决：分类项 ≤ 10 时必须将分类栏内聚为顶部下拉选择器 + 搜索框，收拢为 35%:65% 非对称自适应双栏，严禁机械三栏峡谷挤压与视口高度硬编码死锁；
>    - **富图表/力导向网络类子任务**：必须对照 `rule-echarts-network.md` 明确物理引擎基线（斥力 ≥ 220、边长区间 [70, 220]、引力 0.06）、高度链三级保底与 `onUnmounted` 内存销毁机制；
>    - **工作流/流程图/DAG类子任务**：必须强制采纳 `CAP-WORKFLOW-CANVAS`，方案中必须包含 `BaseWorkflowCanvas` 声明式数据契约，严禁手写私有 SVG 贝塞尔连线与绝对坐标计算；
> 3. **验真门禁**：运行 `python .ai-coding/scripts/contract_verifier.py --plan .tasks/subtasks/TASK-xx.md`：
>    - 动态核验方案是否覆盖当前资源包内所有底座的裁决；
>    - 核验方案中引用的类名、方法与接口是否真实存在；
>    - 检查是否包含对应场景的契约代码块，若方案为空、包含“待制定”或缺少模板骨架，自动物理拦截；
> 4. **物理锁定与状态机熔断**：验真通过后，必须物理运行：
>    `python .ai-coding/scripts/task_pipeline.py submit-plan --id TASK-xx`
>    状态机自动将当前切片锁定为 `AWAITING_APPROVAL`（等待人类审批），任何未批准前修改工程代码的行为将被预检脚本物理熔断阻断！
> 5. **单回合定点断开铁律 (Single-Turn Hard Stop)**：
>    向人类用户完整呈报架构方案与代码蓝图。**本回复必须作为当前轮次的唯一结束点（Stop Token），严禁在同一回复中既呈报方案又调用任何写代码工具！**
> 6. **人类授权解锁门禁**：
>    唯有人类用户明确回复“同意/批准/确认”后，Agent 必须首先运行：
>    `python .ai-coding/scripts/task_pipeline.py approve-plan --id TASK-xx`
>    将切片状态由 `AWAITING_APPROVAL` 解锁为 `IN_PROGRESS`，方可正式开启 JIT-5 编码执行！
> 7. **HTML 原型全栈落地铁律 (No-Static-Shortcut Rule)**：
>    凡以 `.html` 单文件原型为输入物的生产级业务任务，必须强制执行【全栈系统化落地】（数据库实体/DDL + 后端 Controller/Service + 前端网络 API 契约闭环），严禁偷懒将单机原型等同于系统实现！若用户确需纯静态切图，必须由用户在对话中显式指定特批！
> 8. **HTML/Axure 原型业务转译与 UI 规范权责边界铁律 (Prototype vs. Design System Boundary Law)**：
>    - **权责分工**：原型仅作为业务逻辑、字段范围与流程拓扑的**功能参考 (What & Flow)**；目标工程的 Design System (Vuexy 9.0 / Vuetify 3 / `RULE-UI-FOUNDATION`) 是视觉与样式的**唯一法典 (Look & Feel)**！
>    - **样式零拷贝铁律**：严禁死板抄录原型里的 Tailwind 脏类名、内联像素 style (如 `font-size: 10px`)、随意负边距与单机调色盘；必须全量转译为工程原生设计令牌；
>    - **四大归一化铁律**：1) 5 级字阶扫描树与 12px 绝对保底红线；2) 60-30-10 纯白/冷灰基底，杜绝斑马色冲突；3) 大盘 100vh 满屏视口锁定 (`overflow-hidden`) 与单视口独占切换 (`v-if`)，严禁 `d-flex` 击穿 `v-show` 导致多视图串屏；4) 活样板对齐：以工程现存成熟高保真页面为质感基线！

---

### 💻 JIT-5：契约约束下的受限精准编码 (Contract-Driven Execution)
> 🛑 **编码执行纪律**：
> 1. 严格按照 JIT-1 提取的一手契约实现代码，严禁私自引入非标公共库；
> 2. 严禁手写冗余样板代码或假 Mock 数据遮蔽真实接口；
> 3. 涉及新建实体元数据时，运行 `python .ai-coding/scripts/db_probe.py grant --entity "..."` 确保超级管理员赋权并刷新缓存。

---

### 🛡️ JIT-6：语法预检与门禁静态断言 (Preflight & DoD Verification)
> 🛑 **双重确定性断言闭环（在交付人类前消灭低级错误与反复）**：
> 1. **语法与符号真实性预检**：运行 `python .ai-coding/scripts/syntax_preflight.py`，秒级执行：
>    - Java 工作区真实符号探针（自动比对工程内 3500+ 类文件的实际 package 声明，物理拦截并纠偏如 `TableDataInfo`、`PageQuery` 错包漂移）；
>    - 第三方库注解保守检查（物理拦截 `@AutoMapper(reverse)` 等非标参数，断言继承实体 `@EqualsAndHashCode(callSuper = true)`）；
>    - 大括号闭合、import 置顶位置与 Vue/TS 核心模板标签匹配；
> 2. **DoD 静态断言（自适应分轨检测）**：运行 `python .ai-coding/scripts/dod_linter.py --auto`：
>    - **列表轨（含表格/分页）**：断言 `useListPageInit`、`allColumns` 每列必含 `minWidth`、模板严禁裸插值时间戳（必须 `formatDate`）；
>    - **卡片表单轨（含表单/新增/编辑）**：断言 `useFormPageInit`、`FormPageSkeleton` 互斥、严禁手写 Options 字典、严禁虚构接口、断言 `saving` 防重复提交控制；
>    - **组件化弹窗/抽屉与视口**：强制断言父组件标签必须携带 `v-if` 惰性加载；断言拦截 `height: calc(100vh...) + overflow: hidden` 视口高度死锁模式；
>    - **富可视化与图表**：强制断言 ECharts 组件必须在 `onUnmounted` 中调用 `dispose()` 并解绑全局 resize 监听，杜绝内存泄漏；
>    - **工作流与流程图轨**：强制断言流程图场景必须复用 `BaseWorkflowCanvas`，拦截私写原生 `<svg>` 贝塞尔连线与绝对坐标硬编码；
>    - **后端轨**：拦截 VO 日期字段缺失 `@JsonFormat`、VO 泛型映射冲突、事务内长耗时 I/O 调用；断言原生 SQL 查询必须绑定 `tenant_id` 租户隔离防线与软删除过滤，拦截动态拼接 UPDATE 注入风险；
> 3. **沙箱自愈**：若预检或 Linter 报错，**必须在本地根据精准提示直接自愈修复，100% 绿灯前严禁向人类宣布竣工**！

---

### 🔬 JIT-6.5：实体元数据与前后端运行时契约验真 (Runtime Smoke Probe)
> 🛑 **五位一体元数据与运行时契约断言**：
> 涉及实体建表、字段变更、VO 对接或页面列表时，必须运行：
> `python .ai-coding/scripts/smoke_verifier.py --entity "实体编码" --vo "VO文件路径" --vue "页面文件路径"`
> - **元数据五位一体核验**：断言 `sys_entity`、`sys_field`、`field_i18n`、`sys_field_role`、`sys_dict` 数据库物理状态健全无死角；
> - **契约一致性核验**：断言 VO 的日期注解格式与前端 `useListPageInit` 绑定的字典编码真实存在于字典中心；
> - **100% 绿灯后方可推进至 JIT-7！**

---

### 🌐 JIT-6.6：API 资产与 MCP 网关工具自动入库门禁 (API Auto-Registration Gate)
> 🛑 **接口资产自动入库铁律**：
> 当当前子任务涉及新建或修改 Controller 接口时，必须运行：
> `python .ai-coding/scripts/api_registry.py --auto`
> 1. **全自动接口抽取**：静态扫描 Controller 的 `@RequestMapping`、HTTP 方法、路径与前置 Javadoc 注释；
> 2. **丰富业务元数据装配**：自动补充【归属菜单】、【触发表单/按钮父节点】、【适用业务场景】与【适用角色】；
> 3. **幂等持久化与前端同步**：自动登记至 `mcp_gw_api` 服务包与 `mcp_gw_tool` 表，并自动校验同步 `base-framework` 前端业务场景筛选枚举；
> 4. **零感知自动触发**：在 `task_pipeline.py complete` 推进切片时已挂载自动化后置 Hook，确保每个研发切片接口即写即入集市！

---

### 🚀 JIT-6.7：后端路由连通性与服务重载闭环 (Runtime Reload & Route Probe)
> 🛑 **Spring Boot 3 路由生效闭环铁律（彻底杜绝 No static resource 404/500）**：
> 当当前切片涉及新增 Controller、修改 `@RequestMapping` 或发布新 API 时：
> 1. **全量构建与进程热重载**：在根工程执行 Maven 打包编译（`mvn compile -pl mydhr-modules/mydhr-{module}` 或生成主 Fat Jar），确保新路由字节码已进入目标运行包；若后台运行着旧 JVM 进程，必须平滑重启该后端进程；
> 2. **物理发出探测验证 (Deterministic Curl Probe)**：在终端发起真实网络探测：
>    `curl -s -i "http://localhost:{port}/{route-path}"`
> 3. **状态码断言门禁**：
>    - 若返回 `HTTP 404` 或包含 `No static resource`：说明 Spring MVC 容器未装载新控制器，**判定为接口未生效，严禁向人类交付**！
>    - 若返回 `HTTP 200` 或 `HTTP 401 Unauthorized`（说明请求已成功击中 Controller 并被 SaToken 认证拦截）：**判定路由装载 100% 成功，方可放行**！

---

### 🛡️ JIT-6.8：双轨独立第三方红军代码审计门禁 (Independent Red-Team Audit)
> 🛑 **隔离子代理终审铁律（彻底消灭主观确认偏差、偷工减料与作弊打桩）**：
> 主开发 Agent 完成编码与 JIT-6 机器门禁自愈后，**严禁自行判定交付**！
> 必须调用 `invoke_subagent` 派生专职的**隔离红军子代理 (Independent Red-Team Auditor)**，执行背靠背盲审：
> 1. **派生契约与两项唯一输入物**：
>    - `TypeName`: `"research"` 或 `"self"`，`Role`: `"Independent Red-Team Auditor"`；
>    - 输入 1：当前切片实施方案或需求契约（`.tasks/subtasks/TASK-xx.md` 或 PRD 计划）；
>    - 输入 2：真实改动文件与代码增量（`git status -s` 与 `git diff HEAD`）。
> 2. **执行双轨审查 (Dual-Track Audit)**：
>    - 🎯 **Track 1【设计计划与需求对齐度审计 (Plan Alignment)】**：
>      - 步骤与功能全量覆盖：逐项核对方案中的每个步骤，严禁隐形砍需求、降级空壳、或留空 TODO 占位糊弄交付；
>      - 数据契约与接口零漂移：DTO/VO 字段类型、路由路径、HTTP 方法与方案 100% 对齐；严禁主键语义混淆（如把员工 ID 当业务档案 ID 盲调）；
>      - 拒绝私货与非预期膨胀（No Scope Creep）：代码严格聚焦于切片范围，严禁擅改底座保护区或引入旁路逻辑；
>      - 动态数据真实自洽：数据流 100% 绑定真实 API，严禁在计算属性中预置假人名/假数据兜底造成首屏 FOUC 闪烁。
>    - 🎨 **Track 3【UI/UX 工业级规范与工程融入度审计 (UI/UX Design System Fidelity)】**：
>      - 原型样式脱壳：核查是否杜绝了原型中抄录的 Tailwind 类名、内联像素缩小样式；
>      - 5级字阶与 12px 保底：全页面任何文本尺寸绝对不得低于 12px (`text-caption`)，核心业务正文坚守 14px (`text-body-2`)；
>      - 60-30-10 配色与防斑马纹：核查基底是否为统一浅冷灰/纯白，严禁暗黑与微粉色块硬对冲；
>      - 视口锁死与防穿透：大盘看板必须 `100vh` 锁屏无外部无节制滚屏；多视图切换必须 `v-if` 独占，严禁 `v-show + d-flex` 导致多视图纵向重叠串屏；
>      - 出现上述任何一项破损，红军必须直接一票否决裁决 `[STATUS: REJECTED]`！
>    - 🛡️ **Track 2【工程质量与反作弊硬门禁 (Code Integrity & Anti-Cheat)】**：
>      - 反作弊与防打桩：零魔数打桩，严禁针对特定测试人名（如“崔文虎/林澈”）编写 `if` 特判，严禁在前端使用 `6000 + id` 魔法公式伪造映射；
>      - 安全与认证防线：**严禁在业务 Controller 私加 `@SaIgnore` 导致接口鉴权裸奔**；
>      - 质检红线与解耦：**严禁在 Vue SFC 顶部使用 `<!-- eslint-disable -->` 掩耳盗铃**；单文件超过 1200 行强制组件化拆分；
>      - Fail-Closed 刚性熔断：严禁空 catch 吞异常返回空列表/健康假基线；**严禁查无数据时无原则 `LIMIT 1` 导致越权串人信息泄漏**；
>      - 架构泛化防特化：面向自描述元数据编程，严禁不断新增业务 if-else 补丁来支撑同类诉求。
> 3. **刚性熔断决议**：
>    - 独立子代理必须出具结构化《独立第三方代码审计报告》；
>    - 若存在任何违规，最后一行必须输出独占行的 `[STATUS: REJECTED]`，**主 Agent 必须原地根据意见整改代码，绝对禁止推进状态机**！
>    - 唯有设计 100% 对齐且代码零作弊违规，最后一行输出独占行的 `[STATUS: PASSED]` 时，方可准予进入 JIT-7 推进看板！

---

### 📊 JIT-7：看板状态物理写回 & 推进交接 (Physical Writeback)
> 🛑 **状态机流转门禁**：
> 必须物理运行 `python .ai-coding/scripts/task_pipeline.py complete --id TASK-xx`：
> 1. **物理核验方案验真状态**：内部自动调用 `contract_verifier.py`，方案为空或未验真直接阻断！
> 2. **自动触发 API 集市入库 Hook**：自动检测当前切片编写的 Controller 并调用 `api_registry.py --auto` 入库；
> 3. 自动将 `.tasks/TASK_STATE.json` 状态更新为 `COMPLETED`；
> 4. 自动推进当前任务指针到下一个子任务；
> 5. 向用户汇报交接，准备开启下一子任务。

---

## 层级三：任务整体竣工与业务验收交付 (Phase 7 收敛门禁)

### 📋 Phase 7：全栈业务验收与功能体验交付报告 (Acceptance & Handover Guide)
> 🛑 **Phase 7 独立收敛铁律（严禁在最后一个子任务末尾随意敷衍，必须输出固定六大板块标准报告）**：
> 当微切片状态机执行完所有子任务推进至整体竣工（`ALL_COMPLETED`）后：
> 1. **自动化聚合切片与资产**：状态机后置 Hook 自动执行 `python .ai-coding/scripts/acceptance_reporter.py --generate`，自动将从 `TASK-01` 到最后一个子任务的全栈资产（接口、路由、表格、表单、实体表、字典）汇聚渲染至 `.tasks/ACCEPTANCE_REPORT.md`；
> 2. **固定 6 大标准板块强制输出**（严禁缩减核心指标，严禁输出非标散乱文本）：
>    - 📍 **一、 菜单导航与门户挂载清单**：名称、路由 Path、SFC 文件路径、权限标识符 Perms、所属门户/上级目录、展示图标；
>    - 📊 **二、 数据表格交付指标清单**：对接接口、分页机制 (`useListPageInit`)、动态字典绑定、中英多语言双写、字段级权限脱敏、响应式 `minWidth` 与冻结列；
>    - 📝 **三、 业务表单与交互卡片清单**：交互载体类型（抽屉/弹窗）、字段控件选型明细 (`sys_field.CONTROL_TYPE` 对齐)、字典数据源、持久化接口、防重复提交 (`saving` + `@RepeatSubmit`)、`v-if` 惰性加载门禁；
>    - 🧠 **四、 核心业务功能与算法流转清单**：各切片核心算法、特色逻辑、批量处理与第三方系统对接能力；
>    - 🧪 **五、 保姆级业务点验与测试实操路径**：以业务/测试人员为第一视角，给出测试账号、保姆级点击与输入路径、预期业务反应与边界防御验证；
>    - 🗄️ **六、 数据库物理变更与上线运维存证**：涉及物理表清单、租户隔离与 7 大审计字段、Redis 缓存与中间件依赖说明。
> 3. **人机交付对齐**：Agent 必须读取 `.tasks/ACCEPTANCE_REPORT.md`，基于落盘的真实数据事实，向人类呈报标准验收报告，彻底终结格式走样与任务遗忘！

---

## 层级四：代码规范检查审计流 (Code Spec Audit Pipeline - 模式 B)

> 🎯 **审计流核心定位**：专用于用户提供前后端对应远程分支时，对新开发或变更的代码进行严格、确定性的规范审查。
> 🛡️ **两大原则物理保障**：
> 1. **不影响 aicoding 开发使用**：完全只读运行，严禁触碰 `.tasks/TASK_STATE.json` 状态机看板，不创建子任务，审查完成后输出报告即结束；
> 2. **规范更新后续自动复用**：动态加载 `.ai-coding/rules/`、`capabilities/` 与 `dod_linter.py`，任何新补充的规范或断言规则，下一次检查自动生效！

```mermaid
graph TD
    AuditStart[用户提供前后端远程分支] --> Step1[步骤 1: 运行 spec_audit.py 增量提取与机器断言]
    Step1 --> Step2[步骤 2: 动态匹配生效的规范文档 rules & capabilities]
    Step2 --> Step3[步骤 3: 结合 Git Diff 进行深度语义代码审查]
    Step3 --> Step4[步骤 4: 输出结构化《代码规范审查报告》]
```

### 步骤 1：物理执行增量提取与机器门禁断言
运行标准审计脚本：
```bash
python .ai-coding/scripts/spec_audit.py -b <后端远程分支> -f <前端远程分支>
```
* 脚本自动比对基线分支（如 `origin/develop`），过滤忽略目录，提取变更代码文件清单；
* 自动调度 `syntax_preflight.py` 与 `dod_linter.py` 执行秒级机器断言。

### 步骤 2：动态载入对应规范文档 (单一真理源)
根据脚本输出中命中的规范路径，**实时读取对应规范 Markdown**：
* 涉及 Controller $\rightarrow$ 读取 `.ai-coding/rules/rule-backend-api.md`；
* 涉及 VO / DTO $\rightarrow$ 读取 `.ai-coding/rules/rule-backend-api.md` 与 MapStruct 契约；
* 涉及 Entity / SQL $\rightarrow$ 读取 `.ai-coding/rules/rule-db-standards.md`；
* 涉及 Vue 列表 $\rightarrow$ 读取 `.ai-coding/rules/rule-list-card-standard.md`；
* 涉及 Vue 表单 / 抽屉 $\rightarrow$ 读取 `.ai-coding/rules/rule-card-form-standard.md`；
* 涉及公共底座 $\rightarrow$ 动态查阅 `.ai-coding/capabilities/` 对应包。

### 步骤 3：增量 Diff 语义与架构深度审查
针对本次新开发/变更的代码逐项比对规范：
1. **后端审查核心点**：
   - 分页必须为 `@GetMapping('/list')`，返回值必须为 `TableDataInfo` 或 `R`；
   - 接口必须标注 `@SaCheckPermission` 权限字符；
   - 实体类 Controller 必须标注 `@FieldEntity` 接入字段级脱敏防越权；
   - VO 必须标注 `@AutoMapper`，嵌套对象防死锁，日期字段显式 `@JsonFormat`；
   - 实体继承基类必须标注 `@EqualsAndHashCode(callSuper = true)`；
   - 严禁私开下拉只读平铺接口（必须使用成熟动态字典）。
2. **前端审查核心点**：
   - 列表页必须使用 `useListPageInit`，`allColumns` 每列必须显式配置 `minWidth`；
   - 列表表格时间字段严禁裸插值，必须通过 `formatDate` 格式化；
   - 表单页面必须使用 `useFormPageInit`，骨架屏 `FormPageSkeleton` 与内容互斥，具备 `saving` 防重提交；
   - 表单字典严禁在前端硬编码固定 Options，必须动态加载字典；
   - 弹窗/抽屉组件父级引用必须携带 `v-if` 实现惰性加载，杜绝偷跑接口。

### 步骤 4：输出标准化《代码规范审查报告》
审查结果直接面向用户呈现：
1. 📋 **审查概览**：前后端分支名、增量文件数量、机器静态断言结论；
2. 🚨 **阻断项 (Blockers)**：违反硬边界、必引发线上崩溃或安全漏洞的严重项；
3. ⚠️ **规范违背项 (Violations)**：偏离统一框架规范、使用非标写法的项；
4. 💡 **优化建议与代码自愈补丁 (Fix Snippets)**：直接给出规范的代码修改对照（Diff）。

---

## 🛑 规则维护与纠偏铁律 (Maintenance Red Line)

当在研发过程中收到用户纠偏、发现规范遗漏或遇到运行报错时：
1. **严禁修改本文件打业务补丁**！本文件只保留流程流转逻辑；
2. **文档缺失/模糊** $\rightarrow$ 修改或完善 `.ai-coding/capabilities/` 或 `.ai-coding/rules/`；
3. **高频踩坑/需程序化拦截** $\rightarrow$ 在 `.ai-coding/scripts/dod_linter.py` 中增加一条静态断言；
4. **过程记录** $\rightarrow$ 运行 `python .ai-coding/scripts/issue_logger.py add ...` 记录至 `process_issues_log.md`。