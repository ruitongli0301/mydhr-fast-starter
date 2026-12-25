---
type: rules-index
description: 场景规范按需懒加载总索引。AI 根据开发场景动态读取对应规范文件。
update: 2026-08-28
---

# 场景规范懒加载总索引 (Rules Map)

**核心原则**：
- 规划或编写代码时，根据具体涉及的模块与层次，按需 `Read` 对应规范文件。
- 一个需求可能同时匹配多条规范（例如“带审批的表单开发”需同时读取建表规范与表单规范）。

---

## 场景 → 规范映射表

| 场景分类 | 适用场景与关键词 | 对应规范文件路径 | 核心关注点 |
| :--- | :--- | :--- | :--- |
| **数据库层** | 建表, DDL, CREATE TABLE, 字段类型, 索引, TenantEntity, PEO, EMP, 驼峰分词 | `.ai-coding/rules/rule-db-standards.md` | 7大审计字段、PEO/EMP防重、`_`分词边界、索引规范 |
| **后端架构与API** | Controller, Service, Mapper, VO, BO, 四层架构, AutoMapper, 权限注解, BaseMapperPlus | `.ai-coding/rules/rule-backend-api.md` | `@AutoMapper`防converter报错、跨模块API依赖、统一分页与响应 |
| **前端表单规范** | 表单页面, 表单校验, 字段权限, 联动, FormCard, useFormPageInit | `.ai-coding/rules/rule-frontend-form.md` | 表单卡片、字段权限控制、动态验证 |
| **前端列表规范** | 列表页面, 查询过滤, 导出, 分页表格, VDataTableServer, useListPageInit | `.ai-coding/rules/rule-frontend-list.md` | 统一解包、分页初始化、防重复导出 |
| **前端卡片列表与指标看板** | 卡片列表, CardGrid, 指标大盘, KPI, 沙盘卡片, 自适应网格, 宽屏防空洞, VProgressLinear, 卡片三段式 | `.ai-coding/rules/rule-frontend-card-grid.md` | 超宽屏断点防留白、卡片三段式骨架、举措转化进度条、主次CTA分级 |
| **前端 UI 基础与设计令牌** | UI规范, UI重构, UI样式, Vuexy样式, 设计令牌, 配色语义, 字阶排版, 视觉降噪, Chip控制 | `.ai-coding/rules/rule-ui-foundation.md` | 色彩语义防御(缺口禁止primary)、Chip数量上限、金融等宽字阶、间距步长 |
| **前端组件解耦与反膨胀** | 组件拆分, 巨石页面, 架构解耦, 浮层抽离, Anti-Monolith, 弹窗Drawer分离, 状态下沉 | .ai-coding/rules/rule-component-decoupling.md | 5层分层模型、命名空间沙箱化、浮层显式受控v-model、暗依赖零悬空审计 |
| **前端树图规范** | 无限卡片树, 汇报树, 组织架构图, 拓扑树, InfiniteTreeChart, 拓扑连线, Minimap | `.ai-coding/rules/rule-tree-chart-standard.md` | 尺寸守恒契约、冒泡阻断、拖拽防环、视口漫游与高清导出 |
| **前端工作流与流程图** | 流程图, 工作流, 链路图, 泳道图, 节点流转, BaseWorkflowCanvas, VueFlow, 演练沙盘 | `.ai-coding/rules/rule-workflow-canvas-standard.md` | 纯数据驱动免算坐标、防0px高度塌陷、三段式卡片Vuexy规范、一键演练 |
| **前端复杂图谱与ECharts** | ECharts, 力导向拓扑, 关系网络, 知识图谱, 数据血缘, Force Graph, 双重Resize | `.ai-coding/rules/rule-echarts-network.md` | 物理引擎斥力220/边长/引力0.06基线、双重Resize兜底、onUnmounted内存释放、高度链防压迫 |
| **HTML原型业务转译准则** | HTML原型, Axure, 原型还原, 原型参考, 设计规范对齐, 样式零拷贝 | .ai-coding/rules/rule-prototype-translation-standard.md | 功能全吸收样式零拷贝、严禁直译Tailwind/内联、大盘100vh锁屏、工程活样板对齐 |
