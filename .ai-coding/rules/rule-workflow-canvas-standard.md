# 前端工作流与全景链路画布 (Workflow Canvas) 研发门禁与设计规范

## 一、 核心定位与设计哲学

在企业人才供应链决策、入职/离职协同流转、跨系统审批调度以及 AI 运筹链路编排等业务场景中，流程图具有**多前置依赖汇聚 (M:N)、跨角色泳道协同、阶段时序演进与状态机驱动**的显著特征。

本规范确立全系统工作流与流程图的唯一标准实现架构：**统一由公共底座组件 `@/components/base/workflow-canvas/BaseWorkflowCanvas.vue` 承载**。
严禁业务模块重复手写原生 SVG、Canvas 画布，严禁裸写未经封装的 `<VueFlow>` / `<Handle>` 散装代码，严禁硬编码像素坐标。

---

## 二、 五大交付门禁标准 (DoD-Matrix)

### 1. [DoD-1] 统一使用通用底座 BaseWorkflowCanvas
- **禁止**：在业务页面中私自引入 `@vue-flow/core` 裸写 `<VueFlow>`、`<Handle>` 与散装连线；
- **必须**：引入并使用 `@/components/base/workflow-canvas` 统一导出的 `BaseWorkflowCanvas`；
- **核心契约**：
  ```vue
  <script setup lang="ts">
  import { BaseWorkflowCanvas } from '@/components/base/workflow-canvas'
  import type { WorkflowNodeItem } from '@/components/base/workflow-canvas'
  </script>

  <template>
    <BaseWorkflowCanvas
      :nodes="workflowNodes"
      layout="horizontal"
      enable-auto-play
      @node-click="handleNodeClick"
    />
  </template>
  ```

---

### 2. [DoD-2] 纯数据驱动与坐标免算契约 (Zero-Coordinate Data Driven)
- **核心原则**：业务开发人员（及 AI 生成代码时）**只面向业务语义定义节点**，严禁在业务层书写 `x: 100, y: 200` 等硬编码像素坐标。
- **依赖声明**：
  - 节点之间的前后依赖关系直接通过 `dependencies: ['NODE-01', 'NODE-02']` 声明；
  - 底座组件的 `useWorkflowAutoLayout` 引擎会自动计算拓扑分层、防重叠防挤压坐标，并将间距锁定在 `220px+` 舒适区间。

---

### 3. [DoD-3] 容器防坍塌与自适应契约 (Anti-Collapse Viewport)
- **痛点规避**：严禁在未定义高度的容器中裸写 `height: 100%` 导致画布高度塌陷为 0px（白板 Bug）。
- **保底机制**：
  - `BaseWorkflowCanvas` 内置 `minHeight: '620px'` 保底约束；
  - 内部自动监听窗口缩放并触发 `fitView` 自动居中。

---

### 4. [DoD-4] 事件冒泡阻断契约 (Event Stop Propagation)
- **铁律**：自定义节点卡片内部的操作按钮（如查看详情、审批通过、触发 AI、删除重试等），必须显式添加 `@click.stop` 或通过卡片事件代理，严禁卡片内部点击误触发画布拖拽或视口位移。

---

### 5. [DoD-5] Vuexy 设计令牌与视觉降噪契约 (Vuexy Design Tokens)
- **状态语义色映射**：
  - `pending` (待处理): `#64748b` (Secondary 灰)
  - `in_progress` (进行中): `#7367f0` (Primary 科技紫)
  - `completed` (已完成): `#28c76f` (Success 翠绿)
  - `blocked` (风险/阻塞): `#ea5455` (Error 警示红)
  - `review` (审批卡口): `#ff9f43` (Warning 琥珀橙)
- **视觉降噪**：单个卡片内的 Chip 数量严禁超过 2 个，文字超出必须通过 `text-truncate` 截断防护。

---

## 三、 标准 Props 契约清单

| 属性名 | 类型 | 默认值 | 说明 |
| :--- | :--- | :--- | :--- |
| `nodes` | `WorkflowNodeItem[]` | 必须 | 节点数据列表，包含 `id`, `title`, `status`, `dependencies` 等 |
| `edges` | `WorkflowEdgeItem[]` | `[]` | 可选连线，若不传则自动从 `node.dependencies` 提取生成 |
| `lanes` | `WorkflowLane[]` | `[]` | 角色泳道列表（用于矩阵模式） |
| `stages` | `WorkflowStage[]` | `[]` | 阶段列表（横轴里程碑） |
| `layout` | `'horizontal' \| 'vertical' \| 'swimlane'` | `'horizontal'` | 排版方向：水平流 / 垂直流 / 泳道矩阵流 |
| `lineStyle` | `'smoothstep' \| 'bezier' \| 'step' \| 'straight'` | `'smoothstep'` | 连线渲染引擎 |
| `enableAutoPlay` | `boolean` | `false` | 是否开启全流程自动演示演练按钮 |
| `autoPlayInterval`| `number` | `2500` | 自动演练步进间隔 (ms) |
| `selectedNodeId` | `string \| null` | `null` | 当前选中的节点 ID（支持双向高亮） |
| `showControls` | `boolean` | `true` | 是否显示右上方缩放/适应画布小工具条 |
| `minHeight` | `string \| number` | `'620px'` | 画布保底物理高度 |

---

## 四、 极简业务调用范例

```vue
<script setup lang="ts">
import { ref } from 'vue'
import { BaseWorkflowCanvas } from '@/components/base/workflow-canvas'
import type { WorkflowNodeItem } from '@/components/base/workflow-canvas'

const selectedNode = ref<WorkflowNodeItem | null>(null)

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
