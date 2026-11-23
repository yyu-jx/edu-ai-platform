<script setup>
import { ArrowRight, Lightbulb, AlertTriangle, Star } from '@lucide/vue'

defineProps({
  advice: { type: Object, default: () => ({}) }
})

const catCfg = {
  suggestion: { color: '#3b7fff', bg: '#e8f1ff', icon: Lightbulb },
  warning: { color: '#ff7d00', bg: '#fff2e6', icon: AlertTriangle },
  recommend: { color: '#00b46e', bg: '#e6f9ef', icon: Star },
}
</script>

<template>
  <div class="ai-card">
    <!-- Left icon block -->
    <div
      class="ai-card__icon"
      :style="{ background: catCfg[advice.category].bg, color: catCfg[advice.category].color }"
    >
      <component :is="catCfg[advice.category].icon" :size="18" />
    </div>
    <!-- Middle text -->
    <div class="ai-card__body">
      <h4 class="ai-card__title">{{ advice.title }}</h4>
      <p class="ai-card__text">{{ advice.analysis }}</p>
    </div>
    <!-- Right button -->
    <button class="ai-card__btn" @click="$router.push('/teacher/analytics')">
      {{ advice.action }} <ArrowRight :size="14" />
    </button>
  </div>
</template>

<style scoped>
.ai-card {
  display: flex; align-items: flex-start; gap: 12px;
  padding: 18px 16px;
  background: #F8FAFC;
  border-radius: 8px;
  transition: all 200ms ease;
}
.ai-card:hover {
  background: #F0F4FA;
}

/* Icon */
.ai-card__icon {
  width: 42px; height: 42px;
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}

/* Body */
.ai-card__body { flex: 1; min-width: 0; }
.ai-card__title {
  font-size: 15px; font-weight: 600; color: #1d2129;
  margin-bottom: 6px; line-height: 1.35;
}
.ai-card__text {
  font-size: 13px; color: #6b7785; line-height: 1.55;
}

/* Button */
.ai-card__btn {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 6px 14px;
  border-radius: 8px;
  border: 1px solid #c9ddff;
  background: transparent;
  color: #3b7fff;
  font-size: 13px; font-weight: 500;
  cursor: pointer; white-space: nowrap; flex-shrink: 0;
  transition: all 200ms ease;
}
.ai-card__btn:hover {
  background: #e8f1ff;
}
</style>
