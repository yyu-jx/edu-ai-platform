<script setup>
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { User, Sparkles, Send } from '@lucide/vue'

defineProps({
  question: { type: Object, default: undefined },
  summary: { type: Object, default: () => ({}) },
  resources: { type: Array, default: () => [] }
})
</script>

<template>
  <div class="cp" v-if="question">
    <div class="cp__hd">
      <h3 class="cp__title">{{ question.title }}</h3>
      <div class="cp__meta">
        <span class="cp__avatar">{{ question.studentName.charAt(0) }}</span>
        <span class="cp__name">{{ question.studentName }}</span>
        <span class="cp__class">{{ question.className }}</span>
        <span class="cp__time">{{ question.time }}</span>
      </div>
      <div class="cp__tags"><span v-for="t in question.tags" :key="t" class="cp__tag">{{ t }}</span></div>
    </div>
    <div class="cp__bubble">
      <div class="cp__bubble-avatar"><User :size="18" /></div>
      <div class="cp__bubble-text">{{ question.fullContent }}</div>
    </div>
    <div class="cp__ai">
      <div class="cp__ai-hd"><Sparkles :size="16" /><span>AI 智能摘要</span></div>
      <div class="cp__ai-row"><strong>学生真正困惑：</strong>{{ summary.confusion }}</div>
      <div class="cp__ai-row"><strong>推荐知识点：</strong>{{ summary.recommendKnowledge }} · <strong>预计讲解：</strong>{{ summary.estimatedTime }}分钟</div>
      <div class="cp__ai-row"><strong>推荐资源：</strong>{{ summary.recommendResource }}</div>
      <AiGeneratedNotice/>
    </div>
    <div class="cp__actions">
      <button class="cp__btn cp__btn--outline"><Sparkles :size="14" />AI生成回复</button>
      <button class="cp__btn cp__btn--outline"><Sparkles :size="14" />AI生成讲解</button>
      <button class="cp__btn cp__btn--primary"><Send :size="14" />立即回复</button>
    </div>
  </div>
  <div v-else class="cp__empty">💬<p>选择左侧问题开始处理</p></div>
</template>

<style scoped>
.cp{display:flex;flex-direction:column;height:100%;overflow-y:auto;padding:24px;}
.cp__hd{margin-bottom:20px;}
.cp__title{font-size:20px;font-weight:700;color:#1d2129;margin-bottom:10px;}
.cp__meta{display:flex;align-items:center;gap:8px;font-size:13px;color:#64748B;margin-bottom:10px;}
.cp__avatar{width:26px;height:26px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;}
.cp__tags{display:flex;gap:6px;}
.cp__tag{font-size:11px;padding:3px 10px;border-radius:20px;background:#EEF2FF;color:#4F7BFF;}
.cp__bubble{display:flex;gap:12px;padding:18px;background:#F8FAFC;border-radius:16px;margin-bottom:16px;}
.cp__bubble-avatar{width:36px;height:36px;border-radius:50%;background:#EEF2FF;color:#4F7BFF;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cp__bubble-text{font-size:14px;color:#475569;line-height:1.7;}
.cp__ai{background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-radius:16px;padding:16px;margin-bottom:16px;}
.cp__ai-hd{display:flex;align-items:center;gap:6px;font-size:14px;font-weight:700;color:#4F7BFF;margin-bottom:10px;}
.cp__ai-row{font-size:13px;color:#475569;line-height:1.6;margin-bottom:4px;}
.cp__actions{display:flex;gap:10px;margin-top:auto;padding-top:16px;border-top:1px solid #EEF2F7;}
.cp__btn{display:inline-flex;align-items:center;gap:6px;padding:10px 16px;border-radius:12px;font-size:13px;font-weight:500;cursor:pointer;transition:all 200ms ease;}
.cp__btn--outline{background:#FFFFFF;border:1px solid #EEF2F7;color:#4F7BFF;}
.cp__btn--outline:hover{background:#EEF2FF;border-color:#4F7BFF;transform:scale(1.02);}
.cp__btn--primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;}
.cp__btn--primary:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);}
.cp__empty{display:flex;flex-direction:column;align-items:center;justify-content:center;height:100%;color:#94A3B8;font-size:16px;gap:8px;}
</style>
