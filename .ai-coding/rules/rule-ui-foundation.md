---
id: RULE-UI-FOUNDATION
name: Vuexy UI 基础设计与设计令牌规范
category: frontend / rule / ui
update: 2026-10-23
tags: [UI规范, Vuexy, 设计令牌, 60-30-10色彩律, 5级字阶扫描树, 细粒度间距, app微模式, 顶层防留白]
---

# Vuexy UI 基础设计与设计令牌规范 (UI Foundation & Design Tokens)

> **适用场景**：系统全栈所有前端页面（表格、卡片、表单、看板、对话框等）的 UI 视觉、排版、配色、字阶、间距与全局微模式。  
> **核心原则**：严格基于项目主题令牌（Vuetify 3 / Vuexy），保证跨页面工业级一致性，强调系统思维，杜绝调色盘与手写私有样式。

---

## 一、 色彩体系与 60-30-10 色彩支配律 (Color Dominance)

系统颜色严格通过 CSS 变量 `rgb(var(--v-theme-{color}))` 或 Vuetify 的 `color` 属性消费，严禁直接硬编码 `#hex` 或 `rgb()` 绝对值。

### 1. 60-30-10 色彩比例控制铁律
- **60% 纯净基底色（Dominant Neutral）**：白（`surface: #FFFFFF`）与浅冷灰（`background: #F8F7FA`），提供静谧从容的舞台；
- **30% 结构层级色（Secondary Structure）**：深灰文字、极淡分割线（`rgba(var(--v-border-color), 0.12)`）、中性浅灰微容器；
- **10% 核心行动与预警色（Accent & Alerts）**：品牌主色（紫 `#7367F0`）仅用于核心 CTA 按钮，业务告警色（红/橙）**仅在真正发生严重风险时出现，形成精准警示震慑**。

| 色彩角色 | Vuetify 标识 | 主题色值 (Light) | 强制语义使用场景 | 严格禁止场景 |
| :--- | :--- | :--- | :--- | :--- |
| **品牌主色** | `primary` | `#7367F0` (紫) | 主操作按钮、当前激活Tab、核心品牌标识、正向引导 | **严禁用于负向、超标、短缺、危险指标** |
| **辅助中性色** | `secondary` | `#A8AAAE` (灰蓝) | 重置、取消按钮、次要边框、次级图标 | 不得用于强调性状态 |
| **成功 / 健康** | `success` | `#28C76F` (绿) | 人效健康、已通过、正增长、100% 达成 | 不得用于未完成或草稿态 |
| **预警 / 临界** | `warning` | `#FF9F43` (橙) | 编制微缺口、临界风险、待提升项、推演草稿中 | 不得用于健康状态 |
| **危险 / 缺口** | `error` | `#EA5455` (红) | 关键战力缺口、严重卡点(停滞)、剪刀差预警、删除危险操作 | 不得用于普通中性提示 |
| **信息 / 规划** | `info` | `#00CFE8` (青蓝) | SP中长期规划、只读归档、外部系统联动、待验证项 | 不得替代主操作高亮 |
| **背景色** | `background` | `#F8F7FA` (冷浅灰) | 页面全局大背景底色（形成卡片对比） | 不得直接作为卡片底色 |
| **表面色** | `surface` | `#FFFFFF` (白) | 卡片、弹窗、浮层、下拉菜单底色 | - |

---

## 二、 5 级字阶扫描树铁律与类名白名单 (The 5-Level Typography Tree)

严禁页面文字挤成一团全是细字或碎片化类名（如 `text-xs`、`text-sm`、`text-xxs`）！必须建立大开大合的字梯反差，全系统严格锁定 5 级标准类名白名单：

| 语义层级 | 统一白名单 Class | 标准尺寸 / 行高 (1.5x) | 规范使用场景 | 扫描停留与视线动线 |
| :--- | :--- | :--- | :--- | :--- |
| **L1 核心指标大数** | `text-h5 font-mono font-weight-bold` | 1.125rem (18px) / 1.5rem (24px) | **产值、人效、达标率%、人数、金额等关键 KPI 核心巨数** | 0.5 秒直接捕获 |
| **L2 板块/卡片标题** | `text-h6 font-weight-bold` | 0.9375rem (15px) / 1.3125rem (21px) | 卡片主标题、弹窗/抽屉主头部、大盘分栏大标题 | 1.0 秒定界定位 |
| **L3 重点正文/表单** | `text-body-1` | 0.9375rem (15px) / 1.375rem (22px) | 核心总结导语、表单关键输入、高优先级告示文案 | 1.5 秒通读消化 |
| **L4 B端标准正文/叙事** | `text-body-2` | 0.875rem (14px) / 1.3125rem (21px) | **核心业绩叙事、导师评语、员工自评、OKR成果描述、表格标准内容** | 深度阅读（舒适不费眼） |
| **L5 辅助元信息/度量** | `text-caption` | 0.75rem (12px) / 1.125rem (18px) | **系统保底最小字**：仅用于数据源、权重%、绝对时间戳、单位符号 | 次级参阅与数据印证 |

### 1. 字体 CSS 类名严格白名单与禁令
- **强制白名单（Whitelisted Classes）**：
  仅允许使用 Vuetify 官方语义类：`text-h5`, `text-h6`, `text-body-1`, `text-body-2`, `text-caption`。
- **严格禁令（Blacklisted Classes）**：
  🚫 **严禁在模板中随意书写 `text-xs`、`text-sm`、`text-xxs` 等碎片类！**
  🚫 **严禁在 `<style>` 中硬编码小于 12px 的字体（如 `font-size: 10px / 11px`）！**
- **12px 绝对保底红线**：
  全系统任何可读文本的物理最小尺寸不得低于 12px（`0.75rem`），行高严格保证 1.5 倍（18px）。

### 2. 双轨归一模型（Two-Track Normalization Model）
在针对老旧页面或多层紧凑页面重构时，严禁因为“版面紧凑”而将正文暴力包裹在微小字号中，必须执行语义双轨归一：
- **轨 A（业务叙事轨 ➔ `text-body-2` 14px / 21px 行高）**：
  凡属于**人或 AI 表达的核心业务内容**（如员工诉求、导师评价、复盘卡点、OKR 目标明细、综合结论、抽屉详情等），无论排版多紧凑，**必须坚守 14px (`text-body-2` 或 `.app-quote-accent`)**，确保长时间阅读体验舒适。
- **轨 B（元数据度量轨 ➔ `text-caption` 12px / 18px 行高）**：
  仅属于**机器系统标记的元数据与辅助说明**（如 `数据源: PMS/Jira`、`权重 20%`、`创建于 2026-10-23`、`人/万元` 等次要 Label），统一归一为 `text-caption`。

---

## 三、 全局微模式样式契约 (Global Micro-Patterns: `.app-*`)

所有页面必须优先复用在 `src/@core/scss/template/_app-patterns.scss` 中抽取的全局微模式类，严禁私自手写局部样式：

### 1. `.app-card-surface` & `.app-card-hover`（标准实体卡片表面）
纯白背景 + Vuexy 柔和多重阴影 + 10px 圆角，彻底取代单薄生硬的 1px 细线框（`variant="outlined"`）：
```html
<VCard class="app-card-surface app-card-hover pa-5">
  <!-- 卡片内容 -->
</VCard>
```

### 2. `.app-page-header-card`（沉浸式工作台大卡片）
大标题、描述信息与主操作按钮收拢在统一的白色大卡片中，告别裸露浮空：
```html
<VCard class="app-page-header-card">
  <div class="d-flex align-center justify-space-between flex-wrap gap-4">
    <!-- 标题与按钮 -->
  </div>
</VCard>
```

### 3. `.app-quote-accent`（去套娃微引用条）
彻底替代粉/黄/蓝底套娃盒子的微引用条。仅在左侧保留 3px 的 Accent 竖线，底色为极淡微灰（`0.03`），消除视觉疲劳：
```html
<!-- 默认品牌紫 Accent -->
<div class="app-quote-accent d-flex align-center gap-2">
  <VIcon icon="tabler-quote" size="14" class="text-primary shrink-0 opacity-70" />
  <span class="text-body-2 text-high-emphasis">员工诉求或愿景引用内容...</span>
</div>

<!-- 预警橙 Accent: class="app-quote-accent accent-warning" -->
<!-- 危险红 Accent: class="app-quote-accent accent-error" -->
<!-- 成功绿 Accent: class="app-quote-accent accent-success" -->
```

### 4. `.app-kpi-box`（标准指标单元格）
解决 4 格 KPI 的对齐、数字大字号与单位降权：
```html
<div class="app-kpi-box">
  <span class="app-kpi-label">阶段胜任达标率</span>
  <div class="d-flex align-baseline">
    <span class="app-kpi-value text-primary">72</span>
    <span class="app-kpi-unit">%</span>
  </div>
</div>
```

### 5. `.app-clean-list-item`（极简条目卡片）
去套娃时间轴/任务堵点项，左侧状态细线指示：
```html
<div class="app-clean-list-item item-alert-danger mb-3">
  <!-- 严重卡点条目内容 -->
</div>
```

---

## 四、 顶层 Padding 防叠加铁律（顶栏网格线 100% 对齐）

- Vuexy 全局布局底座（`.layout-page-content` 与浮动顶栏 `.layout-navbar`）在底层**已统一注入了 `padding-inline: 1.5rem` (24px)**；
- **业务页面 SFC 根容器严禁添加 `pa-4`、`pa-6`、`pa-md-6` 等外层 padding**！否则会产生 48px 双重缩进，导致页面卡片与顶部导航栏错位；
- 页面大标题距离顶部全局导航条保持自然的 **16px ~ 20px**，杜绝多层累加造成的巨大天花板空洞。

---

## 五、 防御性布局与盒模型抗溢出防线 (Defensive Layout & Anti-Collision)

### 1. 🛡️ 防溢出与弹性抗挤压黄金三角 (The Anti-Overflow Triangle)
在任何两端对齐（`justify-space-between`）或多列卡片内部条目中，为彻底避免内容穿透圆角边框“破圈”或挤扁相邻组件，必须严格执行三位一体防御：
- **① 容器物理兜底（Outer Boundary）**：所有微容器（如 `.app-clean-list-item`）必须具有 `overflow: hidden`，从盒模型物理底层阻断任何固定宽度子元素外溢；
- **② 文本弹性收缩（Fluid Content）**：左侧/主信息文本容器必须声明 `min-w-0 flex-1`，其内部单行文本必须声明 `text-truncate`。在屏幕缩窄或文本超长时优雅截断并展示省略号（`...`），绝不向外挤压右侧元素；
- **③ 度量尺寸锚定（Rigid Metrics）**：右侧的操作按钮、固定宽度的进度条（如 `VProgressLinear`）、数值徽标必须声明 `shrink-0`，保持其自身形态稳定不被压扁变形。

```html
<!-- 🛡️ 标准防溢出两端对齐条目微模式 (克制极简：彻底砍掉鸡肋窄进度条，使用纯净 Tonal 胶囊) -->
<div class="app-clean-list-item d-flex align-center justify-space-between py-2 px-3 gap-2" style="background: rgba(var(--v-theme-on-surface), 0.025);">
  <!-- 左侧：必须声明 min-w-0 flex-1，文本声明 text-truncate 优雅防挤压 -->
  <div class="d-flex align-center gap-1.5 min-w-0 flex-1 me-2">
    <VIcon icon="tabler-user-circle" size="18" class="text-medium-emphasis shrink-0" />
    <span class="text-medium-emphasis shrink-0">责任人：</span>
    <span class="text-high-emphasis font-weight-medium text-truncate">张三 (产研交付架构中心)</span>
  </div>

  <!-- 右侧：必须声明 shrink-0，推荐使用纯净 Tonal 胶囊 (卡片净宽 ≤ 350px 时严禁塞 < 50px 短截进度条) -->
  <VChip size="small" color="primary" variant="tonal" class="font-mono font-weight-medium shrink-0">
    4/6 项转化
  </VChip>
</div>
```

### 2. 🛡️ 底栏操作区与分割线垂直安全防线 (Bottom Action Bar & Divider Clearance)
- **卡片底栏语义强制归一（拒绝随意手写 div 拼装）**：
  卡片底部凡存在操作按钮（`VBtn`）、状态指派、时间戳等交互栏，**严禁手写 `<div class="d-flex...border-t...">`**！必须 100% 统一使用框架语义化组件 **`<VCardActions class="app-card-actions-safe">`**（紧凑微卡片使用 `class="app-card-actions-safe actions-compact"`）。
- **严禁裸 `<VDivider />` 紧贴紧凑 `<VCardActions>`**：这种写法在 Vuetify 3 默认样式下极易导致实色胶囊按钮（`variant="tonal"` / `variant="flat"`）侵入分割线所在像素，产生“物理重叠压线”遮挡分割线。
- **推荐统一使用封装类 `.app-card-actions-safe`**：
  直接在 `<VCardActions>` 上使用 `class="app-card-actions-safe"`，或显式声明 `class="border-t px-4 py-3"`。
- **双向 8px 安全缓冲区铁律（上下防贴线）**：
  - **分割线下边缘**：底部若存在带背景色的胶囊按钮（高度 30~36px），其距离上边缘分割线必须留出 **至少 6px~8px 的垂直安全间距**，保证 1px 分割线干净利落贯穿全宽，绝不允许任何背景元素遮挡分割线；
  - **分割线上边缘**：分割线上方的业务内容容器（标签、文本）必须留出 **至少 8px~10px 的外边距（如 `mt-2` / `my-1`）**，严禁上方内容与分割线肉贴肉。

---

## 六、 垂直视口安全高度律 (Vertical Viewport Safety Budget)

- **严禁局部容器写死 > 480px 绝对定高**：在 1080p 笔记本屏幕及常见系统 125% 缩放下，浏览器有效内容区仅约 650~720px。一旦内部走马灯或卡片容器写死 `min-height: 640px; max-height: 740px`，将完全霸占全屏，导致光标无论落在何处均阻断外层滑动。
- **40% 外层滑动裕度铁律**：单一局部滚动容器的最大可用高度，不得超过视口的 60%，必须为主页面外层留出至少 **40% 物理滑动缓冲区**。
- **推荐弹性计算安全范式**：
  ```scss
  .roller-viewport-stage {
    min-height: 380px;
    max-height: min(calc(100vh - 280px), 480px); // 兼顾小屏与大屏，最高不突破 480px
    overflow-y: auto;
  }
  ```

---

## 七、 滚动吸附与平滑滚动避坑契约 (Scroll Behavior Contract)

- **排他律（Mutual Exclusion）**：
  - 严禁在由 JavaScript 计算平滑滚动（如 `scrollIntoView({ behavior: 'smooth' })` 或自定义动画）的动态卡片容器上混用 CSS `scroll-snap-type: y mandatory;`！
  - 物理吸附引擎与平滑动画引擎冲突会导致在触控板与滚轮滑动时卡片剧烈抖动、抽搐与跳帧。
- **主业务纵向轴原生体验**：
  - 纵向多卡片流式布局必须坚守原生平滑滚动，禁止在纵轴上挂载强制性的 Snap 陷阱。

---

## 八、 边缘遮罩防护契约 (Anti-Clipping Mask Contract)

- **严禁在滚动容器本体使用 `mask-image` 边缘羽化**：
  - 严禁直接给包含卡片、正文与按钮的滚动容器添加 `mask-image: linear-gradient(...)`。这种遮罩会把首张卡片顶部标题/姓名与尾张卡片底部操作按钮直接进行半透明裁剪，造成界面残缺和文字发虚。
- **安全指示阴影标准方案**：
  - 若需提示“上下有可滚动隐藏内容”，必须使用独立于内容层之外的伪元素微弱阴影层，并且必须显式声明 `pointer-events: none;`，同时容器顶部与底部必须具有足够内边距（`padding-block: 16px`）提供安全缓冲，绝不可遮挡交互区域。

---

## 九、 Vuetify 3 实用类纯度契约 (Utility Class Purity Contract)

为彻底杜绝 CSS 类名未命中导致的“内边距归零、贴边、容器挤压”等视觉崩塌，严禁混入 Tailwind / 非标类名：
1. **整数步长铁律**：Vuetify 3 的间距工具类仅支持整数步长（`pa-0` ~ `pa-16`, `px-1` ~ `px-16`），**严禁使用 `px-3.5`、`py-2.5` 等小数类名**！一旦写入，浏览器无法识别，会导致整个容器 padding 归零、内部元素 100% 紧贴边框！
2. **Flex 伸缩类标准语法**：Vuetify 3 扩展类为 **`.flex-grow-1`**（或 `.flex-1-1`），缩减类为 **`.flex-shrink-0` / `.shrink-0`**，**严禁写为 Tailwind 的 `.flex-1`**！在 Vuetify 环境下 `.flex-1` 完全不存在，会导致子容器无法撑开剩余空间，使进度条或主体内容变成一个仅 80px 的怪异小块浮在中间；
3. **负边距（Negative Margin）标准语法**：Vuetify 3 负边距采用 `-n*` 语法（如 **`.mx-n4`、`.mb-n2`**，`n` 代表 negative），**严禁写为 Tailwind 的 `-mx-4` 或手写的 `mx--4`**。

