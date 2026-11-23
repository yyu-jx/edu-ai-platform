/**
 * stores/auth.js — Pinia 认证状态管理
 * 对接后端 POST /user/login
 *
 * 后端返回 LoginResponse:
 *   { id, username, realname, role, avatarUrl, token }
 */

import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { post } from '@/api/request'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(null)
  const isAuthenticated = ref(false)
  const loginLoading = ref(false)

  /** 用户显示名 — 优先真实姓名 */
  const userName = computed(() => user.value?.realname || user.value?.username || '')
  /** 用户角色 student | teacher | researcher */
  const userRole = computed(() => user.value?.role ?? null)
  const isStudent = computed(() => userRole.value === 'student')
  const isTeacher = computed(() => userRole.value === 'teacher')
  /** 用户ID */
  const userId = computed(() => user.value?.id ?? null)

  /**
   * 登录 — 调用 POST /user/login
   * @param {string} username 用户名/学号
   * @param {string} password 密码
   */
  async function login(username, password) {
    loginLoading.value = true

    try {
      // 调用后端登录接口
      const data = await post('/user/login', { username, password })

      // 保存用户信息 + token
      user.value = {
        id: data.userId,
        username: data.username,
        realname: data.realname,
        role: data.role,
        avatarUrl: data.avatarUrl,
      }
      token.value = data.token
      isAuthenticated.value = true

      // 持久化到 localStorage
      localStorage.setItem('edutwin_token', data.token)
      localStorage.setItem('edutwin_user', JSON.stringify(user.value))

      return { success: true, role: data.role }
    } catch (error) {
      return { success: false, message: error.message }
    } finally {
      loginLoading.value = false
    }
  }

  /** 登出 */
  function logout() {
    user.value = null
    token.value = null
    isAuthenticated.value = false
    localStorage.removeItem('edutwin_token')
    localStorage.removeItem('edutwin_user')
  }

  /** 从 localStorage 恢复会话 */
  function restoreSession() {
    const savedToken = localStorage.getItem('edutwin_token')
    const savedUser = localStorage.getItem('edutwin_user')
    if (savedToken && savedUser) {
      try {
        token.value = savedToken
        user.value = JSON.parse(savedUser)
        isAuthenticated.value = true
        return true
      } catch {
        logout()
      }
    }
    return false
  }

  return {
    user, token, isAuthenticated, loginLoading,
    userName, userRole, isStudent, isTeacher, userId,
    login, logout, restoreSession,
  }
})
