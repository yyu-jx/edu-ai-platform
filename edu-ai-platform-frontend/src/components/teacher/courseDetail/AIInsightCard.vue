<script setup>
import { Sparkles } from '@lucide/vue'

defineProps({
  insight: { type: Object, default: () => ({}) }
})
</script>

<template>
  <div class="aic">
    <div class="aic__left">
      <span class="aic__icon"><Sparkles :size="22" /></span>
      <div class="aic__body">
        <h3 class="aic__title">🤖 {{ insight.title }}</h3>
        <p class="aic__text">{{ insight.summary }}</p>
        <span class="aic__gain">预计平均掌握率可提升 {{ insight.expectedGain }}%</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.aic{display:flex;align-items:center;justify-content:space-between;gap:24px;padding:24px 28px;height:140px;background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-radius:24px;transition:box-shadow 300ms ease;}
.aic:hover{box-shadow:0 8px 32px rgba(79,123,255,0.1);}
.aic__left{display:flex;align-items:flex-start;gap:16px;flex:1;}
.aic__icon{width:48px;height:48px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;margin-top:4px;}
.aic__title{font-size:18px;font-weight:700;color:#1d2129;margin-bottom:6px;}
.aic__text{font-size:14px;color:#475569;line-height:1.5;margin-bottom:8px;max-width:600px;}
.aic__gain{font-size:13px;font-weight:600;color:#24C26A;background:#EAFBF1;padding:3px 10px;border-radius:8px;}
@media(max-width:900px){.aic{flex-direction:column;height:auto;}}
</style>
