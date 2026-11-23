/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<object, object, unknown>
  export default component
}

// 以下 .js 模块没有类型声明文件，vue-tsc 严格模式会报 TS7016，这里补最小声明
declare module '@/stores/auth' {
  export function useAuthStore(...args: any[]): any
}
declare module '@/api/apiFetch' {
  export function apiFetch(...args: any[]): Promise<any>
}
