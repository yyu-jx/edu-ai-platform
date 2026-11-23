<script setup>
import { MessageSquare, FileSearch, ClipboardList, Sparkles, TrendingUp, FolderOpen, Settings, Bot } from '@lucide/vue'
import { sidebarMenu } from '../../../mock/teachingWorkflowV2'

const icons = { MessageSquare, FileSearch, ClipboardList, Sparkles, TrendingUp, FolderOpen, Settings }
</script>

<template>
  <aside class="sb">
    <div class="sb__logo">
      <span class="sb__logo-icon"><ClipboardList :size="20" /></span>
      <span class="sb__logo-text">教学任务中心</span>
    </div>
    <nav class="sb__nav">
      <button v-for="m in sidebarMenu" :key="m.id" class="sb__item" :class="{'sb__item--active':m.active}">
        <component :is="icons[m.icon]" :size="18" /><span>{{ m.label }}</span>
      </button>
    </nav>
    <div class="sb__bottom">
      <div class="sb__ai">
        <span class="sb__ai-icon"><Bot :size="18" /></span>
        <div class="sb__ai-text"><span class="sb__ai-title">AI 助手</span><span class="sb__ai-sub">随时为您服务</span></div>
      </div>
      <div class="sb__user">
        <span class="sb__user-avatar">王</span>
        <div><span class="sb__user-name">王教授</span><span class="sb__user-role">数学系</span></div>
      </div>
    </div>
  </aside>
</template>

<style scoped>
.sb{width:220px;height:100vh;background:#FFFFFF;border-right:1px solid #EEF2F7;display:flex;flex-direction:column;position:fixed;left:0;top:0;z-index:100;padding:20px 12px;}
.sb__logo{display:flex;align-items:center;gap:10px;padding:8px 8px 20px;border-bottom:1px solid #EEF2F7;margin-bottom:12px;}
.sb__logo-icon{width:36px;height:36px;border-radius:10px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.sb__logo-text{font-size:15px;font-weight:700;color:#1d2129;}
.sb__nav{flex:1;display:flex;flex-direction:column;gap:2px;}
.sb__item{display:flex;align-items:center;gap:10px;width:100%;padding:10px 12px;border-radius:10px;font-size:14px;font-weight:500;color:#475569;cursor:pointer;transition:all 200ms ease;}
.sb__item:hover{background:#F5F8FF;color:#4F7BFF;}
.sb__item--active{background:linear-gradient(135deg,rgba(79,123,255,0.1),rgba(109,94,249,0.08));color:#4F7BFF;font-weight:600;}
.sb__bottom{border-top:1px solid #EEF2F7;padding-top:12px;display:flex;flex-direction:column;gap:8px;}
.sb__ai{display:flex;align-items:center;gap:10px;padding:10px 12px;background:#F5F8FF;border-radius:12px;cursor:pointer;}
.sb__ai-icon{width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.sb__ai-title{font-size:13px;font-weight:600;color:#1d2129;}.sb__ai-sub{font-size:11px;color:#94A3B8;}
.sb__user{display:flex;align-items:center;gap:10px;padding:8px 12px;}
.sb__user-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;}
.sb__user-name{font-size:13px;font-weight:600;color:#1d2129;}.sb__user-role{font-size:11px;color:#94A3B8;}
</style>
