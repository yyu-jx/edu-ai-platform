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
    <span class="qc__avatar">{{ question.studentName.charAt(0) }}</span>
    <div class="qc__body">
      <div class="qc__title">{{ question.title }}</div>
      <p class="qc__summary">{{ question.summary }}</p>
      <div class="qc__meta">
        <span v-for="t in question.tags" :key="t" class="qc__tag">{{ t }}</span>
        <span class="qc__time">{{ question.time }}</span>
        <span class="qc__class">{{ question.className }}</span>
      </div>
    </div>
    <span class="qc__chip" :class="question.status==='pending'?'qc__chip--pending':'qc__chip--done'">{{ question.status==='pending'?'待回答':'已回答' }}</span>
  </div>
</template>

<style scoped>
.qc{display:flex;align-items:flex-start;gap:12px;padding:16px;min-height:140px;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;position:relative;overflow:hidden;}
.qc:hover{border-color:#4F7BFF;box-shadow:0 8px 24px rgba(15,23,42,.08);}
.qc--active{border-color:#4F7BFF;box-shadow:0 4px 16px rgba(79,123,255,0.1);}
.qc__bar{position:absolute;left:0;top:0;bottom:0;width:4px;}
.qc--high .qc__bar{background:#FF5C6C;}.qc--medium .qc__bar{background:#F6A623;}.qc--low .qc__bar{background:#24C26A;}
.qc__avatar{width:48px;height:48px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:16px;font-weight:700;flex-shrink:0;margin-top:2px;}
.qc__body{flex:1;min-width:0;}
.qc__title{font-size:18px;font-weight:600;color:#1d2129;margin-bottom:6px;}
.qc__summary{font-size:13px;color:#64748B;line-height:1.5;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;margin-bottom:10px;}
.qc__meta{display:flex;align-items:center;gap:6px;flex-wrap:wrap;}
.qc__tag{font-size:10px;padding:2px 8px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.qc__time,.qc__class{font-size:11px;color:#94A3B8;}
.qc__chip{font-size:11px;font-weight:600;padding:3px 10px;border-radius:20px;flex-shrink:0;margin-top:2px;}
.qc__chip--pending{background:#FFF8ED;color:#F6A623;}.qc__chip--done{background:#EAFBF1;color:#24C26A;}
</style>
