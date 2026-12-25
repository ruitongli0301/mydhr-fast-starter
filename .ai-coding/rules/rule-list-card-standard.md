# 前端标准列表与卡片交付门禁规范 (Definition of Done)

## 一、 核心铁律与设计哲学

在进行任何前端业务列表、表单、卡片或抽屉的开发与重构时，**严禁以“先跑通表层流程”为由忽略微观规范**。所有页面必须强制通过以下 6 项标准门禁检查（Check-Matrix），方可视为交付。

---

## 二、 六大交付门禁检查矩阵 (Check-Matrix)

### 1. [DoD-1] 统一使用 useListPageInit Composable 驱动列表
- **禁止**：手写独立的 onMounted + fetchData 进行前端内存过滤与数组分页；
- **必须**：
  ```ts
  const { config, items, totalItems, page, pageSize, listLoading, fetchData, reload } = useListPageInit({
    config: {
      fields: ['实体编码'], // 如 cert_template, emp_employee
      dictionaries: ['字典编码1', '字典编码2'], // 如 cert_type, cert_lang, cert_status
    },
    list: {
      url: '/模块/实体/page', // 服务端分页接口
      defaultPageSize: 10,
      dataKey: 'rows',
      totalKey: 'total',
    },
  })
  ```
- 表格必须绑定 `<VDataTableServer>` 并监听 `@update:options`。

### 2. [DoD-2] 字段元数据、全栈小驼峰 (camelCase) 与多语言/权限全量覆盖
- **全栈字段编码统一为小驼峰 (camelCase)**：
  - 表格列定义 `allColumns` 的 `key`、后端返回行数据属性名、以及元数据字典索引键统一严格使用小驼峰（如 `batchNo`、`applyReason`、`effectiveDate`）；
  - 严禁在表格 `col.key` 中混用下划线物理列名，确保全栈单一契约；
- **动态字段多语言与权限过滤**：
  - 在 `config.fields` 中声明实体编码，系统自动请求 `POST /system/field/batch` 获取字段元数据与当前角色权限；
  - 表头 `headers` **必须强制使用 `getFieldPower` 进行列显隐过滤，并使用 `getFieldLabel` 进行动态字段名渲染**：
    ```ts
    const headers = computed(() => {
      return allColumns
        .filter(col => col.key === 'actions' || getFieldPower(config.value, '实体编码', col.key) !== 0)
        .map(col => ({
          title: getFieldLabel(config.value, '实体编码', col.key, col.fallback),
          key: col.key,
          sortable: col.sortable,
          width: col.width,
        }))
    })
    ```
- **静态资源多语言物理双写**：
  - 页面中的所有静态提示、按钮、表单 label **必须全面使用 `$t('模块.页面.词条', '中文保底')` 包装**；
  - **必须同步在 `src/plugins/i18n/locales/zh.json` 与 `src/plugins/i18n/locales/en.json` 中物理双写注册该词条的中英文翻译**，严禁仅依靠前端 fallback 字符串。

### 3. [DoD-3] 字典中心全动态驱动
- **禁止**：在前端硬编码静态下拉选项数组（如 `[{ title: '在职证明', value: '1' }]`）；
- **必须**：由 `config.dictionaries[dictCode]` 动态提取选项并驱动筛选下拉；
- **必须**：表格列中的枚举状态渲染（Badge / Chip / Tag）必须基于字典返回的 `dictLabel` 或 `listClass` 动态展示。

### 4. [DoD-4] 按钮级与字段级权限强制覆盖
- **必须**：为列表及卡片中的所有操作动作绑定 `v-hasPermi` 指令：
  - 新增：`v-hasPermi="['module:entity:add']"`
  - 编辑/启停：`v-hasPermi="['module:entity:edit']"`
  - 删除：`v-hasPermi="['module:entity:remove']"`
  - 导出/打印：`v-hasPermi="['module:entity:export']"`

### 5. [DoD-5] 新增 / 修改卡片与抽屉功能真实闭环
- **禁止**：只有列表没有有效卡片，或卡片内仅读写 localStorage 伪数据；
- **必须**：提供独立的组件化卡片（如 `EntityEditDialog.vue` 或 `EntityEditDrawer.vue` 或 `/edit/[id].vue`）；
- **生命周期规范**：
  1. 打开时：若为编辑状态，必须调用详情接口 `GET /{id}` 初始化表单数据；
  2. 提交时：必须进行表单规则校验（rules），调用后端持久化接口 `POST /save` 或 `PUT /update`；
  3. 保存成功：触发全局 SnackBar/Toast 提示，关闭弹窗并调用 `fetchData()` 自动刷新列表。

### 6. [DoD-6] 个人隐私与敏感数据安全脱敏
- **必须**：凡涉及身份证号、手机号、银行卡号、薪资金额等敏感字段，表格与详情抽屉中必须使用 `<SensitiveText :value="item.field" />` 进行掩码展示。

### 7. [DoD-7] 实体字段权限默认授予超级管理员 (roleId: 1) 与 Redis 缓存清理
- **核心铁律**：凡涉及新建或重构业务实体（`sys_entity`）及其字段（`sys_field`）时，**必须运行 `python .ai-coding/scripts/db_probe.py grant --entity "实体编码"` 为超级管理员 (ROLE_ID=1) 自动赋权，并清空 Redis 中 `000000:field_role_*` 缓存**；
- 门禁验证：调用 `/system/field/batch` 获取字段元数据时，验证返回字段的 `ispower` 状态，确保前端 `getFieldPower` 判定为 1/2，表头列正常呈现。

### 8. [DoD-8] 菜单路由对齐与孤儿 Mock 清理防漂移
- **路由绑定一致性**：
  - 侧边栏导航（`src/navigation/vertical/apps-and-pages.ts`）与动态菜单补丁表（`src/utils/menuRoutePatch.ts`）中的路由名称（`to: 'apps-xxx'`）必须与真实页面路径 100% 对齐；
  - 严禁重构了新目录却让菜单继续指向旧静态 Mock 页面；
- **禁止 Mock 数据遮蔽**：
  - 严禁在页面 SFC 中保留 `mockDefaultList` 或自定义计算属性覆盖 `useListPageInit` 的真实 `tableData`；
  - 必须直接将表格绑定至 `useListPageInit` 返回的响应式数据流。

### 9. [DoD-9] 网络请求库统一、$api 解包契约与表格插槽规范
- **请求客户端统一与自动解包规范**：
  - 统一使用 `import { $api } from '@/utils/api'`（基于 ofetch 封装，自动解包 `R.ok`、自动携带租户/多语言 Header）；
  - 严禁引用不存在的 `@/utils/request`；
  - **核心铁律：$api 在业务码 200 时已内建 unwrap 解包**，返回的 `res` 直接就是后端业务数据主体（或 `TableDataInfo` 分页对象），**严禁写 `if (res?.data)` 或 `stats.value = res.data`**！
  - **标准代码示例**：
    ```ts
    // ❌ 错误示范：大模型常见的 Axios 惯性，导致 res?.data 恒为 undefined，数据永远赋值失败！
    const res = await $api('/personnel/partyMember/stats')
    if (res?.data) { stats.value = res.data }
    
    // ✅ 正确示范：直接消费 res，或解构分页属性
    const res = await $api('/personnel/partyMember/stats')
    if (res) { stats.value = res }
    
    // 下拉选项/平铺列表
    const res = await $api('/personnel/partyOrg/queryList')
    orgOptions.value = (res || []).map((item: any) => ({ title: item.orgName, value: item.id }))
    ```
- **Vuetify 3 表格插槽契约规范（统一使用 item.xxx，严禁 item.raw.xxx）**：
  - 在本工程 Vuetify 3 (`3.3.22`) 环境中，`<VDataTableServer>` 插槽 `#item.colKey="{ item }"` 暴露的 `item` 在模板内直接映射数据记录；
  - 必须使用 `item.memberName`、`item.status`；**严禁使用 `item.raw.xxx`**（当 `raw` 未挂载时将触发 `TypeError: Cannot read properties of undefined` 导致整行渲染崩溃白屏）。
- **初次挂载请求防重**：
  - `<VDataTableServer>` 在挂载时会触发 `@update:options`，必须确保不与 setup 阶段的初始化产生初次并发双重查询；
  - 严禁粗暴删除搜索监听导致初次进入页面完全不发请求。

### 10. [DoD-10] 字段日期格式化与 VO 强绑定规范
- **VO 注解统一约束**：
  - 凡实体字段在 `sys_field` 中登记为 `CONTROL_TYPE='date'`，后端 VO 对应字段必须静态标注 `@JsonFormat(pattern = "yyyy-MM-dd")`；
  - 登记为 `CONTROL_TYPE='datetime'`，后端 VO 对应字段必须标注 `@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")`；
- **前端模板防裸露规范**：
  - 前端 Vue 模板中严禁直接插值裸时间戳或不带格式化的原始字段（如 `{{ item.applyDate }}`）；
  - 必须编写或复用 `formatDate(val)` 处理（或配合 `toLocaleDateString`），确保不同浏览器下均统一显示为 `YYYY-MM-DD` 格式。

### 11. [DoD-11] Vuetify 表格表头防折行与操作列右侧冻结规范 (No-Wrap & Sticky Actions)
- **表头文字严禁折行（Title Non-Breaking）**：
  - 表格标题必须完整展示，严禁由于宽度不足被浏览器自动折行显示（如“主持人”变成垂直排列、“主办党组\n织”）；
  - 表格组件必须声明 `class="text-no-wrap sticky-actions-table"`，依赖全局 SCSS 强制 `th, td { white-space: nowrap !important; word-break: keep-all !important; }`；
  - `allColumns` 中的 `minWidth` 必须按照字数预留安全基线：
    - 2~3 字（如姓名、状态）：至少 `110px ~ 120px`；
    - 4~5 字（如主办党组织、出勤情况、生效日期）：至少 `130px ~ 160px`；
    - 日期时间（如创建时间、开始时间）：至少 `160px ~ 180px`；
    - 关键主题/描述（如活动主题、申请批次号）：至少 `180px ~ 240px`；
    - 操作列：至少 `160px ~ 220px`。
- **操作列必须右侧冻结（Sticky Actions Column）**：
  - 数据表格必须声明 `class="sticky-actions-table"`；
  - 在横向滚动条滚动时，最右侧的操作列（包含查看、编辑、审批、删除等按钮）必须粘滞固定在屏幕最右侧（`position: sticky; right: 0;`），带有微阴影分割线，严禁操作列被横向滚动条挤出视口！

### 12. [DoD-12] 实体元数据五位一体前置设计规范 (Step 0 绝对原则)
- **开发前置原则**：
  - 实体元数据维护（`sys_entity`, `sys_field`, `field_i18n`, `sys_field_role`, `sys_dict`）必须作为前后端功能开发的第一道前置工序（Step 0），严禁未设计元数据先写前后端代码；
- **字典显式落地与现成库优先复用**：
  - 任何下拉/单选控件必须优先从系统现有字典库（如 `emp_emp_type`, `sys_yes_no` 等）检索复用，严禁随意滥建孤立字典；
  - 字典编码必须在开发时显式落地在代码中：
    - 前端在 `useListPageInit({ config: { dictionaries: [...] } })` 中显式声明；
    - 后端在 VO 中提供成对的 `xxxLabel` 字段并在 Service 中调用 `dictService.getDictLabel(...)` 翻译回填；
    - 前端使用 `item.xxxLabel || getDictLabel(dictCode, item.xxx)` 形成绝对韧性兜底。

### 13. [DoD-13] 弹窗与抽屉式子组件挂载时必须严格执行 v-if 惰性加载
- **杜绝生命周期偷跑**：
  - 列表页面如果引入了新建/编辑/审批抽屉子组件（如 `<XxxDrawer>` 或 `<XxxDialog>`），**父组件调用处必须包裹 `v-if="isOpen"`**；
  - **严禁裸挂**未加 `v-if` 的弹窗/抽屉组件，以防子组件的 `<script setup>` 在列表初次渲染时提前执行，造成 `/system/field/batch` 与 `/system/dict/batch` 的重复偷跑并发请求；
  - 同时保证抽屉关闭时组件被正确卸载，避免脏状态驻留。

### 14. [DoD-14] 数据字典全栈契约统一规范 (Title / Value 铁律)
- **统一结构**：后端 `POST /system/dict/batch` 与前端 `getDictItems(config, '...')` 统一输出标准结构 `[{ title: '...', value: '...', expand: '...' }]`；
### 15. [DoD-15] Smart Grid 智能网格可编辑单元格控件映射规范 (Control Types & Transfer 铁律)
- **严格基于元数据契约映射控件**：
  - 严禁在网格中千篇一律全部采用 `:edit-render="{ name: 'input' }"` 裸文本框！必须严格对照 `sys_field.CONTROL_TYPE` 与 `sys_field.DICT_CODE` 执行组件分类渲染：
  - **1. 日期类型 (`CONTROL_TYPE = 'date'` 或 `'datetime'`)**：
    - 必须使用 `<template #edit="{ row }"><vxe-input v-model="row.xxx" type="date" transfer clearable value-format="yyyy-MM-dd" @change="onCellSelectChange(row)" /></template>`；
    - 严禁使用普通文本输入框展示和编辑日期，防止用户输入非法日期字符串或失去日历面板支持。
  - **2. 离散枚举/字典类型 (`CONTROL_TYPE = 'select'` 或存在 `DICT_CODE`)**：
    - 必须使用 `<template #edit="{ row }"><vxe-select v-model="row.xxx" transfer @change="onCellSelectChange(row)"><vxe-option v-for="item in getDictItems(config, 'dict_type')" :key="item.value" :value="item.value" :label="item.title || item.label" /></vxe-select></template>`；
    - 严禁使用 vxe-table 原生 `:edit-render="{ name: 'select', options: [...] }"`（存在无法触发 `update:modelValue` 的底层事件缺陷）；
    - 必须配置 `transfer` 属性以确保弹层穿透表格容器；
    - 必须监听 `@change="onCellSelectChange(row)"` 触发 `tableRef.value.updateStatus(row)` 实现即时标脏。
  - **3. 文本与数字类型 (`CONTROL_TYPE = 'text' / 'number'`)**：
    - 使用 `:edit-render="canEdit(...) ? { name: 'input' } : undefined"` 或 `<template #edit><vxe-input v-model="row.xxx" /></template>`。






