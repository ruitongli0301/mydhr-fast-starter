<template>
  <div class="app-text-field">
    <label v-if="label" class="app-field-label">{{ label }}</label>
    <VTextField
      v-bind="$attrs"
      :model-value="modelValue"
      :label="undefined"
      variant="outlined"
      density="compact"
      @update:model-value="$emit('update:modelValue', $event)"
    >
      <template v-for="(_, slot) in $slots" #[slot]="scope">
        <slot :name="slot" v-bind="scope || {}" />
      </template>
    </VTextField>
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
