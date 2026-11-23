<script setup>
import { useCountUp } from '../../../composables/useCountUp'
import { MessageSquare, FileSearch, Target, AlertTriangle } from '@lucide/vue'

const props = defineProps({
  stat: { type: Object, default: () => ({}) },
  delay: { type: Number, default: 0 }
})
const icons = { MessageSquare, FileSearch, Target, AlertTriangle }
const { displayValue } = useCountUp({ target: props.stat.value, duration: 800, delay: props.delay || 0 })
</script>

<template>
  <div class="ws">
    <div class="ws__icon" :style="{background:stat.color+'14',color:stat.color}"><component :is="icons[stat.icon]" :size="20" /></div>
    <div class="ws__body">
      <div class="ws__value">{{ displayValue }}<span class="ws__suffix">{{ stat.suffix }}</span></div>
      <div class="ws__label">{{ stat.label }}</div>
      <div class="ws__trend" :class="stat.trend>0?'up':'down'">{{ stat.trend>0?'↑':'↓'}}{{ Math.abs(stat.trend) }}</div>
    </div>
  </div>
</template>

<style scoped>
.ws{display:flex;align-items:flex-start;gap:14px;padding:18px 20px;height:120px;background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;transition:all 250ms ease;}
.ws:hover{transform:translateY(-4px);box-shadow:0 12px 32px rgba(15,23,42,.08);}
.ws__icon{width:44px;height:44px;border-radius:14px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.ws__value{font-size:32px;font-weight:700;color:#1d2129;line-height:1;margin-bottom:4px;}
.ws__suffix{font-size:14px;font-weight:500;color:#94A3B8;}
.ws__label{font-size:13px;color:#64748B;margin-bottom:4px;}
.ws__trend{font-size:12px;font-weight:600;display:inline-flex;align-items:center;gap:2px;}
.ws__trend.up{color:#24C26A;}.ws__trend.down{color:#FF5C6C;}
</style>
