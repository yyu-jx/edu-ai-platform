<script setup>

defineProps({
  icon: { type: [Object, Function], default: undefined },
  title: { type: String, default: undefined },
  description: { type: String, default: undefined },
})
</script>

<template>
  <div class="empty-state">
    <div class="empty-state__icon" v-if="icon">
      <component :is="icon" :size="40" />
    </div>
    <h3 class="empty-state__title">{{ title || '暂无数据' }}</h3>
    <p class="empty-state__desc">{{ description || '这里还没有内容' }}</p>
  </div>
</template>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-48) var(--space-24);
  text-align: center;
}

.empty-state__icon {
  width: 80px;
  height: 80px;
  border-radius: var(--radius-lg);
  background: var(--color-bg-alt);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-tertiary);
  margin-bottom: var(--space-20);
}

.empty-state__title {
  font-size: var(--font-size-md);
  font-weight: var(--font-weight-title);
  color: var(--color-text);
  margin-bottom: var(--space-8);
}

.empty-state__desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}
</style>
