<!--
  GlowBackground.vue — 双对角柔光晕背景组件

  状态：当前未使用（unused component），保留以供将来参考或复用。

  原始用途：
  - 作为登录页 / 全屏页面的底层沉浸式背景
  - 通过两个大型模糊光晕（左上蓝 + 右下紫）向中心渐变过渡，形成视觉聚拢效果
  - 替代零散粒子点方案，用大面积柔光创造更高级、更沉静的科技感氛围

  视觉构成：
  - 底层渐变背景：160deg 多色阶线性渐变（浅蓝灰 → 淡紫），铺满整个视口
  - glow-tl：左上角 700x700 蓝色柔光球体，径向渐变 + 140px 高斯模糊
  - glow-br：右下角 650x650 紫色柔光球体，径向渐变 + 140px 高斯模糊，动画相位偏移 -6s
  - glow-bridge：中心连接光桥，椭圆径向渐变模糊，衔接两个主光晕
  - 所有光晕共享 glowBreathe 呼吸动画（12s 周期），通过 animation-delay 错峰

  技术要点：
  - position: fixed 覆盖整个视口，z-index: 0 作为最底层
  - filter: blur(140px) 实现大面积柔光扩散
  - pointer-events: none 确保不阻挡下层交互
  - aria-hidden="true" 标记为纯装饰，对辅助技术隐藏
-->
<template>
  <!-- 容器：aria-hidden 标记为纯装饰元素 -->
  <div class="glow-bg" aria-hidden="true">
    <!-- 左上角蓝色柔光球体 -->
    <div class="glow-orb glow-tl" />
    <!-- 右下角紫色柔光球体 -->
    <div class="glow-orb glow-br" />
    <!-- 中心连接光桥：衔接两个主光晕，避免中间过暗 -->
    <div class="glow-bridge" />
  </div>
</template>

<style lang="scss" scoped>
// ============================================================
// 背景容器：fixed 定位，覆盖整个视口
// ============================================================
.glow-bg {
  position: fixed;           // 固定定位，不随滚动偏移
  inset: 0;                  // 铺满视口四边
  z-index: 0;                // 最底层
  // 多色阶线性渐变：从淡蓝灰过渡到淡紫，模拟环境光
  background: linear-gradient(
    160deg,                  // 160 度斜向渐变
    #F5F7FA 0%,              // 起始：极浅蓝灰
    #EEF2F8 30%,             // 30%：稍深蓝灰
    #F0F4FA 50%,             // 中点：回归淡蓝
    #F4F0FA 70%,             // 70%：转淡紫
    #F7F5FB 100%             // 结束：极浅紫
  );
  overflow: hidden;          // 隐藏溢出（光晕球体可能超出边界）
}

// ============================================================
// 柔光球体：大面积模糊圆，模拟环境光晕
// ============================================================
.glow-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(140px);              // 核心：140px 高斯模糊实现柔光扩散
  pointer-events: none;             // 不拦截鼠标事件
  animation: glowBreathe 12s ease-in-out infinite; // 呼吸动画
}

// 左上角光晕：科技蓝色调
.glow-tl {
  width: 700px;
  height: 700px;
  top: -35%;                        // 向左上偏移，部分超出视口
  left: -18%;
  // 径向渐变：中心偏左上（45% 位置），模拟光源方向
  background: radial-gradient(
    circle at 45% 45%,
    rgba(91, 155, 213, 0.22) 0%,    // 中心：品牌蓝
    rgba(126, 184, 232, 0.12) 35%,  // 过渡：浅蓝
    rgba(103, 232, 249, 0.06) 60%,  // 过渡：青色
    transparent 100%                 // 边缘：完全透明
  );
}

// 右下角光晕：柔和紫色调
.glow-br {
  width: 650px;
  height: 650px;
  bottom: -30%;                     // 向右下偏移
  right: -15%;
  // 径向渐变：中心偏右下（55% 位置）
  background: radial-gradient(
    circle at 55% 55%,
    rgba(167, 139, 250, 0.2) 0%,    // 中心：淡紫
    rgba(167, 139, 250, 0.1) 35%,   // 过渡：更淡紫
    rgba(244, 114, 182, 0.05) 60%,  // 过渡：极淡粉
    transparent 100%
  );
  animation-delay: -6s;             // 相位偏移半周期，与左上光晕错峰呼吸
}

// 中心连接光桥：椭圆径向渐变模糊条，衔接两个主光晕
.glow-bridge {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) rotate(-20deg); // 居中 + 微旋转
  width: 800px;
  height: 200px;
  // 椭圆径向渐变：中心极淡蓝灰，边缘完全透明
  background: radial-gradient(
    ellipse at center,
    rgba(200, 210, 240, 0.08) 0%,
    transparent 70%
  );
  filter: blur(60px);               // 中等模糊
  pointer-events: none;
}

// ============================================================
// 呼吸动画：缩放 + 透明度联动，模拟光晕的柔和脉动
// ============================================================
@keyframes glowBreathe {
  0%, 100% {
    opacity: 0.75;
    transform: scale(1);            // 基础状态
  }
  33% {
    opacity: 1;                     // 最亮：完全显现
    transform: scale(1.06);         // 略微放大
  }
  66% {
    opacity: 0.7;                   // 最暗：略微收敛
    transform: scale(0.96);         // 略微缩小
  }
}
</style>
