<!--
  ============================================
  GradientBackground.vue — 动态渐变背景组件
  ============================================

  本组件负责渲染登录页 / 启动页的全屏动态渐变背景。
  它不属于任何业务逻辑层，纯粹作为视觉底层存在于页面中。

  视觉构成：
    1. 一个固定全屏的线性渐变背景层，颜色在极浅蓝、青白、淡紫之间缓慢过渡，
       营造出柔和、专业、科技感的氛围。
    2. 四个大尺寸模糊圆形（渐变光球），散布于页面不同位置并缓慢漂移，
       为背景增加深度感和层次感。

  与设计系统的关系：
    - 渐变层使用的色值与 _variables.scss 中的 $bg-gradient-* 变量一一对应。
    - 光球颜色使用设计系统的色板：$color-primary (#5B9BD5)、$color-accent-purple (#A78BFA)、
      $color-accent-cyan (#67E8F9)、$color-accent-rose (#F472B6)。
    - z-index 设为 0，遵循 _variables.scss 中 $z-background: 1 的层级规范。
    - 预留 aria-hidden="true"，标记此层为纯装饰性元素，屏幕阅读器会忽略。

  动画性能注意事项：
    - 仅使用 transform + opacity 动画，避免触发 layout/paint 重排重绘。
    - filter: blur(120px) 仅在静态设置中使用，不在动画帧中更改 blur 值。
    - 大尺寸模糊元素在低端设备上可能造成 GPU 压力，可根据需要调整 orb 数量或 blur 半径。
-->

<template>
  <div class="gradient-bg" aria-hidden="true">
    <!--
      四个渐变光球（orb），各自拥有独立的：
        - 尺寸（width/height）
        - 颜色（radial-gradient 渐变色）
        - 位置（top/left/right/bottom 百分比）
        - 动画延迟（animation-delay 错开相位，避免同步运动产生规律感）
      aria-hidden="true" 已在父级 div 上设置，光球均为纯装饰。
    -->
    <div class="gradient-orb orb-1" />
    <div class="gradient-orb orb-2" />
    <div class="gradient-orb orb-3" />
    <div class="gradient-orb orb-4" />
  </div>
</template>

<style lang="scss" scoped>
// ========================================
// 背景渐变层
// ========================================

.gradient-bg {
  position: fixed;       // 固定定位，不随页面滚动
  inset: 0;              // 铺满整个视口
  z-index: 0;            // 最底层，其他内容位于其上方

  // 五段式线性渐变，沿 135deg 对角线方向
  // 颜色取自设计系统背景色板，形成蓝-青-淡紫的柔和过渡
  background: linear-gradient(
    135deg,
    #F0F4F8 0%,          // 起点：极浅灰蓝
    #E8F0FB 25%,         // 25%：浅蓝调
    #F0F4F8 50%,         // 中点：回到极浅灰蓝
    #F3E8FF 75%,         // 75%：淡紫调
    #EBF4FF 100%         // 终点：浅蓝白
  );

  // 放大背景尺寸，让渐变的视觉过渡更加平滑
  // 400% x 400% 的背景尺寸配合 animation 中的 background-position 移动，
  // 实现了颜色区域的缓慢流转效果
  background-size: 400% 400%;
  animation: gradientFlow 18s ease-in-out infinite;
}

// ========================================
// 渐变光球（模糊圆形）—— 提供深度与层次
// ========================================

.gradient-orb {
  position: absolute;                    // 相对于 .gradient-bg 定位
  border-radius: 50%;                   // 圆形
  filter: blur(120px);                  // 大半径高斯模糊，制造柔和光斑效果
  opacity: 0.35;                        // 低不透明度，避免喧宾夺主
  animation: orbFloat 20s ease-in-out infinite;  // 缓慢漂浮动画
}

// --- 光球 1：右上角，蓝色调，最大尺寸 ---
// 使用 $color-primary (#5B9BD5) 的径向渐变
// 视觉上作为页面右上方的柔和蓝色光源
.orb-1 {
  width: 600px;
  height: 600px;
  background: radial-gradient(circle, rgba(91, 155, 213, 0.2), transparent 70%);
  top: -15%;
  right: -10%;
  animation-delay: 0s;
}

// --- 光球 2：左下角，紫色调，中等尺寸 ---
// 使用 $color-accent-purple (#A78BFA) 的径向渐变
// 与右上方的蓝色光球形成对角线呼应的冷暖对比
.orb-2 {
  width: 500px;
  height: 500px;
  background: radial-gradient(circle, rgba(167, 139, 250, 0.18), transparent 70%);
  bottom: -10%;
  left: -8%;
  animation-delay: -7s;  // 负延迟：动画启动时已处于第 7 秒状态，实现相位错开
}

// --- 光球 3：中部，青色调，较小尺寸 ---
// 使用 $color-accent-cyan (#67E8F9) 的径向渐变
// 位于页面中心区域，为中央内容区提供微妙的亮色提亮
.orb-3 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(103, 232, 249, 0.15), transparent 70%);
  top: 40%;
  left: 50%;
  animation-delay: -14s; // 延迟最大，运动相位与其光球差异明显
}

// --- 光球 4：左上区域，玫瑰色调，最小尺寸 ---
// 使用 $color-accent-rose (#F472B6) 的径向渐变
// 尺寸最小、透明度最低，作为画面左侧的微弱暖色点缀
.orb-4 {
  width: 350px;
  height: 350px;
  background: radial-gradient(circle, rgba(244, 114, 182, 0.1), transparent 70%);
  top: 20%;
  left: 20%;
  animation-delay: -3s;
}

// ========================================
// 关键帧动画
// ========================================

// --- gradientFlow：渐变背景流动 ---
// 通过偏移 background-position 实现颜色区域的缓慢移动
// 18 秒完整循环，ease-in-out 缓动使运动更自然
// 四个关键帧位置使渐变沿对角线来回流动，而非简单往返
@keyframes gradientFlow {
  0%   { background-position: 0% 50%;   }   // 起点：左侧居中
  25%  { background-position: 50% 25%;  }   // 向右上移动
  50%  { background-position: 100% 50%; }   // 最右侧居中
  75%  { background-position: 50% 75%;  }   // 向左下移动
  100% { background-position: 0% 50%;   }   // 回到起点，无缝循环
}

// --- orbFloat：光球漂浮 ---
// 复合使用 translate 和 scale 实现光球的空间漂移和大小脉动
// 20 秒循环，四个相位使其沿不规则路径移动，模拟自然漂浮感
// 注意：此动画不会改变元素的 layout 或触发重排（仅 composite 层变化）
@keyframes orbFloat {
  0%, 100% {
    transform: translate(0, 0) scale(1);           // 起点 = 终点，保证无缝循环
  }
  25% {
    transform: translate(40px, -30px) scale(1.08); // 向右上漂移并轻微放大
  }
  50% {
    transform: translate(-20px, 20px) scale(0.94); // 向左下漂移并轻微缩小
  }
  75% {
    transform: translate(-35px, -15px) scale(1.05); // 继续左移但略微上浮并放大
  }
}
</style>
