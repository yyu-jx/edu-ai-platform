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
    <div class="ql__search"><Search :size="16" class="ql__search-icon" /><input type="text" placeholder="搜索提问..." class="ql__input" /></div>
    <div class="ql__list">
      <QuestionCard v-for="q in questions" :key="q.id" :question="q" :active="activeId===q.id" @select="emit('select', q.id)" />
    </div>
  </div>
</template>

<style scoped>
.ql{display:flex;flex-direction:column;height:100%;overflow:hidden;}
.ql__search{display:flex;align-items:center;gap:8px;padding:10px 14px;margin-bottom:12px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;flex-shrink:0;}
.ql__search-icon{color:#94A3B8;flex-shrink:0;}
.ql__input{flex:1;border:none;background:none;font-size:13px;color:#1d2129;outline:none;}
.ql__input::placeholder{color:#94A3B8;}
.ql__list{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:10px;padding-right:4px;}
</style>
