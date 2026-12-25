import { ofetch } from 'ofetch'
import { reactive } from 'vue'

const toastState = reactive({
  show: false,
  message: '',
  color: 'info',
})

export function useToastState() {
  return toastState
}

export function showToast(message: string, color: 'success' | 'error' | 'warning' | 'info' = 'info') {
  toastState.message = message
  toastState.color = color
  toastState.show = true
}

export const TOKEN_KEY = 'mydhr_fde_token'

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string | null) {
  if (token)
    localStorage.setItem(TOKEN_KEY, token)
  else
    localStorage.removeItem(TOKEN_KEY)
}

export const $api = ofetch.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  onRequest({ options }) {
    const token = getToken()
    if (token) {
      const headers = new Headers(options.headers as HeadersInit)
      headers.set('Authorization', `Bearer ${token}`)
      options.headers = headers
    }
  },
  onResponse({ response }) {
    const data = response._data
    if (data && typeof data === 'object' && 'code' in data && data.code !== 200) {
      if (data.code === 401) {
        setToken(null)
        if (window.location.pathname !== '/login') {
          window.location.href = '/login'
        }
      }
      showToast(data.msg || '请求失败', 'error')
      throw new Error(data.msg || `HTTP ${data.code}`)
    }
  },
  onResponseError({ response }) {
    if (response.status === 401) {
      setToken(null)
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    showToast(`请求异常 (${response.status})`, 'error')
  },
})

export async function downloadFile(url: string, body: Record<string, any> = {}, filename = 'export.csv') {
  const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'
  const token = getToken()
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  if (token)
    headers.Authorization = `Bearer ${token}`

  const res = await fetch(`${baseURL}${url}`, {
    method: 'POST',
    headers,
    body: JSON.stringify(body),
  })
  const contentType = res.headers.get('content-type') || ''
  if (contentType.includes('application/json')) {
    const err = await res.json()
    showToast(err.msg || '导出失败', 'error')
    throw new Error(err.msg || '导出失败')
  }
  if (!res.ok) {
    showToast(`导出异常 (${res.status})`, 'error')
    throw new Error(`HTTP ${res.status}`)
  }
  const blob = await res.blob()
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = filename
  link.click()
  URL.revokeObjectURL(link.href)
}
