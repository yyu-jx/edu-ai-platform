<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { LayoutDashboard, BookOpen, Sparkles, Bot, Zap, Search, GraduationCap } from '@lucide/vue'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const show = ref(false)

const menuItems = [
  { id:'home', label:'首页', icon:'LayoutDashboard', route:'/student/dashboard' },
  { id:'tutor', label:'AI导师', icon:'Bot', route:'/student/ai-tutor' },
  { id:'practice', label:'任务列表', icon:'Zap', route:'/student/practice' },
  { id:'courses', label:'我的课程', icon:'BookOpen', route:'/student/courses' },
]

const iconMap = { LayoutDashboard, Bot, BookOpen, Zap }

onMounted(() => { requestAnimationFrame(() => { show.value = true }) })
</script>

<template>
  <div class="sl">
    <!-- Top Nav Bar -->
    <header class="sl__topbar" :class="{ 'sl__topbar--in': show }">
      <div class="sl__topbar-left">
        <span class="sl__logo"><GraduationCap :size="20"/></span>
        <span class="sl__brand">智耘未来</span>
        <span class="sl__brand-sub">学生端</span>
      </div>
      <nav class="sl__topnav">
        <button v-for="m in menuItems" :key="m.id" class="sl__topnav-item" :class="{'sl__topnav-item--active':route.path===m.route}" @click="router.push(m.route)">
          <component :is="iconMap[m.icon]" :size="16"/><span>{{ m.label }}</span>
        </button>
      </nav>
      <div class="sl__topbar-right">
        <div class="sl__search-mini"><Search :size="14" color="#94A3B8"/><input placeholder="搜索..." class="sl__search-mini-input"/></div>
        <span class="sl__user-avatar">{{ (authStore?.userName || '学').charAt(0) }}</span>
      </div>
    </header>

    <!-- Content -->
    <div class="sl__content">
      <router-view/>
    </div>

  </div>
</template>

<style scoped>
.sl{display:flex;flex-direction:column;height:100vh;overflow:hidden;background:#F7F9FC;}

/* Top Bar */
.sl__topbar{display:flex;align-items:center;height:64px;padding:0 24px;background:rgba(255,255,255,.8);backdrop-filter:blur(16px);-webkit-backdrop-filter:blur(16px);border-bottom:1px solid #EEF2F7;flex-shrink:0;z-index:100;opacity:0;transform:translateY(-8px);transition:all .3s ease-out;}
.sl__topbar--in{opacity:1;transform:translateY(0);}
.sl__topbar-left{display:flex;align-items:center;gap:8px;flex-shrink:0;}
.sl__logo{width:32px;height:32px;border-radius:8px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.sl__brand{font-size:16px;font-weight:700;color:#1d2129;}
.sl__brand-sub{font-size:10px;color:#94A3B8;background:#F1F5F9;padding:2px 6px;border-radius:4px;}

/* Nav */
.sl__topnav{display:flex;align-items:center;gap:4px;margin:0 24px;}
.sl__topnav-item{display:inline-flex;align-items:center;gap:6px;padding:8px 16px;border-radius:10px;font-size:14px;font-weight:500;color:#475569;cursor:pointer;transition:all 200ms ease;}
.sl__topnav-item:hover{background:#F5F8FF;color:#4F7BFF;}
.sl__topnav-item--active{background:linear-gradient(135deg,rgba(79,123,255,.1),rgba(109,94,249,.08));color:#4F7BFF;font-weight:600;}

.sl__topbar-right{display:flex;align-items:center;gap:10px;margin-left:auto;}
.sl__search-mini{display:flex;align-items:center;gap:6px;padding:6px 12px;border-radius:10px;background:#F8FAFC;border:1px solid #EEF2F7;}
.sl__search-mini-input{width:120px;border:none;background:none;font-size:12px;outline:none;}.sl__search-mini-input::placeholder{color:#CBD5E1;}
.sl__user-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;cursor:pointer;}

/* Content */
.sl__content{flex:1;overflow-y:auto;display:flex;flex-direction:column;padding-bottom:32px;}

</style>
