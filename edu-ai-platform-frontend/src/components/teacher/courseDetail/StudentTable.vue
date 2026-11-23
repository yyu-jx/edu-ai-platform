<script setup>
import { ref } from 'vue'
import { Star, ChevronRight } from '@lucide/vue'
import StudentDrawer from './StudentDrawer.vue'

defineProps({
  students: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})
const selectedStudent = ref(null)
</script>

<template>
  <div class="st">
    <div class="st__table">
      <div class="st__row st__row--head">
        <span class="st__cell st__cell--name">学生</span>
        <span class="st__cell st__cell--progress">学习进度</span>
        <span class="st__cell st__cell--ai">AI建议</span>
        <span class="st__cell st__cell--interact">课堂互动</span>
        <span class="st__cell st__cell--status">状态</span>
        <span class="st__cell st__cell--action">操作</span>
      </div>
      <div v-if="loading" v-for="i in 5" :key="i" class="st__row"><span class="st__cell sk" style="width:80px;height:32px;border-radius:16px" /><span class="st__cell sk" style="width:100px;height:8px;border-radius:4px" /><span class="st__cell sk" style="width:140px;height:14px" /><span class="st__cell sk" style="width:60px;height:14px" /><span class="st__cell sk" style="width:50px;height:22px;border-radius:12px" /><span class="st__cell sk" style="width:24px;height:24px;border-radius:6px" /></div>
      <div v-else v-for="s in students" :key="s.id" class="st__row st__row--data" @click="selectedStudent = s">
        <span class="st__cell st__cell--name">
          <span class="st__avatar" :style="{background:s.status==='risk'?'#FF5C6C':s.status==='warning'?'#F6A623':'#4F7BFF'}">{{ s.name.charAt(0) }}</span>
          <span class="st__name">{{ s.name }}</span>
        </span>
        <span class="st__cell st__cell--progress">
          <div class="st__mini-bar"><div class="st__mini-fill" :style="{width:s.mastery+'%',background:s.mastery>=70?'#24C26A':s.mastery>=50?'#F6A623':'#FF5C6C'}" /></div>
          <span class="st__mini-val">{{ s.mastery }}%</span>
        </span>
        <span class="st__cell st__cell--ai">{{ s.aiAdvice }}</span>
        <span class="st__cell st__cell--interact">
          <Star v-for="i in s.interaction" :key="i" :size="12" fill="#F6A623" color="#F6A623" />
          <Star v-for="i in (5-s.interaction)" :key="'e'+i" :size="12" color="#E2E8F0" />
        </span>
        <span class="st__cell st__cell--status">
          <span class="st__chip" :class="`st__chip--${s.status}`">{{ s.status==='risk'?'需关注':s.status==='warning'?'待观察':'正常' }}</span>
        </span>
        <span class="st__cell st__cell--action"><ChevronRight :size="16" color="#94A3B8" /></span>
      </div>
    </div>

    <StudentDrawer v-if="selectedStudent" :student="selectedStudent" @close="selectedStudent = null" />
  </div>
</template>

<style scoped>
.st{background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 32px rgba(15,23,42,.05);overflow:hidden;}
.st__table{width:100%;}
.st__row{display:flex;align-items:center;gap:16px;padding:14px 24px;transition:background 200ms ease;}
.st__row--head{border-bottom:1px solid #EEF2F7;font-size:12px;font-weight:600;color:#94A3B8;text-transform:uppercase;letter-spacing:.05em;}
.st__row--data{border-bottom:1px solid #F8FAFC;cursor:pointer;}
.st__row--data:hover{background:#F8FAFC;}
.st__cell{flex-shrink:0;}
.st__cell--name{width:140px;display:flex;align-items:center;gap:10px;font-weight:600;color:#1d2129;}
.st__cell--progress{width:140px;display:flex;align-items:center;gap:8px;}
.st__cell--ai{flex:1;min-width:0;font-size:13px;color:#64748B;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.st__cell--interact{width:100px;}
.st__cell--status{width:80px;}
.st__cell--action{width:30px;}
.st__avatar{width:32px;height:32px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;}
.st__mini-bar{width:60px;height:6px;background:#EEF2F7;border-radius:3px;overflow:hidden;}
.st__mini-fill{height:100%;border-radius:3px;transition:width 0.8s ease;}
.st__mini-val{font-size:12px;font-weight:600;color:#1d2129;}
.st__chip{font-size:11px;font-weight:600;padding:3px 10px;border-radius:20px;}
.st__chip--normal{background:#EAFBF1;color:#24C26A;}
.st__chip--warning{background:#FFF8ED;color:#F6A623;}
.st__chip--risk{background:#FFF0F2;color:#FF5C6C;}
.sk{background:linear-gradient(90deg,#EEF2F7 25%,#E2E8F0 37%,#EEF2F7 63%);background-size:400% 100%;animation:shim 1.6s infinite;border-radius:6px;}
@keyframes shim{0%{background-position:100% 50%}100%{background-position:0 50%}}
</style>
