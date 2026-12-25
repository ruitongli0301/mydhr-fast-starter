import { ref } from 'vue'
import { $api } from '@/utils/api'
import type { PageConfig } from '@/utils/form-helpers'

export interface UseListPageOptions {
  config: {
    fields?: string[]
    dictionaries?: string[]
  }
  list: {
    url: string
    defaultPageSize?: number
    dataKey?: string
    totalKey?: string
  }
}

export function useListPageInit<T = any>(options: UseListPageOptions) {
  const config = ref<PageConfig>({ fields: {}, dictionaries: {} })
  const items = ref<T[]>([])
  const totalItems = ref(0)
  const page = ref(1)
  const pageSize = ref(options.list.defaultPageSize || 10)
  const listLoading = ref(false)
  const configReady = ref(false)
  let lastFilter: Record<string, any> = {}

  async function loadConfig() {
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
    await Promise.all(tasks)
    configReady.value = true
  }

  async function fetchData(filterParams?: Record<string, any>) {
    if (filterParams !== undefined)
      lastFilter = { ...filterParams }

    listLoading.value = true
    try {
      if (!configReady.value)
        await loadConfig()

      const query: Record<string, any> = {
        pageNum: page.value,
        pageSize: pageSize.value,
        ...lastFilter,
      }
      Object.keys(query).forEach((k) => {
        if (query[k] === '' || query[k] === null || query[k] === undefined)
          delete query[k]
      })

      const res = await $api(options.list.url, { method: 'GET', query })
      items.value = res[options.list.dataKey || 'rows'] || []
      totalItems.value = res[options.list.totalKey || 'total'] || 0
    }
    finally {
      listLoading.value = false
    }
  }

  function handleSearch(filterParams: Record<string, any>) {
    page.value = 1
    return fetchData(filterParams)
  }

  function handleReset(filterRef: Record<string, any>) {
    Object.keys(filterRef).forEach((k) => {
      filterRef[k] = null
    })
    page.value = 1
    return fetchData({})
  }

  return {
    config,
    items,
    totalItems,
    page,
    pageSize,
    listLoading,
    fetchData,
    handleSearch,
    handleReset,
  }
}
