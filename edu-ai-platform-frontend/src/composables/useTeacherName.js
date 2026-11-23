import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'

/**
 * useTeacherName — 教师显示称呼
 * 返回真实姓氏 + 「老师」：中文名取首字，拼音/英文名取首词
 */
export function useTeacherName() {
  const authStore = useAuthStore()
  const teacherName = computed(() => {
    const name = (authStore.userName || '').trim()
    if (!name) return '老师'
    const first = name.charAt(0)
    const surname = /[一-龥]/.test(first) ? first : (name.split(/\s+/)[0] || name)
    return surname + '老师'
  })
  return { teacherName }
}
