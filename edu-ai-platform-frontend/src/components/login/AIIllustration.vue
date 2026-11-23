<!--
  AIIllustration.vue — AI 主题科技插画装饰组件

  状态：当前未使用（unused component），保留以供将来参考或复用。

  原始用途：
  - 作为登录页左侧区域的 AI 主题装饰插画
  - 通过纯 CSS/SVG 实现轻量化 3D 科技感视觉，无需加载外部图片资源

  视觉构成：
  - 中央 AI 核心区（ai-core）：
    · 三层椭圆轨道环（outer / mid / inner），各自有不同的旋转速度与方向
    · 中心发光球体（core-orb），由径向渐变 + 多层 box-shadow 模拟辉光
    · 8 个环绕浮动节点（floating-node），带脉冲波纹动效
  - SVG 连接线层：6 条渐变线条 + 4 个线性渐变定义，模拟神经网络连线
  - 数据粒子层：6 个小圆点沿固定轨迹运动（dataTravel 关键帧动画）

  技术要点：
  - 所有动效均为纯 CSS @keyframes，无 JavaScript 动画依赖
  - 轨道环通过 animation-duration / animation-direction 差异化营造空间层次
  - 节点位置与颜色通过 computed 动态计算，角度均匀分布 + hue 色相轮换
  - 组件标记 aria-hidden="true"，对屏幕阅读器不可见（纯装饰性）
-->
<template>
  <!-- 容器：aria-hidden 标记为纯装饰元素，对辅助技术隐藏 -->
  <div class="ai-illustration" aria-hidden="true">
    <!-- ============================================================
      中央 AI 核心区：轨道环 + 发光球体 + 环绕节点
    ============================================================ -->
    <div class="ai-core">
      <!-- 外层椭圆轨道：最大半径，最慢旋转，反向 -->
      <svg class="orbit orbit-outer" viewBox="0 0 200 200">
        <ellipse cx="100" cy="100" rx="90" ry="35"
          fill="none" stroke="rgba(91,155,213,0.2)" stroke-width="1"
          stroke-dasharray="8 6" />
      </svg>

      <!-- 中层椭圆轨道：中等半径，虚线间隔与外层不同 -->
      <svg class="orbit orbit-mid" viewBox="0 0 200 200">
        <ellipse cx="100" cy="100" rx="65" ry="60"
          fill="none" stroke="rgba(103,232,249,0.25)" stroke-width="1.2"
          stroke-dasharray="6 8" />
      </svg>

      <!-- 内层椭圆轨道：最小半径，最快旋转，近似圆形 -->
      <svg class="orbit orbit-inner" viewBox="0 0 200 200">
        <ellipse cx="100" cy="100" rx="42" ry="42"
          fill="none" stroke="rgba(167,139,250,0.3)" stroke-width="1.5"
          stroke-dasharray="4 4" />
      </svg>

      <!-- 中心发光球体：双层结构（实心球 + 外层辉光扩散） -->
      <div class="core-orb">
        <!-- 内层实心球：径向渐变模拟立体感 -->
        <div class="core-orb-inner" />
        <!-- 外层辉光：更大范围的半透明扩散 -->
        <div class="core-orb-glow" />
      </div>

      <!-- 环绕浮动节点：8 个节点均匀分布于核心周围，各自带脉冲波纹 -->
      <div
        v-for="node in nodes"
        :key="node.id"
        class="floating-node"
        :style="node.style"
      >
        <!-- 节点实心圆点 -->
        <div class="node-dot" :style="node.dotStyle" />
        <!-- 节点脉冲波纹（扩散圆环） -->
        <div class="node-pulse" :style="node.dotStyle" />
      </div>
    </div>

    <!-- ============================================================
      SVG 连接线层：模拟神经网络中的数据流动连线
      使用 linearGradient 实现线的渐变淡出效果
    ============================================================ -->
    <svg class="connecting-lines" viewBox="0 0 400 300" preserveAspectRatio="none">
      <!-- 四条从角落指向中心的渐变连线 -->
      <line x1="50" y1="60" x2="200" y2="150" stroke="url(#lineGrad1)" stroke-width="0.8" opacity="0.3" />
      <line x1="350" y1="40" x2="200" y2="150" stroke="url(#lineGrad2)" stroke-width="0.8" opacity="0.3" />
      <line x1="50" y1="240" x2="200" y2="150" stroke="url(#lineGrad3)" stroke-width="0.8" opacity="0.3" />
      <line x1="350" y1="260" x2="200" y2="150" stroke="url(#lineGrad4)" stroke-width="0.8" opacity="0.3" />
      <!-- 两条水平装饰线 -->
      <line x1="120" y1="100" x2="280" y2="100" stroke="rgba(91,155,213,0.2)" stroke-width="0.6" opacity="0.25" />
      <line x1="120" y1="200" x2="280" y2="200" stroke="rgba(167,139,250,0.2)" stroke-width="0.6" opacity="0.25" />
      <!-- 渐变定义：每种颜色从完全透明渐变到半透明 -->
      <defs>
        <linearGradient id="lineGrad1"><stop offset="0%" stop-color="#5B9BD5" stop-opacity="0" /><stop offset="100%" stop-color="#5B9BD5" stop-opacity="0.5" /></linearGradient>
        <linearGradient id="lineGrad2"><stop offset="0%" stop-color="#A78BFA" stop-opacity="0" /><stop offset="100%" stop-color="#A78BFA" stop-opacity="0.5" /></linearGradient>
        <linearGradient id="lineGrad3"><stop offset="0%" stop-color="#67E8F9" stop-opacity="0" /><stop offset="100%" stop-color="#67E8F9" stop-opacity="0.5" /></linearGradient>
        <linearGradient id="lineGrad4"><stop offset="0%" stop-color="#F472B6" stop-opacity="0" /><stop offset="100%" stop-color="#F472B6" stop-opacity="0.5" /></linearGradient>
      </defs>
    </svg>

    <!-- ============================================================
      数据粒子层：6 个小光点沿固定方向漂移（纯装饰）
    ============================================================ -->
    <div v-for="dp in dataParticles" :key="dp.id" class="data-particle" :style="dp.style" />
  </div>
</template>

<script setup>
import { computed } from 'vue'

/**
 * 环绕节点配置（computed，响应式计算）
 *
 * 生成 8 个均匀分布于核心周围的可浮动节点：
 * - angle: 按索引在 0~2π 之间均匀取角度
 * - radius: 基础半径 95px 叠加微调（i % 3），使各节点径向略有错落
 * - left / top: 以核心中心 (50%, 50%) 为原点，按角度 + 半径计算百分比位置
 * - hue: 从预定义色相数组中取色（蓝、青、紫、天蓝、靛等），丰富色彩层次
 * - delay: 按索引递增的动画延迟，实现错峰运动
 * - size: 基础 5px，根据 i % 3 产生 5/6/8px 三种大小
 */
const nodes = computed(() =>
  Array.from({ length: 8 }, (_, i) => {
    const angle = (i / 8) * Math.PI * 2          // 角度均匀分布
    const radius = 95 + (i % 3) * 15             // 径向距离微调
    const left = 50 + Math.cos(angle) * 42       // 计算水平位置百分比
    const top = 50 + Math.sin(angle) * 42        // 计算垂直位置百分比
    const hue = [210, 190, 260, 180, 220, 250, 200, 240][i] // 色相轮换
    const delay = i * 0.4                         // 动画延迟递增
    const size = 5 + (i % 3) * 3                  // 节点尺寸微调

    return {
      id: i,
      style: {
        left: `${left}%`,
        top: `${top}%`,
        animationDelay: `${delay}s`,             // 错峰浮动动画
      },
      dotStyle: {
        width: `${size}px`,
        height: `${size}px`,
        backgroundColor: `hsla(${hue}, 70%, 65%, 0.7)`,   // 节点颜色
        boxShadow: `0 0 ${size * 2}px hsla(${hue}, 70%, 65%, 0.5)`, // 节点辉光
      },
    }
  })
)

/**
 * 数据粒子配置（computed，响应式计算）
 *
 * 生成 6 个沿固定轨迹漂移的小光点：
 * - delay: 按索引递增的动画延迟，实现依次出发
 * - top / left: 初始位置在左侧纵向排列
 * - hue: 色相轮换
 * - 动画通过 CSS @keyframes dataTravel 实现水平漂移
 */
const dataParticles = computed(() =>
  Array.from({ length: 6 }, (_, i) => {
    const delay = i * 2.5                          // 依次延迟出发
    const top = 15 + i * 14                        // 纵向均匀排列
    const hue = [210, 260, 190, 220, 250, 200][i]  // 色相轮换
    return {
      id: i,
      style: {
        top: `${top}%`,
        left: `${8 + i * 4}%`,                     // 水平起始位置微调
        animationDelay: `${delay}s`,
        backgroundColor: `hsla(${hue}, 70%, 65%, 0.8)`,
        boxShadow: `0 0 6px hsla(${hue}, 70%, 65%, 0.6)`,
      },
    }
  })
)
</script>

<style lang="scss" scoped>
// ============================================================
// 组件容器：居中布局
// ============================================================
.ai-illustration {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;              // 确保在背景层之上
}

// ============================================================
// 中央 AI 核心区：240x240 的正方形区域
// ============================================================
.ai-core {
  position: relative;
  width: 240px;
  height: 240px;
}

// ============================================================
// 椭圆轨道环：三层同心椭圆，以不同速度旋转
// 利用 animation-duration / direction 差异营造空间层次
// ============================================================
.orbit {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 220px;
  height: 220px;
  transform: translate(-50%, -50%);          // 居中定位
  animation: gentleRotate 20s linear infinite; // 基础旋转动画

  // 外层：最慢（28s），反向旋转，形成视觉对比
  &-outer {
    animation-duration: 28s;
    animation-direction: reverse;
  }

  // 中层：中等速度（18s），尺寸稍小
  &-mid {
    animation-duration: 18s;
    width: 170px;
    height: 170px;
  }

  // 内层：最快（12s），最小尺寸，近似圆形轨道
  &-inner {
    animation-duration: 12s;
    width: 120px;
    height: 120px;
  }
}

// ============================================================
// 中心发光球体
// ============================================================
.core-orb {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 64px;
  height: 64px;
}

// 内层实心球：径向渐变（高光偏左上） + 多层辉光阴影
.core-orb-inner {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  // 径向渐变：左上角偏亮模拟光源，向外过渡到蓝紫色
  background: radial-gradient(
    circle at 40% 40%,
    rgba(167, 139, 250, 0.6),
    rgba(91, 155, 213, 0.4) 50%,
    rgba(103, 232, 249, 0.2) 100%
  );
  // 三层 box-shadow 叠加：内层蓝光、中层紫光、外层淡蓝扩散
  box-shadow:
    0 0 30px rgba(91, 155, 213, 0.3),
    0 0 60px rgba(167, 139, 250, 0.2),
    0 0 100px rgba(91, 155, 213, 0.12);
  animation: pulseGlow 4s ease-in-out infinite; // 呼吸辉光动画
}

// 外层辉光扩散：比内球更大范围的半透明光晕
.core-orb-glow {
  position: absolute;
  inset: -30px;                          // 向外扩展 30px
  border-radius: 50%;
  background: radial-gradient(
    circle,
    rgba(91, 155, 213, 0.15),
    transparent 70%
  );
  animation: aiPulse 3s ease-in-out infinite; // 独立脉动节奏
}

// ============================================================
// 环绕浮动节点
// ============================================================
.floating-node {
  position: absolute;
  transform: translate(-50%, -50%);             // 以自身中心定位
  animation: softFloat 5s ease-in-out infinite; // 柔和浮动动画
}

// 节点实心圆点
.node-dot {
  border-radius: 50%;
  animation: numberGlow 3s ease-in-out infinite; // 大小呼吸动效
}

// 节点脉冲波纹：从节点中心向外扩散的圆环
.node-pulse {
  position: absolute;
  inset: -6px;                          // 向外扩展 6px
  border-radius: 50%;
  background: inherit;                  // 继承节点颜色
  opacity: 0.25;                        // 半透明
  animation: ripple 2.5s ease-out infinite; // 波纹扩散动画
}

// ============================================================
// 数据粒子：4px 小圆点，沿 dataTravel 轨迹运动
// ============================================================
.data-particle {
  position: absolute;
  width: 4px;
  height: 4px;
  border-radius: 50%;
  animation: dataTravel 8s ease-in-out infinite; // 轨迹运动
}

// ============================================================
// 关键帧动画定义
// ============================================================

// 数据粒子漂移动画：从左向右上方漂移，淡入淡出
@keyframes dataTravel {
  0% {
    transform: translate(0, 0);
    opacity: 0;
  }
  20% {
    opacity: 0.8;                      // 渐显
  }
  80% {
    opacity: 0.3;                      // 渐隐
  }
  100% {
    transform: translate(320px, -60px); // 漂移至右上方
    opacity: 0;
  }
}

// SVG 连接线层：覆盖整个组件区域
.connecting-lines {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
}
</style>
