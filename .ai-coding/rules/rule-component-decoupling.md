# 前端单文件巨石架构解耦与反膨胀工程军规 (Component Decoupling & Anti-Monolith Specification)

## 1. 架构定位与出发点
为彻底根绝 Vue 3 / 前端工程中单文件巨石架构（Monolithic SFC > 1000行）引发的 Vite/Webpack 热更新缓慢、上下文视界致盲、样式交叉污染与维护灾难，所有复杂大盘、管理工作台、流程中心必须遵循本军规执行**物理分层解耦**。

---

## 2. 关注点物理分层模型 (5-Tier Separation)

任何复杂页面必须严格按照以下五层物理目录结构进行隔离，严禁在单一 SFC 中混聚：

```
src/pages/apps/{domain}/
├── {Feature}Dashboard.vue              // [第 1 层：容器壳层 Container Shell] < 300 行
└── {feature}/
    ├── types/                          // [第 2 层：契约类型层 Contracts]
    │   └── {feature}.ts                // 业务实体 Interface, Enum, Props 类型
    ├── data/                           // [第 3 层：静态数据与规则层 Seed & Config]
    │   └── {feature}MockData.ts        // 静态种子数据、枚举映射 Map、推演规则树
    ├── composables/                    // [第 4 层：逻辑状态机层 Headless State]
    │   └── use{Feature}Workbench.ts    // 响应式状态、计算属性、异步拉取、算分逻辑
    ├── styles/                         // [第 5 层：样式资产层 Tokenized Styles]
    │   └── {feature}Dashboard.scss     // 独立外抽的 SCSS 样式资产
    ├── views/                          // [业务视图层 Domain Views]
    │   ├── SectionViewA.vue            // 独立的 Tab/阶段/大盘视图
    │   └── SectionViewB.vue
    └── modals/                         // [瞬态浮层层 Modals & Drawers]
        ├── {Action}Modal.vue           // 独立的点击弹出对话框
        └── {Detail}Drawer.vue          // 独立的右侧/抽屉详情
```

---

## 3. 避坑工程军规与破局法则 (Anti-Pattern Resolutions)

### 规则一：样式外抽与 Teleport 穿透法则 (Style Isolation & Teleport Anchoring)
- 🚫 **严禁父组件 `<style scoped>` 穿透外抽**：Vue SFC 的 `scoped` 生成的 `[data-v-xxxx]` 绝对无法渗透到抽离出的子组件（Views、Modals）内部，会导致子组件 Grid/Flex 彻底失效塌陷为纯文本。
- ✅ **命名空间天然沙箱化**：外抽的 SCSS 文件最外层必须使用页面独有的顶级特异性类名（如 `.page-feature-workbench`）做 100% 包裹，主容器使用常规 `<style lang="scss">` 引入，既不污染外部，又能无阻碍覆盖全部子视图。
- ✅ **Teleport 浮层多锚点并联**：
  Vuetify/Element 的 `Drawer`、`Dialog` 弹出时会被传送（Teleport）到 `body` 或 `#app` 根节点，完全脱离了页面父级 DOM 树。
  - **铁律**：SCSS 根选择器必须并联挂载专属标记类名，并在抽屉/弹窗根节点上显式附加该类名：
    ```scss
    // 正确范式：并联页面根节点、传送抽屉、传送弹窗
    .hrbp-feature-workbench,
    .v-navigation-drawer.feature-drawer,
    .feature-modal-root {
      // 共享全局微模式与变量
    }
    
    // 抽屉与弹窗的层级及宽度必须作为顶层规则保底
    .v-navigation-drawer.feature-drawer {
      z-index: 2400 !important;
      width: 780px !important;
    }
    ```

---

### 规则二：瞬态浮层 100% 显式受控原则 (Strict Controlled Modals)
- 🚫 **严禁浮层隐式自生自灭**：严禁把显隐状态私藏在浮层子组件内部，而父组件仅写无绑定的空标签 `<DetailDrawer />`！这会导致状态机无法被父级上下文感知与驱动，且在解构 ref 时容易触发 `TypeError: Assignment to constant variable`。
- ✅ **主页面保留显隐状态控制器 (`v-model`)**：
  - 凡点击触发的独立全息浮层（弹窗、抽屉、对话框），必须对外声明 `defineProps<{ modelValue?: boolean }>()` 与 `defineEmits(['update:modelValue'])`；
  - 内部通过 `computed` 实现双向代理：
    ```ts
    const props = withDefaults(defineProps<{ modelValue?: boolean }>(), { modelValue: false })
    const emit = defineEmits<{(e: 'update:modelValue', val: boolean): void}>()
    const isVisible = computed({
      get: () => props.modelValue,
      set: (val: boolean) => emit('update:modelValue', val)
    })
    ```
  - 父容器壳层必须显式书写 `v-model` 与关键事件：
    ```html
    <DetailDrawer v-model="isDrawerVisible" :data="activeItem" @confirm="handleConfirm" />
    <EditModal v-model="isModalVisible" :data="activeItem" />
    ```

---

### 规则三：暗依赖 AST 穷尽审计铁律 (Zero-Dangling-Reference Audit)
- 🚫 **严禁盲目剪切 Template 导致悬空引用**：巨石组件拆分时，绝不能只把 HTML 代码剪走就完事。模板中常常散落着原单文件内部的纯函数、计算工具、枚举字典或共用组件（如 `getCurrentPlanProsCons()`, `parseRank()`, `<ViewModeToggle />`），遗漏会导致 Vue 运行时抛出 `TypeError: _ctx.xxx is not a function` 导致渲染管线彻底崩溃。
- ✅ **交付前三维符号审计**：
  子组件拆解完毕后，必须对子组件模板中出现的每个非内置符号进行交叉审计：
  1. **函数调用符号**：`@click="fn"`, `{{ format(val) }}` -> 检查 `<script setup>` 是否已正确 `import` 或本地实现；
  2. **字典/映射符号**：`statusMap[key]`, `categoryOptions` -> 检查是否已从 `data/` 文件引入；
  3. **嵌套标签符号**：`<CustomComponent />` -> 检查是否已显式注册。

---

### 规则四：状态机与静态数据物理外沉 (Headless Logic & Data Layer)
- 🚫 **严禁在 SFC 中声明数百行静态 Mock**：严禁在 `.vue` 的 `<script>` 顶部内联声明成百上千行的静态 JSON 假数据、树形选项或优劣势规则库。必须 100% 抽取至 `data/*.ts`。
- 🚫 **严禁在视图层承担重度数据演算**：多步筛选、复杂计分、联动过滤等业务逻辑必须抽象为独立的 `composables/use{Feature}.ts`。
- ✅ **单例 Store 与依赖注入规范**：
  跨组件共享状态时，必须明确状态生命周期。推荐通过 Composable 导出响应式对象，或在父容器中调用并 `provide`，子组件 `inject` 消费，杜绝 Vite HMR 期间因模块重复执行导致多组件实例引用分裂。

---

## 4. 架构交付验收门禁 (Architecture DoD Checklist)

在宣布任何页面拆分重构完成前，必须逐项通过以下自动化/机检查验：
- [ ] **体积门禁**：主容器壳层 SFC 行数是否压降至 300 行以内？
- [ ] **浮层受控门禁**：主容器中所有 `<...Modal>` 和 `<...Drawer>` 是否全部显式挂载了 `v-model`？
- [ ] **样式穿透门禁**：外抽的 SCSS 是否拥有顶级命名空间沙箱？传送浮层（Drawer/Dialog）是否在顶层样式中有穿透保底选择器？
- [ ] **悬空引用门禁**：所有子组件模板中的函数与字典是否通过符号扫描确认 100% 就位，无任何 `_ctx.xxx is not a function` 隐患？
- [ ] **编译门禁**：经 `@vue/compiler-sfc` 对拆解后的所有 SFC 执行模板与脚本编译，是否 100% 零错误？
