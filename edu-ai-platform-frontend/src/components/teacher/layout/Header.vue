<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, MessageSquare, Search, ChevronDown, User, Settings, LogOut } from '@lucide/vue'
import { teacherInfo } from '../../../mock/workbench'

const router = useRouter()
const showDropdown = ref(false)
const hasNotification = ref(true)

function toggleDropdown() { showDropdown.value = !showDropdown.value }
function handleAction(a) {
  showDropdown.value = false
  if (a === 'profile') router.push('/teacher/settings')
  else if (a === 'settings') router.push('/teacher/settings')
  else if (a === 'logout') console.log('Logout')
}
function onBlur() { setTimeout(() => { showDropdown.value = false }, 150) }
</script>

<template>
  <header class="header">
    <div class="header__left"><h1 class="header__title">教师工作台</h1></div>
    <div class="header__right">
      <button class="header__icon-btn" title="搜索"><Search :size="18" /></button>
      <button class="header__icon-btn" title="通知">
        <div class="header__icon-wrap" :class="{ 'header__icon-wrap--shake': hasNotification }">
          <Bell :size="18" /><span v-if="hasNotification" class="header__badge" />
        </div>
      </button>
      <button class="header__icon-btn" title="消息"><MessageSquare :size="18" /></button>
      <div class="header__user" @blur="onBlur">
        <button class="header__user-btn" @click="toggleDropdown">
          <div class="header__avatar">{{ teacherInfo.name.charAt(0) }}</div>
          <ChevronDown :size="14" class="header__chevron" :class="{ 'header__chevron--open': showDropdown }" />
        </button>
        <Transition name="dropdown">
          <div v-if="showDropdown" class="header__dropdown">
            <div class="header__dropdown-user">
              <div class="header__dropdown-avatar">{{ teacherInfo.name.charAt(0) }}</div>
              <div><div class="header__dropdown-name">{{ teacherInfo.name }}</div><div class="header__dropdown-role">{{ teacherInfo.title }}</div></div>
            </div>
            <div class="header__dropdown-divider" />
            <button class="header__dropdown-item" @click="handleAction('profile')"><User :size="16" /><span>个人中心</span></button>
            <button class="header__dropdown-item" @click="handleAction('settings')"><Settings :size="16" /><span>设置</span></button>
            <div class="header__dropdown-divider" />
            <button class="header__dropdown-item header__dropdown-item--danger" @click="handleAction('logout')"><LogOut :size="16" /><span>退出登录</span></button>
          </div>
        </Transition>
      </div>
    </div>
  </header>
</template>

<style scoped>
.header {
  height: var(--header-height); display: flex; align-items: center; justify-content: space-between;
  padding: 0 var(--space-32);
  background: rgba(255,255,255,0.64); backdrop-filter: blur(24px) saturate(180%);
  -webkit-backdrop-filter: blur(24px) saturate(180%);
  border-bottom: 1px solid rgba(0,0,0,0.04);
  position: sticky; top: 0; z-index: var(--z-header);
}
.header__title { font-size: var(--font-size-lg); font-weight: 600; color: var(--color-text); letter-spacing: -0.02em; }
.header__right { display: flex; align-items: center; gap: var(--space-4); }
.header__icon-btn {
  width: 40px; height: 40px; border-radius: var(--radius-md);
  display: flex; align-items: center; justify-content: center;
  color: var(--color-text-secondary); cursor: pointer; transition: all var(--transition-fast);
}
.header__icon-btn:hover { background: var(--color-bg-alt); color: var(--color-text); }
.header__icon-wrap { position: relative; }
.header__badge {
  position: absolute; top: -2px; right: -2px; width: 8px; height: 8px;
  border-radius: 50%; background: var(--color-danger); border: 2px solid rgba(255,255,255,0.9);
}
@keyframes bell-shake {
  0%,100%{transform:rotate(0)} 20%{transform:rotate(12deg)} 40%{transform:rotate(-10deg)} 60%{transform:rotate(6deg)} 80%{transform:rotate(-4deg)}
}
.header__icon-wrap--shake:hover { animation: bell-shake 0.5s ease-in-out; }
.header__user { position: relative; margin-left: var(--space-4); }
.header__user-btn { display: flex; align-items: center; gap: var(--space-6); padding: var(--space-4); border-radius: var(--radius-md); cursor: pointer; transition: background var(--transition-fast); }
.header__user-btn:hover { background: var(--color-bg-alt); }
.header__avatar {
  width: 36px; height: 36px; border-radius: 50%; background: var(--color-primary-gradient);
  color: #fff; display: flex; align-items: center; justify-content: center;
  font-size: var(--font-size-base); font-weight: 700; transition: transform var(--transition-fast);
}
.header__user-btn:hover .header__avatar { transform: scale(1.08); }
.header__chevron { color: var(--color-text-tertiary); transition: transform var(--transition-fast); }
.header__chevron--open { transform: rotate(180deg); }
.header__dropdown {
  position: absolute; top: calc(100% + 8px); right: 0; width: 220px;
  background: var(--color-card); border: 1px solid var(--color-border);
  border-radius: var(--radius-lg); box-shadow: var(--shadow-xl); padding: var(--space-8); z-index: var(--z-dropdown);
}
.header__dropdown-user { display: flex; align-items: center; gap: var(--space-10); padding: var(--space-8) var(--space-8) var(--space-10); }
.header__dropdown-avatar {
  width: 36px; height: 36px; border-radius: 50%; background: var(--color-primary-gradient);
  color: #fff; display: flex; align-items: center; justify-content: center; font-size: var(--font-size-sm); font-weight: 700;
}
.header__dropdown-name { font-size: var(--font-size-sm); font-weight: 600; color: var(--color-text); }
.header__dropdown-role { font-size: var(--font-size-xs); color: var(--color-text-tertiary); }
.header__dropdown-item {
  width: 100%; display: flex; align-items: center; gap: var(--space-10); padding: var(--space-10) var(--space-12);
  border-radius: var(--radius-md); font-size: var(--font-size-sm); color: var(--color-text);
  cursor: pointer; transition: all var(--transition-fast);
}
.header__dropdown-item:hover { background: var(--color-bg-alt); }
.header__dropdown-item--danger { color: var(--color-danger); }
.header__dropdown-item--danger:hover { background: var(--color-danger-light); }
.header__dropdown-divider { height: 1px; background: var(--color-border); margin: var(--space-4) 0; }
.dropdown-enter-active { transition: all 0.2s cubic-bezier(0.23,1,0.32,1); }
.dropdown-leave-active { transition: all 0.15s ease-in; }
.dropdown-enter-from { opacity:0; transform: translateY(-8px) scale(0.95); }
.dropdown-leave-to { opacity:0; transform: translateY(-4px) scale(0.97); }
</style>
