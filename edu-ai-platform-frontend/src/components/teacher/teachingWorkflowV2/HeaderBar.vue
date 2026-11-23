<script setup>
import { ArrowLeft, Bell } from '@lucide/vue'
</script>

<template>
  <header class="hb">
    <div class="hb__left">
      <a href="/teacher/course" class="hb__back"><ArrowLeft :size="18" /> 返回课程</a>
      <span class="hb__divider" />
      <span class="hb__course">高等数学A</span>
    </div>
    <div class="hb__right">
      <span class="hb__tag">2025春季学期</span>
      <span class="hb__tag">第8周</span>
      <button class="hb__icon"><Bell :size="18" /></button>
      <span class="hb__avatar">王</span>
    </div>
  </header>
</template>

<style scoped>
.hb{display:flex;align-items:center;justify-content:space-between;height:72px;padding:0 24px;background:rgba(255,255,255,0.72);backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px);border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.hb__left{display:flex;align-items:center;gap:12px;}
.hb__back{display:flex;align-items:center;gap:6px;font-size:14px;font-weight:600;color:#4F7BFF;text-decoration:none;}
.hb__back:hover{opacity:.7;}
.hb__divider{width:1px;height:20px;background:#EEF2F7;}
.hb__course{font-size:18px;font-weight:700;color:#1d2129;}
.hb__right{display:flex;align-items:center;gap:10px;}
.hb__tag{font-size:12px;font-weight:500;padding:5px 12px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.hb__icon{width:36px;height:36px;border-radius:10px;display:flex;align-items:center;justify-content:center;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.hb__icon:hover{background:#F1F5F9;}
.hb__avatar{width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;cursor:pointer;}
</style>
