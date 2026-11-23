<script setup>
import { useRouter } from 'vue-router'
import { ArrowLeft, Sparkles } from '@lucide/vue'

const router = useRouter()
</script>

<template>
  <div class="coming-soon">
    <div class="coming-soon__content">
      <div class="coming-soon__icon">
        <Sparkles :size="48" />
      </div>
      <h1 class="coming-soon__title">功能即将上线</h1>
      <p class="coming-soon__desc">
        我们正在努力开发中<br />
        敬请期待
      </p>
      <button class="coming-soon__btn" @click="router.push('/teacher/workbench')">
        <ArrowLeft :size="18" />
        <span>返回工作台</span>
      </button>
    </div>
    <!-- 背景装饰 -->
    <div class="coming-soon__bg">
      <div class="coming-soon__orb coming-soon__orb--1"></div>
      <div class="coming-soon__orb coming-soon__orb--2"></div>
      <div class="coming-soon__orb coming-soon__orb--3"></div>
    </div>
  </div>
</template>

<style scoped>
.coming-soon {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100%;
  position: relative;
  overflow: hidden;
}

.coming-soon__bg {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.coming-soon__orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.12;
}

.coming-soon__orb--1 {
  width: 400px;
  height: 400px;
  background: var(--color-primary);
  top: -100px;
  right: -100px;
  animation: float 8s ease-in-out infinite;
}

.coming-soon__orb--2 {
  width: 300px;
  height: 300px;
  background: var(--color-secondary);
  bottom: -80px;
  left: -80px;
  animation: float 6s ease-in-out infinite reverse;
}

.coming-soon__orb--3 {
  width: 200px;
  height: 200px;
  background: var(--color-success);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: float 7s ease-in-out infinite 2s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, -20px); }
}

@keyframes float-reverse {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-15px, 15px); }
}

.coming-soon__content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: var(--space-48);
}

.coming-soon__icon {
  width: 96px;
  height: 96px;
  border-radius: var(--radius-xl);
  background: var(--color-primary-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin: 0 auto var(--space-32);
  box-shadow: var(--shadow-lg);
  animation: float 4s ease-in-out infinite;
}

.coming-soon__title {
  font-size: var(--font-size-2xl);
  font-weight: var(--font-weight-title);
  color: var(--color-text);
  margin-bottom: var(--space-12);
}

.coming-soon__desc {
  font-size: var(--font-size-md);
  color: var(--color-text-secondary);
  line-height: var(--line-height-relaxed);
  margin-bottom: var(--space-32);
}

.coming-soon__btn {
  display: inline-flex;
  align-items: center;
  gap: var(--space-8);
  padding: var(--space-12) var(--space-24);
  border-radius: var(--radius-btn);
  background: var(--color-primary-gradient);
  color: #fff;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-body);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.coming-soon__btn:hover {
  transform: scale(1.03);
  box-shadow: var(--shadow-md);
}
</style>
