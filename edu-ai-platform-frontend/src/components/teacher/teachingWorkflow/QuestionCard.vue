<script setup>

defineProps({
  question: { type: Object, default: () => ({}) },
  active: { type: Boolean, default: false }
})
const emit = defineEmits(["select"])
</script>

<template>
  <div class="qc" :class="{'qc--active':active,'qc--high':question.priority==='high','qc--medium':question.priority==='medium','qc--low':question.priority==='low'}" @click="emit('select')">
    <div class="qc__bar" />
    <div class="qc__body">
      <div class="qc__hd">
        <span class="qc__avatar">{{ question.studentName.charAt(0) }}</span>
        <div class="qc__info"><span class="qc__name">{{ question.studentName }}</span><span class="qc__class">{{ question.className }}</span></div>
        <span class="qc__chip" :class="question.status==='pending'?'qc__chip--pending':'qc__chip--done'">{{ question.status==='pending'?'待回答':'已回答' }}</span>
      </div>
      <h4 class="qc__title">{{ question.title }}</h4>
      <p class="qc__summary">{{ question.summary }}</p>
      <div class="qc__tags">
        <span v-for="t in question.tags" :key="t" class="qc__tag">{{ t }}</span>
        <span class="qc__time">{{ question.time }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.qc{display:flex;border-radius:16px;overflow:hidden;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;min-height:130px;}
.qc:hover{box-shadow:0 4px 16px rgba(0,0,0,0.06);border-left:3px solid #4F7BFF;}
.qc--active{border-color:#4F7BFF;box-shadow:0 4px 20px rgba(79,123,255,0.1);}
.qc__bar{width:4px;flex-shrink:0;}
.qc--high .qc__bar{background:#FF5C6C;}.qc--medium .qc__bar{background:#F6A623;}.qc--low .qc__bar{background:#24C26A;}
.qc__body{flex:1;padding:16px;min-width:0;}
.qc__hd{display:flex;align-items:center;gap:8px;margin-bottom:8px;}
.qc__avatar{width:28px;height:28px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;}
.qc__name{font-size:13px;font-weight:600;color:#1d2129;}
.qc__class{font-size:11px;color:#94A3B8;margin-left:4px;}
.qc__chip{font-size:10px;font-weight:600;padding:2px 8px;border-radius:20px;margin-left:auto;}
.qc__chip--pending{background:#FFF8ED;color:#F6A623;}.qc__chip--done{background:#EAFBF1;color:#24C26A;}
.qc__title{font-size:14px;font-weight:600;color:#1d2129;margin-bottom:4px;}
.qc__summary{font-size:12px;color:#64748B;line-height:1.4;margin-bottom:8px;}
.qc__tags{display:flex;gap:6px;flex-wrap:wrap;}
.qc__tag{font-size:10px;padding:2px 8px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.qc__time{font-size:10px;color:#94A3B8;margin-left:auto;}
</style>
