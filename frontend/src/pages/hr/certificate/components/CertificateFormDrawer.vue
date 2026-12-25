<template>
  <VNavigationDrawer
    :model-value="modelValue"
    location="right"
    temporary
    width="520"
    @update:model-value="$emit('update:modelValue', $event)"
  >
    <div class="pa-5 d-flex align-center justify-space-between border-b">
      <div class="text-h6 font-weight-bold">
        {{ recordId ? (isReadOnly ? '证书详情' : '编辑员工证书') : '新增员工证书' }}
      </div>
      <VBtn icon="mdi-close" variant="text" color="secondary" size="small" @click="close" />
    </div>

    <FormPageSkeleton v-if="loading" />

    <div v-else class="pa-5">
      <VForm ref="formRef" @submit.prevent="handleSave">
        <AppSelect
          v-if="canView(config, 'emp_certificate', 'empId')"
          v-model="localForm.empId"
          :items="personOptions"
          item-title="empName"
          item-value="id"
          :label="getFieldLabel(config, 'emp_certificate', 'empId', '持证员工')"
          :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'empId')"
          :rules="[required('请选择持证员工')]"
          class="mb-4"
        >
          <template #item="{ props, item }">
            <VListItem v-bind="props" :subtitle="`${item.raw.empNo} · ${item.raw.positionName}`" />
          </template>
        </AppSelect>

        <AppTextField
          v-if="canView(config, 'emp_certificate', 'certName')"
          v-model="localForm.certName"
          :label="getFieldLabel(config, 'emp_certificate', 'certName', '证书名称')"
          :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'certName')"
          :rules="[required('请输入证书名称')]"
          class="mb-4"
        />

        <AppSelect
          v-if="canView(config, 'emp_certificate', 'certType')"
          v-model="localForm.certType"
          :items="getDictItems(config, 'emp_cert_type')"
          item-title="dictLabel"
          item-value="dictValue"
          :label="getFieldLabel(config, 'emp_certificate', 'certType', '证书类别')"
          :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'certType')"
          :rules="[required('请选择证书类别')]"
          class="mb-4"
        />

        <AppTextField
          v-if="canView(config, 'emp_certificate', 'certNo')"
          v-model="localForm.certNo"
          :label="getFieldLabel(config, 'emp_certificate', 'certNo', '证书编号')"
          :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'certNo')"
          :hint="!canEdit(config, 'emp_certificate', 'certNo') ? '当前角色无权修改此敏感字段' : ''"
          persistent-hint
          :rules="[required('请输入证书编号')]"
          class="mb-4"
        />

        <VRow dense class="mb-2">
          <VCol cols="6">
            <AppTextField
              v-if="canView(config, 'emp_certificate', 'issueDate')"
              v-model="localForm.issueDate"
              type="date"
              :label="getFieldLabel(config, 'emp_certificate', 'issueDate', '发证日期')"
              :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'issueDate')"
              :rules="[required('请选择发证日期')]"
            />
          </VCol>
          <VCol cols="6">
            <AppTextField
              v-if="canView(config, 'emp_certificate', 'expireDate')"
              v-model="localForm.expireDate"
              type="date"
              :label="getFieldLabel(config, 'emp_certificate', 'expireDate', '到期日期')"
              :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'expireDate')"
            />
          </VCol>
        </VRow>

        <AppSelect
          v-if="canView(config, 'emp_certificate', 'certStatus')"
          v-model="localForm.certStatus"
          :items="getDictItems(config, 'emp_cert_status')"
          item-title="dictLabel"
          item-value="dictValue"
          :label="getFieldLabel(config, 'emp_certificate', 'certStatus', '证书状态')"
          :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'certStatus')"
          :rules="[required('请选择证书状态')]"
          class="mb-4"
        />

        <AppTextarea
          v-if="canView(config, 'emp_certificate', 'remark')"
          v-model="localForm.remark"
          :label="getFieldLabel(config, 'emp_certificate', 'remark', '备注说明')"
          :readonly="isReadOnly || !canEdit(config, 'emp_certificate', 'remark')"
          rows="3"
          class="mb-5"
        />

        <div class="d-flex justify-end ga-2 pt-3 border-t">
          <VBtn variant="tonal" color="secondary" @click="close">取消</VBtn>
          <VBtn
            v-if="!isReadOnly"
            type="submit"
            color="primary"
            :loading="saving"
            :disabled="saving"
          >
            保存提交
          </VBtn>
        </div>
      </VForm>
    </div>
  </VNavigationDrawer>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import FormPageSkeleton from '@/components/FormPageSkeleton.vue'
import { useFormPageInit } from '@/composables/useFormPageInit'
import { useUserStore } from '@/stores/user'
import { $api, showToast } from '@/utils/api'
import { canEdit, canView, getDictItems, getFieldLabel } from '@/utils/form-helpers'

const props = defineProps<{
  modelValue: boolean
  recordId: number | null
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'saved'): void
}>()

const userStore = useUserStore()
const formRef = ref()
const saving = ref(false)
const personOptions = ref<any[]>([])
const required = (msg: string) => (v: unknown) => !!v || msg

const isReadOnly = computed(() => {
  if (props.recordId)
    return !userStore.hasPerm('hr:certificate:edit')
  return !userStore.hasPerm('hr:certificate:add')
})

const { loading, config, formData } = useFormPageInit({
  config: {
    fields: ['emp_certificate'],
    dictionaries: ['emp_cert_type', 'emp_cert_status'],
  },
  data: props.recordId ? { url: '/hr/certificate/:id', id: props.recordId } : undefined,
})

const localForm = ref<Record<string, any>>({
  id: null,
  empId: null,
  certName: '',
  certType: 'RISK',
  certNo: '',
  issueDate: '',
  expireDate: '',
  certStatus: 'VALID',
  remark: '',
})

watch(formData, (val) => {
  if (val && Object.keys(val).length > 0)
    localForm.value = { ...val }
}, { immediate: true })

function close() {
  emit('update:modelValue', false)
}

async function handleSave() {
  if (saving.value)
    return
  const { valid } = await formRef.value?.validate()
  if (!valid)
    return

  saving.value = true
  try {
    if (props.recordId) {
      await $api('/hr/certificate', { method: 'PUT', body: localForm.value })
      showToast('更新成功', 'success')
    }
    else {
      await $api('/hr/certificate', { method: 'POST', body: localForm.value })
      showToast('新增成功', 'success')
    }
    emit('saved')
    close()
  }
  finally {
    saving.value = false
  }
}

onMounted(async () => {
  const res = await $api('/system/person/list')
  personOptions.value = res.data || []
})
</script>
