/* ============================================================
   useCountUp — 数字递增动画 Composable
   使用 requestAnimationFrame + easeOutExpo
   ============================================================ */

import { ref, onMounted, onUnmounted } from 'vue'

export function useCountUp(options) {
  const { target, duration = 1200, delay = 0, enabled = true } = options
  const displayValue = ref(0)
  const isAnimating = ref(false)

  let animationId = null
  let startTime = 0
  let startValue = 0

  function easeOutExpo(t) {
    return t === 1 ? 1 : 1 - Math.pow(2, -10 * t)
  }

  function animate(timestamp) {
    if (!startTime) startTime = timestamp
    const elapsed = timestamp - startTime
    const progress = Math.min(elapsed / duration, 1)
    const easedProgress = easeOutExpo(progress)

    displayValue.value = Math.round(
      startValue + (target - startValue) * easedProgress
    )

    if (progress < 1) {
      animationId = requestAnimationFrame(animate)
    } else {
      displayValue.value = target
      isAnimating.value = false
    }
  }

  function start(fromValue = 0) {
    if (!enabled) {
      displayValue.value = target
      return
    }
    startValue = fromValue
    isAnimating.value = true
    const delayedStart = () => {
      startTime = 0
      animationId = requestAnimationFrame(animate)
    }
    if (delay > 0) {
      setTimeout(delayedStart, delay)
    } else {
      delayedStart()
    }
  }

  function stop() {
    if (animationId !== null) {
      cancelAnimationFrame(animationId)
      animationId = null
    }
    isAnimating.value = false
  }

  onMounted(() => {
    start()
  })

  onUnmounted(() => {
    stop()
  })

  return {
    displayValue,
    isAnimating,
    start,
    stop,
  }
}
