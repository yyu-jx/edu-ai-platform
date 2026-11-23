<script setup>
import { Search } from '@lucide/vue'
import QuestionCard from './QuestionCard.vue'

defineProps({
  questions: { type: Array, default: () => [] },
  activeId: { type: String, default: null }
})
const emit = defineEmits(["select"])
</script>

<template>
  <div class="ql">
    <div class="ql__search"><Search :size="16" class="ql__search-icon" /><input placeholder="搜索提问..." class="ql__input" /></div>
    <div class="ql__filters">
      <select class="ql__sel"><option>全部状态</option><option>待回答</option><option>已回答</option></select>
      <select class="ql__sel"><option>全部知识点</option><option>重积分</option><option>积分次序</option></select>
      <select class="ql__sel"><option>全部优先级</option><option>高</option><option>中</option><option>低</option></select>
    </div>
    <div class="ql__list">
      <QuestionCard v-for="q in questions" :key="q.id" :question="q" :active="activeId===q.id" @select="emit('select',q.id)" />
    </div>
  </div>
</template>

<style scoped>
.ql{display:flex;flex-direction:column;height:100%;overflow:hidden;}
.ql__search{display:flex;align-items:center;gap:8px;padding:10px 14px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;flex-shrink:0;margin-bottom:12px;}
.ql__search-icon{color:#94A3B8;}
.ql__input{flex:1;border:none;background:none;font-size:13px;color:#1d2129;outline:none;}
.ql__input::placeholder{color:#94A3B8;}
.ql__filters{display:flex;gap:8px;margin-bottom:12px;flex-shrink:0;}
.ql__sel{padding:6px 12px;border-radius:8px;border:1px solid #EEF2F7;font-size:12px;color:#64748B;background:#FFFFFF;cursor:pointer;outline:none;}
.ql__list{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:10px;padding-right:4px;}
</style>
