<script setup>
import { Users } from '@lucide/vue'
import ClassCard from './ClassCard.vue'
import EmptyState from '../../shared/EmptyState.vue'

defineProps({
  classes: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})
</script>

<template>
  <div class="co">
    <div class="co__hd">
      <div class="co__hd-left"><span class="co__hd-icon"><Users :size="18" /></span><h3 class="co__hd-tt">班级学情概览</h3></div>
      <button class="co__hd-btn" @click="$router.push('/teacher/analytics')">管理班级 →</button>
    </div>
    <div v-if="loading" class="co__sk">
      <div v-for="i in 3" :key="i" class="co__sk-item"><div class="sk" style="width:36px;height:36px;border-radius:8px" /><div style="flex:1"><div class="sk" style="width:60%;height:15px" /><div class="sk" style="width:35%;height:11px;margin-top:6px" /><div class="sk" style="width:100%;height:8px;border-radius:4px;margin-top:8px" /></div></div>
    </div>
    <EmptyState v-else-if="!classes.length" :icon="Users" title="暂无班级数据" />
    <div v-else class="co__list"><ClassCard v-for="c in classes.slice(0,3)" :key="c.id" :class-item="c" /></div>
    <button class="co__btn" @click="$router.push('/teacher/analytics')">查看所有班级 →</button>
  </div>
</template>

<style scoped>
.co{background:#FFFFFF;border-radius:12px;padding:24px 20px;box-shadow:0 1px 3px rgba(0,0,0,0.04);display:flex;flex-direction:column;height:100%;}
.co__hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px;}
.co__hd-left{display:flex;align-items:center;gap:10px;}
.co__hd-icon{width:34px;height:34px;border-radius:50%;background:#EEF0FF;color:#637aff;display:flex;align-items:center;justify-content:center;}
.co__hd-tt{font-size:20px;font-weight:600;color:#1d2129;}
.co__hd-btn{font-size:14px;color:#3b7fff;font-weight:500;cursor:pointer;padding:6px 12px;border-radius:8px;transition:background 200ms ease;}
.co__hd-btn:hover{background:#e8f1ff;}
.co__list{display:flex;flex-direction:column;gap:16px;flex:1;}
.co__btn{margin-top:24px;padding:10px;width:100%;text-align:center;border-radius:8px;font-size:14px;color:#3b7fff;font-weight:500;cursor:pointer;transition:background 200ms ease;}
.co__btn:hover{background:#e8f1ff;}
.co__sk{display:flex;flex-direction:column;gap:16px;}
.co__sk-item{display:flex;gap:12px;padding:18px 16px;background:#F8FAFC;border-radius:8px;}
.sk{background:linear-gradient(90deg,#e8ebf2 25%,#dfe3ea 37%,#e8ebf2 63%);background-size:400% 100%;animation:shim 1.6s infinite;border-radius:6px;}
@keyframes shim{0%{background-position:100% 50%}100%{background-position:0 50%}}
</style>
