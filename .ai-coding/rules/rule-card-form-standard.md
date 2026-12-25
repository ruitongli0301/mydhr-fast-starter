# 前端标准卡片表单交付门禁规范 (Definition of Done - Card & Form)

## 一、 核心定位与适用场景

本规范为前端所有基于卡片（`VCard`）、表单（`<VForm>`）、抽屉（Drawer）或弹窗（Dialog）的**新增、修改、流转与审批页面**的统一开发标准与硬性交付门禁。
**核心原则**：
- **模板先行，脚手架开道**：严禁新建空白 Vue 文件自由发挥！必须使用 `python .ai-coding/scripts/scaffold_generator.py --type drawer` 生成开箱即用的黄金骨架，仅在预留槽位中填充业务字段！
- **严禁手写下拉数据加载**：实体下拉数据源统一收敛为系统动态 SQL 字典（`dict_category='sql'`），通过 `useFormPageInit({ config: { dictionaries: [...] } })` 批量拉取，严禁手写 `loadOrgs()`！
- **严格遵循 ofetch 契约**：底座 `$api` 基于 ofetch，GET 参数必须用 `query:`，POST/PUT 载荷必须用 `body:`，底层自动解包，严禁使用 Axios 风格的 `params:`/`data:` 及 `res?.data`！

---

## 二、 卡片表单六大交付门禁检查矩阵 (Check-Matrix)

### 1. [DoD-Form-1] 统一使用 useFormPageInit 组合式 Hook
- **禁止**：在 `onMounted` 中手动并发调用 `$api` 拉取多个字典或详情，严禁手动维护孤立的 `loading` 标志；
- **必须**：
  ```typescript
  import { useFormPageInit } from '@/composables/useFormPageInit'
  ```
- **新增页面（Create）规范**：
  - **不传** `data` 参数，表单初始值在页面本地 `ref({})` 声明：
    ```typescript
    const { loading, config, error, reload } = useFormPageInit({
      config: {
        fields: ['entity_code'],                    // 实体编码
        dictionaries: ['dict_code_1', 'dict_code_2'], // 数据字典编码数组
        trees: ['dept_tree'],                       // 组织或分类树
      },
    })
    
    const formData = ref({
      fieldA: '',
      fieldB: null,
    })
    ```
- **编辑/详情页面（Edit）规范**：
  - **显式传入** `data: { url: '/api/.../:id', id }`，`formData` 由 Hook 自动调用后端详情接口并返回响应式对象：
    ```typescript
    const route = useRoute()
    const id = route.params.id as string
    
    const { loading, config, formData, error, reload } = useFormPageInit({
      config: {
        fields: ['entity_code'],
        dictionaries: ['dict_code_1'],
      },
      data: {
        url: '/personnel/transfer/:id',
        id,
      },
    })
    ```

---

### 2. [DoD-Form-2] 骨架屏加载与表单互斥规范
- **必须引入**：
  ```typescript
  import FormPageSkeleton from '@/components/FormPageSkeleton.vue'
  ```
- **生命周期互斥铁律**：
  - 骨架屏与 `<VForm>` 必须使用 `v-if="loading"` 与 `v-else` 形成互斥显示，**严禁使用 `v-show`**（防止组件未初始化即提前挂载或高度塌陷）；
  - `:fields` 数量应与实际表单字段数大致匹配（如 `:fields="6" :columns="2"`）；
  - 错误状态使用 `<VAlert v-if="error" type="error">` 并提供 `@click="reload"` 重试按钮。
  ```vue
  <VCardText>
    <VAlert v-if="error" type="error" class="mb-4">
      {{ error }}
      <VBtn variant="text" size="small" class="ml-2" @click="reload">{{ $t('Retry') }}</VBtn>
    </VAlert>

    <FormPageSkeleton v-if="loading" :fields="8" :columns="2" />

    <VForm v-else ref="formRef">
      <VRow>...</VRow>
    </VForm>
  </VCardText>
  ```

---

### 3. [DoD-Form-3] 字典与树结构动态消费辅助函数
- **禁止**：在页面中手写硬编码的下拉选项数组（如 `const typeOptions = [{ title: '...', value: '...' }]`）；
- **必须**：统一使用 `@/utils/form-helpers` 中的标准辅助函数提取选项：
  ```typescript
  import { getDictItems, getTreeData, canEdit, hasPermission, getFieldLabel } from '@/utils/form-helpers'
  ```
  - **下拉选择器**：
    ```vue
    <AppSelect
      v-model="formData.transferType"
      :label="getFieldLabel(config, 'emp_transfer_record', 'transferType', '调动类型')"
      :items="getDictItems(config, 'emp_transfer_type')"
      item-title="title"
      item-value="value"
    />
    ```
  - **树形选择器**：
    ```vue
    <TreeSelect
      v-model="formData.deptId"
      :label="$t('Department', '所属部门')"
      :data="getTreeData(config, 'dept_tree')"
    />
    ```

---

### 4. [DoD-Form-4] 全栈统一小驼峰 (camelCase) 与动态字段标签/权限绑定铁律
- **全栈字段编码统一为小驼峰 (camelCase)**：
  - 业务实体属性、前端 `formData` 状态键、表头 `col.key` 以及元数据寻址参数统一使用小驼峰（如 `memberName`、`salaryBase`、`applyReason`）；
  - 严禁在前端表单控件中传入下划线物理列名，杜绝底层双向猜解与胶水映射；
- **表单控件动态国际化标签绑定铁律**：
  - **严禁在卡片、抽屉或弹窗表单控件上写死静态中文 `label="..."`**；
  - 所有表单控件（`AppTextField`、`AppSelect`、`AppTextarea`、`VTextField` 等）必须强制使用 `:label="getFieldLabel(config, 'entityCode', 'fieldCode', '保底中文')"` 动态绑定；
  - 若为必填字段，拼接星号标志：`:label="`${getFieldLabel(config, 'entityCode', 'fieldCode', '保底中文')} *`"`；
- **必填约束**：
  - 根据 `sys_field` 元数据中 `FIELD_IS_NULL === '0'`，输入控件绑定 `:rules="[v => !!v || '此项为必填项']"`；
- **显隐与编辑权限控制（三态闭环契约）**：
  - **三态定义**：后端 `/system/field/batch` 返回元数据中的 `ispower` 取值：
    - `0` (无权限/隐藏)：前端**绝对不得渲染**该字段！
    - `1` (只读权限)：前端正常渲染展示，但**必须置为只读/禁用状态，严禁修改**！
    - `2` (读写权限)：前端正常展示且允许编辑。
  - **显隐控制标准语法**：
    - 针对字段外层列容器 `<VCol>` 或控件自身，统一绑定：
      ```vue
      <VCol v-if="getFieldPower(config, 'entityCode', 'fieldCode') !== 0" cols="12" sm="6">
      ```
  - **只读/禁用控制标准语法**：
    - 输入类控件（`VTextField`、`AppTextField`、`VTextarea`、`AppTextarea`）：
      ```vue
      :readonly="!canEdit(config, 'entityCode', 'fieldCode')"
      ```
    - 选择/开关/日期类控件（`VSelect`、`AppSelect`、`VCheckbox`、`AppDatePicker`）：
      ```vue
      :readonly="!canEdit(config, 'entityCode', 'fieldCode')"
      :disabled="!canEdit(config, 'entityCode', 'fieldCode')"
      ```
  - **分组标题/卡片分段联动隐藏铁律**：
    - 若表单存在分区标题（如“基本身份信息”、“组织关系”），当该分区下所有字段的 `ispower === 0` 时，标题行必须通过 `.some(...)` 自动隐藏，严禁出现孤立标题：
      ```vue
      <VCol v-if="['fieldA', 'fieldB', 'fieldC'].some(f => getFieldPower(config, 'entityCode', f) !== 0)" cols="12">
        <span class="text-subtitle-2 font-weight-bold text-primary">分段标题</span>
      </VCol>
      ```
  - **工具导入标准规范**：
    - 表单文件必须从 `@/utils/form-helpers` 完整引入权限辅助工具：
      ```typescript
      import { canEdit, getDictItems, getFieldLabel, getFieldPower } from '@/utils/form-helpers'
      ```

---

### 5. [DoD-Form-5] 防重复提交与保存按钮状态
- **防重复提交铁律**：
  - 必须声明 `const saving = ref(false)`；
  - 提交前校验表单 `const { valid } = await formRef.value?.validate()`，校验不通过立即返回；
  - 必须在 `try-finally` 中重置 `saving.value = false`：
    ```typescript
    async function handleSave() {
      if (saving.value) return
      const { valid } = await formRef.value?.validate()
      if (!valid) return
    
      saving.value = true
      try {
        await $api('/system/common/emp_transfer_record/save', {
          method: 'POST',
          body: { data: formData.value },
        })
        router.back()
      }
      finally {
        saving.value = false
      }
    }
    ```
- **按钮状态绑定**：
  ```vue
  <VBtn
    color="primary"
    :loading="saving"
    :disabled="loading || saving"
    @click="handleSave"
  >
    {{ $t('Save', '保存') }}
  </VBtn>
  ```

---

### 6. [DoD-Form-6] 保存接口契约与删除确认
- **接口契约**：
  - 表单保存优先对接通用保存底座 `POST /system/common/{entityCode}/save`；
  - 或对接由后端 Controller 明确提供的业务接口（如 `POST /personnel/transfer/create`）；
  - **严禁使用虚构的 URL**（如 `/api/hr/transfer`）；
- **删除操作（编辑页）**：
  - 必须使用 `<VDialog>` 进行二次确认，**严禁使用原生 `window.confirm()`**。

---

### 7. [DoD-Form-7] 抽屉/弹窗子组件强制 v-if 惰性加载铁律 (Lazy Loading)
- **生命周期穿透风险**：
  - 在 Vue 3 中，当父组件直接在模板中声明子组件（如 `<XxxDrawer v-model:is-drawer-open="isOpen" />`）而缺少 `v-if` 时，哪怕抽屉在视觉上关闭，子组件的 `<script setup>` 依然会在父组件挂载时**立即无条件执行**；
  - 若子组件内调用了 `useFormPageInit`，将直接向网关发出 `/system/field/batch` 与 `/system/dict/batch`，导致未打开抽屉就造成**首屏并发重复请求与不必要的网络流量浪费**！
- **强制约束铁律 (父子双向契约)**：
  1. **父组件挂载铁律**：必须在父页面调用抽屉/弹窗子组件标签上包裹 `v-if` 条件渲染：
     ```html
     <!-- ✅ 正确规范：未打开前 0 实例挂载，0 网络开销，0 渲染损耗 -->
     <XxxDrawer
       v-if="isDrawerOpen"
       v-model:is-drawer-open="isDrawerOpen"
       :id="selectedId"
       @success="handleDrawerSuccess"
     />
     ```
  2. **子组件响应铁律 (防初次打开空白)**：
     - 当父组件使用 `v-if` 挂载时，子组件创建时 `props.isDrawerOpen` 的初始值即为 `true`；
     - 若子组件使用 `watch` 监听显隐并调用 `loadDetail`，**必须显式声明 `{ immediate: true }`**（或在 `onMounted` 中联合触发）：
       ```typescript
       // ✅ 子组件正确响应：immediate 确保 v-if 动态挂载时立即触发初次加载
       watch(
         () => [props.isDrawerOpen, props.id],
         ([val, id]) => {
           if (val && id) {
             loadDetail(id)
           }
         },
         { immediate: true },
       )
       ```
     - **严禁**编写不带 `immediate: true` 的裸 `watch(() => props.isDrawerOpen)`，否则在 `v-if` 场景下初次打开时无法捕获变更，导致单据详情不发请求、弹窗呈现空白！
---

### 8. [DoD-Form-8] 下拉数据源统一收敛为系统字典铁律
- **严禁**：在抽屉/表单中手写异步加载下拉数据的方法（如 `loadOrgs`、`loadDepts`），严禁在组件生命周期内私自发起未统一管控的 HTTP 请求；
- **必须**：
  - 单表实体轻量下拉（如党组织、部门、员工）：在后端配置为 `sys_dict_type` 的 SQL 动态字典（`dict_category='sql'`）；
  - 前端组件统一在 `useFormPageInit({ config: { dictionaries: ['party_org_select'] } })` 批量拉取，并通过 `getDictItems(config, 'party_org_select')` 优雅消费。

---

### 9. [DoD-Form-9] 提交 Payload 净化与只读审计属性清洗铁律
- **严禁**：直接将从接口回显出来的整个 `formData.value` 原封不动作为 `body` 提交（如 `body: formData.value`）。这会导致后端返回的只读元数据（`createTime`, `updateTime`, `createBy`, `updateBy`, `children`, `params` 等）全量抛回，引发 Jackson 反序列化 400 崩溃或未知字段污染；
- **必须**：
  1. 显式解构并构造只包含业务表单属性的纯净 `payload` 对象进行提交；
  2. 日期选择框字段在提交前统一进行 `String(val).substring(0, 10)` 截断清洗，确保为干净的 `yyyy-MM-dd` 格式，禁止携带时分秒字符串或 Date 原始对象。

---

### 10. [DoD-Form-10] 垂直 Flex 布局下 AppTextField 防拉伸与树节点微色调高亮
- **AppTextField 防纵向拉伸**：
  - `AppTextField` 根元素自带 `flex-grow-1`。在任何垂直弹性容器（如 `d-flex flex-column` 或高度为 `h-100` 的卡片）中使用 `AppTextField` 时，**必须外包 `<div class="flex-grow-0 flex-shrink-0">` 容器**，杜绝其纵向拉伸撑满多余空间并在下方留下大块空白；
- **树节点微色调高亮 (Tonal Light Accent)**：
  - 树形/列表节点选中激活时，**严禁使用覆盖式实心纯色背景**（避免与节点内 Primary 色图标/文字同色隐形）；
  - 必须采用轻质主题色底色（`background: rgba(var(--v-theme-primary), 0.12)`）搭配 `border-left: 3px solid rgb(var(--v-theme-primary))` 高亮竖条，确保展开箭头与业务图标清晰可辨。

---

### 11. [DoD-Form-11] 树形层级导引虚线与叶子节点拐角连接线铁律 (Tree Guide Lines)
- **严禁**：在树形节点的叶子节点上使用没有任何连接线的粗暴纯空白占位（如 `<span style="width: 24px;">`），这会导致展开上级节点时，同级叶子节点与下级叶子节点连续出现无箭头图标，让人眼产生“同级节点被误认为下级子项”的严重错觉；
- **必须**：
  1. **层级导引虚线槽位 (`.tree-indent-unit`)**：根据 `node.level` 循环渲染 20px 宽度的导引槽位，贯通上下级的纵向虚线；
  2. **叶子节点拐角连接线 (`.tree-leaf-connector` + `.tree-leaf-arm`)**：无子节点的叶子节点必须渲染 `border-inline-start` 与 `border-block-end` 构成的 90 度 `└─` 虚线拐角，水平指向当前节点图标，视觉上明确锚定到上级垂直虚线上；
  3. **语义化规格图标与副标题文本区隔**：根据业务规格（如党委/总支/支部/小组）赋予不同 Tabler 图标，并在副标题中显式标注层级类型文本。


