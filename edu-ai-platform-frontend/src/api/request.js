/**
 * api/request.js — HTTP 请求封装
 * 基于原生 fetch，统一处理 JWT 携带、超时、错误拦截
 *
 * 后端约定：
 *   code = 1  → 成功
 *   code = 0  → 失败（message 包含错误信息）
 */

const BASE_URL = '/api'
const TIMEOUT = 15000

async function request(url, options = {}) {
  const config = {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  }

  // 自动携带 JWT Token
  const token = localStorage.getItem('edutwin_token')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }

  // 超时控制
  const controller = new AbortController()
  const timeoutId = setTimeout(() => controller.abort(), TIMEOUT)
  config.signal = controller.signal

  try {
    const response = await fetch(`${BASE_URL}${url}`, config)
    clearTimeout(timeoutId)

    const result = await response.json()

    // 后端 code=1 表示成功，code=0 表示失败
    if (result.code !== 1) {
      throw new Error(result.message || '请求失败')
    }

    return result.data
  } catch (error) {
    clearTimeout(timeoutId)
    if (error.name === 'AbortError') {
      throw new Error('请求超时，请检查网络')
    }
    if (error.name === 'TypeError' && error.message === 'Failed to fetch') {
      throw new Error('网络连接失败，请检查后端服务是否启动')
    }
    throw error
  }
}

export function get(url, params) {
  const query = params ? '?' + new URLSearchParams(params).toString() : ''
  return request(`${url}${query}`, { method: 'GET' })
}

export function post(url, data) {
  return request(url, { method: 'POST', body: JSON.stringify(data) })
}

export function put(url, data) {
  return request(url, { method: 'PUT', body: JSON.stringify(data) })
}

export function del(url, data) {
  return request(url, { method: 'DELETE', body: JSON.stringify(data) })
}

export default request
