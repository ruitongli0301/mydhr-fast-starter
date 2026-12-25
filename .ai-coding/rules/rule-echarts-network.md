---
id: RULE-ECHARTS-NETWORK
name: ECharts 复杂关系图谱与富图表工程研发规范
category: frontend / rule / echarts-network
update: 2026-11-03
tags: [ECharts, 力导向拓扑图, 关系网络, 物理引擎参数, 双重Resize兜底, 容器高度链, 内存泄漏防护, 暗黑模式]
---

# ECharts 复杂关系图谱与富图表工程研发规范 (ECharts Force Graph & Rich Visualization Standards)

> **适用场景**：系统全栈所有基于 ECharts 构建的力导向图谱（Graph）、数据血缘图、主数据实体网络、知识图谱、因果推演沙盘及富图表组件。  
> **核心原则**：“**物理参数动态散开 + 容器高度链保底不挤压 + 双重时序 Resize 兜底 + 卸载期 100% 内存销毁 + 暗黑模式变量映射**”。

---

## 一、 力导向物理引擎参数黄金基线 (Force-Directed Physics Baseline)

传统力导向图翻车核心根因：**斥力过小或引力过大，导致上百节点密集聚拢成“中心黑洞”；或者边长过短，文字与连线重叠乱作一团**。  
全系统 ECharts 力导向拓扑图配置必须严格对齐以下黄金物理参数基线：

```typescript
// 🛡️ 标准力导向物理引擎配置 (适用于 20~200 节点的中大型拓扑网络)
series: [
  {
    type: 'graph',
    layout: 'force',
    roam: true,                 // 必须开启平移与缩放 (Roam)
    draggable: true,            // 必须允许节点鼠标拖拽，拖拽后自动固定或释放
    force: {
      // 1. 排斥力斥力系数 (Repulsion)：
      // 节点数 < 30 时建议 180~200；节点数 >= 30 时必须 >= 220；杜绝挤压重叠！
      repulsion: 220,
      
      // 2. 边长弹性区间 (EdgeLength)：
      // 严禁固定死写单一数值，必须使用区间弹性展开，保证主次节点错落有致
      edgeLength: [70, 220],
      
      // 3. 重心引力系数 (Gravity)：
      // 严禁超过 0.08！标准黄金值为 0.05 ~ 0.06，防止向心加速度过大导致节点向中心堆叠
      gravity: 0.06,
      
      // 4. 摩擦系数阻尼 (Friction)：
      friction: 0.6,
    },
    // 标签与连线防遮挡
    label: {
      show: true,
      position: 'bottom',
      distance: 6,
      fontSize: 12,
    },
    edgeSymbol: ['none', 'arrow'],
    edgeSymbolSize: [4, 8],
    lineStyle: {
      curveness: 0.15,          // 弧线微曲，杜绝多条重叠直线的交叠混淆
    },
  }
]
```

---

## 二、 容器高度链与保底防线 (Container Height Chain & Defenses)

传统开发常见翻车：**在页面根容器写 `height: calc(100vh - 64px - 24px)`，叠加 Vuexy 布局自带的 Navbar 与 Padding 后，导致图表卡片被严重挤压成“扁平缝隙”，节点完全展不开**。

### 1. 容器高度三级保底红线
必须从根容器到 ECharts 挂载节点建立完整、透气的弹性高度链：
1. **页面根容器 (Page Root)**：
   * 采用 `style="height: calc(100vh - 84px); min-height: 780px;"`；
   * 消除框架外边距叠加带来的高度压迫，设定 780px 保底高度，小屏幕下允许纵向平滑滚动；
2. **中间画布外层卡片 (Chart Card)**：
   * 声明 `min-height: 650px; flex-grow: 1;`，并在弹性盒模型中拉满可用空间；
3. **ECharts 挂载 DOM 容器 (Chart Mount Node)**：
   * 必须声明保底尺寸与弹性撑满：
     ```html
     <div
       ref="chartContainerRef"
       style="min-height: 580px; flex: 1 1 auto; width: 100%; height: 100%;"
     />
     ```
   * 严禁将挂载节点写死固定小高度（如 `height: 350px`）。

---

## 三、 双重时序 Resize 兜底机制 (Double-Timing Resize Guardrail)

由于后端主数据/图谱数据均为异步接口获取，在初次 `initChart()` 时，Vue 响应式与 Flex 容器尺寸可能尚未完全重排到位，容易导致 ECharts 捕获到 0 宽或未展开的紧缩尺寸。

### 必须严格落地的双重时序兜底模式：
```typescript
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'

const chartContainerRef = ref<HTMLElement | null>(null)
let chartInstance: echarts.ECharts | null = null

// 统一的自适应防抖 Resize 函数
function handleWindowResize() {
  if (chartInstance && !chartInstance.isDisposed()) {
    chartInstance.resize()
  }
}

async function loadGraphData() {
  try {
    const data = await api.getGraphData()
    updateChartOptions(data)
    
    // 🛡️ 兜底 1：数据更新并挂载后的 DOM nextTick 强制触发 Resize
    await nextTick()
    chartInstance?.resize()
  } catch (error) {
    console.error('加载图谱数据异常:', error)
  }
}

onMounted(() => {
  if (chartContainerRef.value) {
    chartInstance = echarts.init(chartContainerRef.value)
    window.addEventListener('resize', handleWindowResize)
  }

  loadGraphData()

  // 🛡️ 兜底 2：300ms 延时二次兜底（等待父级布局过渡动画或抽屉动画稳定）
  setTimeout(() => {
    if (chartInstance && !chartInstance.isDisposed()) {
      chartInstance.resize()
    }
  }, 300)
})

// 🛑 内存泄漏刚性防御：离开页面时必须安全销毁
onUnmounted(() => {
  window.removeEventListener('resize', handleWindowResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
```

---

## 四、 内存泄漏刚性防御 (Anti-Memory-Leak Discipline)

在 SPA 单页面应用中，ECharts 实例与未解绑的全局事件监听是**前端内存泄漏第一大杀手**：
1. **必须在 `onUnmounted` 中成对清理**：
   * 严禁只在 `onMounted` 注册 `window.addEventListener('resize')` 而不在 `onUnmounted` 执行 `removeEventListener`；
   * 必须显式执行 `chartInstance.dispose()` 释放 WebGL/Canvas 上下文与 DOM 句柄；
2. **避免多次 `echarts.init`**：
   * 重复加载数据时，必须复用已有 `chartInstance.setOption(..., true)`，严禁每次请求都重新执行 `echarts.init()`。

---

## 五、 暗黑模式 (Dark Mode) 适配与设计令牌映射

ECharts 节点、连线、背景色与 Tooltip 严禁手写静态十六进制绝对值（如 `#333333`、`#F8F7FA`、`#FFFFFF`）：
* 背景色透明化：`backgroundColor: 'transparent'`，自然透出 Vuexy 的底层表面色；
* 文字与连线颜色消费系统计算样式：
  ```typescript
  import { useTheme } from 'vuetify'
  const theme = useTheme()

  // 动态读取当前主题下的文字与边框色
  const isDark = computed(() => theme.current.value.dark)
  const textColor = computed(() => isDark.value ? '#E1DEF5' : '#4B465C')
  const borderColor = computed(() => isDark.value ? 'rgba(255,255,255,0.12)' : 'rgba(75,70,92,0.12)')
  ```
