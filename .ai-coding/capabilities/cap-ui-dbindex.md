---
id: CAP-UI-DBINDEX
name: AI 对话渲染卡片底座 (Dbindex Card Engine)
category: frontend / ai-card
update: 2026-09-01
tags: [Dbindex, AI卡片, AI图表, HtmlCardDb, 结构化渲染, 智能报告]
---

# 能力名称: AI 对话渲染卡片底座 (Dbindex Card Engine)

## 1. 核心定位与适用场景
- **解决什么问题**：统一在前端以卡片化、图表化形式渲染大模型输出的结构化分析报告、风险检测清单与指标图表。
- **何时使用**：凡涉及 AI 智能审查结果展示、对话流中的富交互卡片、风险高亮报告时。

---

## 2. 核心调用契约 (Contract)

```vue
<template>
  <DbindexCard
    :card-type="cardType"
    :data="auditResultData"
    @action="handleCardAction"
  />
</template>

<script setup lang="ts">
import DbindexCard from '@/components/dbindex/DbindexCard.vue'

const cardType = 'COMPLIANCE_AUDIT_REPORT'
const auditResultData = ref({
  status: 'RISK_DETECTED',
  riskLevel: 'high',
  hitRules: [
    { ruleName: '绝对担保用语', pattern: '保证|承诺', replacement: '修改为中性表述' }
  ],
  suggestions: '建议去除保证类字眼后重新开具'
})

function handleCardAction(action: string) {
  if (action === 'APPLY_AUTO_FIX') {
    // 触发自动修复
  }
}
</script>
```
