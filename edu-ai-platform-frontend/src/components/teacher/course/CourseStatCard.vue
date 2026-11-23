<script setup>
import { useCountUp } from '../../../composables/useCountUp'
import { BookOpen, Users, Target, CheckCircle2, Sparkles } from '@lucide/vue'

const props = defineProps({
  stat: { type: Object, default: () => ({}) },
  delay: { type: Number, default: 0 }
})
const iconMap = { BookOpen, Users, Target, CheckCircle2, Sparkles }
const { displayValue } = useCountUp({ target: props.stat.value, duration: 1000, delay: props.delay || 0 })
</script>

<template>
  <div class="sc">
    <div class="sc__icon" :style="{background:stat.color+'14',color:stat.color}"><component :is="iconMap[stat.icon]" :size="22" /></div>
    <div class="sc__body">
      <div class="sc__value">{{ displayValue }}<span class="sc__suffix">{{ stat.suffix }}</span></div>
      <div class="sc__label">{{ stat.label }}</div>
      <div class="sc__sub">{{ stat.subtitle }}</div>
    </div>
  </div>
</template>

<style scoped>
.sc{display:flex;align-items:flex-start;gap:16px;padding:20px 24px;height:118px;background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 32px rgba(15,23,42,.05);transition:all 250ms ease;cursor:default;}
.sc:hover{transform:translateY(-4px);box-shadow:0 16px 40px rgba(15,23,42,.1);}
.sc__icon{width:48px;height:48px;border-radius:14px;display:flex;align-items:center;justify-content:center;flex-shrink:0;margin-top:4px;}
.sc__value{font-size:40px;font-weight:700;color:#1d2129;line-height:1;margin-bottom:4px;letter-spacing:-0.02em;transition:color 300ms ease;}
.sc:hover .sc__value{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);-webkit-background-clip:text;-webkit-text-fill-color:transparent;}
.sc__suffix{font-size:16px;font-weight:500;color:#64748B;-webkit-text-fill-color:#64748B;}
.sc__label{font-size:14px;color:#64748B;margin-bottom:2px;}
.sc__sub{font-size:12px;color:#94A3B8;}
</style>
