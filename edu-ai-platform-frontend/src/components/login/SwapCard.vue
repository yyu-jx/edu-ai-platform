<!--
  SwapCard.vue — CardSwap 堆叠卡片单卡
  =====================================================
  职责：
    1. 渲染单张玻璃拟态卡片（外观层：毛玻璃背景 + 顶部高光线 + 右下角辉光）
    2. 通过 <slot> 接收父组件 CardSwap.vue 注入的卡片内容（SVG 插图 + 标题 + 描述）
    3. 通过 defineExpose({ el }) 将根 DOM 引用暴露给父组件，
       使 CardSwap 的 GSAP 动画可直接操作此卡片的 transform

  为什么需要 expose？
    Vue 3 中父组件无法直接通过 ref 访问子组件的 DOM 元素。
    defineExpose 暴露 cardEl 后，父组件通过 inst.el 即可拿到真实 DOM 节点，
    省去了在每个卡片上用 id 或 data-attr 查找的麻烦。

  外观设计：
    - 毛玻璃：rgba(255,255,255,0.38) + blur(18px) saturate(1.6) 柔和通透
    - 高光线：卡片顶部 1px 渐变白线，模拟玻璃边缘反光
    - 角辉光：右下角径向渐变，增加层次感
    - GPU 优化：will-change, backface-visibility, transform-style: preserve-3d
-->
<template>
  <!--
    ref="cardEl" — 通过 defineExpose 暴露给 CardSwap 父组件
    :style="cardStyle" — 动态绑定宽高（由父组件 props 传入）
  -->
  <div ref="cardEl" class="swap-card" :style="cardStyle">
    <!-- 顶部高光线：模拟玻璃上沿的反光，仅 decoration，pointer-events: none -->
    <div class="card-shine" />

    <!-- 卡片内容插槽：父组件 CardSwap 在此注入 SVG 插图、标题、描述等 -->
    <div class="card-inner">
      <slot />
    </div>

    <!-- 右下角装饰辉光：径向渐变从右下扩散，pointer-events: none -->
    <div class="card-corner" />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// =====================================================
// Props — 由父组件 CardSwap 传入，控制卡片尺寸
// =====================================================
const props = defineProps({
  /** 卡片宽度（数字=px，字符串=直接用作 CSS 值） */
  width: { type: [Number, String], default: 260 },
  /** 卡片高度 */
  height: { type: [Number, String], default: 340 },
  /** 预留：自定义 CSS class */
  customClass: { type: String, default: '' },
})

// =====================================================
// cardEl — 根 DOM 引用
// 通过 defineExpose 暴露给父组件（GSAP 需要直接操作 DOM）
// =====================================================
const cardEl = ref(null)

/**
 * cardStyle — 动态计算的尺寸样式
 * 数字类型自动添加 'px' 后缀，字符串原样使用（支持 '%', 'vw' 等）
 */
const cardStyle = computed(() => ({
  width: typeof props.width === 'number' ? `${props.width}px` : props.width,
  height: typeof props.height === 'number' ? `${props.height}px` : props.height,
}))

// 暴露根元素的 Ref 对象给父组件
// 父组件通过 inst.el 访问（inst 是模板 ref 拿到组件实例后的值）
defineExpose({ el: cardEl })
</script>

<style lang="scss" scoped>
// =====================================================
// .swap-card — 卡片根元素
// =====================================================
.swap-card {
  // 定位：绝对定位 + top/left 50%，由父组件 GSAP 通过 x/y translate 偏移到堆叠位置
  position: absolute;
  top: 50%;
  left: 50%;

  // 外观：毛玻璃拟态
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.38);         // 半透白底
  backdrop-filter: blur(18px) saturate(1.6);       // 背景模糊 + 色彩增强
  -webkit-backdrop-filter: blur(18px) saturate(1.6); // Safari 兼容
  border: 1px solid rgba(255, 255, 255, 0.5);      // 半透白边框

  // 阴影：双层外阴影 + 内高光，营造玻璃悬浮感
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.06),                // 远距离柔阴影
    0 2px 8px rgba(0, 0, 0, 0.03),                 // 近距离锐阴影
    inset 0 1px 0 rgba(255, 255, 255, 0.55);        // 顶部内高光

  // GPU 加速优化
  transform-style: preserve-3d;       // 保持 3D 变换上下文（GSAP z 轴动画需要）
  will-change: transform;             // 提示浏览器此元素 transform 会频繁变化
  backface-visibility: hidden;        // 隐藏背面，减少 3D 渲染开销
  -webkit-backface-visibility: hidden;

  overflow: hidden;   // 裁剪溢出内容（圆角需要）
  cursor: pointer;    // 暗示可点击
  user-select: none;  // 禁止选中文字
}

// =====================================================
// .card-shine — 顶部高光线（玻璃边缘反光模拟）
// =====================================================
.card-shine {
  position: absolute;
  top: 0;
  left: 20px;
  right: 20px;
  height: 1px;
  // 中间亮 → 两端透明 的渐变白线
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.5) 20%,
    rgba(255, 255, 255, 0.8) 50%,
    rgba(255, 255, 255, 0.5) 80%,
    transparent 100%
  );
  z-index: 2;            // 在卡片内容之上
  pointer-events: none;  // 不阻挡鼠标事件
}

// =====================================================
// .card-corner — 右下角装饰辉光
// =====================================================
.card-corner {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 60px;
  height: 60px;
  // 径向渐变从右下角向外扩散，蓝紫微光
  background: radial-gradient(
    circle at 100% 100%,
    rgba(91, 155, 213, 0.08) 0%,
    rgba(167, 139, 250, 0.04) 40%,
    transparent 70%
  );
  border-radius: 0 0 18px 0; // 贴合卡片右下圆角
  pointer-events: none;
  z-index: 0;
}

// =====================================================
// .card-inner — 内容容器
// =====================================================
.card-inner {
  position: relative;
  z-index: 1;              // 在 shine 之下、corner 之上
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;  // 纵向排列：插图 → 标题 → 描述 → 色条
  padding: 28px 24px;
}
</style>
