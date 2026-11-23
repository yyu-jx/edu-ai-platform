<!--
  ================================================================================
  LoginCard.vue — EduTwin 登录卡片组件
  ================================================================================

  功能概述：
    本组件是 EduTwin 项目的核心登录界面，采用"玻璃拟态"（Glassmorphism）设计风格，
    提供完整的用户身份认证交互流程。

  核心功能模块：
    1. 身份选择器 — 学生 / 教师双角色切换，带有滑动胶囊指示器
    2. 账号密码输入 — 包含 SVG 图标前缀、密码可见性切换按钮、焦点光晕动效
    3. 表单验证 — 客户端非空校验，带错误提示淡入动画
    4. 登录按钮 — 渐变背景 + 闪光掠影动画 + AI 加载状态（三颗弹跳圆点）
    5. 二维码登录入口 — 模态弹窗展示模拟二维码
    6. 角色切换动效 — <transition> 驱动的表单内容淡入淡出

  技术依赖：
    · Vue 3 Composition API（<script setup>）
    · Vue Router（登录成功后路由跳转）
    · Pinia authStore（调用登录接口）
    · DEMO_CREDENTIALS（演示用预填账号密码）
    · SCSS（玻璃拟态样式、关键帧动画）

  设计语言：
    · 半透明毛玻璃背景（backdrop-filter: blur + saturate）
    · 柔和的多层投影 + 内发光边框
    · 悬浮上浮 + 阴影加深的交互动效
    · 渐变色彩系统：蓝 (#5B9BD5) → 紫 (#A78BFA) → 青 (#67E8F9)
  ================================================================================
-->

<template>
  <!--
    ============================================================================
    根容器：.login-card
      · 整个登录卡片的外层容器
      · 通过 ref="cardRef" 暴露给脚本层（预留扩展，如焦点管理、尺寸测量）
    ============================================================================
  -->
  <div class="login-card" ref="cardRef">

    <!-- ========================================================================
         卡片边框发光层：.card-border-glow
            · 一个绝对定位的伪边框元素，通过渐变 + mask-composite 实现
            · 仅在卡片内缘显示一圈微弱的多色渐变光辉
            · 悬浮时透明度从 0.5 过渡到 1.0，增强交互反馈
       ======================================================================== -->
    <div class="card-border-glow" />

    <!-- ========================================================================
         头部区域：.card-header
            · 展示 EduTwin 品牌图标（SVG 渐变 logo）
            · 欢迎标题"欢迎回来" + 副标题"登录您的 EduTwin 账户"
       ======================================================================== -->
    <div class="card-header">
      <!-- 品牌图标：带渐变填充的圆角矩形 + 三角箭头 + 中心圆点 -->
      <div class="header-icon">
        <svg width="28" height="28" viewBox="0 0 28 28" fill="none">
          <rect width="28" height="28" rx="8" fill="url(#logoGrad)" />
          <path d="M8 18L14 8L20 18H8Z" stroke="white" stroke-width="1.8" fill="none" stroke-linejoin="round" />
          <circle cx="14" cy="13" r="2.5" fill="white" opacity="0.9" />
          <defs>
            <!-- 图标渐变：蓝色 → 紫色 -->
            <linearGradient id="logoGrad" x1="0" y1="0" x2="28" y2="28">
              <stop stop-color="#5B9BD5" />
              <stop offset="1" stop-color="#A78BFA" />
            </linearGradient>
          </defs>
        </svg>
      </div>
      <h2 class="card-title">欢迎回来</h2>
      <p class="card-subtitle">登录您的 EduTwin 账户</p>
    </div>

    <!-- 角色选择器 -->
    <div class="role-selector">
      <button
        v-for="role in roles"
        :key="role.key"
        :class="['role-btn', { active: selectedRole === role.key }]"
        @click="switchRole(role.key)"
      >
        <span class="role-icon" v-html="role.icon" />
        <span class="role-label">{{ role.label }}</span>
      </button>
      <div class="role-indicator" :class="{ teacher: selectedRole === 'teacher' }" />
    </div>

    <!-- 登录表单 -->
      <form class="login-form" @submit.prevent="handleLogin">

        <!-- 用户名输入组 -->
        <div class="input-group" :class="{ focused: focusedInput === 'username' }">
          <label class="input-label">用户名</label>
          <div class="input-wrapper">
            <svg class="input-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="8" r="4" />
              <path d="M4 21c0-4.4 3.6-8 8-8s8 3.6 8 8" />
            </svg>
            <input
              ref="usernameRef"
              v-model="form.username"
              type="text"
              placeholder="请输入用户名/学号"
              class="input-field"
              autocomplete="username"
              @focus="focusedInput = 'username'"
              @blur="focusedInput = null"
            />
          </div>
        </div>

        <!-- ====================================================================
             密码输入组：.input-group
                · 包含 SVG 锁图标 + 密码输入框 + 密码可见性切换按钮
                · 输入框类型根据 showPassword 在 text/password 之间切换
           ==================================================================== -->
        <div class="input-group" :class="{ focused: focusedInput === 'password' }">
          <label class="input-label">密码</label>
          <div class="input-wrapper">
            <!-- 密码图标：锁形 SVG -->
            <svg class="input-icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
              <rect x="3" y="11" width="18" height="11" rx="2" />
              <path d="M7 11V7a5 5 0 0110 0v4" />
              <circle cx="12" cy="16" r="1.2" fill="currentColor" />
            </svg>
            <input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              class="input-field"
              autocomplete="current-password"
              @focus="focusedInput = 'password'"
              @blur="focusedInput = null"
            />
            <!-- 密码可见性切换按钮：睁眼 / 闭眼（带斜线）SVG 图标 -->
            <button type="button" class="toggle-password" @click="showPassword = !showPassword">
              <!-- 密码隐藏状态：显示"睁眼"图标，表示点击可显示密码 -->
              <svg v-if="!showPassword" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
              <!-- 密码可见状态：显示"闭眼带斜线"图标，表示点击可隐藏密码 -->
              <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24" />
                <line x1="1" y1="1" x2="23" y2="23" />
              </svg>
            </button>
          </div>
        </div>

        <!-- ====================================================================
             错误提示信息：带淡入淡出过渡动画
                · 仅当 errorMsg 非空时渲染
                · 使用 <transition name="error-fade"> 包裹，实现平滑出现和消失
           ==================================================================== -->
        <transition name="error-fade">
          <p v-if="errorMsg" class="error-msg">{{ errorMsg }}</p>
        </transition>

        <!-- ====================================================================
             登录提交按钮：.login-btn
                · 正常状态：显示"登 录"文字 + 右箭头 SVG
                · 加载状态（loading = true）：按钮禁用，显示三颗弹跳圆点 +
                  "AI 验证中"文字
                · 渐变背景是核心视觉效果：蓝 → 浅蓝 → 紫 → 青四色流动
                · 悬浮时触发伪元素 ::after 的闪光掠影动画（shimmer）
           ==================================================================== -->
        <button
          type="submit"
          class="login-btn"
          :class="{ loading: loading }"
          :disabled="loading"
        >
          <!-- 正常状态：显示"登 录"文字 + 右箭头 -->
          <span v-if="!loading" class="btn-content">
            <span class="btn-text">登 录</span>
            <svg class="btn-arrow" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M5 12h14M12 5l7 7-7 7" />
            </svg>
          </span>
          <!-- AI 思考加载状态：三颗弹跳圆点 + 提示文字 -->
          <span v-else class="btn-loading">
            <span
              class="loading-dot"
              v-for="i in 3"
              :key="i"
              :style="{ animationDelay: `${i * 0.15}s` }"
            />
            <span class="loading-text">AI 验证中</span>
          </span>
        </button>
      </form>

  </div>
</template>

<script setup>
// ============================================================================
// 依赖导入
// ============================================================================

// Vue 3 Composition API 核心函数
// ref:      创建单一响应式引用（基本类型 / DOM 引用）
// reactive: 创建深层响应式对象（form 表单数据）
// computed: 创建计算属性（如 placeholder 根据角色动态变化）
// watch:    侦听响应式数据变化（预留，当前未在组件内直接使用）
// nextTick: 等待 DOM 更新完成后执行回调（角色切换后聚焦输入框）
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'


// ============================================================================
// 实例初始化
// ============================================================================

const router = useRouter()
const authStore = useAuthStore()

// ============================================================================
// 响应式状态
// ============================================================================

const cardRef = ref(null)
const usernameRef = ref(null)
const focusedInput = ref(null)
const showPassword = ref(false)
const loading = ref(false)
const errorMsg = ref('')

/** 登录表单 — 字段名对应后端 LoginRequest */
const form = reactive({
  username: '',
  password: '',
})

/** 当前选中角色 */
const selectedRole = ref('student')

/** 角色定义 */
const roles = [
  {
    key: 'student', label: '学生',
    icon: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c0 2 3 3 6 3s6-1 6-3v-5"/></svg>',
  },
  {
    key: 'teacher', label: '教师',
    icon: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="3" width="20" height="14" rx="2"/><path d="M8 21h8M12 17v4"/></svg>',
  },
]

/** 切换角色 */
function switchRole(role) {
  if (role === selectedRole.value) return
  selectedRole.value = role
  errorMsg.value = ''
}

// ============================================================================
// 登录处理
// ============================================================================

/**
 * handleLogin — 调用 POST /user/login，根据后端返回的角色跳转
 */
async function handleLogin() {
  errorMsg.value = ''

  if (!form.username.trim()) {
    errorMsg.value = '请输入用户名'
    usernameRef.value?.focus()
    return
  }
  if (!form.password.trim()) {
    errorMsg.value = '请输入密码'
    return
  }

  loading.value = true

  try {
    const result = await authStore.login(form.username.trim(), form.password.trim())

    if (result.success) {
      const targetPath = result.role === 'teacher' ? '/teacher/home' : '/student'
      await router.push(targetPath)
    } else {
      errorMsg.value = result.message || '登录失败'
    }
  } catch {
    errorMsg.value = '网络异常，请检查后端服务'
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
// ============================================================================
// LoginCard — 玻璃拟态（Glassmorphism）登录卡片样式
// ============================================================================
//
// 设计理念：
//   整个卡片采用现代玻璃拟态设计语言，通过以下技术实现：
//     · backdrop-filter: blur() + saturate() — 背景模糊 + 色彩饱和度增强
//     · 半透明背景 + 边框 — 营造磨砂玻璃的视觉质感
//     · 多层投影 — 增加深度感和悬浮感
//     · 渐变色彩系统 — 蓝 (#5B9BD5) → 紫 (#A78BFA) → 青 (#67E8F9)
//     · 关键帧动画 — 背景流动、闪光掠影、圆点弹跳
// ============================================================================

// ============================================================================
// 卡片根容器 — 玻璃拟态核心
// ============================================================================
.login-card {
  position: relative;
  width: 100%;
  max-width: 420px;                 // 最大宽度限制，适配桌面端
  padding: 40px 36px 32px;          // 上 40px / 左右 36px / 下 32px

  // --- 玻璃拟态核心 ---
  background: rgba(255, 255, 255, 0.42);              // 半透明白色基底
  backdrop-filter: blur(24px) saturate(1.8);           // 背景模糊 24px + 饱和度 1.8x
  -webkit-backdrop-filter: blur(24px) saturate(1.8);   // Safari 兼容
  border: 1px solid rgba(255, 255, 255, 0.55);         // 半透明白色边框

  border-radius: 24px;              // 大圆角，柔和现代感

  // --- 多层投影：底部阴影 + 内发光 ---
  box-shadow:
    0 8px 40px rgba(0, 0, 0, 0.05),          // 远距离大范围阴影（氛围感）
    0 2px 10px rgba(0, 0, 0, 0.03),          // 近距离小阴影（立体感）
    inset 0 1px 0 rgba(255, 255, 255, 0.6);   // 顶部内发光（玻璃高光边缘）

  z-index: 20;                      // 确保卡片在背景装饰之上

  // 平滑过渡：使用弹性缓出曲线
  transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);

  // --- 悬浮效果：上浮 + 阴影增强 ---
  &:hover {
    transform: translateY(-3px);               // 向上浮动 3px
    box-shadow:
      0 16px 56px rgba(91, 155, 213, 0.1),     // 带品牌色调的远距离阴影
      0 4px 16px rgba(0, 0, 0, 0.05),
      inset 0 1px 0 rgba(255, 255, 255, 0.65); // 顶部内发光稍亮
  }
}

// ============================================================================
// 卡片边框发光层 — 内缘渐变光辉
// ============================================================================
//
// 实现原理：
//   通过绝对定位 + 渐变背景 + mask-composite 实现仅在内边缘显示的渐变光效。
//   渐变在蓝-紫-青之间循环流动，悬浮时透明度从 0.5 提升至 1.0。
//
.card-border-glow {
  position: absolute;
  inset: -1px;                      // 覆盖卡片边框区域
  border-radius: 24px;              // 与卡片圆角一致
  padding: 1px;                     // 留出边框厚度

  // 四色渐变：蓝 → 紫 → 青 → 蓝，形成循环流动的视觉效果
  background: linear-gradient(
    135deg,
    rgba(91, 155, 213, 0.15),
    rgba(167, 139, 250, 0.15),
    rgba(103, 232, 249, 0.1),
    rgba(91, 155, 213, 0.15)
  );
  background-size: 300% 300%;       // 放大背景以实现动画位移空间
  animation: borderFlow 6s ease infinite;   // 6 秒循环的边框流动动画

  // --- 遮罩技巧：仅显示边框轮廓，中间透明 ---
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;       // Safari：异或遮罩，仅保留边框
  mask-composite: exclude;           // 标准：排除内容区域

  pointer-events: none;              // 不拦截鼠标事件
  opacity: 0.5;                      // 默认半透明
  transition: opacity 0.5s ease;     // 悬浮时平滑过渡

  // 卡片悬浮时边框光辉完全显示
  .login-card:hover & {
    opacity: 1;
  }
}

// ============================================================================
// 头部区域 — 品牌图标 + 标题
// ============================================================================
.card-header {
  text-align: center;
  margin-bottom: 28px;
}

// 品牌图标容器：居中显示，带投影增加层次
.header-icon {
  display: inline-flex;
  margin-bottom: 14px;
  filter: drop-shadow(0 4px 8px rgba(91, 155, 213, 0.25));  // SVG 投影（品牌蓝色调）
}

// 主标题："欢迎回来"
.card-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1E293B;                   // 深灰蓝色，文字清晰
  letter-spacing: -0.02em;          // 微调字距，提升中文排版品质感
  margin-bottom: 4px;
}

// 副标题："登录您的 EduTwin 账户"
.card-subtitle {
  font-size: 0.875rem;
  color: #94A3B8;                   // 柔和灰色，与主标题形成层级对比
  font-weight: 400;
}

// ============================================================================
// 角色选择器 — 学生/教师切换
// ============================================================================
//
// 结构：外层 flex 容器 + 两个按钮 + 底部滑动指示器。
// 指示器通过 position: absolute + translateX 在按钮之间平滑滑动。
//
.role-selector {
  position: relative;               // 作为滑动指示器的定位父级
  display: flex;
  background: rgba(241, 245, 249, 0.6);     // 浅灰蓝色半透明背景
  border-radius: 12px;
  padding: 4px;                     // 内边距留给指示器留空
  margin-bottom: 24px;
  backdrop-filter: blur(8px);       // 轻微毛玻璃效果
}

// 单个角色按钮 — 基础样式
.role-btn {
  flex: 1;                          // 两按钮等宽
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;                         // 图标与文字间距
  padding: 10px 16px;
  border: none;
  background: transparent;          // 透明背景，由下方指示器提供高亮
  border-radius: 10px;
  font-size: 0.9rem;
  font-weight: 500;
  color: #64748B;                   // 默认灰色文字
  cursor: pointer;
  position: relative;
  z-index: 2;                       // 在指示器（z-index: 1）之上
  transition: color 0.3s ease;      // 激活态颜色平滑过渡

  // 激活状态：文字颜色加深
  &.active {
    color: #1E293B;
  }

  // 激活时 SVG 图标轻微放大
  :deep(svg) {
    transition: transform 0.3s ease;
  }

  &.active :deep(svg) {
    transform: scale(1.1);
  }
}

// 滑动胶囊指示器 — 白色半透明圆角矩形
.role-indicator {
  position: absolute;
  top: 4px;
  left: 4px;
  width: calc(50% - 4px);           // 宽度为容器一半减去左右间距
  height: calc(100% - 8px);         // 高度为容器减去上下间距
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(8px);
  border-radius: 10px;

  // 柔和的微投影
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.05),
    0 1px 2px rgba(0, 0, 0, 0.04);

  // 核心动画：translateX 实现左右滑动
  transition: transform 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 1;

  // 教师角色被选中时，指示器向右平移 100%（自身宽度），滑到第二个按钮下方
  &.teacher {
    transform: translateX(100%);
  }
}

// ============================================================================
// 登录表单 — 输入组 + 按钮
// ============================================================================
.login-form {
  display: flex;
  flex-direction: column;
  gap: 18px;                        // 各表单元素之间统一间距
}

// --- 输入组 ---
.input-group {
  display: flex;
  flex-direction: column;
  gap: 6px;                         // label 与 input 之间间距
}

// 输入标签："账号" / "密码"
.input-label {
  font-size: 0.8rem;
  font-weight: 600;
  color: #64748B;
  letter-spacing: 0.02em;
  padding-left: 2px;                // 与输入框左内边距对齐
}

// 输入包装器：作为图标绝对定位的参考系
.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

// 输入框前缀图标（人物 / 锁）
.input-icon {
  position: absolute;
  left: 14px;
  color: #94A3B8;                   // 默认灰色
  pointer-events: none;             // 不拦截点击，点击穿透到输入框
  transition: color 0.35s ease;     // 焦点时颜色过渡

  // 输入组获得焦点时，图标变为品牌蓝色
  .input-group.focused & {
    color: #5B9BD5;
  }
}

// 输入框 — 核心控件
.input-field {
  width: 100%;
  padding: 12px 44px 12px 42px;     // 右侧留空给密码切换按钮，左侧留空给图标
  background: rgba(241, 245, 249, 0.5);     // 浅灰蓝半透明背景
  border: 1.5px solid rgba(203, 213, 225, 0.5);  // 浅色半透明边框
  border-radius: 12px;
  font-size: 0.925rem;
  font-family: inherit;
  color: #1E293B;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  outline: none;                    // 移除默认 focus outline，由自定义样式替代

  // 占位符颜色
  &::placeholder {
    color: #CBD5E1;
  }

  // --- 焦点光晕效果 ---
  // 当输入组获得焦点时，边框变蓝 + 外发光 + 背景增白
  .input-group.focused & {
    background: rgba(255, 255, 255, 0.7);                // 背景提亮
    border-color: rgba(91, 155, 213, 0.4);               // 边框变为品牌蓝色
    box-shadow:
      0 0 0 3px rgba(91, 155, 213, 0.06),               // 紧贴边框的微弱光晕
      0 0 16px rgba(91, 155, 213, 0.08);                // 外扩散光晕
  }

  // --- 浏览器自动填充样式覆盖 ---
  // 覆盖 Chrome 等浏览器默认的黄色/蓝色自动填充背景
  &:-webkit-autofill {
    -webkit-box-shadow: 0 0 0 30px rgba(241, 245, 249, 0.5) inset;
    -webkit-text-fill-color: #1E293B;
  }
}

// 密码可见性切换按钮
.toggle-password {
  position: absolute;
  right: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  color: #94A3B8;                   // 默认灰色图标
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.2s ease;

  // 悬浮效果：图标变蓝 + 浅蓝背景
  &:hover {
    color: #5B9BD5;
    background: rgba(91, 155, 213, 0.06);
  }
}

// ============================================================================
// 错误提示信息
// ============================================================================
.error-msg {
  font-size: 0.8rem;
  color: #EF4444;                   // 红色（Tailwind red-500）
  padding: 4px 4px 0;
  font-weight: 500;
}

// ============================================================================
// 登录按钮 — 渐变流动 + 闪光掠影 + AI 加载动画
// ============================================================================
.login-btn {
  position: relative;
  width: 100%;
  padding: 14px 24px;
  margin-top: 4px;
  border: none;
  border-radius: 14px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 600;
  font-family: inherit;
  color: white;
  letter-spacing: 0.05em;           // 中文文字适当拉开字距

  // --- 四色渐变背景 ---
  // 蓝 (#5B9BD5) → 浅蓝 (#7EB8E8) → 紫 (#A78BFA) → 青 (#67E8F9)
  background: linear-gradient(
    135deg,
    #5B9BD5 0%,
    #7EB8E8 30%,
    #A78BFA 70%,
    #67E8F9 100%
  );
  background-size: 200% 200%;       // 放大背景，配合动画产生流动感
  animation: gradientShift 4s ease infinite;  // 4 秒循环的渐变位移动画

  // 初始投影：柔和蓝色发光阴影
  box-shadow:
    0 4px 20px rgba(91, 155, 213, 0.3),
    0 1px 4px rgba(91, 155, 213, 0.2);

  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;                 // 裁剪伪元素的闪光动画，防止溢出

  // --- 悬浮状态（非禁用） ---
  &:hover:not(:disabled) {
    // 阴影增强：蓝色 + 紫色混合发光
    box-shadow:
      0 8px 32px rgba(91, 155, 213, 0.42),
      0 2px 8px rgba(167, 139, 250, 0.32);
    transform: translateY(-2px);     // 轻微上浮
  }

  // --- 按下状态（非禁用） ---
  &:active:not(:disabled) {
    transform: translateY(0) scale(0.98);  // 回弹 + 轻微缩小，模拟按压感
    transition: transform 0.1s ease;        // 按下用更快的过渡
  }

  // --- 禁用状态（加载中） ---
  &:disabled {
    cursor: not-allowed;
    opacity: 0.85;                  // 轻微降低不透明度
  }

  // --- 闪光掠影伪元素 ---
  // 悬浮时在按钮表面产生一道从左到右掠过的白光
  &::after {
    content: '';
    position: absolute;
    inset: 0;
    // 斜向白色渐变条（105deg），模拟光线反射
    background: linear-gradient(
      105deg,
      transparent 40%,
      rgba(255, 255, 255, 0.1) 45%,
      rgba(255, 255, 255, 0.2) 50%,
      rgba(255, 255, 255, 0.1) 55%,
      transparent 60%
    );
    opacity: 0;                     // 默认隐藏
    transition: opacity 0.3s ease;
  }

  // 悬浮时启用闪光掠影动画
  &:hover:not(:disabled)::after {
    opacity: 1;
    animation: shimmer 1.8s ease-in-out infinite;  // 1.8 秒循环
  }
}

// 按钮正常状态内容（"登 录" + 箭头）
.btn-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

// 右箭头 SVG：悬浮时向右平移 4px
.btn-arrow {
  transition: transform 0.35s cubic-bezier(0.34, 1.56, 0.64, 1);  // 弹性缓出

  .login-btn:hover:not(:disabled) & {
    transform: translateX(4px);
  }
}

// ============================================================================
// AI 加载状态 — 三颗弹跳圆点
// ============================================================================
.btn-loading {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

// 单颗加载圆点
.loading-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: white;
  // 弹跳动画：1.2 秒循环，每颗圆点通过行内 animationDelay 错开 0.15s
  animation: loadingDot 1.2s ease-in-out infinite;
  box-shadow: 0 0 8px rgba(255, 255, 255, 0.6);  // 白色发光
}

// 加载提示文字 "AI 验证中"
.loading-text {
  font-size: 0.9rem;
  letter-spacing: 0.08em;
  opacity: 0.9;
}

// --- 圆点弹跳关键帧 ---
// 0% 和 80%-100%：缩小至 0.6x + 半透明（低谷）
// 40%：放大至 1.2x + 完全显示（高峰）
// 三颗圆点错开延迟后产生波浪式弹跳效果
@keyframes loadingDot {
  0%, 80%, 100% {
    transform: scale(0.6);
    opacity: 0.4;
  }
  40% {
    transform: scale(1.2);
    opacity: 1;
  }
}

</style>
