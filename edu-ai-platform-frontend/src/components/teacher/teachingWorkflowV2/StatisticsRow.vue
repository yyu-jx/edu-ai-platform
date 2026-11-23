<script setup>
import { useCountUp } from '../../../composables/useCountUp'
import { MessageSquare, FileSearch, Target, AlertTriangle, Sparkles } from '@lucide/vue'

const props = defineProps({
  stat: { type: Object, default: () => ({}) },
  delay: { type: Number, default: 0 }
})
const icons = { MessageSquare, FileSearch, Target, AlertTriangle, Sparkles }
const { displayValue } = useCountUp({ target: props.stat.value, duration: 800, delay: props.delay || 0 })
</script>

<template>
  <div class="sc" :class="{'sc--ai':stat.isAI}">
    <template v-if="!stat.isAI">
      <div class="sc__icon" :style="{background:stat.color+'14',color:stat.color}"><component :is="icons[stat.icon]" :size="20" /></div>
      <div class="sc__body">
        <div class="sc__value">{{ displayValue }}<span class="sc__suffix">{{ stat.suffix }}</span></div>
        <div class="sc__label">{{ stat.label }}</div>
        <div v-if="stat.trendLabel" class="sc__trend" :style="{color:stat.color}">{{ stat.trendLabel }}</div>
      </div>
    </template>
    <template v-else>
      <div class="sc__icon" :style="{background:stat.color+'14',color:stat.color}"><Sparkles :size="20" /></div>
      <div class="sc__body">
        <div class="sc__label">{{ stat.label }}</div>
        <div class="sc__ai-text">{{ stat.aiTitle }}</div>
        <div class="sc__ai-sub">{{ stat.aiContent }}</div>
        <button class="sc__ai-btn">{{ stat.aiBtnLabel }}</button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.sc{display:flex;align-items:flex-start;gap:14px;padding:18px 20px;height:130px;background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 30px rgba(15,23,42,.05);transition:all 250ms ease;}
.sc:hover{transform:translateY(-4px);box-shadow:0 16px 40px rgba(15,23,42,.1);}
.sc__icon{width:44px;height:44px;border-radius:14px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.sc__value{font-size:30px;font-weight:700;color:#1d2129;line-height:1;margin-bottom:4px;}
.sc__suffix{font-size:14px;font-weight:500;color:#94A3B8;}
.sc__label{font-size:13px;color:#64748B;}
.sc__trend{font-size:12px;font-weight:600;margin-top:4px;}
.sc--ai{flex-direction:column;gap:8px;}
.sc__ai-text{font-size:13px;font-weight:600;color:#1d2129;line-height:1.4;}
.sc__ai-sub{font-size:12px;color:#64748B;}
.sc__ai-btn{margin-top:4px;padding:8px 14px;border-radius:10px;background:#4F7BFF;color:#fff;font-size:12px;font-weight:600;cursor:pointer;transition:all 200ms ease;width:fit-content;}
.sc__ai-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);}
</style>
