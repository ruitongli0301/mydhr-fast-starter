# 前端无限卡片树图 (Infinite Tree Chart) 研发门禁与设计规范

## 一、 核心定位与设计哲学

在人力资源 (HR SaaS)、组织架构治理、党政群团管理、权责汇报拓扑与科目分类体系中，层级图谱不仅是简单的文字树（TreeSelect / TreeView），更需要**高信息密度、自由视口漫游、支持连线拓扑与节点级微缩导航的卡片树（Infinite Tree Chart）**。

本规范确立全系统卡片树的统一架构与交付门禁（DoD），统一由公共组件 `@/components/base/InfiniteTreeChart.vue` 承载，严禁各业务模块重复制造轮子或手写非标 Canvas/SVG 画布。

---

## 二、 五大交付门禁标准 (DoD-Matrix)

### 1. [DoD-1] 统一使用底座公共组件 InfiniteTreeChart
- **禁止**：业务模块内部手写私有 Canvas/SVG 连线与缩放平移算法；
- **禁止**：业务模块私自硬编码业务类型调色盘；
- **必须**：引入 `@/components/base/InfiniteTreeChart.vue`；
- **核心能力覆盖**：
  1. **视口无限漫游**：支持鼠标左键抓取平移（Pan）、滚轮缩放（Zoom 0.2x ~ 2.8x）、重置视口与平滑居中；
  2. **拓扑连线引擎**：支持三次贝塞尔曲线 (`bezier`)、直角折线 (`step`) 与直线 (`straight`)；支持实线与虚线，支持关系标签 `lineLabel`；
  3. **小地图全景导航 (Minimap)**：右下角内置可折叠 Minimap，实时同步视口取景框 (Lens)，支持拖拽取景框或点击快速定位；
  4. **搜索联动与高亮剪枝**：输入关键词时，画布自动高亮命中节点，非命中节点半透明淡化（isDimmed），支持展开与收起；
  5. **高清矢量级全景导出**：内置 `exportImage(filename)`，无视当前视口局部缩放，瞬时展开整棵树并输出 2x 高清 PNG。

---

### 2. [DoD-2] 卡片尺寸守恒契约 (Size Invariance Contract)
- **核心原理**：SVG 贝塞尔曲线连接锚点 (Anchor Points) 的计算严格依赖 `nodeWidth` 与 `nodeHeight`：
  - 横向布局（Horizontal）：连接点为 `(node.x + nodeWidth, node.y + nodeHeight / 2)` 到下级的 `(child.x, child.y + nodeHeight / 2)`；
  - 纵向布局（Vertical）：连接点为 `(node.x + nodeWidth / 2, node.y + nodeHeight)` 到下级的 `(child.x + nodeWidth / 2, child.y)`；
- **铁律**：
  - **自定义节点卡片的根容器尺寸必须严格等于 `nodeWidth` 与 `nodeHeight`（默认 220px × 104px）**；
  - 严禁卡片内部产生未受控的 margin 撑开外层几何尺寸，卡片内部如有溢出内容必须配置 `overflow: hidden` 或 `text-overflow: ellipsis`。

---

### 3. [DoD-3] 事件冒泡阻断契约 (Event Stop Propagation)
- **核心原理**：画布层监听了 `mousedown`、`mousemove` 与节点选中 `handleSelect`。
- **铁律**：
  - 卡片内的**折叠/展开按钮**必须显式添加 `@click.stop="toggle"`；
  - 卡片内的**快捷操作按钮**（如编辑、查看、更多菜单、头像点击等）必须显式添加 `@click.stop`；
  - 严禁点击卡片内部子控件时误触发整张画布的视口拖拽或父级节点选中。

---

### 4. [DoD-4] 拖拽调级防环机制契约 (Cycle-Free Drag & Drop)
- **核心原理**：在拖拽调整上下级或汇报关系时，必须杜绝将父节点拖拽为其自身子孙节点，导致循环拓扑结构（Tree Cycle）；
- **门禁实现**：
  - `InfiniteTreeChart` 内置 `isDescendant(sourceId, targetId)` 强校验，当检测到目标节点是当前节点的子孙时，光标显示禁止 (`dropEffect = 'none'`) 并阻止触发 `@drag-move`；
  - 业务页面在接收 `@drag-move` 弹窗确认时，必须提示调整生效日期与变更原因，并在提交后端前二次校验有效性。

---

### 5. [DoD-5] 字段安全与脱敏纵深契约 (Field-Level Security)
- **敏感数据渲染防护**：
  - 节点卡片展示关键指标（如薪资、职级、手机号、身份证、党员涉密信息）时，**必须强制接入字段权限控制**：
    ```vue
    <span v-if="getFieldPower(config, 'emp_employee', 'salary') !== 0">
      {{ formatEncrypted(node.salary) }}
    </span>
    ```
  - 当字段权限为隐藏 (`power === 0`) 时，前端直接不渲染对应 DOM，配合后端 `@FieldEntity` 与 `FieldPermissionResponseBodyAdvice` 实现双端纵深防护。

---

## 三、 标准 Props 契约清单

| 属性名 | 类型 | 默认值 | 说明 |
| :--- | :--- | :--- | :--- |
| `data` | `T[]` | 必须 | 树形拓扑数据，每个节点包含 `id`, `name`, `children`, 可选 `relationType`, `relationLabel` |
| `direction` | `'horizontal' \| 'vertical'` | `'horizontal'` | 布局方向：横向（宽扁拓扑）或纵向（金字塔层级） |
| `lineStyle` | `'bezier' \| 'step' \| 'straight'` | `'bezier'` | 连线渲染引擎：三次贝塞尔平滑曲线 / 直角折线 / 直线 |
| `nodeWidth` | `number` | `220` | 单个节点卡片物理宽度 (px) |
| `nodeHeight` | `number` | `104` | 单个节点卡片物理高度 (px) |
| `hGap` | `number` | `64` | 水平节点间距 (px) |
| `vGap` | `number` | `24` | 垂直节点间距 (px) |
| `searchKeyword` | `string` | `''` | 检索关键字，自动模糊匹配并触发聚焦淡化 |
| `draggable` | `boolean` | `false` | 是否开启节点拖拽调级模式 |
| `showMinimap` | `boolean` | `true` | 是否渲染右下角导航全景小地图 |
| `selectedId` | `string \| number \| null` | `null` | 当前选中的节点 ID，支持 `v-model:selectedId` 双向绑定 |
| `nodeColorGetter` | `(node: CanvasNodeItem<T>) => string` | `undefined` | 自定义小地图微缩节点颜色映射函数 |
| `nodeColorMap` | `Record<string, string>` | `undefined` | 节点类型/状态到十六进制色值的映射字典 |

---

## 四、 作用域插槽 `#node` 契约

```vue
<template #node="{ node, depth, isSelected, isExpanded, hasChildren, childCount, toggle }">
  <!-- 自定义节点卡片 -->
  <MyNodeCard
    :node="node"
    :depth="depth"
    :is-selected="isSelected"
    :is-expanded="isExpanded"
    :has-children="hasChildren"
    :child-count="childCount"
    @toggle="toggle"
  />
</template>
```

---

## 五、 标准整页与卡片黄金模板

- **整页骨架模板**：`.ai-coding/templates/template-infinite-tree-chart.vue`
- **节点卡片骨架模板**：`.ai-coding/templates/template-tree-node-card.vue`
