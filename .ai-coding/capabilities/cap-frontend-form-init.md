---
id: CAP-FE-FORM-INIT
name: 前端标准卡片表单 Hook 底座 (useFormPageInit)
category: frontend / form
update: 2026-09-04
tags: [表单, 新增, 编辑, 卡片, 抽屉, useFormPageInit, FormPageSkeleton, getDictItems, 通用保存]
---

# 能力名称: 前端标准卡片表单 Hook 底座 (useFormPageInit)

## 1. 核心定位与适用场景
- **解决什么问题**：统一接管卡片表单（`VCard`）、抽屉（Drawer）或弹窗（Dialog）中的配置并行拉取（字典、字段权限、树数据）、编辑数据自动回显、骨架屏状态联动与防重复提交。
- **何时使用**：凡涉及新增页面（`create.vue`）、编辑页面（`edit-[id].vue`）、详情审批抽屉或包含 `<VForm>` 的卡片录入页面。

---

## 2. 核心调用契约 (Contract)

### A. 新增页面（Create）契约：
不传 `data` 参数，表单初始值在页面本地由 `ref({})` 显式定义：
```typescript
import { useFormPageInit } from '@/composables/useFormPageInit'
import { getDictItems, getTreeData, canEdit, getFieldLabel } from '@/utils/form-helpers'
import FormPageSkeleton from '@/components/FormPageSkeleton.vue'
import { $api } from '@/utils/api'

// 1. 初始化 Hook (并行加载元数据与字典)
const { loading, config, error, reload } = useFormPageInit({
  config: {
    fields: ['emp_transfer_record'],                                // 实体编码
    dictionaries: ['emp_transfer_type', 'emp_salary_change_type'],  // 字典编码数组
    trees: ['dept_tree'],                                           // 树形结构
  },
})

// 2. 本地声明表单数据初始值
const formRef = ref()
const saving = ref(false)
const formData = ref({
  empId: null,
  transferType: null,
  applyDate: '',
  toSalary: null,
  reason: '',
})

// 3. 标准防重复提交保存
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

### B. 编辑页面（Edit）契约：
传入 `data: { url: '/api/.../:id', id }`，`formData` 由 Hook 自动调用接口并返回响应式对象：
```typescript
const route = useRoute()
const id = route.params.id as string

const { loading, config, formData, error, reload } = useFormPageInit({
  config: {
    fields: ['emp_transfer_record'],
    dictionaries: ['emp_transfer_type'],
  },
  data: {
    url: '/personnel/transfer/:id', // :id 会被自动替换为真实 id
    id,
  },
})
```

---

## 3. 标准页面模板骨架 (Template Skeleton)

```vue
<template>
  <VCard>
    <VCardTitle class="pa-4">{{ $t('页面标题') }}</VCardTitle>

    <VCardText>
      <!-- 错误状态告警 -->
      <VAlert v-if="error" type="error" class="mb-4">
        {{ error }}
        <VBtn variant="text" size="small" class="ml-2" @click="reload">{{ $t('Retry') }}</VBtn>
      </VAlert>

      <!-- 骨架屏: 必须使用 FormPageSkeleton 且与 VForm 互斥 -->
      <FormPageSkeleton v-if="loading" :fields="6" :columns="2" />

      <!-- 表单内容 -->
      <VForm v-else ref="formRef">
        <VRow>
          <VCol cols="12" sm="6">
            <AppSelect
              v-model="formData.transferType"
              :label="getFieldLabel(config, 'emp_transfer_record', 'transferType', '调动类型')"
              :items="getDictItems(config, 'emp_transfer_type')"
              item-title="title"
              item-value="value"
              :rules="[v => !!v || $t('Required')]"
            />
          </VCol>
          <VCol cols="12">
            <AppTextarea
              v-model="formData.reason"
              :label="$t('Reason')"
              rows="3"
            />
          </VCol>
        </VRow>
      </VForm>
    </VCardText>

    <!-- 操作按钮 -->
    <VCardActions class="pa-4">
      <VSpacer />
      <VBtn variant="text" @click="router.back()">{{ $t('Cancel') }}</VBtn>
      <VBtn color="primary" :loading="saving" :disabled="loading || saving" @click="handleSave">
        {{ $t('Save') }}
      </VBtn>
    </VCardActions>
  </VCard>
</template>
```

---

## 4. 辅助函数快速索引 (@/utils/form-helpers)
| 辅助函数 | 作用 | 使用场景示例 |
| :--- | :--- | :--- |
| `getDictItems(config, 'dict_code')` | 获取下拉选项数组（固定返回 `[{ title, value, expand }]`） | `AppSelect` / `VSelect` 的 `:items` |
| `getTreeData(config, 'tree_code')` | 获取树形数据 | `TreeSelect` 的 `:data` |
| `canEdit(config, 'entity', 'field')` | 判断字段是否具有编辑权限 | `:readonly="!canEdit(...)"` |
| `getFieldLabel(config, 'entity', 'field', 'fallback')` | 动态多语言字段标签 | `:label="getFieldLabel(...)"` |

### 4.1 数据字典全栈统一契约铁律
- **统一结构**：后端 `POST /system/dict/batch` 与前端 `getDictItems()` 固定返回 `[{ title, value, expand }]`；
- **UI 零配置对齐**：与 Vuetify 3 默认属性天然一致，页面使用 `<VSelect :items="getDictItems(config, 'xxx')" />` 即可正常显示，**无需手动声明 `item-title` 和 `item-value`**；
- **严禁非标别名**：严禁在选择器组件中配置 `item-title="dictLabel"` 或 `item-value="dictValue"`，门禁脚本将直接阻断！

---

## 5. 抽屉/弹窗子组件调用契约 (强制 v-if 惰性加载与 immediate 响应)
1. **父页面挂载契约**：凡将表单抽取为 Drawer 或 Dialog 子组件供列表页调用的，父页面挂载处必须显式包裹 `v-if="isOpen"`：
```html
<!-- 父组件模板 -->
<UserEditDrawer
  v-if="isDrawerOpen"
  v-model:is-drawer-open="isDrawerOpen"
  :id="selectedId"
  @success="fetchData"
/>
```
**铁律原因**：避免子组件 `useFormPageInit` 在父页面初次挂载时提前执行，杜绝未打开弹窗就偷跑重复网络请求。

2. **子组件加载契约**：子组件监听 `isDrawerOpen` 或 `id` 触发详情加载时，必须配置 `{ immediate: true }`，确保在 `v-if` 初次挂载时能够立即触发初次拉取：
```typescript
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
