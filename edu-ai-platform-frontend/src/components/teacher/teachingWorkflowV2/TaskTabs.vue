<script setup>

defineProps({
  tabs: { type: Array, default: () => [] },
  active: { type: String, default: '' },
})
const emit = defineEmits(["change"])
</script>

<template>
  <div class="tt">
    <button v-for="t in tabs" :key="t.key" class="tt__tab" :class="{'tt__tab--active':active===t.key}" @click="emit('change',t.key)">{{ t.label }}</button>
    <div class="tt__slider" :style="{transform:`translateX(${tabs.findIndex(t=>t.key===active)*100}%)`,width:`${100/tabs.length}%`}" />
  </div>
</template>

<style scoped>
.tt{display:flex;position:relative;gap:0;background:#F1F5F9;border-radius:14px;padding:4px;width:fit-content;}
.tt__tab{position:relative;z-index:1;padding:10px 22px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 300ms ease;}
.tt__tab--active{color:#1d2129;font-weight:600;}
.tt__slider{position:absolute;top:4px;left:0;height:calc(100% - 8px);background:#FFFFFF;border-radius:11px;box-shadow:0 1px 3px rgba(0,0,0,0.08);transition:transform 300ms cubic-bezier(0.23,1,0.32,1);}
</style>
