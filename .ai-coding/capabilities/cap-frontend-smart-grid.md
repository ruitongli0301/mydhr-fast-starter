---
id: CAP-FE-SMART-GRID
name: 前端高性能智能网格底座 (Smart Grid / vxe-table)
category: frontend / grid
update: 2026-09-14
tags: [Smart Grid, 智能表格, vxe-table, xe-utils, 虚拟滚动, 键盘导航, 标脏追踪, 单元格编辑, 动态计算, 失焦校验, Excel粘贴, 原生用法]
---

# 能力名称: 前端高性能智能网格底座 (Smart Grid / vxe-table)

## 1. 核心定位与适用场景
- **解决什么问题**：传统前端表格（如 Vuetify `VDataTable`）在大数据量（万行、数十百列）、密集单元格编辑、全键盘快速录入、修改标脏差异追踪场景下，存在渲染卡顿、缺乏精细单元格级状态控制的问题。
- **何时使用**：凡是涉及**多行多列矩阵编辑、工时/预算/薪酬/计费快速录入、类 Excel 键盘漫游体验、千行至万行大数据无卡顿渲染**的需求，必须采用本 Smart Grid 底座。

---

## 2. 插件注册契约 (Plugin Architecture)

工程通过 `src/@core/utils/plugins.ts` 的 `import.meta.glob` 自动扫描机制完成插件加载。

### `src/plugins/vxe-table/index.ts`
```typescript
import type { App } from 'vue'
import VXETable from 'vxe-table'
import 'vxe-table/lib/style.css'

export default function (app: App) {
  VXETable.setup({
    size: 'small',
    zIndex: 3000,
    table: {
      autoResize: true,
      stripe: true,
      border: true,
      showOverflow: 'tooltip',
      showHeaderOverflow: 'tooltip',
    },
  })

  app.use(VXETable)
}
```

---

## 3. 六大核心基准能力规范与实现契约 (纯正原生用法)

### 🟢 1. 双向虚拟滚动 (Virtual Scrolling)
- **配置规则**：在大数据场景下开启 `scroll-y` 与 `scroll-x`。必须指定明确的表格高度（如 `height="600"` 或 `height="100%"`）。
- **契约代码**：
```html
<vxe-table
  ref="tableRef"
  height="600"
  :scroll-y="{ enabled: true, gt: 0 }"
  :scroll-x="{ enabled: true, gt: 0 }"
  :data="displayGridData"
>
```
- **技术要点**：通过虚拟 DOM 只渲染当前可视区域及其缓冲区的行与列，确保 10,000+ 行高速拖拽丝滑流畅无掉帧。

---

### 🟢 2. 全键盘导航与单格就地编辑 (Keyboard Navigation & In-place Editing)
- **配置规则**：配置 `keyboard-config` 与 `mouse-config`，实现方向键漫游、Tab 跨列、Enter 编辑/确认、Delete 清空聚焦格与 Esc 撤销。
- **契约代码**：
```html
<vxe-table
  :mouse-config="{ selected: true }"
  :keyboard-config="{
    isArrow: true, // 启用方向键 ↑ ↓ ← → 移动焦点
    isTab: true,   // 启用 Tab / Shift+Tab 移动到下一个/上一个单元格
    isEnter: true, // 启用 Enter 进入编辑 / 确认编辑
    isEdit: true,  // 启用可编辑
    isEsc: true,   // 启用 Esc 键退出编辑并放弃暂存
    isDel: true,   // 启用 Delete 清空单元格
  }"
  :edit-config="{
    trigger: 'dblclick', // 双击或 Enter 激活编辑
    mode: 'cell',        // 单元格级编辑模式
    showStatus: true,    // 显示单元格修改标脏红角标
    autoClear: true,     // 点击外部自动退出编辑
    beforeEditMethod: handleBeforeEdit, // 权限与锁定动态拦截
  }"
>
```

---

### 🟢 3. 单元格状态与字段级权限控制 (State Control & Field Permission)
- **控件支持**：支持文本输入框 (`input`)、数字输入框 (`attrs: { type: 'number' }`)、下拉字典 (`select` + `options`)。
- **动态只读拦截 (`beforeEditMethod`)**：在激活编辑前执行权限与状态断言，返回 `false` 即可动态阻断编辑。
- **联动计算与脱敏**：
```typescript
// 1. 动态只读与权限阻断
const handleBeforeEdit: VxeTablePropTypes.EditConfig['beforeEditMethod'] = ({ row, column }) => {
  if (row.isLocked) return false // 锁定行只读
  if (column.field === 'totalAmount') return false // 联动计算列只读
  if (column.field && !canEdit(config.value, entityCode, column.field)) return false // 字段权限只读拦截
  return true
}

// 2. 动态联动计算 (单价 * 数量 = 总金额)
const handleEditClosed = ({ row, column }: any) => {
  if (column.field === 'unitPrice' || column.field === 'quantity') {
    row.totalAmount = (Number(row.unitPrice || 0) * Number(row.quantity || 0)).toFixed(2)
  }
}
```

---

### 🟢 4. 修改追踪与标脏 (Dirty Tracking)
- **配置规则**：必须显式声明 `:keep-source="true"`，结合 `edit-config.showStatus: true` 自动呈现修改角标。
- **核心 API 契约**：
```typescript
// 提取修改变更集 (仅包含被用户或程序修改过的行)
const updates = tableRef.value.getUpdateRecords()

// 撤销全部修改，回滚至初始状态
await tableRef.value.revertData()

// 撤销指定行修改
await tableRef.value.revertData(targetRow)

// 标记单行标脏
tableRef.value.updateStatus(targetRow)

// 保存成功后重置标脏基线状态
tableRef.value.reloadData(tableData.value)
```

---

### 🟢 5. 单元格失焦校验与错误 Tooltip (Blur Validation)
- **配置规则**：声明 `:valid-config="{ mode: 'cell' }"` 与 `:edit-rules="rules"`。
- **契约代码**：
```typescript
const validRules: VxeTablePropTypes.EditRules = {
  name: [
    { required: true, message: '员工姓名不能为空' },
    { min: 2, max: 20, message: '姓名长度需在 2 到 20 个字符' },
  ],
  age: [
    { required: true, message: '年龄必填' },
    { type: 'number', min: 18, max: 65, message: '年龄必须在 18 ~ 65 岁合规区间' },
  ],
}

// 主动触发全表校验
const handleValidate = async () => {
  const errMap = await tableRef.value.fullValidate()
  if (errMap) {
    // 自动高亮并定位首个错误单元格
  }
}
```

---

### 🟢 6. 原生批量操作与受控 Excel 导入范式 (Native Batch & Import)
- **批量操作**：必须基于原生 Checkbox 列 (`<vxe-column type="checkbox" width="50" align="center" fixed="left" />`)。
  - 获取勾选行：`const selectedRows = tableRef.value.getCheckboxRecords()`
  - 针对选中行批量清空、批量填充、批量删除或批量提交审批，与虚拟滚动 100% 深度兼容。
- **Excel 批量贴入/导入**：采用受控弹窗（Import/Paste Dialog），用户在弹窗中粘贴 TSV 文本并获得结构化预览，确认后按行批量写入表格并调用 `updateStatus(row)` 标脏，杜绝脆弱的全局 DOM 监听。

```typescript
// 基于原生 Checkbox 的批量填充
const handleBatchFill = (field: string, val: any) => {
  const rows = tableRef.value.getCheckboxRecords()
  rows.forEach(r => {
    if (!r.isLocked && canEdit(config.value, entityCode, field)) {
      r[field] = val
      tableRef.value.updateStatus(r)
    }
  })
}
```

---

## 4. 架构禁令与红线 (Red Lines)
1. 🛑 **严禁手写全局 DOM 监听模拟拖拽框选**：在虚拟滚动环境下，视口外的 DOM 节点会被动态销毁和复用，手写 `mousedown/mousemove/mouseup` 监听 `closest('td')` 必然导致坐标错位、漂移和性能卡顿。批量操作必须一律基于原生 Checkbox 列 (`getCheckboxRecords()`)。
2. 🛑 **严禁遗漏 `keep-source: true`**：若未开启此选项，`getUpdateRecords()` 与 `revertData()` 将无法准确跟踪旧值与变更集。
3. 🛑 **严禁在虚拟滚动容器中省略固定高度**：虚拟滚动依赖外层容器计算视口几何尺寸，未声明 `height` 会导致渲染高度塌陷或白屏。
4. 🛑 **严禁对联动只读计算字段配置编辑渲染器**：联动列（如 `totalAmount`）必须通过插槽渲染并在 `beforeEditMethod` 中拦截阻断编辑。
5. 🛑 **雪花算法 19 位主键 ID 必须保持原值字符串**：批量保存或数据传递时，严禁将实体 ID 强转 `Number`，防止精度丢失。
