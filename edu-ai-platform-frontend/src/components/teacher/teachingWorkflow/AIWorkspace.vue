<script setup>
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { Sparkles, BookOpen, Video, Lightbulb, Copy } from '@lucide/vue'

defineProps({
  knowledge: { type: Object, default: () => ({}) },
  resources: { type: Array, default: () => [] },
  replyDraft: { type: Object, default: () => ({}) }
})
</script>

<template>
  <div class="aw">
    <div class="aw__card">
      <div class="aw__card-hd"><Lightbulb :size="16" color="#4F7BFF" /><span>推荐知识点</span></div>
      <p class="aw__card-text">{{ knowledge.title }}：{{ knowledge.content }}</p>
    </div>
    <div class="aw__card">
      <div class="aw__card-hd"><BookOpen :size="16" color="#6D5EF9" /><span>推荐资源</span></div>
      <div v-for="r in resources" :key="r.title" class="aw__res">
        <span class="aw__res-icon"><Video :size="14" v-if="r.type==='视频'" /><BookOpen :size="14" v-else /></span>
        <div><div class="aw__res-title">{{ r.title }}</div><div class="aw__res-desc">{{ r.description }}</div></div>
      </div>
    </div>
    <div class="aw__card">
      <div class="aw__card-hd"><Sparkles :size="16" color="#24C26A" /><span>AI建议回复方向</span></div>
      <p class="aw__card-text">从雅可比行列式的几何意义出发，用面积微元缩放的概念解释。</p>
      <AiGeneratedNotice/>
    </div>
    <div class="aw__card">
      <div class="aw__card-hd"><Sparkles :size="16" color="#F6A623" /><span>生成回复草稿</span></div>
      <p class="aw__draft">{{ replyDraft.content }}</p>
      <button class="aw__btn"><Copy :size="13" />复制草稿</button>
      <AiGeneratedNotice/>
    </div>
  </div>
</template>

<style scoped>
.aw{display:flex;flex-direction:column;gap:16px;height:100%;overflow-y:auto;padding-right:4px;}
.aw__card{background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;padding:16px;}
.aw__card-hd{display:flex;align-items:center;gap:8px;font-size:14px;font-weight:700;color:#1d2129;margin-bottom:10px;}
.aw__card-text{font-size:13px;color:#475569;line-height:1.6;}
.aw__res{display:flex;gap:10px;margin-bottom:10px;}
.aw__res-icon{width:30px;height:30px;border-radius:8px;background:#F8FAFC;display:flex;align-items:center;justify-content:center;color:#6D5EF9;flex-shrink:0;}
.aw__res-title{font-size:13px;font-weight:600;color:#1d2129;}
.aw__res-desc{font-size:11px;color:#94A3B8;}
.aw__draft{font-size:13px;color:#475569;line-height:1.6;margin-bottom:10px;}
.aw__btn{display:inline-flex;align-items:center;gap:5px;padding:8px 14px;border-radius:10px;background:#EEF2FF;color:#4F7BFF;font-size:12px;font-weight:500;cursor:pointer;transition:all 200ms ease;}
.aw__btn:hover{background:#4F7BFF;color:#fff;}
</style>
