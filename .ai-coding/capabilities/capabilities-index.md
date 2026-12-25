---
type: capabilities-index
description: 底座能力地图总索引。AI 遇到业务需求时，优先检索此表，主动装配已有底座资产。
update: 2026-08-30
---

# 底座能力地图总索引 (Capabilities Map)

**核心原则**：
- 遇到业务需求时，AI 必须先扫描本表，识别是否有可直接复用的底座能力。
- 若匹配到对应能力 $\rightarrow$ 动态读取对应文件，将该能力作为方案的**默认推荐解**，严禁重复手写造轮子。

---

## 核心底座能力路由表

| 能力名称 | 能力标识 | 适用场景与关键词 | 对应能力文件路径 |
| :--- | :--- | :--- | :--- |
| **统一大模型调用底座** | `CAP-AI-LLM-INVOKER` | 大模型, LLM, OpenAI, Qwen, DeepSeek, ILlmInvoker, LlmRequest, chatSync, 提示词调用, Langfuse | `.ai-coding/capabilities/cap-ai-llm-invoker.md` |
| **统一外部 HTTP 调用底座** | `CAP-INFRA-HTTP-CLIENT` | HTTP, OkHttpUtil, 外部接口, 三方调用, doGet, doPostJson, 微信接口, 接口超时 | `.ai-coding/capabilities/cap-infra-http-client.md` |
| **系统数据字典与级联翻译底座** | `CAP-INFRA-DICT` | 字典, 数据字典, dict, /system/dict/batch, 级联下拉, DictCacheUtils, ISysDictTypeService | `.ai-coding/capabilities/cap-infra-dict.md` |
| **公共多模态 OCR 识别底座** | `CAP-INFRA-OCR` | OCR, 图像识别, 身份证识别, 银行卡识别, 通用文字识别, OcrStrategyFactory, OcrClient | `.ai-coding/capabilities/cap-infra-ocr.md` |
| **垂直业务知识库扩展底座** | `CAP-AI-KNOWLEDGE-BASE` | 知识库, 向量检索, IBaseKnowledgeService, smart-search, UnifiedKnowledgeController, RAG, 政策库 | `.ai-coding/capabilities/cap-ai-knowledge-base.md` |
| **动态多实例 MQ & Kafka 底座** | `CAP-INFRA-MQ-KAFKA` | MQ, RabbitMQ, Kafka, 消息队列, 异步解耦, DynamicMqProvider, DynamicKafkaProvider | `.ai-coding/capabilities/cap-infra-dynamic-mq-kafka.md` |
| **Agent 长期认知与偏好记忆底座** | `CAP-AI-COGNEE-MEMORY` | Cognee, 长期记忆, 认知图谱, 用户偏好, 个性化, 指代消歧, Agent网关 | `.ai-coding/capabilities/cap-ai-cognee-memory.md` |
| **前端标准列表 Hook 底座** | `CAP-FE-LIST-INIT` | 列表, 分页, 查询, 表格, useListPageInit, VDataTableServer | `.ai-coding/capabilities/cap-frontend-list-init.md` |
| **前端标准表单 Hook 底座** | `CAP-FE-FORM-INIT` | 表单, 新增页, 编辑页, FormCard, useFormPageInit, 抽屉表单 | `.ai-coding/capabilities/cap-frontend-form-init.md` |
| **字段元数据与动态权限** | `CAP-SYS-FIELD-META` | 字段元数据, 字段权限, 动态控件, /system/field/batch, sys_field_role | `.ai-coding/capabilities/cap-sys-field-meta.md` |
| **AI 对话渲染卡片底座** | `CAP-UI-DBINDEX` | Dbindex, AI卡片, AI图表, HtmlCardDb | `.ai-coding/capabilities/cap-ui-dbindex.md` |
| **前端高性能智能网格底座** | `CAP-FE-SMART-GRID` | vxe-table, Smart Grid, 智能表格, 虚拟滚动, 单元格编辑, 标脏追踪, 批量粘贴, Excel复制粘贴, 矩阵粘贴, 高性能网格 | `.ai-coding/capabilities/cap-frontend-smart-grid.md` |
| **前端工作流与全景链路画布底座** | `CAP-WORKFLOW-CANVAS` | 流程图, 工作流, 链路图, 泳道图, 节点流转, BaseWorkflowCanvas, VueFlow, 演练沙盘, DAG | `.ai-coding/capabilities/cap-workflow-canvas.md` |
| **确定性规则与计算引擎底座** | `CAP-BACKEND-CALC-ENGINE` | 计算引擎, Aviator, AviatorScript, 规则引擎, DAG, 拓扑排序, 守恒校验, 预算计算, 参数快照, 穿透反查 | `.ai-coding/capabilities/cap-backend-calc-engine.md` |
