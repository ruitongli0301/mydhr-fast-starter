import { defineStore } from 'pinia'
import { $api, getToken, setToken } from '@/utils/api'

export interface UserInfo {
  userId: number
  tenantId: string
  tenantName?: string
  deptId: number
  userName: string
  nickName: string
  roles: string[]
  permissions: string[]
  authorizedDeptIds: number[] | null
}

export interface RouterMenu {
  menuId: number
  name: string
  path: string
  component?: string
  icon?: string
  perms?: string
  children?: RouterMenu[]
}

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null as UserInfo | null,
    menus: [] as RouterMenu[],
    loaded: false,
  }),
  getters: {
    hasPerm: state => (perm: string) => {
      if (!state.userInfo)
        return false
      return state.userInfo.permissions.includes(perm)
    },
  },
  actions: {
    async login(username: string, password: string) {
      const res = await $api('/auth/login', {
        method: 'POST',
        body: { username, password },
      })
      setToken(res.data.access_token)
      this.userInfo = res.data.user
      await this.fetchMenus()
      this.loaded = true
    },
    async fetchUserInfo() {
      if (!getToken())
        return false
      const [userRes, menuRes] = await Promise.all([
        $api('/auth/userInfo'),
        $api('/getRouters'),
      ])
      this.userInfo = userRes.data
      this.menus = menuRes.data || []
      this.loaded = true
      return true
    },
    async fetchMenus() {
      const res = await $api('/getRouters')
      this.menus = res.data || []
    },
    async logout() {
      try {
        await $api('/auth/logout', { method: 'POST' })
      }
      catch {}
      setToken(null)
      this.userInfo = null
      this.menus = []
      this.loaded = false
    },
  },
})
