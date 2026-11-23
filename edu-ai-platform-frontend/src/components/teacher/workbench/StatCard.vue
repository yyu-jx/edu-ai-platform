<script setup>
import { useRouter } from 'vue-router'
import { useCountUp } from '../../../composables/useCountUp'
import { FileSearch, MessageSquare, AlertTriangle, Target, CheckCircle2 } from '@lucide/vue'

const props = defineProps({
  stat: { type: Object, default: () => ({}) },
  delay: { type: Number, default: 0 }
})
const router = useRouter()
const iconMap = { FileSearch, MessageSquare, AlertTriangle, Target, CheckCircle2 }
const { displayValue } = useCountUp({ target: props.stat.value, duration: 1200, delay: props.delay || 0 })
</script>

<template>
  <button class="stat-card" @click="router.push(stat.route)">
    <div class="stat-card__icon" :style="{ background: stat.color + '12', color: stat.color }">
      <component :is="iconMap[stat.icon]" :size="22" />
    </div>
    <div class="stat-card__body">
      <div class="stat-card__value">{{ displayValue }}<span class="stat-card__suffix">{{ stat.suffix }}</span></div>
      <div class="stat-card__label">{{ stat.label }}</div>
    </div>
  </button>
</template>

<style scoped>
.stat-card {
  display:flex;align-items:flex-start;gap:var(--space-16);padding:var(--space-20) var(--space-24);
  height:90px;background:var(--color-card);border-radius:var(--radius-lg);border:1px solid var(--color-border);
  text-align:left;cursor:pointer;transition:all var(--transition-base);
}
.stat-card:hover { transform:translateY(-4px) scale(1.02);box-shadow:var(--shadow-card-hover);border-color:rgba(79,123,255,0.25); }
.stat-card:active { transform:translateY(-2px) scale(0.99); }
.stat-card__icon{width:48px;height:48px;border-radius:var(--radius-md);display:flex;align-items:center;justify-content:center;flex-shrink:0;margin-top:var(--space-4);}
.stat-card__value{font-size:var(--font-size-2xl);font-weight:700;color:var(--color-text);line-height:1;margin-bottom:var(--space-4);letter-spacing:-0.02em;}
.stat-card__suffix { font-size:var(--font-size-base);font-weight:500;color:var(--color-text-secondary); }
.stat-card__label { font-size:var(--font-size-sm);color:var(--color-text-secondary);margin-bottom:var(--space-4); }
.stat-card__trend { font-size:var(--font-size-xs);display:inline-flex;align-items:center;gap:2px;padding:2px 8px;border-radius:var(--radius-full);font-weight:500; }
.stat-card__trend.up { color:var(--color-success);background:var(--color-success-light); }
.stat-card__trend.down { color:var(--color-danger);background:var(--color-danger-light); }
</style>
