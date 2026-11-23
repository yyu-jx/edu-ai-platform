<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { LayoutDashboard, BookOpen, Users, Home, Sparkles } from '@lucide/vue'
import { teacherInfo } from '../../../mock/workbench'

const router = useRouter()
const route = useRoute()
const show = ref(false)

const menuItems = [
  { id:'home', label:'首页', icon:Home, route:'/teacher/home' },
  { id:'workbench', label:'AI智教', icon:LayoutDashboard, route:'/teacher/workbench' },
  { id:'course', label:'课程管理', icon:BookOpen, route:'/teacher/course' },
  { id:'question', label:'备课面板', icon:Users, route:'/teacher/question-bank' },
]

onMounted(() => { requestAnimationFrame(() => { show.value = true }) })

</script>

<template>
  <div class="tl">
    <!-- Top Nav Bar -->
    <header class="tl__topbar" :class="{ 'tl__topbar--in': show }">
      <div class="tl__topbar-left">
        <span class="tl__logo"><Sparkles :size="20"/></span>
        <span class="tl__brand">智耘未来</span>
        <span class="tl__brand-sub">教师端</span>
      </div>
      <nav class="tl__topnav">
        <button v-for="m in menuItems" :key="m.id" class="tl__topnav-item" :class="{'tl__topnav-item--active':route.path.startsWith(m.route)}" @click="router.push(m.route)">
          <component :is="m.icon" :size="16"/><span>{{ m.label }}</span>
        </button>
      </nav>
      <div class="tl__topbar-right">
        <span class="tl__user-avatar">{{ teacherInfo.name.charAt(0) }}</span>
      </div>
    </header>

    <!-- Content -->
    <div class="tl__content">
      <router-view v-slot="{ Component }">
        <Transition name="page">
          <component :is="Component" />
        </Transition>
      </router-view>
    </div>
  </div>
</template>

<style scoped>
.tl{display:flex;flex-direction:column;height:100vh;overflow:hidden;background:#F7F9FC;}

/* Top Bar */
.tl__topbar{display:flex;align-items:center;height:64px;padding:0 24px;background:rgba(255,255,255,.8);backdrop-filter:blur(16px);border-bottom:1px solid #EEF2F7;flex-shrink:0;z-index:100;opacity:0;transform:translateY(-8px);transition:all .3s ease-out;}
.tl__topbar--in{opacity:1;transform:translateY(0);}
.tl__topbar-left{display:flex;align-items:center;gap:8px;flex-shrink:0;}
.tl__logo{width:32px;height:32px;border-radius:8px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.tl__brand{font-size:16px;font-weight:700;color:#1d2129;}
.tl__brand-sub{font-size:10px;color:#94A3B8;background:#F1F5F9;padding:2px 6px;border-radius:4px;}

/* Nav */
.tl__topnav{display:flex;align-items:center;gap:4px;margin:0 24px;}
.tl__topnav-item{display:inline-flex;align-items:center;gap:6px;padding:8px 16px;border-radius:10px;font-size:14px;font-weight:500;color:#475569;cursor:pointer;transition:all 200ms ease;border:none;background:none;}
.tl__topnav-item:hover{background:#F5F8FF;color:#4F7BFF;}
.tl__topnav-item--active{background:linear-gradient(135deg,rgba(79,123,255,.1),rgba(109,94,249,.08));color:#4F7BFF;font-weight:600;}

.tl__topbar-right{display:flex;align-items:center;gap:10px;margin-left:auto;}
.tl__user-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;cursor:pointer;}

/* Content */
.tl__content{flex:1;overflow-y:auto;display:flex;flex-direction:column;position:relative;padding-bottom:32px;}

/* 页面切换：缩放 + 淡入淡出（丝滑过渡） */
.page-enter-active,.page-leave-active{position:absolute;inset:0;transition:opacity .4s cubic-bezier(.22,1,.36,1),transform .4s cubic-bezier(.22,1,.36,1);}
.page-enter-from{opacity:0;transform:scale(.96) translateY(14px);}
.page-leave-to{opacity:0;transform:scale(.99);}
</style>
