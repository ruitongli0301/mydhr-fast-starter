<template>
  <VLayout class="fill-height bg-background">
    <VNavigationDrawer permanent width="260" class="vuexy-sidebar border-e" elevation="0">
      <div class="pa-5 d-flex align-center ga-3">
        <VAvatar color="primary" size="36" rounded="md">
          <VIcon icon="mdi-shield-account-outline" color="white" size="20" />
        </VAvatar>
        <div>
          <div class="text-subtitle-1 font-weight-bold" style="line-height: 1.2">MyDHR</div>
          <div class="text-caption text-medium-emphasis">FDE 工程基座</div>
        </div>
      </div>

      <VList density="comfortable" nav class="px-3">
        <VListItem
          prepend-icon="mdi-view-dashboard-outline"
          title="工作台概览"
          to="/"
          rounded="md"
          class="mb-1"
        />
        <template v-for="menu in userStore.menus" :key="menu.menuId">
          <VListSubheader v-if="menu.children?.length" class="text-caption font-weight-bold text-uppercase mt-3 mb-1">
            {{ menu.name }}
          </VListSubheader>
          <VListItem
            v-for="child in menu.children || [menu]"
            :key="child.menuId"
            :prepend-icon="child.icon || 'mdi-file-document-outline'"
            :title="child.name"
            :to="child.path"
            rounded="md"
            class="mb-1"
          />
        </template>
      </VList>
    </VNavigationDrawer>

    <VMain>
      <div class="px-6 pt-4">
        <VSheet class="vuexy-navbar px-5 py-3 d-flex align-center justify-space-between">
          <div class="text-body-1 font-weight-medium">
            企业级 HR 权限与元数据底座
          </div>

          <div class="d-flex align-center ga-3">
            <VBtn size="small" variant="tonal" color="error" prepend-icon="mdi-logout" @click="onLogout">
              切换/退出
            </VBtn>
          </div>
        </VSheet>
      </div>

      <VContainer fluid class="pa-6">
        <RouterView />
      </VContainer>
    </VMain>
  </VLayout>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

async function onLogout() {
  await userStore.logout()
  router.push('/login')
}
</script>
