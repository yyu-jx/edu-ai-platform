<script setup>
import { X, Sparkles, Target, TrendingUp } from '@lucide/vue'

defineProps({
  student: { type: Object, default: () => ({}) }
})
const emit = defineEmits(["close"])
</script>

<template>
  <div class="drawer-overlay" @click.self="emit('close')">
    <div class="drawer">
      <button class="drawer__x" @click="emit('close')"><X :size="20" /></button>
      <div class="drawer__hd">
        <span class="drawer__avatar" :style="{background:student.status==='risk'?'#FF5C6C':student.status==='warning'?'#F6A623':'#4F7BFF'}">{{ student.name.charAt(0) }}</span>
        <div><h3 class="drawer__name">{{ student.name }}</h3><span class="drawer__status" :class="`drawer__status--${student.status}`">{{ student.status==='risk'?'需关注':student.status==='warning'?'待观察':'正常' }}</span></div>
      </div>
      <div class="drawer__section">
        <h4 class="drawer__label"><Target :size="14" /> 最近成绩</h4>
        <div class="drawer__scores">
          <span v-for="(s,i) in student.recentScores" :key="i" class="drawer__score" :style="{background:s>=70?'#24C26A':s>=50?'#F6A623':'#FF5C6C'}">{{ s }}</span>
        </div>
      </div>
      <div class="drawer__section">
        <h4 class="drawer__label"><TrendingUp :size="14" /> 学习轨迹</h4>
        <div class="drawer__mini-chart">
          <div v-for="(s,i) in student.recentScores" :key="i" class="drawer__bar-col">
            <div class="drawer__bar" :style="{height:(s/100*60)+'px',background:s>=70?'#24C26A':s>=50?'#F6A623':'#FF5C6C'}" />
            <span class="drawer__bar-label">{{ i+1 }}</span>
          </div>
        </div>
      </div>
      <div class="drawer__section">
        <h4 class="drawer__label"><Sparkles :size="14" /> AI分析</h4>
        <p class="drawer__ai">{{ student.aiAdvice }}</p>
      </div>
      <button class="drawer__btn">生成学习报告</button>
    </div>
  </div>
</template>

<style scoped>
.drawer-overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(8px);z-index:400;display:flex;justify-content:flex-end;}
.drawer{width:520px;height:100%;background:rgba(255,255,255,.92);backdrop-filter:blur(24px);padding:32px;overflow-y:auto;animation:slideIn 300ms ease-out;}
@keyframes slideIn{from{transform:translateX(100%)}to{transform:translateX(0)}}
.drawer__x{position:absolute;top:20px;right:20px;width:36px;height:36px;border-radius:12px;display:flex;align-items:center;justify-content:center;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.drawer__x:hover{background:#EEF2F7;}
.drawer__hd{display:flex;align-items:center;gap:14px;margin-bottom:28px;}
.drawer__avatar{width:52px;height:52px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:20px;font-weight:700;}
.drawer__name{font-size:22px;font-weight:700;color:#1d2129;}
.drawer__status{font-size:12px;font-weight:600;padding:3px 10px;border-radius:20px;}
.drawer__status--normal{background:#EAFBF1;color:#24C26A;}
.drawer__status--warning{background:#FFF8ED;color:#F6A623;}
.drawer__status--risk{background:#FFF0F2;color:#FF5C6C;}
.drawer__section{margin-bottom:24px;}
.drawer__label{display:flex;align-items:center;gap:6px;font-size:14px;font-weight:600;color:#1d2129;margin-bottom:12px;}
.drawer__scores{display:flex;gap:10px;}
.drawer__score{width:42px;height:42px;border-radius:12px;color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;}
.drawer__mini-chart{display:flex;align-items:flex-end;gap:12px;height:80px;padding:0 8px;}
.drawer__bar-col{display:flex;flex-direction:column;align-items:center;gap:4px;flex:1;}
.drawer__bar{width:24px;border-radius:6px 6px 0 0;transition:height 0.6s ease;}
.drawer__bar-label{font-size:10px;color:#94A3B8;}
.drawer__ai{font-size:14px;color:#475569;line-height:1.6;background:#EEF2FF;padding:14px;border-radius:12px;}
.drawer__btn{width:100%;padding:14px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:14px;font-weight:600;cursor:pointer;transition:all 200ms ease;}
.drawer__btn:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);}
</style>
