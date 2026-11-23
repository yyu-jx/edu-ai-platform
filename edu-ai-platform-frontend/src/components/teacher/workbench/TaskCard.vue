<script setup>
import { useRouter } from 'vue-router'
import { Pen, MessageSquare, FileText } from '@lucide/vue'

defineProps({
  task: { type: Object, default: () => ({}) }
})
const router = useRouter()
const iconMap = { t1: Pen, t2: MessageSquare, t3: Pen, t4: FileText }
</script>

<template>
  <button class="tc" @click="router.push(task.route)">
    <span class="tc__icon" :style="{ background: task.iconBg, color: task.iconColor }"><component :is="iconMap[task.id]||Pen" :size="16" /></span>
    <div class="tc__body"><div class="tc__title">{{ task.title }}</div><div class="tc__sub">{{ task.subtitle }}</div></div>
    <div class="tc__right">
      <div v-if="task.count" class="tc__count" :style="{color:task.countColor}">{{ task.count }} <span class="tc__count-label">{{ task.countLabel }}</span></div>
      <span v-if="task.tagLabel" class="tc__tag" :style="{background:task.tagColor+'1A',color:task.tagColor}">{{ task.tagLabel }}</span>
      <div v-if="task.deadlineLabel" class="tc__deadline">{{ task.deadlineLabel }}</div>
    </div>
  </button>
</template>

<style scoped>
.tc{width:100%;display:flex;align-items:center;gap:12px;padding:16px 12px;border-radius:8px;background:#F8FAFC;text-align:left;cursor:pointer;transition:all 200ms ease;}
.tc:hover{background:#F0F4FA;}
.tc__icon{width:38px;height:38px;border-radius:8px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.tc__body{flex:1;min-width:0;}
.tc__title{font-size:15px;font-weight:600;color:#1d2129;margin-bottom:2px;}
.tc__sub{font-size:13px;color:#6b7785;}
.tc__right{display:flex;flex-direction:column;align-items:flex-end;gap:2px;flex-shrink:0;}
.tc__count{font-size:20px;font-weight:700;line-height:1;}
.tc__count-label{font-size:11px;font-weight:500;}
.tc__tag{font-size:11px;font-weight:600;padding:3px 8px;border-radius:8px;}
.tc__deadline{font-size:11px;color:#6b7785;}
</style>
