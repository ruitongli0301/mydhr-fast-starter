import { ref } from 'vue'
import { $api } from '@/utils/api'
import type { PageConfig } from '@/utils/form-helpers'

export interface UseFormPageOptions {
  config: {
    fields?: string[]
    dictionaries?: string[]
  }
  data?: {
    url: string
    id?: string | number | null
  }
}

export function useFormPageInit<T = Record<string, any>>(options: UseFormPageOptions) {
  const loading = ref(true)
  const error = ref<string | null>(null)
  const config = ref<PageConfig>({ fields: {}, dictionaries: {} })
  const formData = ref<T>({} as T)

  async function reload() {
    loading.value = true
    error.value = null
    try {
      const tasks: Promise<void>[] = []
      if (options.config.fields?.length) {
        tasks.push(
          $api('/system/field/batch', { method: 'POST', body: options.config.fields }).then((res) => {
            config.value.fields = res.data || {}
          }),
        )
      }
      if (options.config.dictionaries?.length) {
        tasks.push(
          $api('/system/dict/batch', { method: 'POST', body: options.config.dictionaries }).then((res) => {
            config.value.dictionaries = res.data || {}
          }),
        )
      }
      if (options.data?.id !== undefined && options.data?.id !== null && options.data?.id !== '') {
        const url = options.data.url.replace(':id', String(options.data.id))
        tasks.push(
          $api(url, { method: 'GET' }).then((res) => {
            formData.value = res.data || {}
          }),
        )
      }
      await Promise.all(tasks)
    }
    catch (e: any) {
      error.value = e?.message || '表单数据加载失败'
    }
    finally {
      loading.value = false
    }
  }

  reload()

  return {
    loading,
    config,
    formData,
    error,
    reload,
  }
}
