<script setup>
import { courseHeroData } from '../../../mock/courses'
</script>

<template>
  <div class="hero">
    <div class="hero__bg"><div class="hero__orb hero__orb--1" /><div class="hero__orb hero__orb--2" /></div>
    <div class="hero__content">
      <div class="hero__left">
        <h1 class="hero__title">📚 {{ courseHeroData.title }}</h1>
        <p class="hero__desc">本学期共教授{{ courseHeroData.totalCourses }}门课程，覆盖{{ courseHeroData.totalStudents }}名学生</p>
        <p class="hero__sub">整体掌握率{{ courseHeroData.avgMastery }}% · AI已生成{{ courseHeroData.aiSuggestions }}条课程分析建议</p>
      </div>
      <div class="hero__right">
        <div class="hero__illus">
          <div class="hero__illus-orb"><div class="hero__illus-inner" /></div>
          <div class="hero__illus-float hero__illus-float--1"><div class="hero__illus-dot" /></div>
          <div class="hero__illus-float hero__illus-float--2"><div class="hero__illus-bar" /></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.hero{position:relative;height:180px;border-radius:28px;overflow:hidden;background:linear-gradient(135deg,#EEF5FF 0%,#F8FBFF 100%);}
.hero__bg{position:absolute;inset:0;pointer-events:none;}
.hero__orb{position:absolute;border-radius:50%;filter:blur(60px);}
.hero__orb--1{width:240px;height:240px;background:rgba(79,123,255,0.08);top:-60px;right:-30px;}
.hero__orb--2{width:180px;height:180px;background:rgba(109,94,249,0.06);bottom:-40px;right:150px;}
.hero__content{position:relative;z-index:1;display:flex;align-items:center;height:100%;padding:24px 40px;gap:32px;}
.hero__left{flex:1;display:flex;flex-direction:column;gap:6px;}
.hero__title{font-size:34px;font-weight:700;color:#1d2129;letter-spacing:-0.02em;}
.hero__desc{font-size:16px;color:#64748B;}
.hero__sub{font-size:14px;color:#94A3B8;}
.hero__right{width:260px;flex-shrink:0;display:flex;align-items:center;justify-content:center;}
.hero__illus{position:relative;width:180px;height:140px;}
.hero__illus-orb{position:absolute;top:50%;left:50%;transform:translate(-50%,-50%);width:80px;height:80px;border-radius:50%;background:linear-gradient(135deg,rgba(79,123,255,0.15),rgba(109,94,249,0.2));backdrop-filter:blur(20px);border:1px solid rgba(255,255,255,0.6);display:flex;align-items:center;justify-content:center;animation:float 6s ease-in-out infinite;}
.hero__illus-inner{width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);}
.hero__illus-float{position:absolute;}
.hero__illus-float--1{top:10px;right:20px;animation:float 5s ease-in-out infinite 1s;}
.hero__illus-float--2{bottom:20px;left:20px;animation:float 5.5s ease-in-out infinite 0.5s;}
.hero__illus-dot{width:40px;height:40px;border-radius:12px;background:rgba(79,123,255,0.15);backdrop-filter:blur(12px);border:1px solid rgba(255,255,255,0.6);}
.hero__illus-bar{width:48px;height:48px;border-radius:12px;background:rgba(109,94,249,0.12);backdrop-filter:blur(12px);border:1px solid rgba(255,255,255,0.6);}
@keyframes float{0%,100%{transform:translateY(0)}50%{transform:translateY(-8px)}}
@media(max-width:1100px){.hero__right{display:none}}
</style>
