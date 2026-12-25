<template>
  <VContainer class="fill-height justify-center align-center bg-background">
    <VCard width="440" class="vuexy-card pa-6">
      <div class="text-center mb-6">
        <VAvatar color="primary" size="48" rounded="lg" class="mb-3">
          <VIcon icon="mdi-rocket-launch-outline" color="white" size="26" />
        </VAvatar>
        <h2 class="text-h5 font-weight-bold">MyDHR FDE 培训工程</h2>
        <p class="text-body-2 text-medium-emphasis mt-1">
          真实 Sa-Token 鉴权 · SQLite 持久化 · 元数据字段权限
        </p>
      </div>

      <VForm @submit.prevent="handleLogin">
        <AppTextField
          v-model="form.username"
          label="账号"
          prepend-inner-icon="mdi-account-outline"
          class="mb-4"
        />
        <AppTextField
          v-model="form.password"
          label="密码"
          type="password"
          prepend-inner-icon="mdi-lock-outline"
          class="mb-5"
        />
        <VBtn
          type="submit"
          color="primary"
          block
          size="large"
          :loading="loading"
        >
          登录系统
        </VBtn>
      </VForm>
    </VCard>
  </VContainer>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { showToast } from '@/utils/api'

definePage({
  meta: {
    public: true,
    layout: 'blank',
  },
})

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const form = ref({
  username: 'admin',
  password: '123456',
})

async function handleLogin() {
  loading.value = true
  try {
    await userStore.login(form.value.username, form.value.password)
    showToast('登录成功', 'success')
    router.push('/')
  }
  finally {
    loading.value = false
  }
}
</script>
