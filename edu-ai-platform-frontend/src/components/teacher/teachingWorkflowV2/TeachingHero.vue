<script setup>
import { Sparkles, Play } from '@lucide/vue'
import WorkflowTimeline from './WorkflowTimeline.vue'

defineProps({
  hero: { type: Object, default: () => ({}) },
  steps: { type: Array, default: () => [] }
})
</script>

<template>
  <div class="th">
    <div class="th__bg"><div class="th__orb th__orb--1" /><div class="th__orb th__orb--2" /></div>
    <div class="th__left">
      <h1 class="th__title">🤖 {{ hero.title }}</h1>
      <p class="th__greeting">{{ hero.greeting }}</p>
      <p class="th__time">预计耗时：<strong>{{ hero.totalTime }}分钟</strong></p>
      <WorkflowTimeline :steps="steps" />
    </div>
    <div class="th__right">
      <div class="th__robot">
        <div class="th__robot-body">
          <div class="th__robot-head"><Sparkles :size="22" color="#fff" /></div>
          <div class="th__robot-torso" />
        </div>
        <div class="th__robot-float th__robot-float--1" />
        <div class="th__robot-float th__robot-float--2" />
      </div>
      <button class="th__btn"><Play :size="16" />开始今天的工作</button>
    </div>
  </div>
</template>

<style scoped>
.th{position:relative;height:250px;border-radius:28px;overflow:hidden;background:linear-gradient(135deg,#EEF5FF,#F5F3FF);display:flex;align-items:center;padding:24px 36px;gap:24px;}
.th__bg{position:absolute;inset:0;pointer-events:none;}
.th__orb{position:absolute;border-radius:50%;filter:blur(60px);}
.th__orb--1{width:220px;height:220px;background:rgba(79,123,255,0.06);top:-40px;right:-20px;}
.th__orb--2{width:160px;height:160px;background:rgba(109,94,249,0.05);bottom:-30px;right:180px;}
.th__left{flex:1;position:relative;z-index:1;display:flex;flex-direction:column;gap:8px;}
.th__title{font-size:28px;font-weight:700;color:#1d2129;}
.th__greeting{font-size:14px;color:#64748B;}
.th__time{font-size:14px;color:#64748B;}
.th__time strong{color:#4F7BFF;font-size:20px;}
.th__right{position:relative;z-index:1;display:flex;flex-direction:column;align-items:center;gap:16px;flex-shrink:0;}
.th__robot{position:relative;width:100px;height:100px;}
.th__robot-body{display:flex;flex-direction:column;align-items:center;gap:4px;animation:float 5s ease-in-out infinite;}
.th__robot-head{width:48px;height:48px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);display:flex;align-items:center;justify-content:center;}
.th__robot-torso{width:56px;height:40px;border-radius:16px 16px 20px 20px;background:linear-gradient(135deg,rgba(79,123,255,0.15),rgba(109,94,249,0.2));border:1px solid rgba(255,255,255,0.6);}
.th__robot-float{position:absolute;border-radius:12px;backdrop-filter:blur(12px);border:1px solid rgba(255,255,255,0.6);}
.th__robot-float--1{width:32px;height:32px;top:5px;right:-10px;background:rgba(79,123,255,0.1);animation:float 4s ease-in-out infinite 0.5s;}
.th__robot-float--2{width:24px;height:24px;bottom:10px;left:-15px;background:rgba(109,94,249,0.1);animation:float 5s ease-in-out infinite 1s;}
@keyframes float{0%,100%{transform:translateY(0)}50%{transform:translateY(-8px)}}
.th__btn{display:inline-flex;align-items:center;gap:8px;padding:12px 28px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:14px;font-weight:600;cursor:pointer;transition:all 250ms ease;}
.th__btn:hover{transform:scale(1.03);box-shadow:0 8px 24px rgba(79,123,255,0.3);}
@media(max-width:1100px){.th__right{display:none}}
</style>
