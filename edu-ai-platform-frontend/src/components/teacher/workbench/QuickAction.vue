<script setup>
import { useRouter } from 'vue-router'
import { FilePlus, Brain, ClipboardList, BarChart3 } from '@lucide/vue'

const props = defineProps({
  action: { type: Object, default: () => ({}) }
})
const router = useRouter()
const icons = { FilePlus, Brain, ClipboardList, BarChart3 }
</script>

<template>
  <button class="qa" @click="router.push(action.route)">
    <span class="qa__icon" :style="{ background: action.gradient }"><component :is="icons[action.icon]" :size="15" /></span>
    <span class="qa__label">{{ action.label }}</span>
  </button>
</template>

<style scoped>
.qa {
  display:inline-flex;align-items:center;gap:var(--space-8);
  padding:10px 18px;border-radius:var(--radius-full);
  background:rgba(255,255,255,0.55);backdrop-filter:blur(16px);
  -webkit-backdrop-filter:blur(16px);border:1px solid rgba(255,255,255,0.7);
  font-size:var(--font-size-sm);font-weight:500;color:var(--color-text);
  cursor:pointer;transition:all var(--transition-base);
}
.qa:hover { background:rgba(255,255,255,0.8);transform:translateY(-2px);box-shadow:0 4px 16px rgba(79,123,255,0.12);border-color:rgba(79,123,255,0.25); }
.qa:active { transform:scale(0.97); }
.qa__icon { width:28px;height:28px;border-radius:50%;display:flex;align-items:center;justify-content:center;color:#fff;flex-shrink:0; }
.qa__label { white-space:nowrap; }
</style>
