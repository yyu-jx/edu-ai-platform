<script setup>
defineProps({
  width: { type: String, default: undefined },
  height: { type: String, default: undefined },
  radius: { type: String, default: undefined },
  variant: { type: String, default: undefined },
})
</script>

<template>
  <div
    class="skeleton"
    :class="[`skeleton--${variant || 'text'}`]"
    :style="{
      width: width || '100%',
      height: height || '16px',
      borderRadius: radius || 'var(--radius-md)',
    }"
  />
</template>

<style scoped>
.skeleton {
  background: linear-gradient(
    90deg,
    var(--color-border) 25%,
    #E8EDF4 37%,
    var(--color-border) 63%
  );
  background-size: 400% 100%;
  animation: skeleton-shimmer 1.6s ease-in-out infinite;
}

.skeleton--text {
  height: 16px;
  border-radius: var(--radius-sm);
}

.skeleton--card {
  height: 120px;
  border-radius: var(--radius-lg);
}

.skeleton--circle {
  border-radius: var(--radius-full);
}

.skeleton--rect {
  border-radius: var(--radius-md);
}

@keyframes skeleton-shimmer {
  0% { background-position: 100% 50%; }
  100% { background-position: 0 50%; }
}
</style>
