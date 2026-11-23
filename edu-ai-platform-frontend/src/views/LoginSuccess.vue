<!--
  LoginSuccess.vue — 登录成功过渡页面

  职责：
  - 在用户成功登录后展示欢迎信息与身份确认
  - 作为 Module 1（登录模块）与后续学习/教学驾驶舱之间的视觉过渡页
  - 提供“返回登录页”按钮，便于开发阶段反复测试

  页面结构：
  - GradientBackground：底层渐变背景
  - ParticlesBackground：粒子动效背景层
  - success-card：居中玻璃拟态卡片，展示用户名、角色、提示信息及操作按钮

  状态依赖：
  - 依赖 Pinia authStore（@/stores/auth）获取 userName / isStudent
  - 点击返回按钮时调用 authStore.logout() 清除登录态并跳转回 /login
-->
<template>
  <div class="success-page">
    <!-- 底层渐变背景组件 -->
    <GradientBackground />
    <!-- 粒子动效背景组件 -->
    <ParticlesBackground />

    <!-- 成功提示卡片：玻璃拟态风格，居中展示 -->
    <div class="success-card">
      <!-- 成功图标：带光晕圆环 + 对勾的 SVG -->
      <div class="success-icon">
        <svg width="48" height="48" viewBox="0 0 48 48" fill="none">
          <!-- 外圈圆环：半透明蓝色描边 + 填充 -->
          <circle cx="24" cy="24" r="22" fill="rgba(91,155,213,0.15)" stroke="rgba(91,155,213,0.3)" stroke-width="2" />
          <!-- 对勾路径 -->
          <path d="M14 24l7 7 13-13" stroke="#5B9BD5" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" />
        </svg>
      </div>
      <!-- 主标题 -->
      <h2>登录成功</h2>
      <!-- 欢迎语：展示当前登录用户名 -->
      <p class="success-user">欢迎，{{ authStore.userName }}</p>
      <!-- 角色提示：根据 isStudent 动态展示“学生”或“教师” -->
      <p class="success-role">
        您以 <strong>{{ authStore.isStudent ? '学生' : '教师' }}</strong> 身份登录
      </p>
      <!-- 开发阶段提示：说明后续模块的跳转规划 -->
      <p class="success-note">
        Module 1 登录页已完成。<br />
        后续模块将跳转至对应的学习 / 教学驾驶舱。
      </p>
      <!-- 返回登录页按钮：用于退出登录并回到登录页 -->
      <button class="back-btn" @click="handleBack">返回登录页</button>
    </div>
  </div>
</template>

<script setup>
// === 依赖导入 ===
import { useRouter } from 'vue-router'                // Vue Router 路由实例
import { useAuthStore } from '@/stores/auth'          // Pinia 认证状态管理
import GradientBackground from '@/components/login/GradientBackground.vue'   // 渐变背景组件
import ParticlesBackground from '@/components/login/ParticlesBackground.vue' // 粒子背景组件

// === 组合式 API 实例 ===
const router = useRouter()        // 路由实例，用于编程式导航
const authStore = useAuthStore()  // 认证 Store，管理登录状态与用户信息

/**
 * 处理“返回登录页”按钮点击
 * 1. 调用 authStore.logout() 清除当前登录状态
 * 2. 通过 router.push 导航回 /login 路由
 */
function handleBack() {
  authStore.logout()
  router.push('/login')
}
</script>

<style lang="scss" scoped>
// ============================================================
// 页面容器：全屏居中布局
// ============================================================
.success-page {
  width: 100%;
  height: 100vh;            // 占满整个视口高度
  display: flex;
  align-items: center;      // 垂直居中
  justify-content: center;  // 水平居中
}

// ============================================================
// 成功卡片：玻璃拟态（Glassmorphism）风格
// ============================================================
.success-card {
  position: relative;
  z-index: 10;                           // 确保卡片在背景层之上
  text-align: center;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.42); // 半透明白色基底
  backdrop-filter: blur(24px) saturate(1.8); // 背景模糊 + 饱和度增强（毛玻璃效果）
  border: 1px solid rgba(255, 255, 255, 0.55); // 半透明边框
  border-radius: 24px;                   // 大圆角
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.05); // 柔和投影

  // 卡片内标题样式
  h2 {
    font-size: 1.5rem;
    font-weight: 700;
    color: #1E293B;      // 深灰蓝色（Slate 800 附近）
    margin-top: 16px;
    margin-bottom: 8px;
  }
}

// 用户名展示文字
.success-user {
  font-size: 1rem;
  color: #334155;        // Slate 700
  margin-bottom: 4px;
}

// 角色信息文字
.success-role {
  font-size: 0.875rem;
  color: #64748B;        // Slate 500

  strong {
    color: #5B9BD5;      // 品牌蓝色高亮角色名称
  }
}

// 开发提示文字（浅色辅助信息）
.success-note {
  font-size: 0.8rem;
  color: #94A3B8;        // Slate 400
  line-height: 1.6;
  margin-bottom: 24px;
}

// “返回登录页”按钮
.back-btn {
  padding: 10px 28px;
  border: 1.5px solid rgba(91, 155, 213, 0.3); // 半透明蓝色边框
  background: rgba(255, 255, 255, 0.5);         // 半透明白色背景
  border-radius: 12px;
  color: #5B9BD5;        // 品牌蓝文字
  font-size: 0.875rem;
  font-family: inherit;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease; // 平滑过渡动效

  // 悬停状态：加深背景与边框颜色
  &:hover {
    background: rgba(91, 155, 213, 0.08);
    border-color: #5B9BD5;
  }
}
</style>
