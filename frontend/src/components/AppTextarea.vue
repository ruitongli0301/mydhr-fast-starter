<template>
  <div class="app-textarea">
    <label v-if="label" class="app-field-label">{{ label }}</label>
    <VTextarea
      v-bind="$attrs"
      :model-value="modelValue"
      :label="undefined"
      variant="outlined"
      density="compact"
      @update:model-value="$emit('update:modelValue', $event)"
    />
  </div>
</template>

<script setup lang="ts">
defineOptions({ inheritAttrs: false })
defineProps<{
  modelValue?: any
  label?: string
}>()
defineEmits<{
  (e: 'update:modelValue', val: any): void
}>()
</script>
