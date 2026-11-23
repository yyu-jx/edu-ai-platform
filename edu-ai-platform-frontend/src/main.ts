import {createApp} from 'vue'
import {createPinia} from 'pinia'
import App from './App.vue'
import router from './router'
import {useAuthStore} from '@/stores/auth'
import '@/assets/global.css'

const app = createApp(App)

/*
 * 注册插件
 *   Pinia: 全局状态管理（auth store 等）
 *   Router: 路由
 */
const pinia = createPinia()
app.use(pinia)
app.use(router)

// 启动时从 localStorage 恢复登录会话，避免刷新后用户信息丢失（userId 兜底成 1）
useAuthStore(pinia).restoreSession()

app.mount('#app')
