<script setup>
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { Sparkles, Clock } from '@lucide/vue'

defineProps({
  tasks: { type: Array, default: () => [] }
})
const totalTime = (tasks) => tasks.reduce((s, t) => s + t.estimatedTime, 0)
</script>

<template>
  <div class="atp">
    <div class="atp__hd"><span class="atp__icon"><Sparkles :size="18" /></span><h3 class="atp__title">🤖 AI今日建议</h3></div>
    <div class="atp__list">
      <div v-for="(t,i) in tasks" :key="t.id" class="atp__item"><span class="atp__num">{{ i+1 }}</span><span class="atp__text">{{ t.text }}</span><span class="atp__time"><Clock :size="11" />{{ t.estimatedTime }}分钟</span></div>
    </div>
    <AiGeneratedNotice/>
    <div class="atp__foot">
      <span class="atp__total">预计总耗时：<strong>{{ totalTime(tasks) }}分钟</strong></span>
      <button class="atp__btn">一键处理</button>
    </div>
  </div>
</template>

<style scoped>
.atp{background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;padding:20px;display:flex;flex-direction:column;gap:14px;width:320px;flex-shrink:0;}
.atp__hd{display:flex;align-items:center;gap:8px;}
.atp__icon{width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.atp__title{font-size:16px;font-weight:700;color:#1d2129;}
.atp__list{display:flex;flex-direction:column;gap:8px;}
.atp__item{display:flex;align-items:center;gap:8px;font-size:13px;color:#475569;}
.atp__num{width:20px;height:20px;border-radius:50%;background:#EEF2FF;color:#4F7BFF;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;flex-shrink:0;}
.atp__text{flex:1;}
.atp__time{font-size:11px;color:#94A3B8;display:flex;align-items:center;gap:3px;flex-shrink:0;}
.atp__foot{display:flex;align-items:center;justify-content:space-between;padding-top:12px;border-top:1px solid #EEF2F7;}
.atp__total{font-size:13px;color:#64748B;}
.atp__btn{padding:8px 18px;border-radius:12px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:13px;font-weight:600;cursor:pointer;transition:all 200ms ease;}
.atp__btn:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);}
</style>
