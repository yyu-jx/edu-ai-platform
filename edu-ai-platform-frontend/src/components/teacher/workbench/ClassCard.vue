<script setup>
import { useRouter } from 'vue-router'
import { BookOpen, CheckCircle2 } from '@lucide/vue'

defineProps({
  classItem: { type: Object, default: () => ({}) }
})
const router = useRouter()
</script>

<template>
  <button class="cc" @click="router.push(classItem.route)">
    <div class="cc__row1">
      <div class="cc__left">
        <span class="cc__icon" :style="{background:classItem.iconBg,color:classItem.iconColor}"><BookOpen :size="16" /></span>
        <span class="cc__name">{{ classItem.className }} · {{ classItem.courseName }} · {{ classItem.studentCount }}人</span>
      </div>
      <span class="cc__tag" :style="{background:classItem.weakTagColor+'1A',color:classItem.weakTagColor}"><CheckCircle2 v-if="classItem.riskLevel==='low'" :size="12" />{{ classItem.weakTag }}</span>
    </div>
    <div class="cc__row2"><span class="cc__label">掌握率</span><div class="cc__bar"><div class="cc__bar-fill" :class="`fill--${classItem.riskLevel}`" :style="{width:classItem.masteryRate+'%'}" /></div><span class="cc__pct">{{ classItem.masteryRate }}%</span></div>
    <div class="cc__row2"><span class="cc__label">提交率</span><div class="cc__bar"><div class="cc__bar-fill fill--low" :style="{width:classItem.submitRate+'%'}" /></div><span class="cc__pct">{{ classItem.submitRate }}%</span></div>
  </button>
</template>

<style scoped>
.cc{width:100%;display:flex;flex-direction:column;gap:8px;padding:18px 16px;border-radius:8px;background:#F8FAFC;text-align:left;cursor:pointer;transition:all 200ms ease;}
.cc:hover{background:#F0F4FA;}
.cc__row1{display:flex;align-items:center;justify-content:space-between;}
.cc__left{display:flex;align-items:center;gap:10px;min-width:0;}
.cc__icon{width:36px;height:36px;border-radius:8px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cc__name{font-size:15px;font-weight:600;color:#1d2129;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.cc__tag{font-size:12px;font-weight:500;padding:3px 10px;border-radius:8px;white-space:nowrap;flex-shrink:0;display:flex;align-items:center;gap:4px;}
.cc__row2{display:flex;align-items:center;gap:8px;}
.cc__label{font-size:11px;color:#86909c;width:40px;flex-shrink:0;}
.cc__bar{flex:1;height:6px;background:#e8ebf2;border-radius:3px;overflow:hidden;}
.cc__bar-fill{height:100%;border-radius:3px;transition:width 0.6s ease;}
.fill--low{background:var(--color-success)}.fill--medium{background:var(--color-warning)}.fill--high{background:var(--color-danger)}
.cc__pct{font-size:12px;font-weight:600;color:#1d2129;width:32px;text-align:right;}
</style>
