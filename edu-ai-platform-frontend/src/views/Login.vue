<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Eye, EyeOff, Sparkles, GraduationCap, UserCheck } from '@lucide/vue'

const router = useRouter()
const role = ref('teacher')
const email = ref('')
const password = ref('')
const showPassword = ref(false)
const loading = ref(false)

function handleLogin() {
  if (!email.value || !password.value) return
  loading.value = true
  setTimeout(() => {
    loading.value = false
    if (role.value === 'teacher') {
      router.push('/teacher/workbench')
    } else {
      router.push('/student/dashboard')
    }
  }, 800)
}
</script>

<template>
  <div class="login">
    <!-- Background -->
    <div class="login__bg">
      <div class="login__orb login__orb--1" />
      <div class="login__orb login__orb--2" />
      <div class="login__orb login__orb--3" />
    </div>

    <!-- Card -->
    <div class="login__card">
      <!-- Brand -->
      <div class="login__brand">
        <div class="login__logo"><Sparkles :size="24" /></div>
        <h1 class="login__brand-name">智耘未来</h1>
        <p class="login__brand-sub">学科垂类大模型智能教学系统</p>
      </div>

      <!-- Role Toggle -->
      <div class="login__roles">
        <button
          class="login__role"
          :class="{ 'login__role--active': role === 'teacher' }"
          @click="role = 'teacher'"
        >
          <UserCheck :size="18" />
          <span>教师端</span>
        </button>
        <button
          class="login__role"
          :class="{ 'login__role--active': role === 'student' }"
          @click="role = 'student'"
        >
          <GraduationCap :size="18" />
          <span>学生端</span>
        </button>
      </div>

      <!-- Form -->
      <form class="login__form" @submit.prevent="handleLogin">
        <div class="login__field">
          <label>邮箱</label>
          <input
            v-model="email"
            type="email"
            placeholder="请输入邮箱地址"
            class="login__input"
          />
        </div>
        <div class="login__field">
          <label>密码</label>
          <div class="login__pw">
            <input
              v-model="password"
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入密码"
              class="login__input"
            />
            <button type="button" class="login__pw-toggle" @click="showPassword = !showPassword">
              <EyeOff v-if="showPassword" :size="18" />
              <Eye v-else :size="18" />
            </button>
          </div>
        </div>

        <div class="login__options">
          <label class="login__remember"><input type="checkbox" /> 记住我</label>
          <a href="#" class="login__forgot">忘记密码？</a>
        </div>

        <button type="submit" class="login__btn" :disabled="loading">
          <span v-if="loading" class="login__spinner" />
          <span v-else>{{ role === 'teacher' ? '教师登录' : '学生登录' }}</span>
        </button>
      </form>

      <!-- Footer -->
      <p class="login__footer">
        还没有账号？<a href="#">联系管理员注册</a>
      </p>
    </div>
  </div>
</template>

<style scoped>
.login {
  width: 100vw; height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #F0F4FF 0%, #F5F3FF 40%, #EEF5FF 100%);
  position: relative; overflow: hidden;
}
.login__bg { position: absolute; inset: 0; pointer-events: none; }
.login__orb { position: absolute; border-radius: 50%; filter: blur(80px); }
.login__orb--1 { width: 400px; height: 400px; background: rgba(79,123,255,.08); top: -100px; right: -80px; }
.login__orb--2 { width: 300px; height: 300px; background: rgba(109,94,249,.06); bottom: -60px; left: -60px; }
.login__orb--3 { width: 200px; height: 200px; background: rgba(36,194,106,.05); top: 40%; left: 60%; }

.login__card {
  position: relative; z-index: 1;
  width: 420px; background: rgba(255,255,255,.88);
  backdrop-filter: blur(24px); -webkit-backdrop-filter: blur(24px);
  border-radius: 28px; border: 1px solid rgba(255,255,255,.6);
  box-shadow: 0 24px 80px rgba(15,23,42,.08);
  padding: 40px 36px;
}
.login__brand { text-align: center; margin-bottom: 28px; }
.login__logo {
  width: 52px; height: 52px; border-radius: 16px;
  background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
  color: #fff; display: flex; align-items: center; justify-content: center;
  margin: 0 auto 12px;
}
.login__brand-name { font-size: 24px; font-weight: 700; color: #1d2129; letter-spacing: -.03em; }
.login__brand-sub { font-size: 13px; color: #94A3B8; margin-top: 4px; }

.login__roles { display: flex; gap: 8px; margin-bottom: 24px; padding: 4px; background: #F1F5F9; border-radius: 14px; }
.login__role { flex: 1; display: flex; align-items: center; justify-content: center; gap: 8px; padding: 10px; border-radius: 11px; font-size: 14px; font-weight: 500; color: #64748B; cursor: pointer; transition: all 200ms ease; }
.login__role--active { background: #FFFFFF; color: #4F7BFF; font-weight: 600; box-shadow: 0 1px 3px rgba(0,0,0,.06); }

.login__form { display: flex; flex-direction: column; gap: 16px; }
.login__field label { display: block; font-size: 13px; font-weight: 600; color: #475569; margin-bottom: 6px; }
.login__input { width: 100%; padding: 11px 14px; border-radius: 12px; border: 1px solid #EEF2F7; font-size: 14px; color: #1d2129; outline: none; background: #F8FAFC; transition: all 200ms ease; }
.login__input:focus { border-color: #4F7BFF; background: #FFFFFF; box-shadow: 0 0 0 3px rgba(79,123,255,.06); }
.login__input::placeholder { color: #CBD5E1; }
.login__pw { position: relative; }
.login__pw-toggle { position: absolute; right: 12px; top: 50%; transform: translateY(-50%); color: #94A3B8; cursor: pointer; padding: 4px; border-radius: 6px; transition: all 150ms ease; }
.login__pw-toggle:hover { color: #475569; background: #EEF2F7; }

.login__options { display: flex; align-items: center; justify-content: space-between; font-size: 13px; }
.login__remember { display: flex; align-items: center; gap: 6px; color: #64748B; cursor: pointer; }
.login__remember input { accent-color: #4F7BFF; }
.login__forgot { color: #4F7BFF; font-weight: 500; text-decoration: none; }
.login__forgot:hover { text-decoration: underline; }

.login__btn {
  width: 100%; padding: 13px; border-radius: 14px;
  background: linear-gradient(135deg, #4F7BFF, #6D5EF9); color: #fff;
  font-size: 15px; font-weight: 600; cursor: pointer; transition: all 200ms ease;
  display: flex; align-items: center; justify-content: center; margin-top: 4px;
}
.login__btn:hover { box-shadow: 0 8px 24px rgba(79,123,255,.3); transform: scale(1.01); }
.login__btn:disabled { opacity: .6; cursor: not-allowed; transform: none; box-shadow: none; }
.login__spinner { width: 20px; height: 20px; border: 2px solid rgba(255,255,255,.3); border-top-color: #fff; border-radius: 50%; animation: spin .6s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }

.login__footer { text-align: center; margin-top: 20px; font-size: 13px; color: #94A3B8; }
.login__footer a { color: #4F7BFF; font-weight: 500; text-decoration: none; }
.login__footer a:hover { text-decoration: underline; }
</style>
