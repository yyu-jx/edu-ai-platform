<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  LayoutDashboard, BookOpen,
  Users, Settings, Home,
  Sparkles,
  Moon, Sun,
} from '@lucide/vue'
import { menuItems, teacherInfo } from '../../../mock/workbench'

const router = useRouter()
const route = useRoute()
const isDark = ref(false)
const show = ref(false)

const currentRoute = computed(() => route.path)

const iconMap = {
  LayoutDashboard, BookOpen,
  Users, Settings, Home,
}

onMounted(() => {
  requestAnimationFrame(() => { show.value = true })
})

function navigate(r) { router.push(r) }
function toggleTheme() {
  isDark.value = !isDark.value
  document.documentElement.classList.toggle('dark', isDark.value)
}
</script>

<template>
  <aside class="sidebar" :class="{ 'sidebar--visible': show }">
    <!-- ① Brand -->
    <div class="sidebar__brand" :class="{ 'sidebar__brand--in': show }" @click="navigate('/teacher/workbench')">
      <div class="sidebar__logo">
        <Sparkles :size="22" />
      </div>
      <div class="sidebar__brand-text">
        <span class="sidebar__brand-name">智耘未来</span>
        <span class="sidebar__brand-sub">Teacher Workspace</span>
      </div>
    </div>

    <!-- ② Navigation -->
    <nav class="sidebar__nav" :class="{ 'sidebar__nav--in': show }">
      <ul class="sidebar__menu">
        <li v-for="(item, idx) in menuItems" :key="item.id" :style="{ transitionDelay: (120 + idx * 50) + 'ms' }">
          <button
            class="sidebar__item"
            :class="{ 'sidebar__item--active': currentRoute === item.route, 'sidebar__item--in': show }"
            @click="navigate(item.route)"
          >
            <span class="sidebar__item-icon">
              <component :is="iconMap[item.icon]" :size="20" />
            </span>
            <span class="sidebar__item-label">{{ item.label }}</span>
          </button>
        </li>
      </ul>

    </nav>

    <!-- ④ User Center -->
    <div class="sidebar__user" :class="{ 'sidebar__user--in': show }">
      <div class="sidebar__user-top">
        <div class="sidebar__user-avatar">{{ teacherInfo.name.charAt(0) }}</div>
        <div class="sidebar__user-info">
          <span class="sidebar__user-name">{{ teacherInfo.name }}</span>
          <span class="sidebar__user-dept">计算机学院</span>
        </div>
      </div>
      <div class="sidebar__user-actions">
        <button class="sidebar__user-btn" @click="toggleTheme">
          <Moon v-if="!isDark" :size="15" />
          <Sun v-else :size="15" />
          <span>{{ isDark ? '浅色模式' : '深色模式' }}</span>
        </button>
      </div>
      <div class="sidebar__version">v1.0.0</div>
    </div>
  </aside>
</template>

<style scoped>
.sidebar {
  width: 260px;
  height: 100vh;
  background: #FFFFFF;
  border-right: 1px solid #EEF2F7;
  display: flex;
  flex-direction: column;
  padding: 24px 16px;
  position: fixed;
  left: 0;
  top: 0;
  z-index: var(--z-sidebar);
  user-select: none;
  transform: translateX(-40px);
  opacity: 0;
  transition: transform 320ms ease-out, opacity 320ms ease-out;
}

.sidebar--visible {
  transform: translateX(0);
  opacity: 1;
}

/* ═══════════════════════════════════════════════════════
   ① Brand
   ═══════════════════════════════════════════════════════ */
.sidebar__brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 8px;
  border-radius: 18px;
  cursor: pointer;
  transition: background 200ms ease;
  opacity: 0;
  transform: translateY(6px);
}

.sidebar__brand--in {
  opacity: 1;
  transform: translateY(0);
  transition: all 280ms ease-out 60ms;
}

.sidebar__brand:hover {
  background: #F8FAFC;
}

.sidebar__logo {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  transition: transform 200ms ease;
}

.sidebar__brand:hover .sidebar__logo {
  transform: scale(1.05);
}

.sidebar__brand-text {
  display: flex;
  flex-direction: column;
  gap: 1px;
}

.sidebar__brand-name {
  font-size: 18px;
  font-weight: 600;
  color: #1E293B;
  letter-spacing: -0.03em;
  line-height: 1.2;
}

.sidebar__brand-sub {
  font-size: 13px;
  color: #94A3B8;
  font-weight: 400;
  line-height: 1.2;
}

/* ═══════════════════════════════════════════════════════
   ② Navigation
   ═══════════════════════════════════════════════════════ */
.sidebar__nav {
  flex: 1;
  margin-top: 24px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  opacity: 0;
}

.sidebar__nav--in {
  opacity: 1;
  transition: opacity 280ms ease-out 120ms;
}

.sidebar__menu {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sidebar__item {
  width: 100%;
  height: 48px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 16px;
  border-radius: 16px;
  font-size: 14px;
  font-weight: 500;
  color: #475569;
  cursor: pointer;
  transition: all 280ms cubic-bezier(0.23, 1, 0.32, 1);
  position: relative;
  opacity: 0;
  transform: translateX(-8px);
}

.sidebar__item--in {
  opacity: 1;
  transform: translateX(0);
}

.sidebar__item:hover {
  background: #F5F8FF;
  color: #4F7BFF;
  transform: translateX(2px);
}

.sidebar__item:hover .sidebar__item-icon {
  color: #4F7BFF;
  transform: rotate(-3deg);
}

.sidebar__item--active {
  background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
  color: #FFFFFF;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(79, 123, 255, 0.2);
}

.sidebar__item--active::before {
  content: '';
  position: absolute;
  left: -4px;
  top: 12px;
  bottom: 12px;
  width: 3px;
  background: linear-gradient(180deg, #4F7BFF, #6D5EF9);
  border-radius: 0 3px 3px 0;
  box-shadow: 0 0 8px rgba(79, 123, 255, 0.3);
}

.sidebar__item--active .sidebar__item-icon {
  color: #FFFFFF;
}

.sidebar__item--active:hover {
  background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
  color: #FFFFFF;
  transform: none;
}

.sidebar__item--active:hover .sidebar__item-icon {
  color: #FFFFFF;
  transform: none;
}

.sidebar__item-icon {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #64748B;
  transition: all 200ms ease;
}

.sidebar__item--active .sidebar__item-icon {
  color: #FFFFFF;
}

/* ═══════════════════════════════════════════════════════
   ③ User Center
   ═══════════════════════════════════════════════════════ */
.sidebar__user {
  margin-top: auto;
  background: #F8FAFC;
  border-radius: 18px;
  padding: 16px;
  opacity: 0;
}

.sidebar__user--in {
  opacity: 1;
  transition: opacity 280ms ease-out 650ms;
}

.sidebar__user-top {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.sidebar__user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 700;
  flex-shrink: 0;
  transition: transform 200ms ease;
  cursor: pointer;
}

.sidebar__user-avatar:hover {
  transform: scale(1.05);
}

.sidebar__user-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.sidebar__user-name {
  font-size: 13px;
  font-weight: 600;
  color: #1E293B;
  line-height: 1.3;
}

.sidebar__user-dept {
  font-size: 11px;
  color: #94A3B8;
  line-height: 1.3;
}

.sidebar__user-actions {
  display: flex;
  flex-direction: column;
  gap: 2px;
  margin-bottom: 8px;
}

.sidebar__user-btn {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  border-radius: 10px;
  font-size: 12px;
  color: #64748B;
  cursor: pointer;
  transition: all 180ms ease;
}

.sidebar__user-btn:hover {
  background: #EEF2FF;
  color: #4F7BFF;
}

.sidebar__version {
  font-size: 11px;
  color: #94A3B8;
  text-align: center;
  letter-spacing: 0.02em;
}
</style>
