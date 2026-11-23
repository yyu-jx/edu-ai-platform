<script setup>
import { ref, onMounted, watch, shallowRef } from 'vue'
import * as echarts from 'echarts'
import { ChevronDown } from '@lucide/vue'

const props = defineProps({
  data: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})
const container = ref()
const instance = shallowRef(null)

function init() {
  if (!container.value || !props.data.length) return
  instance.value?.dispose()
  const inst = echarts.init(container.value)
  inst.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255,255,255,0.92)',
      borderColor: '#EDF2F7',
      borderRadius: 12,
      padding: [10, 14],
      textStyle: { color: '#1E293B', fontSize: 13 },
      extraCssText: 'backdrop-filter:blur(20px);box-shadow:0 8px 32px rgba(30,41,59,0.08);',
      formatter: (p) => `<div style="display:flex;flex-direction:column;gap:4px;"><span style="font-size:12px;color:#64748B;">${p[0].name}</span><span style="font-size:22px;font-weight:700;color:#1E293B;">${p[0].value}%</span></div>`,
    },
    grid: { top: 16, right: 16, bottom: 8, left: 16, containLabel: true },
    xAxis: {
      type: 'category', data: props.data.map(d => d.label),
      axisLine: { show: false }, axisTick: { show: false },
      axisLabel: { color: '#94A3B8', fontSize: 11, margin: 10 },
    },
    yAxis: {
      type: 'value', min: 0, max: 100,
      splitLine: { lineStyle: { color: '#EDF2F7', type: 'dashed' } },
      axisLabel: { color: '#94A3B8', fontSize: 11, formatter: '{value}%' },
    },
    series: [{
      type: 'line', data: props.data.map(d => d.value), smooth: true,
      symbol: 'circle', symbolSize: 6, showSymbol: true,
      lineStyle: { width: 2.5, color: new echarts.graphic.LinearGradient(0,0,1,0, [{offset:0,color:'#3b7fff'},{offset:1,color:'#637aff'}]), cap: 'round' },
      itemStyle: { color: '#3b7fff', borderColor: '#fff', borderWidth: 2 },
      areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1, [{offset:0,color:'rgba(59,127,255,0.12)'},{offset:1,color:'rgba(59,127,255,0.0)'}]) },
      animationDuration: 1400, animationEasing: 'cubicOut',
    }],
  })
  instance.value = inst
}

onMounted(init)
watch(() => [props.data, props.loading], () => { if (!props.loading) setTimeout(init, 80) })
</script>

<template>
  <div class="trend">
    <div class="trend__header">
      <h3 class="trend__title">作业提交率趋势</h3>
      <div class="trend__select">
        <span>近 7 天</span>
        <ChevronDown :size="14" />
      </div>
    </div>
    <div v-if="loading" class="trend__sk" />
    <div v-else ref="container" class="trend__chart" />
    <router-link to="/teacher/assignments" class="trend__link">前往任务中心 →</router-link>
  </div>
</template>

<style scoped>
.trend {
  background: #FFFFFF; border: 1px solid var(--color-border);
  border-radius: 12px; padding: 24px 20px;
}
.trend__header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.trend__title { font-size: 20px; font-weight: 600; color: #1d2129; }
.trend__select {
  display: flex; align-items: center; gap: 6px;
  font-size: 13px; color: var(--color-text-secondary);
  padding: 6px 12px; border-radius: 8px;
  background: #FFFFFF; border: 1px solid var(--color-border);
  cursor: pointer; transition: all 200ms ease;
}
.trend__select:hover { border-color: #3b7fff; }
.trend__chart { width: 100%; height: 200px; }
.trend__sk {
  height: 200px;
  background: linear-gradient(90deg, var(--color-border) 25%, #E8EDF4 37%, var(--color-border) 63%);
  background-size: 400% 100%; animation: shim 1.6s infinite; border-radius: var(--radius-md);
}
.trend__link {
  display: block; text-align: center; margin-top: 16px; padding-top: 16px;
  border-top: 1px solid var(--color-border);
  font-size: 14px; color: #3b7fff; text-decoration: none; font-weight: 500;
}
.trend__link:hover { text-decoration: underline; }
@keyframes shim { 0% { background-position: 100% 50%; } 100% { background-position: 0 50%; } }
</style>
