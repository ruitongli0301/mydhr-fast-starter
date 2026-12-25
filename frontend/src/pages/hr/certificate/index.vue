<template>
  <div>
    <VCard class="vuexy-card mb-5 pa-5">
      <div class="d-flex flex-wrap align-center justify-space-between ga-3 mb-5">
        <div>
          <h2 class="text-h6 font-weight-bold">员工技能证书台账</h2>
          <div class="text-caption text-medium-emphasis mt-1">
            已接入五位一体元数据权限（字段隐藏/脱敏）与组织数据范围隔离
          </div>
        </div>
        <div class="d-flex ga-2">
          <VBtn
            v-if="userStore.hasPerm('hr:certificate:export')"
            color="secondary"
            variant="tonal"
            prepend-icon="mdi-download"
            :loading="exporting"
            @click="onExport"
          >
            导出 CSV
          </VBtn>
          <VBtn
            v-if="userStore.hasPerm('hr:certificate:add')"
            color="primary"
            prepend-icon="mdi-plus"
            @click="openDrawer(null)"
          >
            新增证书
          </VBtn>
        </div>
      </div>

      <VRow dense align="end">
        <VCol cols="12" sm="3">
          <AppSelect
            v-model="filter.deptId"
            :items="deptOptions"
            item-title="deptName"
            item-value="deptId"
            label="所属机构（授权范围）"
            placeholder="全部授权机构"
            clearable
          />
        </VCol>
        <VCol cols="12" sm="2">
          <AppSelect
            v-model="filter.certType"
            :items="getDictItems(config, 'emp_cert_type')"
            item-title="dictLabel"
            item-value="dictValue"
            label="证书类别"
            placeholder="全部类别"
            clearable
          />
        </VCol>
        <VCol cols="12" sm="2">
          <AppSelect
            v-model="filter.certStatus"
            :items="getDictItems(config, 'emp_cert_status')"
            item-title="dictLabel"
            item-value="dictValue"
            label="证书状态"
            placeholder="全部状态"
            clearable
          />
        </VCol>
        <VCol cols="12" sm="3">
          <AppTextField
            v-model="filter.keyword"
            label="证书名称"
            placeholder="输入关键字搜索"
            prepend-inner-icon="mdi-magnify"
            clearable
            @keyup.enter="handleSearch(filter)"
          />
        </VCol>
        <VCol cols="12" sm="2" class="d-flex ga-2">
          <VBtn color="primary" variant="tonal" @click="handleSearch(filter)">
            查询
          </VBtn>
          <VBtn color="secondary" variant="tonal" @click="onReset">
            重置
          </VBtn>
        </VCol>
      </VRow>
    </VCard>

    <VCard class="vuexy-card overflow-hidden">
      <VDataTableServer
        v-model:page="page"
        v-model:items-per-page="pageSize"
        :headers="visibleHeaders"
        :items="items"
        :items-length="totalItems"
        :loading="listLoading"
        item-value="id"
        @update:options="fetchData(filter)"
      >
        <template #item.certType="{ item }">
          <VChip size="small" variant="tonal" :color="getDictColor(config, 'emp_cert_type', item.certType)">
            {{ getDictLabel(config, 'emp_cert_type', item.certType) }}
          </VChip>
        </template>

        <template #item.certStatus="{ item }">
          <VChip size="small" variant="tonal" :color="getDictColor(config, 'emp_cert_status', item.certStatus)">
            {{ getDictLabel(config, 'emp_cert_status', item.certStatus) }}
          </VChip>
        </template>

        <template #item.issueDate="{ item }">
          {{ formatDate(item.issueDate) }}
        </template>

        <template #item.expireDate="{ item }">
          {{ formatDate(item.expireDate) }}
        </template>

        <template #item.actions="{ item }">
          <div class="d-flex ga-1">
            <VBtn
              size="small"
              variant="text"
              color="primary"
              @click="openDrawer(item.id)"
            >
              {{ userStore.hasPerm('hr:certificate:edit') ? '编辑' : '查看' }}
            </VBtn>
            <VBtn
              v-if="userStore.hasPerm('hr:certificate:remove')"
              size="small"
              variant="text"
              color="error"
              @click="onDelete(item)"
            >
              删除
            </VBtn>
          </div>
        </template>
      </VDataTableServer>
    </VCard>

    <CertificateFormDrawer
      v-if="drawerOpen"
      v-model="drawerOpen"
      :record-id="editingId"
      @saved="fetchData(filter)"
    />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useListPageInit } from '@/composables/useListPageInit'
import { useUserStore } from '@/stores/user'
import { $api, downloadFile, showToast } from '@/utils/api'
import {
  canView,
  formatDate,
  getDictColor,
  getDictItems,
  getDictLabel,
  getFieldLabel,
} from '@/utils/form-helpers'
import CertificateFormDrawer from './components/CertificateFormDrawer.vue'

const userStore = useUserStore()
const deptOptions = ref<any[]>([])
const drawerOpen = ref(false)
const editingId = ref<number | null>(null)
const exporting = ref(false)

const filter = ref<Record<string, any>>({
  deptId: null,
  certType: null,
  certStatus: null,
  keyword: '',
})

const {
  config,
  items,
  totalItems,
  page,
  pageSize,
  listLoading,
  fetchData,
  handleSearch,
  handleReset,
} = useListPageInit({
  config: {
    fields: ['emp_certificate'],
    dictionaries: ['emp_cert_type', 'emp_cert_status'],
  },
  list: {
    url: '/hr/certificate/list',
    defaultPageSize: 10,
    dataKey: 'rows',
    totalKey: 'total',
  },
})

const visibleHeaders = computed(() => {
  const allColumns = [
    { title: '工号', key: 'empNo', minWidth: 100, alwaysShow: true },
    { title: getFieldLabel(config.value, 'emp_certificate', 'empId', '持证员工'), key: 'empName', minWidth: 110, field: 'empId' },
    { title: '所属机构', key: 'deptName', minWidth: 130, alwaysShow: true },
    { title: getFieldLabel(config.value, 'emp_certificate', 'certName', '证书名称'), key: 'certName', minWidth: 180, field: 'certName' },
    { title: getFieldLabel(config.value, 'emp_certificate', 'certType', '证书类别'), key: 'certType', minWidth: 130, field: 'certType' },
    { title: getFieldLabel(config.value, 'emp_certificate', 'certNo', '证书编号'), key: 'certNo', minWidth: 150, field: 'certNo' },
    { title: getFieldLabel(config.value, 'emp_certificate', 'issueDate', '发证日期'), key: 'issueDate', minWidth: 120, field: 'issueDate' },
    { title: getFieldLabel(config.value, 'emp_certificate', 'expireDate', '到期日期'), key: 'expireDate', minWidth: 120, field: 'expireDate' },
    { title: getFieldLabel(config.value, 'emp_certificate', 'certStatus', '证书状态'), key: 'certStatus', minWidth: 110, field: 'certStatus' },
    { title: getFieldLabel(config.value, 'emp_certificate', 'remark', '备注说明'), key: 'remark', minWidth: 180, field: 'remark' },
    { title: '操作', key: 'actions', minWidth: 140, sortable: false, alwaysShow: true },
  ]
  return allColumns.filter(col => col.alwaysShow || (col.field && canView(config.value, 'emp_certificate', col.field)))
})

function openDrawer(id: number | null) {
  editingId.value = id
  drawerOpen.value = true
}

function onReset() {
  handleReset(filter.value)
}

async function onExport() {
  if (exporting.value)
    return
  exporting.value = true
  try {
    await downloadFile('/hr/certificate/export', filter.value, '员工技能证书台账.csv')
    showToast('导出成功', 'success')
  }
  finally {
    exporting.value = false
  }
}

async function onDelete(item: any) {
  if (!window.confirm(`确认删除【${item.empName} - ${item.certName}】的证书记录吗？`))
    return
  await $api(`/hr/certificate/${item.id}`, { method: 'DELETE' })
  showToast('删除成功', 'success')
  fetchData(filter.value)
}

onMounted(async () => {
  const res = await $api('/system/dept/list')
  deptOptions.value = res.data || []
})
</script>
