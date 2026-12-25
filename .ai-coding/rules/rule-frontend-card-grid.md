---
id: RULE-FE-CARD-GRID
name: 前端卡片列表与复合大盘原型契约规范
category: frontend / rule / card-grid
update: 2026-10-23
tags: [卡片列表, CardGrid, 指标大盘, KPI, 四大原型族, 容器嵌套深度, 去套娃, app微模式, 视线重力对齐]
---

# 前端卡片列表与复合大盘原型契约规范 (Card Grid & Cockpit Workspace Standards)

> **适用场景**：系统所有以卡片宫格、指标看板、战略沙盘、实体卡片视图、复合带教工作台等呈现的业务页面。  
> **核心设计哲学**：**“四大原型契约化推导 + 容器嵌套深度不超过 2 层（Max Depth ≤ 2）+ 内容驱动弹性布局”**。

---

## 一、 五大 B 端标准页面原型族决策树 (The 5 Archetypes)

任何业务页面在进行开发或重构时，**必须首先判定归属哪一类原型，并套用对应的标准骨架**：

```mermaid
flowchart TD
    Req["业务需求输入"] --> Type{"判定页面类型"}
    Type -->|高频检索/批量编辑/台账数据| A["原型 A【标准台账列表 (Data Grid)】<br/>Header ➔ 搜索卡 ➔ VDataTableServer ➔ 冻结操作列"]
    Type -->|独立实体/方案对比/推演沙盘| B["原型 B【实体卡片宫格 (Card Gallery)】<br/>Header ➔ 视图切换 ➔ 内容驱动弹性网格(minmax 380px)"]
    Type -->|多维监控/学员带教/综合诊断| C["原型 C【复合指标指挥舱 (Cockpit Workspace)】<br/>Header工作台 ➔ 4项KPI药丸 ➔ 非对称双列工作区(4:6)"]
    Type -->|复杂新增/审批分步/配置录入| D["原型 D【业务表单向导 (Form & Wizard)】<br/>步骤条 Stepper ➔ 分段卡片 ➔ 底部悬浮操作栏"]
    Type -->|高密度资产检索/函数算子/规则沙箱| E["原型 E【高密度双栏工作台 (Dual-Pane Workbench)】<br/>Header大卡片 ➔ 顶部内聚下拉搜索 ➔ 35%:65%非对称双栏(卡片流+宽幅舞台)"]
```

---

## 二、 容器嵌套深度不得超过 2 层铁律 (Max Depth ≤ 2)

传统大模型开发最严重的翻车场景：**大卡片套中卡片，中卡片套白卡，白卡里再套粉色/黄色/蓝色底色的小盒子**，造成窒息的边框地狱（Border Hell）。

### 🛑 铁律一：严格禁止 3 层以上嵌套与彩色大盒子平铺
1. **物理层级限制**：
   - **L0 级**：全局页面冷浅灰背景（`#F8F7FA`）；
   - **L1 级**：标准白色表面主卡片（`.app-card-surface`）；
   - **L2 级**：卡片内部的平层微条目（`.app-clean-list-item` 或 `.app-kpi-box`）；
   - **🛑 绝对禁止 L3/L4 级嵌套**：严禁在 L2 条目内再画实线框，严禁套用大面积粉色、黄色底色盒子！
2. **次级引用去套娃法则**：
   - 诉求原文、愿景说明、导师建议等次要文本，**必须统一使用全局微引用类 `.app-quote-accent`**（仅左侧 3px Accent 细竖线 + 极淡微灰 `0.03` 底色，背景透气通透）。

### 🛡️ 铁律二：结构性骨架免死白名单 (Structural Scaffolding Whitelist)
“去套娃（Max Depth ≤ 2）”针对的是**无意义的业务装饰性外框、卡片内再套实线卡片、大面积彩色背景框**。  
**以下语义化布局骨架属于页面基础物理支架，严禁当作“套娃”误删破坏**：
1. **栅格与列断点容器**：`<VRow>`、`<VCol>`（负责多端响应式断点计算与自适应排版，严禁强行抹平成裸 div）；
2. **向导与流式步骤容器**：`<VStepper>`、横向步骤条外层 Flex 容器（负责阶段状态机与向导动线，严禁打散为垂直裸露文本）；
3. **三段式标准卡片插槽**：`<VCardItem>`、`<VCardText>`、`<VCardActions class="app-card-actions-safe">`（负责语义分层与安全防线）；
4. **弹性自适应 Grid 容器**：如 `display: grid` 包含容器。

> [!CAUTION]
> 严禁在执行“去套娃”重构时，将并排的 4 栏 KPI 栅格抹除并拉伸成 100% 满宽通栏横幅！严禁将水平向导步骤条暴力降级为散乱无容器的纯文本行！

---

## 三、 原型 B【实体卡片宫格】标准实现契约 (Card Gallery)

适用于：企业战略输入、业务模板库、人才战力卡片等。

```html
<!-- 1. 工作台 Header 卡片 -->
<VCard class="app-page-header-card">
  <div class="d-flex align-center justify-space-between flex-wrap gap-4">
    <div>
      <h1 class="text-h5 font-weight-bold text-high-emphasis mb-1">页面功能大标题</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">系统化功能核心价值说明</p>
    </div>
    <div class="d-flex align-center gap-3">
      <VBtn color="primary" prepend-icon="tabler-plus">主操作行为</VBtn>
    </div>
  </div>
</VCard>

<!-- 2. 内容驱动的弹性自适应网格 (严禁死板强制几列) -->
<div class="insight-cards-grid">
  <VCard
    v-for="item in list"
    :key="item.id"
    class="app-card-surface app-card-hover h-100 d-flex flex-column cursor-pointer"
  >
    <!-- 三段式骨架: VCardItem ➔ VCardText ➔ VDivider ➔ VCardActions -->
  </VCard>
</div>
```

```css
.insight-cards-grid {
  display: grid;
  /* 由信息物理密度决定最小宽度(380px保证2x2格不折字)，大屏版心收拢 */
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 20px;
  max-width: 1440px;
}
```

---

## 四、 原型 C【复合指标指挥舱】标准实现契约 (Cockpit Workspace)

适用于：`/apps/my-team-onboarding`（团队新人带教与转正）、经营分析指挥舱等。

### 1. 顶部学员卡片与 4 大 KPI 看板契约
- **4 大 KPI 统一使用中性白底小卡片**：
  - 严禁满底铺红/橙/绿/紫大色块；
  - 核心数值必须是 `22px font-mono font-weight-bold`，单位 `11px text-medium-emphasis`；
  - 左上角仅以极淡小图标（tonal 微色底）区分维度。

### 2. 双列工作区视线重力对齐契约 (4:6 Grid)
- **左列 (40% 状态与画像)**：
  - 雷达图卡片与员工画像合流为统一白色卡片；
  - 标签以两栏网格（2-Column）整齐排布，移除处处乱画的实线边框。
- **右列 (60% 动态流与行动现场)**：
  - **实战困难与堵点**：移除最外层大红框与粉/黄/蓝套娃！统一使用 `.app-clean-list-item.item-alert-danger`，诉求原文使用 `.app-quote-accent`；
  - **重点项目交付**：干净的表格与 Mini 进度条；
  - **辅导会议排程**：清晰时间轴展示。

```html
<!-- 原型 C 双列栅格骨架 (严禁在双列外层使用 match-height) -->
<VRow>
  <!-- 左列: 40% 状态诊断与画像 (若为树/目录导览，必须配置 sticky 悬浮与视口滚动锁) -->
  <VCol cols="12" md="5" lg="4">
    <div class="sticky-side-panel">
      <VCard class="app-card-surface">
        <VCardItem title="岗位胜任要求 vs 现状能力" />
        <VCardText>
          <!-- 雷达图 + 画像分析 (去边框化平铺) -->
        </VCardText>
      </VCard>
    </div>
  </VCol>

  <!-- 右列: 60% 行动流与协作现场 (垂直堆叠多个独立卡片) -->
  <VCol cols="12" md="7" lg="8" class="d-flex flex-column gap-5">
    <!-- 板块 1: 困难与堵点 (平铺微条目) -->
    <VCard class="app-card-surface">
      <VCardItem title="员工当前实战困难与堵点抓取">
        <template #append>
          <VChip size="small" color="error" variant="tonal">2 个未关闭堵点</VChip>
        </template>
      </VCardItem>
      <VCardText class="d-flex flex-column gap-3">
        <div class="app-clean-list-item item-alert-danger">
          <div class="d-flex align-center justify-space-between mb-2">
            <span class="text-body-1 font-weight-bold text-high-emphasis">大客户坚持 90 天账期无法签署</span>
            <VBtn size="small" color="primary" variant="tonal">预约 1v1 辅导</VBtn>
          </div>
          <div class="app-quote-accent mb-2">
            <span class="text-caption text-high-emphasis">“客户是大客户，法务已驳回两次...”</span>
          </div>
          <div class="text-caption text-medium-emphasis">
            💡 导师协助建议：协调双签垫资兜底方案，申请特殊特批。
          </div>
        </div>
      </VCardText>
    </VCard>

    <!-- 板块 2: 重点项目与交付成果 -->
    <VCard class="app-card-surface">
      <!-- 交付表格 -->
    </VCard>
  </VCol>
</VRow>
```

> [!CAUTION]
> **严禁在垂直多卡片堆叠容器上使用 `class="match-height"`（样式穿透撑爆 4000+ 像素避坑）**：
> 1. **Vuexy 全局穿透机制**：Vuexy 全局工具样式（`_utilities.scss`）中定义了 `.match-height.v-row .v-card { block-size: 100%; }`。该规则本意是让左右并排单卡片等高，但选择器为后代匹配（所有子孙 `.v-card`）；
> 2. **撑爆灾难根因**：当右侧列垂直堆叠了多个独立卡片时，每个 `<VCard>` 都会被样式穿透强行赋予 `100%` 视口高度，直接将页面纵向撑爆至 4000+ 像素并产生巨大空白断层；
> 3. **铁律**：**只要一列内包含 2 个以上垂直堆叠卡片，外层 `<VRow>` 绝对严禁添加 `class="match-height"`！**

### 3. 主从双栏布局左侧资产树/目录粘性悬浮与滚动锁规范 (Sticky Side Panel)
在类似“左侧要素分类树 + 右侧卡片工作台”的双栏页面中，为防止向下滑动时左侧脱焦滑出视野，**左侧栏容器必须强制配置粘性定位与视口高度约束**：
```css
.sticky-side-panel {
  position: sticky;
  top: 80px; /* 避让 Vuexy 顶部浮动导航栏 */
  max-height: calc(100vh - 100px);
  overflow-y: auto; /* 左侧独立平滑滚动，不被右侧长内容拖拽出视口 */
}
```

---

## 五、 原型 D【向导式流程工作台】标准实现契约 (Wizard & Dynamic Deduction)

适用于：企业战略推演工作台、分步配置与审批、多阶段测算沙盘（如 `/apps/hrd/strategic/strategy-decode/planning` 的推演模式）。

### 1. 核心骨架布局规范 (The 5-Layer Stack)
- **Layer 1: 工作台 Header**：返回按钮 + 规划标题 + 阶段标签 + 右侧辅助动作（统一白色背景，与全局网格对齐）；
- **Layer 2: 全局核心 KPI 指标条（强制 4 列栅格）**：
  - **必须保持紧凑的 4 列并排栅格（`VRow cols="12" sm="6" md="3"`）**；
  - 严禁将 4 个指标拉扯成占满屏幕宽度的 4 行通栏长条（否则撑爆首屏）！
  - 每个指标卡片采用 `.app-card-surface` 配合轻量状态徽标；
- **Layer 3: 横向向导步骤流（Horizontal Stepper）**：
  - 清晰呈现 Step 1 ~ Step 4 横向进度流动（已完成 / 进行中 / 待解锁）；
  - 容器必须使用高质感的水平包裹卡片，严禁剥离为散落的垂直纯文本；
- **Layer 4: 双栏工作区（4:8 或 5:7 联动）**：
  - **左栏（推演与参数操控）**：滑动条、敏感度参数、差距解构示意（微容器去套娃）；
  - **右栏（事实录入与综合算分）**：四象限要素（SWOT），严禁单列向下无限滚动死磕，推荐 2×2 对称矩阵或整洁的平铺卡片；
- **Layer 5: 底部吸底行动栏（Sticky Bottom Action Bar）**：
  - 左侧展示当前阶段完成状态提示，右侧展示明确的主动线 CTA 按钮（如“保存并进入 Step 2”）。

```html
<!-- 原型 D 顶层 4 栏 KPI 指标骨架（标准 4 列并排，绝不通栏横扯） -->
<VRow class="mb-4">
  <VCol v-for="kpi in kpiList" :key="kpi.label" cols="12" sm="6" md="3">
    <VCard class="app-card-surface pa-4 h-100">
      <div class="d-flex align-center justify-space-between mb-2">
        <span class="text-caption text-medium-emphasis font-weight-medium">{{ kpi.label }}</span>
        <VChip size="x-small" :color="kpi.statusColor" variant="tonal" class="font-mono">
          {{ kpi.badgeText }}
        </VChip>
      </div>
      <div class="d-flex align-baseline gap-1">
        <span class="text-h5 font-mono font-weight-bold text-high-emphasis">{{ kpi.value }}</span>
        <span class="text-caption text-medium-emphasis">{{ kpi.unit }}</span>
      </div>
      <div class="text-caption text-disabled mt-1 font-mono">
        {{ kpi.subText }}
      </div>
    </VCard>
  </VCol>
</VRow>
```


---

## 六、 多视图切换控制器统一化契约 (View Mode Toggle Standard)

同一业务页面内存在多视图（如卡片/表格/矩阵切换）时，**严禁各个子 Tab 私自手写样式各异的胶囊、非标按钮组**。必须强制统一：

1. **统一组件化调用**：
   优先复用公共组件 `<ViewModeToggle v-model="viewMode" :modes="['card', 'table', 'matrix']" />`。
2. **标准内联实现契约（若公共组件不可用）**：
   统一使用 Vuetify 标准 `VBtnToggle` 并应用 `.app-view-mode-toggle` 微模式：
   ```html
   <VBtnToggle
     v-model="viewMode"
     mandatory
     density="compact"
     variant="outlined"
     color="primary"
     class="app-view-mode-toggle"
   >
     <VBtn value="card" prepend-icon="tabler-layout-grid" size="small">卡片</VBtn>
     <VBtn value="table" prepend-icon="tabler-table" size="small">表格</VBtn>
   </VBtnToggle>
   ```

---

## 七、 复杂矩阵（九宫格/四象限）中小屏弹性降级契约 (Responsive Matrix Contract)

九宫格（人才生态位画像）、四象限矩阵等多维分析视图，必须严格适配 1200px~1366px 及 Windows 125% 缩放屏幕：

1. **单元格弹性均分铁律**：
   - 严禁对九宫格列宽硬编码过大的固定像素（如写死 `min-width: 170px` + `125px` 表头，导致中小屏直接被撑爆出横向滚动条）；
   - 必须使用百分比均分（`width: 33.333%`）或 `minmax(110px, 1fr)` 弹性栅格。
2. **中小屏降级断点**：
   - 当屏幕 `< 1280px` 或容器处于非满宽状态时，单元格内边距自动收缩（`pa-2` 代替 `pa-4`），字号收敛至 `text-caption`，保证完整 3x3 矩阵首屏可读，杜绝横向滚动截断。

---

## 八、 弹窗与抽屉（Dialog/Drawer）二级容器设计契约

弹窗（`VDialog`）与侧边抽屉（`VNavigationDrawer`）属于全息沉浸式二级容器，必须与主页面遵循相同严苛标准：

1. **双重滚动条绝对禁令（Single Scrollbar Law）**：
   - 弹窗外壳已有视口高度约束（如 `max-width="900"`），内部 `<VCardText>` 或内部容器**严禁硬编码 `style="max-height: 70vh; overflow-y: auto"`**！
   - 滚动容器只保留最外层 `VCardText` 或抽屉 Body 单一滚动轴，彻底杜绝内外套娃导致的“双滚动条打架”。
2. **弹窗内部套娃深度铁律（Depth ≤ 2）**：
   - 弹窗内同样禁止在大卡片中嵌套多层厚边框盒子，信息模块使用标准分割线与 `.app-quote-accent` 呈现。
3. **模态伴生父级滚动阻断契约（Modal Scroll Lock）**：
   - `<VNavigationDrawer>` 必须配置 `scroll-strategy="block"`；
   - 抽屉/全屏模态展开时，必须动态在 `document.documentElement` 上添加全局类（如 `.probation-drawer-open`），样式声明 `overflow: hidden !important;`，彻底阻断父级背景滚动条穿透。
4. **抽屉与模态留白保底铁律（Drawer Body Padding & Margin Guardrail）**：
   - 抽屉内容主体滚动容器必须保证四周充足留白，`padding: 20px 24px 28px 24px` 或模板声明 `pa-5`，严禁任何内容贴边；
   - 抽屉内部独立业务区块纵向间隔严格保证 **`mb-4` (16px) 或 `mb-5` (20px)**，杜绝紧贴粘连。
5. **嵌套卡片层级反差公理（Nested Hierarchy Contrast Axiom）**：
   - 在白底（`bg-surface`）卡片内部再嵌套次级实体卡片（如多年度计划、方案卡、穿透节点）时，**严禁同为纯白同阶平铺**；
   - 必须通过微色阶差（`rgba(var(--v-theme-xxx), 0.035)` 淡底色阶）或微阴影浮层（`elevation-1` / soft shadow）建立清晰物理纵深与边界辨识度。

---

## 九、 网格断行自适应与防孔洞契约 (Grid Orphan & Hole Prevention)

在采用固定 2 列或多列的 `display: grid` 布局中，当选项或卡片为奇数个（如 3 选项、5 卡片）时，**最后 1 个卡片必须自适应横跨满宽**：
```scss
.solution-cards-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;

  // 奇数个选项时，最后 1 个卡片自动横跨通栏，彻底消除单侧巨大孔洞留白与失衡
  & > *:last-child:nth-child(odd) {
    grid-column: 1 / -1;
  }
}
```

---

## 十、 B 端标准数据表格与复合单元格微模式契约 (Standard Data Table & Key-Value Cell Contract)

系统所有清单表格与数据台账视图，必须严格对齐工业级标准：

1. **统一组件化底座**：
   - 必须使用 Vuetify 3 官方 `<VTable hover class="app-standard-data-table">`；
   - 严禁手写裸 HTML `<table>` 与自定义 `.table-responsive` 避免滚动条闪烁与盒模型失控。
2. **列宽弹性百分比权重 + min-width 保底律**：
   - 表头各列宽度严格采用“百分比总和 100% + min-width 保底”（如 `style="width: 20%; min-width: 140px;"`）；
   - 严禁对复杂列写死绝对像素（如 `width: 140px`）导致长文本重叠穿模。
3. **单元格垂直对齐锁定 `vertical-align: top`**：
   - 包含多行图文（如头像 + 姓名 + 部门，或键值标签）时，单元格统一使用 `vertical-align: top !important;`；
   - 确保头像、状态胶囊与操作按钮始终在顶部第一行平直拉齐，杜绝 `middle` 造成的参差浮动。
4. **多行键值结构化微模式 (`.table-key-value-row` + `.mini-status-tag`)**：
   - 事实、AI 建议、风险、方案等复合信息，统一使用 11px 的轻量 `.mini-status-tag` 代替厚重的外部胶囊；
   - 正文文本强制配套 `-webkit-line-clamp: 2` 两行截断与省略号。
5. **筛选工具栏与表格呼吸间距**：
   - 搜索输入框、状态筛选下拉与下方表格之间，必须留出至少 **16px ~ 20px (`mb-4` ~ `mb-5`)** 的垂直安全呼吸间距，严禁贴边挤压。
6. **操作列事件穿透阻断**：
   - 操作按钮所在单元格必须在按钮或容器上声明 `@click.stop`，避免点击操作时误触发整行的行级点击事件。

---

## 十一、 原型 E【高密度双栏工作台】标准实现契约 (Dual-Pane Workbench)

适用于：薪酬算子库、函数计算中心、规则决策树、知识实体全景及在线沙箱调试等高密度资产页面。

### 1. 空间密度与版心治理（杜绝三栏“峡谷挤压”）
- **机械三栏死锁禁令**：严禁采用 `侧边分类树 (270px) + 中间列表 (340px) + 右侧沙箱 (剩余)` 的机械硬切架构。在 1366px 或 1440px 常见屏宽下，此结构会导致核心卡片流被挤成仅 340px 的窄缝，卡片文本密集折叠，体验压抑；
- **分类内聚收拢仲裁律**：
  * **当资产分类数量 $\le 10$ 项时**：必须取消占用 270px 的独立左侧分类竖栏，将其内聚为左栏顶部的分类下拉选择器（`VSelect`）与关键词搜索框（`VTextField`），一举省出 270px 水平空间；
  * **双栏黄金比例**：统一采用非对称自适应双栏（**左栏约 35%~38%，右栏约 62%~65%**）。

### 2. 视口高度死锁阻断（消灭“笼子感”）
- **根容器视口禁令**：业务根容器严禁硬编码 `height: calc(100vh - ...); overflow: hidden;`；
- **自然流排版**：页面整体遵循浏览器自然纵向舒展；顶部标配 Vuexy 标准 `.app-page-header-card`，集成业务大标题、状态徽标与主操作按钮；
- **滚动条单轨收敛（消灭三滚动条地狱）**：
  * 左栏卡片流：设定弹性吸附最大高度（`max-height: calc(100vh - 200px)`）与平滑独立滚动，宽度 100% 撑满（$\ge 400\text{px}$）；
  * 右栏主舞台：大面积舒展，取消局部强制滚动条，参数表格与代码高亮面板自然流展开。

### 3. 卡片大盘与 5 级字阶坚守
- **卡片留白**：单个卡片内边距提升至 `pa-4` (16px)，纵向间距 `mb-3` (12px)；
- **严格落地 5 级字阶**：
  * 算子/实体编码：`font-mono text-subtitle-2 font-weight-bold text-primary`；
  * 中文名称：`text-body-1 font-weight-bold text-high-emphasis`；
  * 核心业务说明：坚守 **`text-body-2` (14px)**，严禁为图省事暴力降级为 12px `text-caption`；
  * 激活项视觉：具备 `border-2 border-primary` 与专属柔和阴影，悬停具备平滑上浮动效。

### 4. 工业级防线落地
- **抽屉惰性门禁**：挂载抽屉/弹窗组件（如 `<UdfCreateDrawer>`）必须配置 `v-if="isOpen"`，彻底杜绝首屏偷跑字典与元数据；
- **字典统一驱动**：表单组件接入 `useFormPageInit`，分类、返回值类型等选项严禁手写静态数组，必须全量由系统字典中心驱动；
- **权限安全绑定**：新建、编辑、发布等敏感操作按钮必须显式声明 `v-hasPermi` 权限指令。

