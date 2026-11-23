<script setup>
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { User, Sparkles, Send } from '@lucide/vue'

defineProps({
  question: { type: Object, default: undefined }
})

</script>

<template>
  <div class="cw" v-if="question">
    <div class="cw__hd">
      <div><h3 class="cw__title">{{ question.title }}</h3><div class="cw__meta"><span class="cw__avatar">{{ question.studentName.charAt(0) }}</span> {{ question.studentName }} · {{ question.className }}</div></div>
      <div class="cw__tags"><span v-for="t in question.tags" :key="t" class="cw__tag">{{ t }}</span></div>
    </div>
    <div class="cw__bubble">
      <div class="cw__bubble-avatar"><User :size="16" /></div>
      <div class="cw__bubble-text">{{ question.fullContent }}</div>
    </div>
    <div class="cw__ai">
      <div class="cw__ai-hd"><Sparkles :size="16" /><span>AI 智能摘要</span></div>
      <p class="cw__ai-text"><strong>学生真正困惑：</strong>变量替换过程中dxdy转换关系，核心在于雅可比行列式的几何意义。</p>
      <p class="cw__ai-text"><strong>推荐知识：</strong>雅可比行列式 · <strong>预计讲解：</strong>3分钟</p>
      <AiGeneratedNotice/>
    </div>
    <div class="cw__actions">
      <button class="cw__btn cw__btn--outline"><Sparkles :size="14" />AI生成回复</button>
      <button class="cw__btn cw__btn--outline"><Sparkles :size="14" />AI生成讲解</button>
      <button class="cw__btn cw__btn--primary"><Send :size="14" />立即回复</button>
    </div>
  </div>
  <div v-else class="cw__empty">
    <span class="cw__empty-icon">💬</span>
    <p>选择左侧问题开始处理</p>
  </div>
</template>

<style scoped>
.cw{display:flex;flex-direction:column;height:100%;overflow-y:auto;padding:24px;}
.cw__hd{margin-bottom:20px;}
.cw__title{font-size:20px;font-weight:700;color:#1d2129;margin-bottom:8px;}
.cw__meta{display:flex;align-items:center;gap:8px;font-size:13px;color:#64748B;}
.cw__avatar{width:24px;height:24px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;}
.cw__tags{display:flex;gap:6px;margin-top:10px;}
.cw__tag{font-size:11px;padding:3px 10px;border-radius:20px;background:#EEF2FF;color:#4F7BFF;}
.cw__bubble{display:flex;gap:12px;padding:18px;background:#F8FAFC;border-radius:16px;margin-bottom:16px;}
.cw__bubble-avatar{width:36px;height:36px;border-radius:50%;background:#EEF2FF;color:#4F7BFF;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cw__bubble-text{font-size:14px;color:#475569;line-height:1.7;}
.cw__ai{background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-radius:16px;padding:16px;margin-bottom:16px;}
.cw__ai-hd{display:flex;align-items:center;gap:6px;font-size:14px;font-weight:700;color:#4F7BFF;margin-bottom:10px;}
.cw__ai-text{font-size:13px;color:#475569;line-height:1.6;margin-bottom:4px;}
.cw__actions{display:flex;gap:10px;margin-top:auto;padding-top:16px;border-top:1px solid #EEF2F7;}
.cw__btn{display:inline-flex;align-items:center;gap:6px;padding:10px 16px;border-radius:12px;font-size:13px;font-weight:500;cursor:pointer;transition:all 200ms ease;}
.cw__btn--outline{background:#FFFFFF;border:1px solid #EEF2F7;color:#4F7BFF;}
.cw__btn--outline:hover{background:#EEF2FF;border-color:#4F7BFF;transform:scale(1.02);}
.cw__btn--primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;}
.cw__btn--primary:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);}
.cw__empty{display:flex;flex-direction:column;align-items:center;justify-content:center;height:100%;color:#94A3B8;gap:8px;}
.cw__empty-icon{font-size:48px;}
</style>
