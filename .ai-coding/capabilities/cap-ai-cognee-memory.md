---
id: CAP-AI-COGNEE-MEMORY
name: Agent 长期认知与用户偏好记忆底座
category: agent / ai / gateway
update: 2026-08-28
tags: [Cognee, 长期记忆, 认知图谱, 用户偏好, 个性化, 指代消歧, Agent网关]
---

# 能力名称: Agent 长期认知与用户偏好记忆底座 (Cognee Memory Engine)

## 1. 核心定位与适用场景
- **解决什么问题**：为业务 Agent（考勤、薪酬、报表、招聘等）提供“千人千面”的长期偏好记忆、跨会话人物关系指代消歧、个性化大盘焦点渲染。
- **何时使用**：业务 Agent 对话需要记住用户长期关注的部门、偏好的图表形态、跨会话人物关系时。

## 2. 核心架构边界与四大铁律 (Guardrails)
1. ❌ **严禁存入客观业务真理**：部门/职级/薪资/请假余额必须实时调用 Java API，绝不能存在 Cognee（防止数据脏读）。
2. ❌ **严禁在 5 分钟内同会话多轮中滥用 Cognee**：短时追问直接依靠大模型本身的 Context Window。
3. ❌ **严禁手动传入 AI 生成的 `Dbindex` JSON**：提取记忆时只关注用户真实的纯文本问句。
4. ✅ **全自动托管**：底层网关已实现自动召回（注入 Prompt 和 `_ctx.memories`）与自动异步提炼写入，业务开发通常**无需手写 Cognee 调用代码**。

## 3. 业务层个性化消费示例 (Frontend / Agent Renderer)

```typescript
// 业务在 Renderer 或 FastPath 中读取已自动召回的长期记忆：
export function renderDashboard(rawData: any, ctx: AgentContext) {
  const memories = ctx.memories || [];
  // 检查用户是否长期重点关注【研发部】
  const focusDept = memories.find(m => m.includes('研发部')) ? '研发部' : null;

  return {
    type: 'BarChartDb',
    highlightKey: focusDept, // 自动高亮用户关注的重点
    data: rawData
  };
}
```
