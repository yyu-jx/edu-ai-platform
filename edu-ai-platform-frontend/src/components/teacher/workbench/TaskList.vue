<script setup>
import { ClipboardList } from '@lucide/vue'
import TaskCard from './TaskCard.vue'
import EmptyState from '../../shared/EmptyState.vue'

defineProps({
  tasks: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})
</script>

<template>
  <div class="tl">
    <div class="tl__hd">
      <div class="tl__hd-left"><span class="tl__hd-icon"><ClipboardList :size="18" /></span><h3 class="tl__hd-tt">今日任务</h3></div>
      <button class="tl__hd-btn" @click="$router.push('/teacher/assignments')">查看全部 →</button>
    </div>
    <div v-if="loading" class="tl__sk">
      <div v-for="i in 4" :key="i" class="tl__sk-item"><div class="sk" style="width:38px;height:38px;border-radius:8px" /><div style="flex:1"><div class="sk" style="width:70%;height:15px" /><div class="sk" style="width:50%;height:12px;margin-top:4px" /></div><div class="sk" style="width:36px;height:20px;border-radius:4px" /></div>
    </div>
    <EmptyState v-else-if="!tasks.length" :icon="ClipboardList" title="暂无任务" />
    <div v-else class="tl__list"><TaskCard v-for="t in tasks" :key="t.id" :task="t" /></div>
    <button class="tl__btn" @click="$router.push('/teacher/assignments')">前往任务中心 →</button>
  </div>
</template>

<style scoped>
.tl{background:#FFFFFF;border-radius:12px;padding:24px 20px;box-shadow:0 1px 3px rgba(0,0,0,0.04);display:flex;flex-direction:column;height:100%;}
.tl__hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px;}
.tl__hd-left{display:flex;align-items:center;gap:10px;}
.tl__hd-icon{width:34px;height:34px;border-radius:50%;background:#e8f1ff;color:#3b7fff;display:flex;align-items:center;justify-content:center;}
.tl__hd-tt{font-size:20px;font-weight:600;color:#1d2129;}
.tl__hd-btn{font-size:14px;color:#3b7fff;font-weight:500;cursor:pointer;padding:6px 12px;border-radius:8px;transition:background 200ms ease;}
.tl__hd-btn:hover{background:#e8f1ff;}
.tl__list{display:flex;flex-direction:column;gap:12px;flex:1;}
.tl__btn{margin-top:24px;padding:10px;width:100%;text-align:center;border-radius:8px;font-size:14px;color:#3b7fff;font-weight:500;cursor:pointer;transition:background 200ms ease;}
.tl__btn:hover{background:#e8f1ff;}
.tl__sk{display:flex;flex-direction:column;gap:12px;}
.tl__sk-item{display:flex;gap:12px;align-items:center;padding:14px 12px;background:#F8FAFC;border-radius:8px;}
.sk{background:linear-gradient(90deg,#e8ebf2 25%,#dfe3ea 37%,#e8ebf2 63%);background-size:400% 100%;animation:shim 1.6s infinite;border-radius:6px;}
@keyframes shim{0%{background-position:100% 50%}100%{background-position:0 50%}}
</style>
