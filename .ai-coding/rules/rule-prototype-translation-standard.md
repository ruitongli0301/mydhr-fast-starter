---
id: RULE-PROTOTYPE-TRANSLATION
name: HTML/Axure 原型业务转译与目标工程 Design System 权责对齐准则
category: frontend / rule / architecture
update: 2026-11-13
tags: [原型转译, 权责边界, 业务吸收, 样式零拷贝, 视口锁屏, 设计令牌归一化]
---

# HTML/Axure 原型业务转译与目标工程 Design System 权责对齐准则

> **适用场景**：所有以静态 HTML、Axure 原型、第三方 Demo 或产品草稿页面作为输入的前端页面与大盘开发任务。  
> **核心宪章**：**“功能全吸收，样式零拷贝” (Absorb Logic, Zero-Copy Styling)**。原型只管“做什么（What）”与“怎么走（Flow）”，目标工程的设计系统（Design System）严格统治“长成什么样（Look & Feel）”与“怎么交互（Interaction）”。

---

## 一、 原型与工程规范的“权责防火墙” (The Firewall of Responsibility)

```
                    【输入：HTML / Axure 原型】
                               │
            ┌──────────────────┴──────────────────┐
            ▼                                     ▼
     【提取：业务与逻辑 (What & Flow)】       【严禁：抄袭其UI代码 (Zero-Copy)】
   • 展现哪些业务数据与关键度量              • 🚫 严禁抄其 Tailwind 类名 (如 text-[10px])
   • 流程步骤与状态机流转                    • 🚫 严禁抄其 内联像素 style (如 font-size: 10px)
   • 页面信息架构与业务分区                  • 🚫 严禁抄其 随意调色盘与单机脏样式
            │                                     │
            └──────────────────┬──────────────────┘
                               ▼
        【强制归一化为：目标工程的原生 Design System (How)】
     • 容器 ➔ Vuetify 3 标准卡片 (VCard, VRow, VCol, .app-card-surface)
     • 颜色 ➔ 60-30-10 主题设计令牌 (primary, surface, background, border)
     • 文字 ➔ 5 级字阶扫描树 (text-h5, text-body-2, text-caption 保底 12px)
     • 交互 ➔ 单视口锁定 (100vh) + 语义化组件 (VNavigationDrawer, VDialog)
```

### 1. 原型的本质属性：临时业务草稿
* 原型（特别是产品经理使用 Tailwind CDN 或 Axure 导出的单机 HTML）的唯一目的是在离线单页中快速演示功能概念。
* 为了将海量信息塞进单屏，原型中充斥着随意缩放的负间距、`text-[10px]` 脏字阶、硬编码的 `#HEX` 背景色块与无节制的全局滚动。
* **铁律**：原型中的 CSS、Tailwind Class、`<style>` 与内联样式属于**“不可信污染源”**，严禁直接转译或搬进目标生产工程！

### 2. 目标工程 Design System 的唯一法典地位
* 目标生产工程（Vue 3 + Vuetify 3 / Vuexy）拥有严密的工业级设计规范与全局 SCSS 变量；
* 任何新开发的页面必须看起来**像是由项目原生设计团队精心打造的一部分**，绝对不能产生“从外网生搬硬套一个页面嵌入系统”的拼装异物感。

---

## 二、 四大强制转译原则 (The 4 Normalization Principles)

### 原则 1：字阶双轨归一，严守 12px 绝对保底红线
* 原型中为了排版紧凑常出现 `text-[10px]`、`text-xs` 或内联缩小文字；
* **转译铁律**：
  * 凡属**人或 AI 表达的核心业务叙事**（诉求、痛点、解法、方案）：必须坚守 `text-body-2` (14px，行高 21px)；
  * 凡属**辅助度量与元数据**（权重、时间、单位、副标题）：统一归一化为 `text-caption` (12px，行高 18px)；
  * 🚫 **全系统任何可读文字的物理尺寸绝对不得低于 12px**，严禁在 `<style>` 或内联中强加 `font-size: 10px / 11px !important;`。

### 原则 2：60-30-10 色彩支配律，根绝斑马纹冲突
* 原型中常为了区隔色块，随意搭配暗灰、浅粉、墨绿大背景；
* **转译铁律**：
  * **60% 基底**：严格保持浅冷灰大背景（`bg-background`，如 `#F8F7FA`）与纯白卡片表面（`bg-surface`）；
  * **30% 结构**：淡灰细边框（`rgba(var(--v-border-color), 0.12)`）、中性文字；
  * **10% 重点**：品牌主色（`primary`）用于激活项与操作；告警红/橙**仅在真正发生严重风险与缺口时作为点缀，绝不允许铺满整块卡片当底色**！
  * 🚫 **严禁在深黑底色（如 `bg-surface-variant`）中直接嵌套浅粉浅蓝小卡片**，杜绝斑马纹视觉污染。

### 原则 3：大盘视口工业化锁定 (Viewport Lock 100vh)
* 原型通常为整页纵向无限滚动的展示页，而企业级指挥中心大盘必须是**全局视口锁定（Viewport Locked）**：
* **转译铁律**：
  * 页面根容器必须标定 `h-screen overflow-hidden d-flex flex-column bg-background`；
  * 顶层 Header、KPI 指标栏、Tab 导航栏声明 `shrink-0` 锁定在视口顶部；
  * 主舞台声明 `flex-grow-1 overflow-hidden position-relative`；
  * **多视图之间必须采用独占显隐控制 (`v-if`)**：严禁在带有 `d-flex` 的容器上使用 `v-show`，防止 `display: flex !important` 击穿隐藏导致多个视图垂直重叠串屏；
  * 仅允许活动视图内部滚动，全局滚动条必须统一定制为 7px 细微圆角滑块，杜绝 Windows 原生 17px 粗灰滚动轴。

### 原则 4：活样板对齐原则 (Existing Page Benchmark)
* 在动手写组件前，必须优先在目标工程的 `src/pages/apps/` 下寻找 1~2 个最成熟的高保真活样板（如 `Onboarding Hub` 或 `Recruitment Dashboard`）；
* 观察真实工程中使用的卡片阴影（`.app-card-surface`）、边框圆角、按钮间距（`gap-2 / gap-4`）、图标尺寸（16px / 20px / 24px），以真实工程的视觉质感作为验收基线，而非贴合粗糙的原型 HTML。

---

## 三、 JIT-2 实施方案强制自检清单 (Verification Checklist)

在 `aicoding-workflow` 的 JIT-2 架构方案呈报时，方案中必须包含本准则的符合性声明：

- [ ] **[逻辑吸收]** 是否已穷尽提取原型中的业务字段、流程步骤、计算逻辑与交互关系？
- [ ] **[样式清零]** 是否已彻底剥离原型的 Tailwind 内联类、随意负外边距与私有脏颜色？
- [ ] **[令牌对齐]** 字体是否严格对齐 5 级字阶扫描树（无任何 `< 12px` 文字）？
- [ ] **[色彩统一]** 是否严格遵循 60-30-10 白/冷灰基底（无暗黑+浅粉对冲）？
- [ ] **[视口锁定]** 大盘页面是否实现了 `100vh` 锁屏与单视口独占切换（无多视图堆叠与套娃滚动条）？

任何一项未达标，方案禁止提交人类审批，代码禁止落盘。
