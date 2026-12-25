---
id: CAP-WORKFLOW-CANVAS
name: 前端工作流与全景链路画布底座 (Vue Flow Canvas Engine)
category: frontend / workflow
update: 2026-11-13
tags: [流程图, 工作流, 链路图, 泳道图, 节点流转, BaseWorkflowCanvas, VueFlow, 演练沙盘, DAG]
---

# 能力名称: 前端工作流与全景链路画布底座 (Workflow Canvas Engine)

## 1. 核心定位与适用场景
- **解决什么问题**：为全栈业务提供统一的流程拓扑、多角色泳道、业务办理链路与自动演示沙盘底座。
- **何时使用**：凡涉及业务节点流转、入职/离职审批链路、邮件决策流、战略人才供应链全景决策等流程图场景时，**必须强制采纳此底座**。
- **核心禁令**：严禁私自手写原生 SVG 贝塞尔连线与绝对坐标计算，严禁裸写未经封装的 `<VueFlow>` / `<Handle>`。

---

## 2. 核心调用契约 (Contract)

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { BaseWorkflowCanvas } from '@/components/base/workflow-canvas'
import type { WorkflowNodeItem } from '@/components/base/workflow-canvas'

const selectedNode = ref<WorkflowNodeItem | null>(null)

// 纯数据驱动，免算 x, y 坐标，依赖关系声明式驱动连线
const nodes: WorkflowNodeItem[] = [
  { id: 'S1', title: '录用审批', status: 'completed', responsible: '部门总监' },
  { id: 'S2', title: '材料签署', status: 'in_progress', dependencies: ['S1'], responsible: 'HR专员' },
  { id: 'S3', title: '工位与账号', status: 'pending', dependencies: ['S2'], nodeType: 'ai', responsible: 'IT运维' },
  { id: 'S4', title: '入职办结', status: 'pending', dependencies: ['S3'], nodeType: 'output' },
]
</script>

<template>
  <VCard class="pa-4">
    <BaseWorkflowCanvas
      :nodes="nodes"
      layout="horizontal"
      enable-auto-play
      @node-click="(node) => selectedNode = node"
    />
  </VCard>
</template>
```
