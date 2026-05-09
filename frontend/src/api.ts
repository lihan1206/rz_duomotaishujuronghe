import type { ApiResponse } from './types'

const TOKEN_KEY = 'multimodal_token'
const USER_KEY = 'multimodal_user'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function saveSession(token: string, user: unknown) {
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function readUser<T = unknown>(): T | null {
  const value = localStorage.getItem(USER_KEY)
  if (!value) return null
  return JSON.parse(value) as T
}

async function request<T>(input: RequestInfo, init?: RequestInit): Promise<T> {
  const headers = new Headers(init?.headers || {})
  const token = getToken()
  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }
  const response = await fetch(input, {
    ...init,
    headers
  })
  const payload = (await response.json()) as ApiResponse<T>
  if (!response.ok || payload.code !== 0) {
    throw new Error(payload.message || '请求失败')
  }
  return payload.data
}

export function apiGet<T>(url: string) {
  return request<T>(url, { method: 'GET' })
}

export function apiDelete<T>(url: string) {
  return request<T>(url, { method: 'DELETE' })
}

export function apiPostJson<T>(url: string, body: unknown) {
  return request<T>(url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(body)
  })
}

export function apiPostForm<T>(url: string, body: FormData) {
  return request<T>(url, {
    method: 'POST',
    body
  })
}
