<!--
  CardSwap.vue — 卡片循环交换动画组件
  =====================================================
  职责：
    1. 渲染 N 张 SwapCard 堆叠卡片，通过 GSAP timeline 驱动循环交换动画
    2. 每轮动画：最前面卡片下坠消失 → 其余卡片依次前移 → 消失卡片回到末尾
    3. 通过 setInterval 定时触发 swap()，实现无限循环轮播

  来源：
    本组件是原始 React CardSwap 组件的 Vue 3 端口，完整保留了原始逻辑：
    - makeSlot(i, distX, distY, total)：计算第 i 张卡片的三维槽位
    - placeNow(el, slot, skew)：GSAP set 瞬间放置卡片到槽位
    - swap()：执行一轮「坠落 → 前移 → 归位」动画序列

  镜像处理：
    原始 React 版本卡片向右展开（x 正值）。
    本项目将 makeSlot 中 x 改为负值（-i * distX），实现左方展开，
    适配 LoginView 中 CardSwap 位于页面左侧的布局。

  Props（全部可配，默认值匹配原始 React）：
    - cardWidth / cardHeight：单张卡片尺寸
    - cardDistance：卡片之间水平间距（px）
    - verticalDistance：卡片之间垂直间距（px）
    - delay：每轮动画间隔（ms）
    - skewAmount：卡片倾斜角度（deg）
    - easing：'elastic'（弹性缓动）或 'smooth'（平滑缓动）
    - pauseOnHover：鼠标悬停时是否暂停动画

  与 SwapCard 的关系：
    CardSwap 通过动态 ref 函数 :ref="(el) => setCardRef(i, el)" 收集所有子组件实例。
    SwapCard 通过 defineExpose({ el }) 暴露根 DOM，CardSwap 通过 inst.el 获取真实节点。
-->
<template>
  <!--
    containerRef：用于 hover 暂停/恢复事件绑定
    containerStyle：动态设置宽高，匹配 cardWidth/cardHeight props
  -->
  <div ref="containerRef" class="card-swap-container" :style="containerStyle">
    <!--
      v-for 渲染 4 张 SwapCard，通过动态 ref 函数收集组件实例到 cardRefs 数组
      :key="i" 使用索引 —— 卡片顺序由 order 数组控制，卡片本身不会新增/删除
      :width / :height 传入当前 props 的卡片尺寸
    -->
    <SwapCard
      v-for="(card, i) in cards"
      :key="i"
      :ref="(el) => setCardRef(i, el)"
      :width="cardWidth"
      :height="cardHeight"
    >
      <!-- 每张卡片的内容：SVG 插图 + 标题 + 描述 + 底部渐变色条 -->
      <div class="card-content">
        <!-- SVG 插图区域（内联 SVG，v-html 渲染） -->
        <div class="card-illustration" v-html="card.illustration" />
        <!-- 卡片标题 -->
        <h3 class="card-title">{{ card.title }}</h3>
        <!-- 卡片描述文字 -->
        <p class="card-desc">{{ card.description }}</p>
        <!-- 底部渐变色条（每种卡片独特的渐变色） -->
        <div class="card-accent" :style="{ background: card.accentGradient }" />
      </div>
    </SwapCard>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import gsap from 'gsap'
import SwapCard from './SwapCard.vue'

// =====================================================
// 卡片数据 — 4 张硬编码的 SVG 图文卡片
// 每张卡片包含：标题、描述文案、内联 SVG 插画、底部渐变色条
// =====================================================

/** 插图 1：知识图谱 — 节点-连线拓扑结构 */
const illGraph = `<svg viewBox="0 0 200 160" fill="none"><circle cx="100" cy="40" r="14" fill="rgba(91,155,213,0.15)" stroke="#5B9BD5" stroke-width="1.5"/><circle cx="55" cy="100" r="10" fill="rgba(103,232,249,0.12)" stroke="#67E8F9" stroke-width="1.2"/><circle cx="145" cy="100" r="10" fill="rgba(167,139,250,0.12)" stroke="#A78BFA" stroke-width="1.2"/><circle cx="100" cy="130" r="8" fill="rgba(91,155,213,0.1)" stroke="#5B9BD5" stroke-width="1"/><line x1="90" y1="52" x2="60" y2="92" stroke="rgba(91,155,213,0.25)" stroke-width="1" stroke-dasharray="4 3"/><line x1="110" y1="52" x2="140" y2="92" stroke="rgba(167,139,250,0.25)" stroke-width="1" stroke-dasharray="4 3"/><line x1="70" y1="105" x2="95" y2="124" stroke="rgba(103,232,249,0.2)" stroke-width="1" stroke-dasharray="3 3"/><line x1="130" y1="105" x2="105" y2="124" stroke="rgba(103,232,249,0.2)" stroke-width="1" stroke-dasharray="3 3"/><circle cx="100" cy="40" r="4" fill="#5B9BD5" opacity="0.5"/><circle cx="55" cy="100" r="3" fill="#67E8F9" opacity="0.5"/><circle cx="145" cy="100" r="3" fill="#A78BFA" opacity="0.5"/></svg>`

/** 插图 2：学习路径 — 曲线路径 + 里程碑节点 */
const illPath = `<svg viewBox="0 0 200 160" fill="none"><path d="M20 130 C60 110, 80 80, 110 65 C140 50, 160 30, 180 20" stroke="rgba(91,155,213,0.3)" stroke-width="2" fill="none" stroke-dasharray="6 4"/><circle cx="40" cy="120" r="8" fill="rgba(167,139,250,0.15)" stroke="#A78BFA" stroke-width="1.5"/><rect x="36" y="116" width="8" height="8" rx="2" fill="#A78BFA" opacity="0.5"/><circle cx="85" cy="78" r="10" fill="rgba(91,155,213,0.15)" stroke="#5B9BD5" stroke-width="1.5"/><polygon points="85,73 89,81 81,81" fill="#5B9BD5" opacity="0.5"/><circle cx="130" cy="45" r="10" fill="rgba(103,232,249,0.15)" stroke="#67E8F9" stroke-width="1.5"/><circle cx="130" cy="45" r="4" fill="#67E8F9" opacity="0.6"/><circle cx="175" cy="20" r="14" fill="rgba(91,155,213,0.12)" stroke="#5B9BD5" stroke-width="1.5"/><polygon points="175,15 179,23 171,23" fill="#5B9BD5" opacity="0.5"/></svg>`

/** 插图 3：学情分析 — 柱状图 + 趋势线 */
const illChart = `<svg viewBox="0 0 200 160" fill="none"><rect x="20" y="20" width="160" height="120" rx="10" fill="rgba(241,245,249,0.5)" stroke="rgba(203,213,225,0.4)" stroke-width="1"/><line x1="40" y1="120" x2="170" y2="120" stroke="rgba(203,213,225,0.6)" stroke-width="1"/><line x1="40" y1="120" x2="40" y2="30" stroke="rgba(203,213,225,0.6)" stroke-width="1"/><rect x="55" y="80" width="16" height="40" rx="3" fill="rgba(91,155,213,0.35)" stroke="#5B9BD5" stroke-width="1"/><rect x="78" y="55" width="16" height="65" rx="3" fill="rgba(167,139,250,0.35)" stroke="#A78BFA" stroke-width="1"/><rect x="101" y="70" width="16" height="50" rx="3" fill="rgba(103,232,249,0.35)" stroke="#67E8F9" stroke-width="1"/><rect x="124" y="40" width="16" height="80" rx="3" fill="rgba(91,155,213,0.45)" stroke="#5B9BD5" stroke-width="1"/><rect x="147" y="60" width="16" height="60" rx="3" fill="rgba(167,139,250,0.4)" stroke="#A78BFA" stroke-width="1"/><line x1="50" y1="100" x2="160" y2="45" stroke="rgba(103,232,249,0.35)" stroke-width="1.5" stroke-dasharray="5 5"/></svg>`

/** 插图 4：AI 引擎 — 神经网络状同心圆 + 突触连线 */
const illAI = `<svg viewBox="0 0 200 160" fill="none"><circle cx="100" cy="80" r="50" fill="rgba(91,155,213,0.06)" stroke="rgba(91,155,213,0.2)" stroke-width="1"/><circle cx="100" cy="65" r="18" fill="rgba(167,139,250,0.12)" stroke="#A78BFA" stroke-width="1.2"/><circle cx="80" cy="95" r="12" fill="rgba(91,155,213,0.1)" stroke="#5B9BD5" stroke-width="1"/><circle cx="120" cy="95" r="12" fill="rgba(103,232,249,0.1)" stroke="#67E8F9" stroke-width="1"/><line x1="88" y1="72" x2="82" y2="86" stroke="rgba(167,139,250,0.3)" stroke-width="1.2"/><line x1="112" y1="72" x2="118" y2="86" stroke="rgba(103,232,249,0.3)" stroke-width="1.2"/><line x1="88" y1="100" x2="108" y2="100" stroke="rgba(91,155,213,0.2)" stroke-width="1" stroke-dasharray="3 3"/><circle cx="100" cy="65" r="5" fill="#A78BFA" opacity="0.5"/><circle cx="80" cy="95" r="3" fill="#5B9BD5" opacity="0.5"/><circle cx="120" cy="95" r="3" fill="#67E8F9" opacity="0.5"/><circle cx="65" cy="45" r="2.5" fill="rgba(91,155,213,0.4)"/><circle cx="135" cy="45" r="2.5" fill="rgba(167,139,250,0.4)"/><circle cx="100" cy="135" r="2.5" fill="rgba(103,232,249,0.4)"/></svg>`

/** 卡片数组 — 渲染顺序由 order ref 控制，初始顺序 = 数组索引顺序 */
const cards = [
  { title: 'AI 知识图谱', description: '学科知识结构化表示，动态关联推理，精准定位知识薄弱点', illustration: illGraph, accentGradient: 'linear-gradient(90deg, #5B9BD5, #67E8F9)' },
  { title: '个性化学习路径', description: '基于能力模型的动态路径规划，千人千面的自适应学习体验', illustration: illPath, accentGradient: 'linear-gradient(90deg, #A78BFA, #F472B6)' },
  { title: '智能学情分析', description: '多维学情数据采集与建模，可视化诊断报告驱动精准教学决策', illustration: illChart, accentGradient: 'linear-gradient(90deg, #67E8F9, #5B9BD5)' },
  { title: '学科大模型引擎', description: '垂类学科大语言模型深度定制，毫秒级推理响应，覆盖 50+ 学科', illustration: illAI, accentGradient: 'linear-gradient(90deg, #5B9BD5, #A78BFA)' },
]

// =====================================================
// Props — 全部可配，默认值匹配原始 React CardSwap
// =====================================================
const props = defineProps({
  /** 单张卡片宽度（px） */
  cardWidth: { type: Number, default: 500 },
  /** 单张卡片高度（px） */
  cardHeight: { type: Number, default: 400 },
  /** 卡片之间水平间距（px）—— 值越大堆叠越散开 */
  cardDistance: { type: Number, default: 60 },
  /** 卡片之间垂直间距（px）—— 值越大堆叠越高低错落 */
  verticalDistance: { type: Number, default: 70 },
  /** 每轮动画间隔（ms） */
  delay: { type: Number, default: 5000 },
  /** 鼠标悬停暂停动画 */
  pauseOnHover: { type: Boolean, default: false },
  /** 卡片 skewY 倾斜角度（deg） */
  skewAmount: { type: Number, default: 6 },
  /** 缓动模式：'elastic' = 弹性回弹，其他 = 平滑缓动 */
  easing: { type: String, default: 'elastic' },
})

const emit = defineEmits(['cardClick'])

/**
 * easingConfig — 根据 easing prop 返回动画时长与重叠参数
 *
 * elastic 模式（默认）：
 *   - ease: elastic.out(0.6, 0.9) — GSAP 弹性缓出
 *   - durDrop/Move/Return: 2s — 较慢，配合弹性曲线
 *   - promoteOverlap: 0.9 — 前移动画与坠落动画高度重叠（90%）
 *   - returnDelay: 0.05 — 归位几乎在前移完成后立即开始
 *
 * smooth 模式：
 *   - ease: power1.inOut — 平滑缓入缓出
 *   - 各阶段 0.8s — 较快
 *   - promoteOverlap: 0.45 — 重叠较少
 */
const easingConfig = computed(() =>
  props.easing === 'elastic'
    ? { ease: 'elastic.out(0.6,0.9)', durDrop: 2, durMove: 2, durReturn: 2, promoteOverlap: 0.9, returnDelay: 0.05 }
    : { ease: 'power1.inOut', durDrop: 0.8, durMove: 0.8, durReturn: 0.8, promoteOverlap: 0.45, returnDelay: 0.2 }
)

// =====================================================
// Refs — 组件内部状态
// =====================================================

/** 容器根 DOM 引用 */
const containerRef = ref(null)
/** SwapCard 子组件实例数组（通过动态 ref 函数收集） */
const cardRefs = ref([])
/**
 * order — 控制卡片的前后堆叠顺序
 * order[0] = 最前面（即将被坠落的卡片）在 cards 中的索引
 * order[length-1] = 最后面（刚归位的卡片）在 cards 中的索引
 * 每次 swap() 完成后：order = [rest..., front]
 */
const order = ref(Array.from({ length: cards.length }, (_, i) => i))
/** 当前正在执行的 GSAP timeline 引用 */
const tlRef = ref(null)
/** setInterval 句柄 */
let intervalId = null

/** 容器尺寸绑定（供模板 :style 使用） */
const containerStyle = computed(() => ({
  width: `${props.cardWidth}px`,
  height: `${props.cardHeight}px`,
}))

/**
 * setCardRef — 动态 ref 回调
 * Vue 3 中 v-for 内的 :ref 使用函数模式收集子组件实例
 *
 * @param {number} i  — cards 数组索引
 * @param {object} el — SwapCard 组件实例（defineExpose 暴露了 { el }）
 */
function setCardRef(i, el) { if (el) cardRefs.value[i] = el }

// =====================================================
// makeSlot — 计算第 i 张卡片的 3D 槽位
// =====================================================
/**
 * 原始 React 版本：x = i * distX（向右展开）
 * Vue 镜像版本：x = -i * distX（向左展开，适配 LoginView 左侧定位）
 *
 * z = -i * distX * 1.5：z 轴越远越"深"，制造透视深度感
 * zIndex = total - i：前面的卡片 z-index 更高，正确遮挡关系
 *
 * @param {number} i     — 卡片在堆叠中的位置（0 = 最前）
 * @param {number} distX — 水平间距
 * @param {number} distY — 垂直间距
 * @param {number} total — 卡片总数
 * @returns {{ x: number, y: number, z: number, zIndex: number }}
 */
function makeSlot(i, distX, distY, total) {
  return { x: -i * distX, y: -i * distY, z: -i * distX * 1.5, zIndex: total - i }
}

// =====================================================
// placeNow — 瞬间放置卡片到指定槽位
// =====================================================
/**
 * 使用 gsap.set（零时长）将卡片瞬间移动到槽位
 * xPercent/yPercent: -50 将卡片中心对齐槽位坐标
 * skewY: 制造轻微倾斜，增加堆叠的层次感
 * force3D: true 强制 GPU 3D 渲染
 *
 * @param {HTMLElement} el   — 卡片 DOM 元素
 * @param {object}      slot — makeSlot 返回的槽位对象
 * @param {number}      skew — skewY 倾斜角度
 */
function placeNow(el, slot, skew) {
  gsap.set(el, {
    x: slot.x,
    y: slot.y,
    z: slot.z,
    xPercent: -50,          // 水平居中于槽位坐标
    yPercent: -50,          // 垂直居中于槽位坐标
    skewY: skew,
    transformOrigin: 'center center',
    zIndex: slot.zIndex,
    force3D: true,          // 强制 GPU 加速
  })
}

/**
 * getEl — 从 cardRefs 中安全提取 DOM 元素
 * inst.el  = defineExpose 暴露的 Ref<HTMLElement>
 * inst.$el = Vue 组件实例的根 DOM（兜底兼容）
 *
 * @param {number} index — cards 数组索引
 * @returns {HTMLElement|null}
 */
function getEl(index) {
  const inst = cardRefs.value[index]
  return inst?.el ?? inst?.$el ?? null
}

// =====================================================
// swap — 执行一轮卡片交换动画（核心逻辑）
// =====================================================
/**
 * 动画序列（3 阶段）：
 *
 *   阶段 1「坠落」：最前面卡片 y += 500（向屏幕下方掉落）
 *   阶段 2「前移」：剩余卡片依次移动到前一个槽位（向前方推进）
 *   阶段 3「归位」：坠落的卡片瞬间移到最后一槽位，动画过渡到此位置
 *
 * 阶段之间通过 GSAP label + -= 负偏移实现重叠：
 *   - 前移在坠落未完成时就已开始（promoteOverlap 控制重叠比例）
 *   - 归位在前移未完成时就已开始（returnDelay 控制延迟比例）
 *
 * 动画完成后更新 order 数组，触发 Vue 响应式但不触发重渲染
 * （因为 :key="i" 是索引，卡片本身不销毁重建）
 */
function swap() {
  const total = cards.length
  const ord = order.value
  if (ord.length < 2) return // 至少需要 2 张卡片

  const cfg = easingConfig.value
  const [front, ...rest] = ord       // 解构：最前面卡片 + 剩余卡片
  const elFront = getEl(front)
  if (!elFront) return               // 防御：DOM 尚未就绪

  // 清除上一轮动画，避免 timeline 堆积
  if (tlRef.value) { tlRef.value.kill(); tlRef.value = null }
  const tl = gsap.timeline()
  tlRef.value = tl

  // --- 阶段 1：坠落 ---
  // 最前面卡片 y 轴向下移动 500px（相对偏移 +=500）
  tl.to(elFront, { y: '+=500', duration: cfg.durDrop, ease: cfg.ease })

  // --- 阶段 2：前移 ---
  // 在坠落动画的 promoteOverlap 比例处开始前移（例如 90% = 坠落还剩 10% 时开始）
  tl.addLabel('promote', `-=${cfg.durDrop * cfg.promoteOverlap}`)
  rest.forEach((idx, i) => {
    const el = getEl(idx)
    if (!el) return
    // 第 i 张剩余卡片移动到第 i 个槽位（即向前推进一格）
    const slot = makeSlot(i, props.cardDistance, props.verticalDistance, total)
    tl.set(el, { zIndex: slot.zIndex }, 'promote')           // 先更新 z-index
    tl.to(el, {                                               // 再动画过渡到新槽位
      x: slot.x, y: slot.y, z: slot.z,
      duration: cfg.durMove,
      ease: cfg.ease,
    }, `promote+=${i * 0.15}`)                                // 每张卡片错开 0.15s，形成依次推进效果
  })

  // --- 阶段 3：归位 ---
  // 坠落的卡片移到最后一槽位
  const backSlot = makeSlot(total - 1, props.cardDistance, props.verticalDistance, total)
  tl.addLabel('return', `promote+=${cfg.durMove * cfg.returnDelay}`)
  // 先用 call 瞬间更新 z-index（GSAP 的 z-index 过渡无意义）
  tl.call(() => { gsap.set(elFront, { zIndex: backSlot.zIndex }) }, undefined, 'return')
  // 再动画飞到末尾槽位
  tl.to(elFront, {
    x: backSlot.x, y: backSlot.y, z: backSlot.z,
    duration: cfg.durReturn,
    ease: cfg.ease,
  }, 'return')

  // 动画完成 → 更新顺序：front 移到数组末尾
  tl.call(() => { order.value = [...rest, front] })
}

// =====================================================
// 生命周期
// =====================================================

onMounted(() => {
  // nextTick 确保所有 SwapCard 子组件已挂载，cardRefs 已填充
  nextTick(() => {
    const total = cards.length
    // 初始放置：将每张卡片瞬间放到其初始槽位
    cardRefs.value.forEach((inst, i) => {
      const el = inst?.el ?? inst?.$el
      if (el) placeNow(el, makeSlot(i, props.cardDistance, props.verticalDistance, total), props.skewAmount)
    })

    // 执行首轮动画，然后启动定时器进入循环
    swap()
    intervalId = setInterval(swap, props.delay)

    // 鼠标悬停暂停/恢复（可选功能，默认关闭）
    if (props.pauseOnHover && containerRef.value) {
      const node = containerRef.value
      const pause = () => { tlRef.value?.pause(); clearInterval(intervalId) }
      const resume = () => { tlRef.value?.play(); intervalId = setInterval(swap, props.delay) }
      node.addEventListener('mouseenter', pause)
      node.addEventListener('mouseleave', resume)
    }
  })
})

/** 组件卸载时清理定时器和 GSAP timeline，防止内存泄漏 */
onUnmounted(() => { clearInterval(intervalId); tlRef.value?.kill() })
</script>

<style lang="scss" scoped>
// =====================================================
// .card-swap-container — 卡片堆叠容器
// =====================================================
.card-swap-container {
  // perspective 创建 3D 透视空间，使 z 轴偏移产生远近感
  // 值越大透视越平缓（900px = 轻微透视）
  perspective: 900px;
  overflow: visible;   // 卡片可能超出容器边界（阴影、移动中）
  position: relative;  // 为内部绝对定位的 SwapCard 提供定位参考
  transform-origin: center center;
}

// =====================================================
// 卡片内部内容样式
// =====================================================

/** 卡片内容容器：纵向 Flex 排列 */
.card-content {
  position: relative;
  display: flex;
  flex-direction: column;
  height: 100%;
  z-index: 1;
}

/** SVG 插图区域：顶部渐变背景 + 居中放置 */
.card-illustration {
  width: 100%;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 12px 12px 0 0;                        // 只切顶部圆角
  background: linear-gradient(180deg, rgba(241,245,249,0.4) 0%, rgba(255,255,255,0) 100%);

  // 穿透 scoped 样式，控制 slot 内的 SVG 尺寸
  :deep(svg) { width: 100%; height: 100%; max-width: 220px; max-height: 180px; }
}

/** 卡片标题 */
.card-title {
  font-size: 1.2rem;
  font-weight: 700;
  color: #1E293B;
  letter-spacing: -0.02em;
  margin: 4px 24px 8px;
  line-height: 1.3;
}

/** 卡片描述 */
.card-desc {
  font-size: 0.8rem;
  color: #64748B;
  line-height: 1.6;
  margin: 0 24px;
  flex: 1;                 // 自动填充剩余空间，推底部色条到最下
}

/** 底部渐变色条 — 每张卡片的色彩标识 */
.card-accent {
  height: 2px;
  width: 44px;
  border-radius: 1px;
  margin: auto 24px 20px;  // auto 顶部 = 配合 flex:1 的 card-desc 推到底部
  opacity: 0.6;
}

// =====================================================
// 响应式：小屏缩小卡片
// =====================================================
@media (max-width: 768px) { .card-swap-container { transform: scale(0.65) !important; } }
@media (max-width: 480px) { .card-swap-container { transform: scale(0.5) !important; } }
</style>
