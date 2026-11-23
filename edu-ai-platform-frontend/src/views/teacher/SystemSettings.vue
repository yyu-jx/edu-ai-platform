<script setup>
import { User, Lock, Bell, Save } from '@lucide/vue'
</script>

<template>
  <div class="ss">
    <h1 class="ss__title">系统设置</h1>

    <!-- Profile -->
    <div class="ss__card">
      <h2><User :size="18"/> 个人资料</h2>
      <div class="ss__avatar-row"><span class="ss__avatar">王</span><div><button class="ss__btn-outline">更换头像</button></div></div>
      <div class="ss__row"><label>姓名</label><input value="王慧" class="ss__input"/></div>
      <div class="ss__row"><label>职称</label><input value="教授" class="ss__input"/></div>
      <div class="ss__row"><label>院系</label><input value="数学与计算机学院" class="ss__input"/></div>
      <div class="ss__row"><label>邮箱</label><input value="wanghui@edu.cn" class="ss__input"/></div>
      <button class="ss__btn-primary"><Save :size="14"/> 保存修改</button>
    </div>

    <!-- Password -->
    <div class="ss__card">
      <h2><Lock :size="18"/> 修改密码</h2>
      <div class="ss__row"><label>当前密码</label><input type="password" placeholder="输入当前密码" class="ss__input"/></div>
      <div class="ss__row"><label>新密码</label><input type="password" placeholder="输入新密码" class="ss__input"/></div>
      <div class="ss__row"><label>确认密码</label><input type="password" placeholder="再次输入新密码" class="ss__input"/></div>
      <button class="ss__btn-primary"><Save :size="14"/> 更新密码</button>
    </div>

    <!-- Notifications -->
    <div class="ss__card">
      <h2><Bell :size="18"/> 通知偏好</h2>
      <div class="ss__toggle-row"><div><strong>学生提问通知</strong><span class="ss__sub">学生提交新问题时提醒</span></div><label class="ss__toggle"><input type="checkbox" checked/><span class="ss__toggle-slider"/></label></div>
      <div class="ss__toggle-row"><div><strong>作业提交通知</strong><span class="ss__sub">学生提交作业时提醒</span></div><label class="ss__toggle"><input type="checkbox" checked/><span class="ss__toggle-slider"/></label></div>
      <div class="ss__toggle-row"><div><strong>AI分析完成通知</strong><span class="ss__sub">AI生成分析报告时提醒</span></div><label class="ss__toggle"><input type="checkbox"/><span class="ss__toggle-slider"/></label></div>
      <div class="ss__toggle-row"><div><strong>系统更新通知</strong><span class="ss__sub">平台更新时提醒</span></div><label class="ss__toggle"><input type="checkbox"/><span class="ss__toggle-slider"/></label></div>
    </div>
  </div>
</template>

<style scoped>
.ss{display:flex;flex-direction:column;gap:20px;max-width:800px;margin:0 auto;width:100%;padding-bottom:40px;}
.ss__title{font-size:24px;font-weight:700;color:#1d2129;}

.ss__card{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:28px;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.ss__card h2{display:flex;align-items:center;gap:8px;font-size:18px;font-weight:700;color:#1d2129;margin-bottom:24px;}

.ss__avatar-row{display:flex;align-items:center;gap:16px;margin-bottom:20px;}
.ss__avatar{width:56px;height:56px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:20px;font-weight:700;}
.ss__btn-outline{font-size:13px;padding:6px 14px;border-radius:8px;border:1px solid #EEF2F7;background:#FFFFFF;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.ss__btn-outline:hover{background:#F8FAFC;color:#4F7BFF;border-color:#4F7BFF;}

.ss__row{display:flex;align-items:center;gap:16px;margin-bottom:14px;}
.ss__row label{width:80px;font-size:13px;font-weight:600;color:#64748B;flex-shrink:0;}
.ss__input{flex:1;max-width:320px;padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:14px;color:#1d2129;outline:none;}
.ss__input:focus{border-color:#4F7BFF;}
.ss__input::placeholder{color:#CBD5E1;}

.ss__btn-primary{display:inline-flex;align-items:center;gap:6px;padding:10px 24px;border-radius:12px;font-size:14px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;cursor:pointer;transition:all 200ms ease;margin-top:12px;}
.ss__btn-primary:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}

.ss__toggle-row{display:flex;align-items:center;justify-content:space-between;padding:12px 0;border-bottom:1px solid #F1F5F9;}
.ss__toggle-row strong{font-size:14px;color:#1d2129;}
.ss__sub{display:block;font-size:12px;color:#94A3B8;margin-top:2px;}

.ss__toggle{position:relative;width:44px;height:24px;cursor:pointer;}
.ss__toggle input{opacity:0;width:0;height:0;}
.ss__toggle-slider{position:absolute;inset:0;background:#E2E8F0;border-radius:24px;transition:all 200ms ease;}
.ss__toggle-slider::before{content:'';position:absolute;width:18px;height:18px;left:3px;bottom:3px;background:#FFFFFF;border-radius:50%;transition:all 200ms ease;}
.ss__toggle input:checked+.ss__toggle-slider{background:#4F7BFF;}
.ss__toggle input:checked+.ss__toggle-slider::before{transform:translateX(20px);}
</style>
