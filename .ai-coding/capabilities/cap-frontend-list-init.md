---
id: CAP-FE-LIST-INIT
name: 前端标准列表 Hook 底座 (useListPageInit)
category: frontend / hook
update: 2026-09-01
tags: [列表, 分页, 查询, 表格, 筛选, useListPageInit, VDataTableServer, 字段权限, 数据字典, system/field/batch, system/dict/batch]
---

# 能力名称: 前端标准列表 Hook 底座 (useListPageInit)

## 1. 核心定位与适用场景
- **解决什么问题**：统一管理动态字典拉取（`POST /system/dict/batch`）、字段元数据权限（`POST /system/field/batch`）、分页搜索与数据流转。
- **何时使用**：凡是开发后台管理列表、数据表格页，**必须包含 `config: { fields, dictionaries }` 动态配置**。

---

## 2. 核心调用契约 (Contract)

```typescript
import { useListPageInit } from '@/composables/useListPageInit'
import { getFieldPower, getFieldLabel } from '@/utils/form-helpers'

const {
  config,          // 包含动态字典与字段权限: config.value.dictionaries, config.value.fields
  items: tableData,// 表格数据行 (Ref<any[]>)
  totalItems,      // 总记录数 (Ref<number>)
  page,            // 当前页码 (Ref<number>)
  pageSize,        // 每页条数 (Ref<number>)
  listLoading,     // 综合加载状态 (Ref<boolean>)
  fetchData,       // 触发查询方法: fetchData(filterParams)
  handleSearch,    // 触发搜索 (重置到第1页)
  handleReset,     // 重置搜索条件
} = useListPageInit({
  config: {
    fields: ['cert_compliance_rule'], // 👈 动态加载实体字段权限与多语言 (/system/field/batch)
    dictionaries: ['cert_risk_level', 'cert_match_type'], // 👈 动态加载字典 (/system/dict/batch)
  },
  list: {
    url: '/certificate/compliance-rule/list', // 👈 后端标准 GET 列表接口
    defaultPageSize: 20,
    dataKey: 'rows',
    totalKey: 'total',
  },
})
```

---

## 3. 黄金最小标准代码骨架

```vue
<template>
  <VCard>
    <!-- 动态字典下拉选择 -->
    <VSelect
      v-model="filter.riskLevel"
      :items="config.dictionaries.cert_risk_level || []"
      item-title="dictLabel"
      item-value="dictValue"
      :label="$t('certificate.riskLevel', '风险等级')"
      clearable
    />

    <!-- 服务端数据表格 -->
    <VDataTableServer
      :items="tableData"
      :items-length="totalItems"
      :loading="listLoading"
      :headers="visibleHeaders"
      item-value="id"
      v-model:page="page"
      v-model:items-per-page="pageSize"
      @update:options="fetchData(filter)"
    />
  </VCard>
</template>
```
