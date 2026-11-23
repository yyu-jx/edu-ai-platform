<script setup>
import { BookOpen } from '@lucide/vue'

defineProps({
  course: { type: Object, default: () => ({}) }
})
</script>

<template>
  <div class="hero">
    <div class="hero__bg"><div class="hero__orb hero__orb--1" /><div class="hero__orb hero__orb--2" /></div>
    <div class="hero__content">
      <div class="hero__left">
        <div class="hero__top">
          <span class="hero__logo" :style="{background:course.logoColor+'18',color:course.logoColor}"><BookOpen :size="28" /></span>
          <div>
            <h1 class="hero__name">{{ course.name }}</h1>
            <p class="hero__meta">{{ course.semester }} · 第{{ course.week }}教学周 · {{ course.className }} · 共{{ course.studentCount }}名学生</p>
          </div>
        </div>
      </div>
      <div class="hero__right">
        <div class="hero__stats">
          <div class="hero__stat"><span class="hero__stat-val">{{ course.studentCount }}</span><span class="hero__stat-label">学生人数</span></div>
          <div class="hero__stat"><span class="hero__stat-val">{{ course.avgMastery }}%</span><span class="hero__stat-label">平均掌握率</span></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hero{position:relative;height:220px;border-radius:24px;overflow:hidden;background:linear-gradient(135deg,#EEF5FF,#F8FBFF);}
.hero__bg{position:absolute;inset:0;pointer-events:none;}
.hero__orb{position:absolute;border-radius:50%;filter:blur(70px);}
.hero__orb--1{width:280px;height:280px;background:rgba(79,123,255,0.06);top:-80px;right:-40px;}
.hero__orb--2{width:200px;height:200px;background:rgba(109,94,249,0.05);bottom:-50px;right:200px;}
.hero__content{position:relative;z-index:1;display:flex;height:100%;padding:28px 36px;gap:36px;}
.hero__left{flex:1;display:flex;flex-direction:column;justify-content:center;gap:12px;}
.hero__top{display:flex;align-items:center;gap:14px;}
.hero__logo{width:56px;height:56px;border-radius:16px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.hero__name{font-size:30px;font-weight:700;color:#1d2129;letter-spacing:-0.02em;}
.hero__meta{font-size:14px;color:#64748B;margin-top:2px;}
.hero__right{display:flex;align-items:center;}
.hero__stats{display:flex;gap:40px;}
.hero__stat{display:flex;flex-direction:column;gap:2px;text-align:center;}
.hero__stat-val{font-size:40px;font-weight:700;color:#1d2129;line-height:1;}
.hero__stat-label{font-size:13px;color:#94A3B8;}
@media(max-width:1000px){.hero__right{display:none}}
</style>
