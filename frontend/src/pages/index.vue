<template>
  <div>
    <!-- 顶部问候横幅（参考系统个人工作台视觉规范） -->
    <VRow class="mb-5">
      <VCol cols="12" lg="8">
        <VCard class="welcome-banner pa-6 d-flex flex-wrap align-center justify-space-between ga-4 h-100">
          <div>
            <div class="d-flex align-baseline flex-wrap ga-2 mb-2">
              <span class="greeting-prefix">{{ greetingText }}，</span>
              <span class="greeting-tenant">{{ displayUserName }}</span>
            </div>
            <div class="text-body-2 mb-1" style="color: #FF9F43">
              幸运有你！<span class="text-medium-emphasis">携手走过</span>
              <span class="font-weight-bold mx-1" style="color: #5A8DEE; font-size: 16px">365</span>
              <span class="text-medium-emphasis">天</span>
            </div>
            <div class="text-caption text-medium-emphasis">
              今天也是元气满满的一天 ✨
            </div>
          </div>

          <div class="welcome-capsule pa-4 d-flex align-center ga-3">
            <div>
              <div class="text-caption text-white" style="opacity: 0.85">MyDHR 工程化基座</div>
              <div class="text-subtitle-1 font-weight-bold text-white">底座能力已就绪</div>
              <div class="text-caption text-white mt-1" style="opacity: 0.9">
                {{ scopeSummary }}
              </div>
            </div>
            <VAvatar size="46" color="rgba(255,255,255,0.2)" rounded="lg">
              <VIcon icon="mdi-rocket-launch-outline" color="white" size="24" />
            </VAvatar>
          </div>
        </VCard>
      </VCol>

      <VCol cols="12" lg="4">
        <VCard class="vuexy-card pa-5 h-100 d-flex flex-column justify-space-between">
          <div class="d-flex align-center justify-space-between mb-3">
            <span class="text-subtitle-2 font-weight-bold">当前会话与权限凭证</span>
            <VChip size="small" color="success" variant="tonal">在线</VChip>
          </div>
          <div class="d-flex flex-column ga-2 text-body-2">
            <div class="d-flex justify-space-between">
              <span class="text-medium-emphasis">当前账号</span>
              <span class="font-weight-medium">{{ userStore.userInfo?.nickName }}</span>
            </div>
            <div class="d-flex justify-space-between">
              <span class="text-medium-emphasis">所属租户</span>
              <span class="font-weight-medium">{{ tenantName }} ({{ userStore.userInfo?.tenantId }})</span>
            </div>
            <div class="d-flex justify-space-between">
              <span class="text-medium-emphasis">激活角色</span>
              <span class="font-weight-medium text-primary">{{ userStore.userInfo?.roles?.join(', ') }}</span>
            </div>
          </div>
        </VCard>
      </VCol>
    </VRow>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const tenantName = computed(() => userStore.userInfo?.tenantName || '亚派家人')
const displayUserName = computed(() => userStore.userInfo?.nickName || userStore.userInfo?.userName || '同事')

const greetingText = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const scopeSummary = computed(() => {
  const scope = userStore.userInfo?.authorizedDeptIds
  if (scope === null || scope === undefined)
    return '当前授权：全集团机构范围'
  return `当前授权：${scope.length} 个机构范围`
})
</script>

<style scoped>
.welcome-banner {
  background: linear-gradient(125deg, #F6F0FF 0%, #FAF8FF 48%, #EEF5FF 100%) !important;
  box-shadow: var(--vuexy-shadow) !important;
  border: 1px solid rgba(138, 43, 226, 0.08) !important;
  border-radius: 12px !important;
}

.greeting-prefix {
  font-size: 24px;
  font-weight: 600;
  color: #2F2B3D;
}

.greeting-tenant {
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(90deg, #8A2BE2 0%, #5E81F4 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.welcome-capsule {
  min-width: 240px;
  border-radius: 12px;
  background: linear-gradient(135deg, #9B51E0 0%, #B983FF 55%, #8A75FF 100%);
  box-shadow: 0 8px 20px rgba(138, 43, 226, 0.22);
}
</style>
