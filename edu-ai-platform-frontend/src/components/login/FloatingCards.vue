<!--
  FloatingCards.vue — 散落背景装饰功能卡片组件

  状态：当前未使用（unused component），保留以供将来参考或复用。

  原始用途：
  - 作为登录页背景的氛围装饰层，通过错落排布的玻璃拟态卡片营造空间纵深感
  - 每张卡片展示一个教育平台的功能关键词，暗示产品能力范围

  设计理念：
  - 三层景深系统（Near → Mid → Far），模拟摄影中的前景/中景/远景
    · Near（depth-1）：最大 (130-150px)、最快 (14-16s)、最不透明 (0.28-0.32)
    · Mid （depth-2）：中等 (110-120px)、中速 (18-22s)、中等透明 (0.20-0.24)
    · Far （depth-3）：最小 (90-100px)、最慢 (24-28s)、最透明 (0.12-0.16)
  - 每张卡片包含一个 SVG 图标 + 中文标签
  - 所有卡片通过 CSS @keyframes 实现独立的浮动动画（不同振幅、速度）

  技术要点：
  - 卡片位置、尺寸、透明度、动画参数均通过 computed 响应式计算
  - SVG 图标内联定义，避免额外 HTTP 请求
  - position: fixed + pointer-events: none，不阻挡用户交互
  - 响应式处理：小屏幕逐步隐藏近景/中景卡片，减少视觉干扰
  - 通过 -webkit-backdrop-filter 兼容 Safari
-->
<template>
  <!-- 容器层：fixed 覆盖整个视口，pointer-events: none 保证不拦截交互 -->
  <div class="floating-cards-layer" aria-hidden="true">
    <!--
      遍历 floatingCards 数组渲染每张卡片
      :class 绑定 depth-N 类名控制景深层级与浮动动画
      :style 绑定计算后的位置、尺寸、透明度、动画参数
    -->
    <div
      v-for="card in floatingCards"
      :key="card.id"
      class="floating-card"
      :class="[`depth-${card.depth}`]"
      :style="card.style"
    >
      <!-- SVG 图标：通过 v-html 渲染内联 SVG 字符串 -->
      <div class="fc-icon" v-html="card.icon" />
      <!-- 功能标签文字 -->
      <span class="fc-label">{{ card.label }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

/**
 * 浮动卡片配置（computed，响应式计算）
 *
 * 三层景深 × 每层 3 张 = 共 9 张卡片
 * 每张卡片包含：
 * - id: 唯一标识符（n=Near, m=Mid, f=Far）
 * - label: 显示的功能名称
 * - depth: 景深层级（1=近景, 2=中景, 3=远景）
 * - icon: 内联 SVG 图标字符串
 * - x / y: 百分比定位（左上角原点）
 * - size: 卡片宽度（px），高度按 0.82 比例计算
 * - opacity: 透明度（近景 > 中景 > 远景）
 * - dur: 浮动动画周期（s，近景最快）
 * - delay: 动画延迟（s，错峰启动避免同步运动）
 */
const floatingCards = computed(() => {
  const baseCards = [
    // --- 近景层（depth 1）：大、快、不透明度高 ---
    { id: 'n1', label: '知识图谱', depth: 1, icon: iconGraph, x: 8, y: 22, size: 150, opacity: 0.32, dur: 14, delay: 0 },
    { id: 'n2', label: '学情分析', depth: 1, icon: iconChart, x: 78, y: 78, size: 140, opacity: 0.28, dur: 16, delay: 4 },
    { id: 'n3', label: 'AI 推理',   depth: 1, icon: iconAI,    x: 15, y: 68, size: 130, opacity: 0.30, dur: 15, delay: 8 },
    // --- 中景层（depth 2）：中等大小、速度、透明度 ---
    { id: 'm1', label: '学习路径', depth: 2, icon: iconPath,      x: 72, y: 15, size: 120, opacity: 0.22, dur: 20, delay: 2 },
    { id: 'm2', label: '智能推荐', depth: 2, icon: iconRecommend, x: 88, y: 45, size: 110, opacity: 0.20, dur: 22, delay: 7 },
    { id: 'm3', label: '错题归因', depth: 2, icon: iconBug,       x: 6,  y: 48, size: 115, opacity: 0.24, dur: 18, delay: 5 },
    // --- 远景层（depth 3）：最小、最慢、最透明 ---
    { id: 'f1', label: '数据建模', depth: 3, icon: iconData,   x: 45, y: 10, size: 95,  opacity: 0.14, dur: 26, delay: 3 },
    { id: 'f2', label: '自适应评测', depth: 3, icon: iconTest, x: 55, y: 85, size: 90,  opacity: 0.12, dur: 28, delay: 9 },
    { id: 'f3', label: '学科引擎', depth: 3, icon: iconEngine, x: 35, y: 55, size: 100, opacity: 0.16, dur: 24, delay: 6 },
  ]

  // 将基础配置映射为包含内联 style 对象的完整卡片数据
  return baseCards.map((c) => ({
    ...c,
    style: {
      left: `${c.x}%`,                          // 水平位置（百分比）
      top: `${c.y}%`,                           // 垂直位置（百分比）
      width: `${c.size}px`,                     // 卡片宽度
      height: `${c.size * 0.82}px`,             // 卡片高度（0.82 比例，接近名片比例）
      opacity: c.opacity,                       // 透明度
      animationDuration: `${c.dur}s`,           // 浮动动画周期
      animationDelay: `${c.delay}s`,            // 动画延迟（错峰启动）
    },
  }))
})

// ============================================================
// 内联 SVG 图标定义
// 每个图标 18x18 viewBox="0 0 24 24"，统一 stroke 描边风格
// 使用 currentColor 继承父元素颜色，便于统一调整
// ============================================================

/** 知识图谱图标：节点 + 连线 */
const iconGraph = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="5" r="2"/><circle cx="5" cy="19" r="2"/><circle cx="19" cy="19" r="2"/><path d="M12 7v5l3.5 2"/><path d="M10.5 7l-4.5 9"/><path d="M13.5 7l4.5 9"/></svg>'

/** 学情分析图标：表格/图表 */
const iconChart = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="3" width="18" height="18" rx="2"/><path d="M3 9h18"/><path d="M9 21V9"/></svg>'

/** AI 推理图标：时钟 / 分析 */
const iconAI = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg>'

/** 学习路径图标：路线 / 阶梯 */
const iconPath = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M22 10v6M2 10l10-5 10 5-10 5z"/><path d="M6 12v5c0 2 3 3 6 3s6-1 6-3v-5"/></svg>'

/** 智能推荐图标：星形 */
const iconRecommend = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87L18.18 22 12 18.56 5.82 22 7 14.14l-5-4.87 6.91-1.01L12 2z"/></svg>'

/** 错题归因图标：错误 / Bug */
const iconBug = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="10"/><path d="M16 8l-4 4-4-4"/></svg>'

/** 数据建模图标：层级 / 数据库 */
const iconData = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 2L2 7l10 5 10-5-10-5z"/><path d="M2 17l10 5 10-5"/><path d="M2 12l10 5 10-5"/></svg>'

/** 自适应评测图标：面板 / 布局 */
const iconTest = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="3" width="18" height="18" rx="2"/><path d="M9 3v18"/></svg>'

/** 学科引擎图标：齿轮 / 设置 */
const iconEngine = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><circle cx="12" cy="12" r="3"/><path d="M12 1v2m0 18v2M4.22 4.22l1.42 1.42m12.72 12.72l1.42 1.42M1 12h2m18 0h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/></svg>'
</script>

<style lang="scss" scoped>
// ============================================================
// 浮动卡片容器层
// ============================================================
.floating-cards-layer {
  position: fixed;           // 固定定位，不随页面滚动
  inset: 0;                  // 铺满视口
  pointer-events: none;      // 不拦截鼠标/触摸事件，保证下层可交互
  z-index: 2;                // 在背景之上、内容之下
  overflow: hidden;          // 隐藏超出视口的卡片部分
}

// ============================================================
// 基础浮动卡片样式：玻璃拟态卡片
// ============================================================
.floating-card {
  position: absolute;                  // 绝对定位，由内联 style 控制位置
  display: flex;
  flex-direction: column;              // 纵向排列：图标在上，标签在下
  align-items: center;
  justify-content: center;
  gap: 8px;                            // 图标与标签间距
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.35); // 半透明白色基底
  backdrop-filter: blur(10px) saturate(1.4); // 毛玻璃效果：模糊 + 饱和度增强
  -webkit-backdrop-filter: blur(10px) saturate(1.4); // Safari 兼容
  border: 1px solid rgba(255, 255, 255, 0.45); // 半透明边框增强玻璃感
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.03),   // 外层柔和大阴影
    0 1px 4px rgba(0, 0, 0, 0.02);    // 内层微阴影
  animation: floatCard ease-in-out infinite; // 占位动画名（由 depth 类覆盖具体动画）
  transform-origin: center center;     // 变换原点设在中心
}

// ============================================================
// 景深变体：不同层级的 z-index 与动画
// ============================================================

// 近景（depth-1）：最前层，最快，移动幅度最大
.depth-1 {
  animation-name: floatNear;
  z-index: 6;
}

// 中景（depth-2）：中间层
.depth-2 {
  animation-name: floatMid;
  z-index: 4;
}

// 远景（depth-3）：最后层，最慢，移动幅度最小
.depth-3 {
  animation-name: floatFar;
  z-index: 2;
}

// ============================================================
// 卡片内部元素样式
// ============================================================

// SVG 图标容器
.fc-icon {
  display: flex;
  color: #64748B;           // Slate 500
  opacity: 0.65;            // 半透明，融入卡片
}

// 功能标签文字
.fc-label {
  font-size: 0.68rem;
  font-weight: 500;
  color: #64748B;           // Slate 500
  letter-spacing: 0.03em;   // 微字间距
  opacity: 0.7;
}

// ============================================================
// 浮动关键帧动画：不同景深有不同的移动幅度
// ============================================================

// 近景浮动：4 个关键帧，XY 平移 + 微缩放，幅度最大
@keyframes floatNear {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(12px, -18px) scale(1.04);  // 右上移动 + 微放大
  }
  50% {
    transform: translate(-8px, -8px) scale(0.97);   // 左上移动 + 微缩小
  }
  75% {
    transform: translate(-14px, 10px) scale(1.02);  // 左下移动 + 微放大
  }
}

// 中景浮动：3 个关键帧，幅度适中
@keyframes floatMid {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(18px, -14px) scale(1.03);  // 右上方平移
  }
  66% {
    transform: translate(-12px, 16px) scale(0.97);  // 左下方平移
  }
}

// 远景浮动：2 个关键帧，幅度最小，最舒缓
@keyframes floatFar {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  50% {
    transform: translate(10px, -20px) scale(1.02);  // 缓慢向右上方漂移
  }
}

// ============================================================
// 响应式处理：小屏幕逐步隐藏近景/中景卡片，减少视觉干扰
// ============================================================

// 屏幕宽度 ≤ 900px：隐藏近景层卡片
@media (max-width: 900px) {
  .floating-card.depth-1 { display: none; }
}

// 屏幕宽度 ≤ 600px：进一步隐藏中景层卡片，仅保留远景
@media (max-width: 600px) {
  .floating-card.depth-2 { display: none; }
}
</style>
