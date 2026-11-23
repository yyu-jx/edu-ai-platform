<script setup>
import { ChevronRight } from '@lucide/vue'

defineProps({
  steps: { type: Array, default: () => [] }
})
</script>

<template>
  <div class="wft">
    <template v-for="(s,i) in steps" :key="s.id">
      <div class="wft__card" :style="{animationDelay:(i*100)+'ms'}">
        <span class="wft__num" :style="{background:s.color}">{{ s.step }}</span>
        <div class="wft__title">{{ s.title }}</div>
        <div class="wft__sub">{{ s.subtitle }}</div>
        <div class="wft__time">{{ s.time }}</div>
      </div>
      <ChevronRight v-if="i < steps.length-1" :size="18" class="wft__arrow" />
    </template>
  </div>
</template>

<style scoped>
.wft{display:flex;align-items:center;gap:8px;}
.wft__card{width:220px;height:110px;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;padding:16px;display:flex;flex-direction:column;gap:4px;transition:all 250ms ease;animation:fadeUp 400ms ease-out both;}
@keyframes fadeUp{from{opacity:0;transform:translateY(8px)}to{opacity:1;transform:translateY(0)}}
.wft__card:hover{transform:translateY(-4px);box-shadow:0 12px 32px rgba(15,23,42,.1);}
.wft__num{width:24px;height:24px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;}
.wft__title{font-size:14px;font-weight:600;color:#1d2129;}
.wft__sub{font-size:12px;color:#64748B;}
.wft__time{font-size:11px;color:#94A3B8;}
.wft__arrow{color:#CBD5E1;flex-shrink:0;}
</style>
