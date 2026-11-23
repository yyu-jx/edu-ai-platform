/**
 * api/apiFetch.js — 统一 fetch 封装
 * - 自动带 JWT token
 * - 超时控制
 * - 非 2xx 抛出友好错误
 * - 返回解析后的 JSON（页面自行判断 code）
 * - 内置调试日志：发请求前打印参数、响应打印结果、异常捕获
 */
const BASE_URL = '/api'
const TIMEOUT = 15000

export async function apiFetch(url, options = {}) {
  const token = localStorage.getItem('edutwin_token')
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  }

  const method = (options.method || 'GET').toUpperCase()

  // ── 调试日志：请求前打印完整参数 ──
  if (import.meta.env.DEV) {
    console.groupCollapsed(`[API] ${method} ${url}`)
    console.log('参数:', options.body ? safeParse(options.body) : (options.params || '无'))
    console.log('Headers:', { ...headers })
  }

  const controller = new AbortController()
  const timeoutId = setTimeout(() => controller.abort(), TIMEOUT)

  try {
    const resp = await fetch(`${BASE_URL}${url}`, { ...options, headers, signal: controller.signal })
    const json = await resp.json()
    if (import.meta.env.DEV) {
      console.log('响应:', json)
      console.groupEnd()
    }
    if (!resp.ok) {
      throw new Error(resp.status === 401 ? '登录已过期，请重新登录' : `请求失败（${resp.status}）`)
    }
    return json
  } catch (e) {
    if (import.meta.env.DEV) {
      console.error(`[API] ${method} ${url} 请求异常:`, e.message)
      console.groupEnd()
    }
    if (e.name === 'AbortError') throw new Error('请求超时，请检查网络')
    if (e.name === 'TypeError' && e.message === 'Failed to fetch') throw new Error('网络连接失败，请检查后端服务')
    throw e
  } finally {
    clearTimeout(timeoutId)
  }
}

/** 安全解析 body（避免 JSON.parse 抛错） */
function safeParse(str) {
  try { return JSON.parse(str) } catch { return str }
}
