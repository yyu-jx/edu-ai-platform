<!--
  ============================================
  ParticlesBackground.vue — 浮动粒子背景系统
  ============================================

  本组件为登录页 / 启动页提供一层微光浮动粒子效果。
  粒子以不同的尺寸、速度、颜色和透明度从页面底部向上漂移，
  营造出一种通透、轻盈的“星点”质感 —— 不会杂乱拥挤，也不会过度吸引注意力。

  设计原则：
    - 确定性生成（deterministic）：使用稳定的伪随机公式在模块级别计算粒子，
      避免每次渲染的不确定性抖动或 SSR 水合不匹配。
    - 纯 CSS 驱动：所有粒子动画由 CSS @keyframes 驱动，
      不依赖 requestAnimationFrame 循环，减少 JS 层开销。
    - 性能友好：动画仅使用 transform + opacity，运行在 GPU composite 层。
    - 无障碍：父容器标记 aria-hidden="true"，屏幕阅读器将此层完全忽略。

  色相范围：
    - hue 200~239（蓝-蓝紫区域），与设计系统的 $color-primary 和
      $color-accent-purple 色板一致。
    - 不透明度 0.15~0.47，保证粒子在任何背景上都不会过于显眼。

  与设计系统的关系：
    - z-index: 0，对应 $z-particles: 0，位于所有内容层之下。
    - pointer-events: none，确保粒子层不会拦截任何鼠标/触摸事件。
    - 颜色与全局色板协调：主色蓝 (#5B9BD5) 到紫 (#A78BFA) 范围。
-->

<template>
  <!--
    particles-layer: 固定全屏容器
    aria-hidden="true": 纯装饰层，辅助技术应忽略
  -->
  <div class="particles-layer" aria-hidden="true">
    <!--
      使用 v-for 遍历 computed 生成的粒子数组
      每个 <span> 为一个独立的圆形粒子，
      其位置、大小、颜色、动画参数均由 :style 绑定
    -->
    <span
      v-for="p in particles"
      :key="p.id"
      class="particle"
      :style="p.style"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'

// ========================================
// 粒子生成配置
// ========================================

/**
 * PARTICLE_COUNT — 粒子总数
 * 40 个粒子在 1920x1080 视口下分布密度适中：
 * 既不会显得稀疏，也不会因粒子过多而拥挤。
 * 可根据视口大小按需调整。
 */
const PARTICLE_COUNT = 40

/**
 * particles — 计算属性
 *
 * 使用 computed（而非 reactive/ref）包裹是因为：
 * 1. 粒子参数在组件生命周期内不变 —— 它们是纯展示数据。
 * 2. Vue 的 computed 自动缓存结果，避免每次渲染重新计算。
 *
 * 生成算法：
 * - 每个粒子的尺寸、位置、延迟、时长、不透明度、色相均使用
 *   (i * 质数1 + 质数2) % 范围 的公式计算。
 * - 这保证了：
 *   a) 同一索引 i 每次生成相同结果（确定性）
 *   b) 相邻索引的粒子参数有明显差异（视觉分布均匀）
 */
const particles = computed(() =>
  Array.from({ length: PARTICLE_COUNT }, (_, i) => {
    // 尺寸：2px ~ 6.5px，4 档循环
    // 较小的粒子更轻、更远；较大的粒子更近、更明显 — 制造景深感
    const size = 2 + (i % 4) * 1.5

    // 水平位置：使用 37*i+13 的模 100 分布
    // 37 是质数，乘以 i 后取模 100 确保粒子随机散布在 0%~99% 之间
    const left = ((i * 37 + 13) % 100)

    // 动画延迟：0s ~ 12.6s，每 0.7s 递增一档，取模 18s 后折返
    // 错开的延迟确保粒子不会全部同时启动，形成连续不断的流动感
    const delay = (i * 0.7) % 18

    // 动画时长：12s ~ 33s，8 档循环
    // 时长越长，粒子漂移越慢，远近差异越大，层次越丰富
    const duration = 12 + (i % 8) * 3

    // 不透明度：0.15 ~ 0.47，5 档循环
    // 不透明度与尺寸形成正相关：较大的粒子通常略透明，
    // 较小的粒子则相对更亮（因为 boxShadow 的叠加效应）
    const opacity = 0.15 + (i % 5) * 0.08

    // 色相：200 ~ 239（蓝-蓝紫区间）
    // 使用 HSL 模型，饱和度 70%，亮度 65%，色相在 40 步内循环
    // 色相 200 是标准蓝色，240 是蓝色-紫色边界
    const hue = 200 + (i % 40)

    return {
      id: i,
      style: {
        // 粒子圆形直径
        width: `${size}px`,
        height: `${size}px`,
        // 水平位置（百分比）
        left: `${left}%`,
        // 垂直起始位置：使用 23*i+7 的模 100 分布
        // 23 是质数，与 left 的常数不同，避免水平和垂直位置的相关性
        top: `${(i * 23 + 7) % 100}%`,
        // CSS 动画延迟与时长
        animationDelay: `${delay}s`,
        animationDuration: `${duration}s`,
        // 粒子自身不透明度
        opacity,
        // 背景色（基色 + 不透明度）
        backgroundColor: `hsla(${hue}, 70%, 65%, ${opacity})`,
        // 外部辉光（box-shadow），半径约为粒子尺寸的 2 倍
        // 辉光的不透明度比基色高 1.5 倍，在粒子周围形成柔和光晕
        boxShadow: `0 0 ${size * 2}px hsla(${hue}, 70%, 65%, ${opacity * 1.5})`,
      },
    }
  })
)
</script>

<style lang="scss" scoped>
// ========================================
// 粒子容器层
// ========================================

.particles-layer {
  position: fixed;           // 固定定位，不随滚动位移
  inset: 0;                  // 覆盖全视口
  pointer-events: none;      // 禁止鼠标事件穿透，用户可正常操作下方内容
  z-index: 0;                // 背景层（对应于 $z-particles: 0）
  overflow: hidden;          // 防止粒子飞出视口边界时产生滚动条
}

// ========================================
// 单个粒子
// ========================================

.particle {
  position: absolute;        // 相对于 .particles-layer 定位
  border-radius: 50%;       // 正圆形
  // 核心动画：线性匀速向上漂移
  animation: particleDrift linear infinite;

  /**
   * 奇偶差异化 —— 利用 :nth-child(odd) 选择器
   *
   * 奇数粒子：
   *   - animation-direction: alternate（往返运动）
   *   - 动画时长乘以 1.5，运动更慢
   *
   * 效果：约一半的粒子以较慢速度在来回漂移，
   * 另一半以较快速度单向向上流动，
   * 两种运动模式的叠加使粒子系统呈现出更自然的分布。
   *
   * 注意：这里引用了 CSS 自定义属性 --duration，
   * 但当前版本未在 :style 中设置此变量，
   * 因此备选值 18s 生效。这是一个可扩展的设计预留点。
   */
  &:nth-child(odd) {
    animation-direction: alternate;
    animation-duration: calc(var(--duration, 18s) * 1.5);
  }
}

// ========================================
// 关键帧动画 — particleDrift
// ========================================

/**
 * particleDrift：粒子向上漂移
 *
 * 视觉过程：
 *   0%    — 粒子在视口底部（或原位），完全透明
 *   8%    — 迅速显现至峰值不透明度（出现阶段）
 *   85%   — 缓慢淡化
 *   100%  — 漂移至视口上方 105vh 处，缩小至 0.4x，完全透明
 *
 * 这种“快速出现 - 缓慢上升 - 逐渐消失”的节奏
 * 模拟了光线中微粒的自然浮沉感。
 *
 * translateY(-105vh)：粒子向上移动超过一整个视口高度，
 * 确保粒子完全移出可视区域后才会循环重生。
 * translateX(30px)：轻微的水平位移使运动轨迹略微倾斜，
 * 避免所有粒子笔直上升的机械感。
 *
 * 注意：--peak-opacity 自定义属性当前未在模板中注入，
 * 因此默认值 0.6 生效。这是为未来可能的不同粒子类型的预留设计。
 */
@keyframes particleDrift {
  0% {
    transform: translateY(0) translateX(0) scale(1);
    opacity: 0;
  }
  8% {
    opacity: var(--peak-opacity, 0.6);  // 峰值亮度：可配置，默认 0.6
  }
  85% {
    opacity: 0.15;                       // 接近终点时已大幅淡化
  }
  100% {
    transform: translateY(-105vh) translateX(30px) scale(0.4);
    opacity: 0;                          // 完全透明，准备下一循环
  }
}
</style>
