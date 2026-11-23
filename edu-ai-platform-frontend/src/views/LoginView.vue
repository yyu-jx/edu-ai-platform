<!--
  LoginView.vue — 登录页主视图
  =====================================================
  职责：
    本页面是 EduTwin 系统的入口登录页，负责协调所有视觉层的布局与动画。

  页面结构（从底层到顶层）：
    第 0 层（背景层）：
      - GradientBackground：全屏动态渐变 + 四个模糊光球
      - ParticlesBackground：40 个浮动 CSS 粒子
      - LightSweep：两条对角线光带扫过

    第 1 层（交互装饰层，z-index: 8）：
      - CardSwap：左侧绝对定位的 4 张循环交换卡片（左方展开，1/4 被屏幕遮挡）

    第 2 层（顶栏，z-index: 20）：
      - top-stats-bar：3 张毛玻璃统计卡片（50+ / 10万+ / 99.7%）
      - top-features-bar：4 个功能标签（竖排，右对齐统计卡片）

    第 3 层（主内容，z-index: 10）：
      - login-container（Flex 布局）：
        ├─ 左侧 brand-panel：品牌标识 + 系统名称 + 标语 + 描述
        └─ 右侧 login-panel：LoginCard 登录卡片 + 页脚

  入场动画：
    GSAP timeline 按顺序编排：
      1. brandPanelRef 从左侧淡入（0.8s）
      2. loginPanelRef 从右侧淡入（0.7s，与上一步重叠 0.5s）
      3. brand-badge 从上方淡入
      4. system-name 从下方淡入
      5. system-slogan 从下方淡入
      6. top-feature-chip 逐个淡入（stagger 0.08s）
      7. top-stat-card 弹性下落（back.out 缓动）
      8. cardsRef 缩放淡入

  响应式策略：
    - ≥1200px：CardSwap 显示
    - ≤1024px：品牌面板隐藏（仅保留登录卡片）
    - ≤768px：顶栏隐藏
-->
<template>
  <div class="login-page">
    <!-- ============================================== -->
    <!-- 第 0 层：背景系统（z-index: 0~1）               -->
    <!-- ============================================== -->
    <GradientBackground />
    <ParticlesBackground />
    <LightSweep />

    <!-- ============================================== -->
    <!-- 左侧滚动卡片动画（z-index: 8）                    -->
    <!-- ============================================== -->
    <div class="card-swap-layer" ref="cardsRef">
      <CardSwap
        :card-width="1050"
        :card-height="840"
        :card-distance="130"
        :vertical-distance="146"
        :delay="5000"
        :skew-amount="6"
        easing="elastic"
        :pause-on-hover="false"
      />
    </div>

    <!-- ============================================== -->
    <!-- 主内容区（z-index: 10）                           -->
    <!-- Flex 布局：左侧品牌 + 右侧登录                       -->
    <!-- ============================================== -->
    <div class="login-container">
      <!-- ========== 左侧：品牌面板 ========== -->
      <div class="brand-panel" ref="brandPanelRef">
        <div class="brand-content">
          <!-- 品牌徽章：Logo + EduTwin + v2.0 -->
          <div class="brand-badge">
            <div class="badge-icon">
              <!-- 三角山形 Logo（渐变蓝紫） -->
              <svg width="22" height="22" viewBox="0 0 28 28" fill="none">
                <rect width="28" height="28" rx="8" fill="url(#badgeGrad)" />
                <path d="M8 18L14 8L20 18H8Z" stroke="white" stroke-width="1.8" fill="none" stroke-linejoin="round" />
                <circle cx="14" cy="13" r="2.5" fill="white" opacity="0.9" />
                <defs><linearGradient id="badgeGrad" x1="0" y1="0" x2="28" y2="28"><stop stop-color="#5B9BD5" /><stop offset="1" stop-color="#A78BFA" /></linearGradient></defs>
              </svg>
            </div>
            <span class="badge-text">EduTwin</span>
            <span class="badge-version">v2.0</span>
          </div>

          <!-- 系统标题：两行渐变文字 -->
          <h1 class="system-name">
            <span class="name-line-1">学科垂类大模型</span>
            <span class="name-line-2">智能教学系统</span>
          </h1>
          <!-- 一句话口号 -->
          <p class="system-slogan">AI 驱动的下一代一流学科建设平台</p>
          <!-- 详细描述 -->
          <p class="system-desc">
            基于学科垂类大语言模型，为高校一流学科建设提供
            个性化学习路径规划、智能知识图谱构建与精准学情分析
          </p>
        </div>
      </div>

      <!-- ========== 右侧：登录面板 ========== -->
      <div class="login-panel" ref="loginPanelRef">
        <!-- 登录卡片组件（含角色选择、表单、按钮、QR 码） -->
        <LoginCard />
        <!-- 页脚：版权 + 隐私政策 + 使用条款 -->
        <p class="login-footer">
          © 2026 EduTwin · 学科垂类大模型智能教学系统
          <span class="footer-dot">·</span><a href="#" class="footer-link">隐私政策</a>
          <span class="footer-dot">·</span><a href="#" class="footer-link">使用条款</a>
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import gsap from 'gsap'
import GradientBackground from '@/components/login/GradientBackground.vue'
import ParticlesBackground from '@/components/login/ParticlesBackground.vue'
import LightSweep from '@/components/login/LightSweep.vue'
import CardSwap from '@/components/login/CardSwap.vue'
import LoginCard from '@/components/login/LoginCard.vue'

// =====================================================
// 模板 Refs — GSAP 入场动画的目标元素
// =====================================================
const brandPanelRef = ref(null)   // 左侧品牌面板
const loginPanelRef = ref(null)   // 右侧登录面板
const cardsRef = ref(null)        // CardSwap 滚动卡片容器层

// =====================================================
// onMounted — GSAP 入场动画序列
// =====================================================
onMounted(() => {
  if (!gsap || !brandPanelRef.value || !loginPanelRef.value) return

  const tl = gsap.timeline({ defaults: { ease: 'power3.out' } })

  // 1. 品牌面板从左侧滑入
  tl.from(brandPanelRef.value, { opacity: 0, x: -40, duration: 0.8 })
  // 2. 登录面板从右侧滑入（与上一步重叠 0.5s）
  tl.from(loginPanelRef.value, { opacity: 0, x: 40, duration: 0.7 }, '-=0.5')
  // 3. 品牌徽章从上方落入
  tl.from('.brand-badge', { opacity: 0, y: -20, duration: 0.5 }, '-=0.3')
  // 4. 系统名称从下方浮入
  tl.from('.system-name', { opacity: 0, y: 20, duration: 0.5 }, '-=0.2')
  // 5. 标语从下方浮入
  tl.from('.system-slogan', { opacity: 0, y: 16, duration: 0.4 }, '-=0.15')
  // 6. 滚动卡片层缩放淡入
  tl.from(cardsRef.value, { opacity: 0, scale: 0.9, duration: 0.9 }, '-=0.5')
})
</script>

<style lang="scss" scoped>
// =====================================================
// .login-page — 页面根容器
// =====================================================
.login-page {
  position: relative;
  width: 100%;
  height: 100vh;      // 全视口高度，无滚动
  overflow: hidden;    // 裁剪所有溢出内容（光球、粒子、卡片均不可见溢出）
}

// =====================================================
// .card-swap-layer — 卡片动画层
// 左侧绝对定位，translate 将 1/4 移出屏幕左/下边缘
// 大屏逐步减小偏移量（屏幕越大，隐藏比例越少）
// =====================================================
.card-swap-layer {
  position: absolute;
  left: 0;
  bottom: 0;
  transform: translate(-5%, 55%);       // 默认：左移 5% + 下移 55%（遮挡约 1/4）
  transform-origin: bottom left;         // 缩放/变换原点设在左下角
  z-index: 8;                            // 高于背景，低于主内容和顶栏
  display: none;                         // 小屏默认隐藏

  @media (min-width: 1200px) { display: block; }
  @media (min-width: 1400px) { transform: translate(-2%, 53%); }
  @media (min-width: 1600px) { transform: translate(0%, 50%); }
}

// =====================================================
// .top-bar-group — 顶部统计 + 功能标签容器
// 水平居中，内容右对齐（功能标签右边缘 = 统计卡片右边缘）
// top 值 = 登录卡片顶部位置（calc(50vh - 320px)）
// =====================================================
.top-bar-group {
  position: absolute;
  top: calc(50vh - 320px);               // 上端对齐登录卡片上沿
  left: 50%;
  transform: translateX(-50%);           // 水平居中
  z-index: 20;                           // 最高层，不被任何元素遮挡
  display: flex;
  flex-direction: column;                // 纵向排列：统计行 → 功能列
  align-items: flex-end;                 // 右对齐（功能标签右边对齐统计卡片右边）
  gap: 10px;                             // 统计与功能之间的间距
}

// =====================================================
// .top-stats-bar — 统计卡片横排
// =====================================================
.top-stats-bar {
  display: flex;
  gap: 4px;                              // 卡片之间 4px 间隔
  padding: 6px;
  background: rgba(255, 255, 255, 0.35); // 半透白底
  backdrop-filter: blur(16px) saturate(1.4); // 毛玻璃模糊 + 色彩增强
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 20px;
  box-shadow: 0 4px 24px rgba(91, 155, 213, 0.06), 0 1px 4px rgba(0, 0, 0, 0.04);
}

// --- 单张统计卡片 ---
.top-stat-card {
  position: relative;
  display: flex;
  flex-direction: column;               // 竖排：图标 → 分隔线 → 数值 → 标签
  align-items: center;
  gap: 2px;
  padding: 14px 22px 12px;
  min-width: 110px;                      // 保证 3 张卡片等宽
  border-radius: 14px;
  background: transparent;               // 默认透明，hover 时才显示背景
  transition: all .35s cubic-bezier(.4, 0, .2, 1);
  cursor: default;
  overflow: hidden;

  // hover：背景浮现 + 微浮起 + 图标/分隔线/数字渐变着色
  &:hover {
    background: rgba(255, 255, 255, 0.45);
    box-shadow: 0 4px 16px rgba(91, 155, 213, 0.1);
    transform: translateY(-2px);

    .top-stat-icon { color: #5B9BD5; transform: scale(1.08); }
    .top-stat-divider { width: 28px; background: linear-gradient(90deg, #5B9BD5, #A78BFA); }
    .top-stat-value {
      background: linear-gradient(135deg, #5B9BD5, #A78BFA);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
  }
}

.top-stat-icon {
  display: flex;
  color: #94A3B8;                        // 默认灰色图标
  transition: all .35s ease;
  margin-bottom: 2px;
}

.top-stat-divider {
  width: 18px;                           // 默认短分隔线
  height: 2px;
  border-radius: 1px;
  background: rgba(203, 213, 225, 0.5);
  transition: all .35s ease;
  margin-bottom: 2px;
}

.top-stat-value {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1E293B;
  letter-spacing: -.02em;
  font-family: 'JetBrains Mono', monospace; // 等宽字体，数字对齐
  transition: all .35s ease;
  line-height: 1.2;
}

.top-stat-label {
  font-size: .68rem;
  color: #94A3B8;
  font-weight: 500;
  letter-spacing: .02em;
}

// =====================================================
// .top-features-bar — 功能标签竖排
// =====================================================
.top-features-bar {
  display: flex;
  flex-direction: column;                // 竖排
  gap: 4px;
  padding: 6px;
  background: rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(12px) saturate(1.3);
  border: 1px solid rgba(255, 255, 255, 0.45);
  border-radius: 16px;
  box-shadow: 0 2px 16px rgba(91, 155, 213, 0.04);
}

// --- 单个功能标签 ---
.top-feature-chip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: transparent;
  border-radius: 12px;
  font-size: .76rem;
  font-weight: 500;
  color: #475569;
  transition: all .3s ease;
  cursor: default;
  white-space: nowrap;                   // 标签文字不换行

  // hover：背景浮现 + 图标变蓝
  &:hover {
    background: rgba(255, 255, 255, 0.5);
    box-shadow: 0 2px 8px rgba(91, 155, 213, 0.08);

    .top-feature-icon { color: #5B9BD5; }
  }
}

.top-feature-icon {
  display: flex;
  color: #94A3B8;
  transition: color .3s ease;
  flex-shrink: 0;                        // 图标宽度固定，不受文字挤压
}

.top-feature-label {
  transition: color .3s ease;
}

// 小屏：隐藏整个顶栏组
@media (max-width: 768px) {
  .top-bar-group { display: none; }
}

// =====================================================
// .login-container — 主内容 Flex 容器
// =====================================================
.login-container {
  position: relative;
  z-index: 10;                           // 高于动画层，低于顶栏
  display: flex;
  width: 100%;
  height: 100%;
  max-width: 1440px;                     // 大屏居中限宽
  margin: 0 auto;
  padding: 0 60px;
}

// =====================================================
// .brand-panel — 左侧品牌展示区
// =====================================================
.brand-panel {
  flex: 1;                               // 自动填充剩余空间
  display: flex;
  flex-direction: column;
  justify-content: flex-start;           // 内容靠上（非居中）
  padding-top: 2vh;                      // 视口顶部留白
  padding-left: 5.5rem;                  // 左内边距（向右偏移约 3cm）
  padding-right: 40px;
  z-index: 10;
  min-width: 0;                          // 允许 flex 收缩至内容以下
}

.brand-content {
  max-width: 520px;                      // 限制文字行宽，保证可读性
}

// --- 品牌徽章（EduTwin v2.0） ---
.brand-badge {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 6px 16px 6px 8px;
  background: rgba(255, 255, 255, 0.4);
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 40px;                   // 胶囊形
  margin-bottom: 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.03);
}

.badge-icon {
  display: flex;
  filter: drop-shadow(0 2px 4px rgba(91, 155, 213, 0.3)); // Logo 微发光
}

.badge-text {
  font-size: .925rem;
  font-weight: 700;
  color: #1E293B;
  letter-spacing: -.01em;
}

.badge-version {
  font-size: .7rem;
  font-weight: 500;
  color: #94A3B8;
  background: rgba(148, 163, 184, 0.1);
  padding: 2px 8px;
  border-radius: 8px;
  font-family: 'JetBrains Mono', monospace;
}

// --- 系统名称（两行渐变文字） ---
.system-name {
  margin-bottom: 12px;
  line-height: 1.25;
}

.name-line-1 {
  display: block;
  font-size: 3.4rem;
  font-weight: 700;
  letter-spacing: -.03em;
  // 深灰渐变：文字用 background-clip 裁切实现渐变填充
  background: linear-gradient(135deg, #1E293B 0%, #334155 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.name-line-2 {
  display: block;
  font-size: 3.4rem;
  font-weight: 700;
  letter-spacing: -.03em;
  // 蓝紫渐变：更醒目，凸显"智能教学系统"关键词
  background: linear-gradient(135deg, #5B9BD5 0%, #A78BFA 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.system-slogan {
  font-size: 1.35rem;
  font-weight: 500;
  color: #64748B;
  margin-bottom: 16px;
  letter-spacing: -.01em;
}

.system-desc {
  font-size: 1.05rem;
  color: #94A3B8;
  line-height: 1.7;
  margin-bottom: 24px;
  max-width: 480px;                      // 加宽适配更大字号
}

// =====================================================
// .login-panel — 右侧登录卡片区
// =====================================================
.login-panel {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;               // 垂直居中登录卡片
  width: 480px;                          // 固定宽度
  flex-shrink: 0;                        // 不被左侧品牌面板挤压
  z-index: 10;
}

// --- 页脚 ---
.login-footer {
  margin-top: 20px;
  font-size: .72rem;
  color: #94A3B8;
  text-align: center;
  white-space: nowrap;                   // 不换行
}

.footer-dot {
  margin: 0 4px;
  opacity: .4;
}

.footer-link {
  color: #94A3B8;
  text-decoration: none;
  transition: color .2s ease;

  &:hover { color: #5B9BD5; }
}

// =====================================================
// 响应式：平板及以下
// =====================================================
@media (max-width: 1024px) {
  .login-container { padding: 0 32px; }
  .brand-panel { display: none; }        // 隐藏品牌面板，仅显示登录
  .login-panel { width: 100%; }          // 登录卡片占满宽度
}
</style>
