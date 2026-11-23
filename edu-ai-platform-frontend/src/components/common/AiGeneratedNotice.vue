<template>
  <div class="ai-gen-notice">
    <span class="ai-gen-notice__icon">✦</span>
    <span>内容由AI生成，仅供参考</span>
  </div>
</template>

<script setup>
// 展示在 AI 生成内容之后的免责说明
// 用法：<AiGeneratedNotice />
</script>

<style scoped>
.ai-gen-notice {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 11px;
  line-height: 1.4;
  color: #94a3b8;
  background: rgba(148, 163, 184, 0.08);
  border: 1px solid #eef2f7;
  border-radius: 6px;
  padding: 2px 8px;
  user-select: none;
}
.ai-gen-notice__icon {
  font-size: 10px;
  opacity: 0.8;
}
</style>
