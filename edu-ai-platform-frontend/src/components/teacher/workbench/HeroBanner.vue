<script setup>
import { ref, onMounted } from 'vue'
import { teacherInfo, quickActions, stats } from '../../../mock/workbench'
import QuickAction from './QuickAction.vue'

const greeting = ref('')
onMounted(() => {
  const h = new Date().getHours()
  greeting.value = h < 12 ? '上午好' : h < 18 ? '下午好' : '晚上好'
})
</script>

<template>
  <div class="hero">
    <div class="hero__bg">
      <div class="hero__orb hero__orb--1" />
      <div class="hero__orb hero__orb--2" />
      <div class="hero__orb hero__orb--3" />
    </div>
    <div class="hero__content">
      <div class="hero__left">
        <div class="hero__greeting">
          <span class="hero__wave">👋</span>
          <span>{{ greeting }}，</span>
          <span class="hero__name">{{ teacherInfo.name }}！</span>
        </div>
        <div class="hero__meta">今天是：{{ teacherInfo.semester }} · 第{{ teacherInfo.week }}周 · {{ teacherInfo.dayOfWeek }}</div>
        <div class="hero__summary">
          <div class="hero__summary-item"><span class="hero__summary-num">{{ stats[0].value }}份</span><span class="hero__summary-label">作业等待批改</span></div>
          <div class="hero__summary-divider" />
          <div class="hero__summary-item"><span class="hero__summary-num">{{ stats[1].value }}位</span><span class="hero__summary-label">学生等待回复</span></div>
          <div class="hero__summary-divider" />
          <div class="hero__summary-item"><span class="hero__summary-num">2条<span class="hero__ai-dot" /></span><span class="hero__summary-label">AI生成教学建议</span></div>
        </div>
        <div class="hero__actions"><QuickAction v-for="qa in quickActions" :key="qa.id" :action="qa" /></div>
      </div>
      <div class="hero__right">
        <div class="hero__illustration">
          <div class="hero__illu hero__illu--book"><div class="hero__illu-shape" /></div>
          <div class="hero__illu hero__illu--ai"><div class="hero__illu-orb"><div class="hero__illu-inner" /></div></div>
          <div class="hero__illu hero__illu--data"><div class="hero__illu-bars"><span /><span /><span /></div></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hero {
  position: relative; height: 180px; border-radius: var(--radius-xl); overflow: hidden;
  background: linear-gradient(135deg, #E8EEFF 0%, #EDE9FF 35%, #F0F7FF 65%, #EDF4FF 100%);
}
.hero__bg { position: absolute; inset: 0; pointer-events: none; }
.hero__orb { position: absolute; border-radius: 50%; }
.hero__orb--1 { width:320px;height:320px;background:rgba(79,123,255,0.08);filter:blur(70px);top:-120px;right:-40px; }
.hero__orb--2 { width:220px;height:220px;background:rgba(109,94,249,0.07);filter:blur(60px);bottom:-80px;right:180px; }
.hero__orb--3 { width:180px;height:180px;background:rgba(79,123,255,0.05);filter:blur(50px);top:20px;left:40%; }
.hero__content { position:relative;z-index:1;display:flex;align-items:center;height:100%;padding:var(--space-20) var(--space-32);gap:var(--space-32); }
.hero__left { flex:1;display:flex;flex-direction:column;gap:4px;justify-content:center; }
.hero__greeting { font-size:var(--font-size-xl);font-weight:600;color:var(--color-text);letter-spacing:-0.02em; }
.hero__wave { display:inline-block;animation:wave 2s ease-in-out infinite;transform-origin:70% 70%; }
@keyframes wave { 0%,100%{transform:rotate(0)} 25%{transform:rotate(14deg)} 50%{transform:rotate(-8deg)} 75%{transform:rotate(14deg)} }
.hero__name { color:var(--color-primary); }
.hero__meta { font-size:var(--font-size-sm);color:var(--color-text-secondary); }
.hero__summary { display:flex;align-items:center;gap:var(--space-24);margin-top:2px; }
.hero__summary-item { display:flex;flex-direction:column;gap:2px; }
.hero__summary-num { font-size:var(--font-size-lg);font-weight:700;color:var(--color-text);display:flex;align-items:center;gap:var(--space-6); }
.hero__summary-label { font-size:var(--font-size-xs);color:var(--color-text-secondary); }
.hero__ai-dot { width:7px;height:7px;border-radius:50%;background:var(--color-secondary);box-shadow:0 0 0 3px rgba(109,94,249,0.15);display:inline-block; }
.hero__summary-divider { width:1px;height:36px;background:rgba(30,41,59,0.08); }
.hero__actions { display:flex;gap:var(--space-8);margin-top:6px; }
.hero__right { width:260px;flex-shrink:0; }
.hero__illustration { position:relative;width:100%;height:180px; }
.hero__illu { position:absolute; }
.hero__illu--book { top:10px;left:30px;animation:hero-float 5s ease-in-out infinite; }
.hero__illu--ai { top:50%;left:50%;animation:hero-float-center 6s ease-in-out infinite 0.5s; }
.hero__illu--data { bottom:15px;right:30px;animation:hero-float 5.5s ease-in-out infinite 1s; }
@keyframes hero-float { 0%,100%{transform:translateY(0)} 50%{transform:translateY(-10px)} }
@keyframes hero-float-center { 0%,100%{transform:translate(-50%,-50%) translateY(0)} 50%{transform:translate(-50%,-50%) translateY(-8px)} }
.hero__illu-shape { width:56px;height:56px;border-radius:var(--radius-md);background:linear-gradient(135deg,rgba(79,123,255,0.2),rgba(79,123,255,0.3));backdrop-filter:blur(12px);border:1px solid rgba(255,255,255,0.6);box-shadow:var(--shadow-md); }
.hero__illu-orb { width:90px;height:90px;border-radius:50%;background:linear-gradient(135deg,rgba(79,123,255,0.15),rgba(109,94,249,0.2));backdrop-filter:blur(20px);border:1px solid rgba(255,255,255,0.7);display:flex;align-items:center;justify-content:center;box-shadow:var(--shadow-lg); }
.hero__illu-inner { width:44px;height:44px;border-radius:50%;background:var(--color-primary-gradient);box-shadow:0 4px 20px rgba(79,123,255,0.3); }
.hero__illu-bars { display:flex;align-items:flex-end;gap:8px;height:56px;padding:6px 10px;background:rgba(255,255,255,0.5);backdrop-filter:blur(12px);border-radius:var(--radius-md);border:1px solid rgba(255,255,255,0.6);box-shadow:var(--shadow-md); }
.hero__illu-bars span { width:8px;border-radius:4px;background:var(--color-primary-gradient); }
.hero__illu-bars span:nth-child(1){height:28px;opacity:0.6}
.hero__illu-bars span:nth-child(2){height:40px;opacity:0.8}
.hero__illu-bars span:nth-child(3){height:32px;opacity:0.7}
@media(max-width:1200px){.hero__right{display:none}}
</style>
