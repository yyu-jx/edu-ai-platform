<script setup>
import CourseCard from './CourseCard.vue'

defineProps({
  courses: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})
</script>

<template>
  <div class="grid">
    <div v-if="loading" v-for="i in 3" :key="i" class="sk">
      <div class="sk__block" style="width:48px;height:48px;border-radius:14px" />
      <div class="sk__block" style="width:60%;height:20px;margin-top:12px" />
      <div class="sk__block" style="width:40%;height:12px;margin-top:8px" />
      <div class="sk__block" style="width:100%;height:80px;margin-top:16px;border-radius:16px" />
      <div class="sk__block" style="width:100%;height:120px;margin-top:12px;border-radius:16px" />
    </div>
    <CourseCard v-for="(c,i) in courses" :key="c.id" :course="c" :delay="i*80" />
  </div>
</template>

<style scoped>
.grid{display:grid;grid-template-columns:repeat(3,1fr);gap:24px;}
.sk{background:#FFFFFF;border-radius:24px;padding:24px;border:1px solid #EEF2F7;}
.sk__block{background:linear-gradient(90deg,#EEF2F7 25%,#E2E8F0 37%,#EEF2F7 63%);background-size:400% 100%;animation:shim 1.6s infinite;border-radius:8px;}
@keyframes shim{0%{background-position:100% 50%}100%{background-position:0 50%}}
@media(max-width:1200px){.grid{grid-template-columns:repeat(2,1fr)}}
@media(max-width:768px){.grid{grid-template-columns:1fr}}
</style>
