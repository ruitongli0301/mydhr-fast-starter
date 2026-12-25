<template>
  <VApp>
    <RouterView />
    <VSnackbar v-model="toast.show" :color="toast.color" timeout="3000" location="top">
      {{ toast.message }}
    </VSnackbar>
  </VApp>
</template>

<script setup lang="ts">
import { useToastState } from '@/utils/api'

const toast = useToastState()
</script>
