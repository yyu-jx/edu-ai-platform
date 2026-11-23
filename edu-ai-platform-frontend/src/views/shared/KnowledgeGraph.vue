<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { use } from 'echarts/core'
import { GraphChart } from 'echarts/charts'
import { TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import VChart from 'vue-echarts'
import { get } from '@/api/request'

use([GraphChart, TooltipComponent, LegendComponent, CanvasRenderer])

/** 关系类型 → 边颜色 */
const EDGE_COLORS = {
  PREREQUISITE_OF: '#f56c6c',
  IS_A: '#67c23a',
  HAS_A: '#409eff',
  SIMILAR_TO: '#e6a23c',
  APPLIED_IN: '#8b5cf6',
  DIFFERENTIATES_FROM: '#b88230',
  RELATED_TO: '#94a3b8',
}

/**
 * props:
 *  - nodes/edges: 传入则直接渲染这些数据（如课程过滤后的知识点图）；不传则拉取 /kdb/graph 全图
 *  - compact:     嵌入卡片时隐藏自带头部/详情面板，图表填满容器
 */
const props = defineProps({
  nodes: { type: Array, default: null },
  edges: { type: Array, default: null },
  compact: { type: Boolean, default: false },
})

const loading = ref(false)
const empty = ref(false)
const graph = ref({ nodes: [], edges: [] })
const selected = ref(null)

const option = computed(() => {
  const nodes = graph.value.nodes || []
  const edges = graph.value.edges || []
  const deg = {}
  edges.forEach(e => {
    deg[e.source] = (deg[e.source] || 0) + 1
    deg[e.target] = (deg[e.target] || 0) + 1
  })
  const maxDeg = Math.max(1, ...Object.values(deg))

  return {
    tooltip: {
      formatter: (p) => {
        if (p.dataType === 'edge') {
          const d = p.data
          return `${d.source} ─<b>${d.type}</b>→ ${d.target}`
        }
        return `<b>${p.data.name}</b><br/>${p.data.description || '暂无描述'}`
      },
    },
    legend: { data: Object.keys(EDGE_COLORS), bottom: 8, textStyle: { fontSize: 11 }, icon: 'circle' },
    series: [{
      type: 'graph',
      layout: 'force',
      roam: true,
      draggable: true,
      label: { show: true, position: 'bottom', formatter: '{b}', fontSize: 11, color: '#475569' },
      force: { repulsion: 300, gravity: 0.08, edgeLength: [80, 200] },
      lineStyle: { width: 2, curveness: 0.1 },
      emphasis: { focus: 'adjacency', lineStyle: { width: 4 } },
      data: nodes.map(n => ({
        id: n.id, name: n.name, description: n.description,
        value: deg[n.id] || 0,
        symbolSize: 28 + Math.min(28, (deg[n.id] || 0) * 6),
        itemStyle: { color: degreeColor(deg[n.id] || 0, maxDeg) },
      })),
      links: edges.map(e => ({
        source: e.source, target: e.target, type: e.type,
        lineStyle: { color: EDGE_COLORS[e.type] || EDGE_COLORS.RELATED_TO },
      })),
    }],
  }
})

const selectedEdges = computed(() => {
  if (!selected.value) return []
  const name = selected.value.name
  return (graph.value.edges || []).filter(e => e.source === name || e.target === name)
})

function degreeColor(d, max) {
  const t = max <= 1 ? 0 : d / max
  return `hsl(${200 - t * 140}, 70%, ${55 - t * 15}%)`
}

function onChartClick(params) {
  if (params.dataType === 'node' && params.data) selected.value = params.data
}

async function load() {
  loading.value = true
  empty.value = false
  try {
    if (Array.isArray(props.nodes) && Array.isArray(props.edges)) {
      graph.value = { nodes: props.nodes, edges: props.edges }
    } else {
      const data = await get('/kdb/graph')
      graph.value = data && Array.isArray(data.nodes) ? data : { nodes: [], edges: [] }
    }
    empty.value = !graph.value.nodes.length || !graph.value.edges.length
    selected.value = null
  } catch (e) {
    console.error('[KnowledgeGraph] 加载失败:', e)
    graph.value = { nodes: [], edges: [] }
    empty.value = true
  } finally {
    loading.value = false
  }
}

onMounted(load)
// 传入数据变化时重新渲染
watch(() => [props.nodes, props.edges], load)
</script>

<template>
  <div class="kg" :class="{ 'kg--compact': compact }">
    <div v-if="!compact" class="kg__hd">
      <div>
        <h2>🧠 知识图谱</h2>
        <p class="kg__sub">数据来源：Neo4j（{{ graph.nodes.length }} 节点 · {{ graph.edges.length }} 关系）</p>
      </div>
      <button class="kg__refresh" @click="load">刷新</button>
    </div>

    <div v-if="loading" class="kg__state">加载中…</div>
    <div v-else-if="empty" class="kg__state">暂无知识图谱数据，请先导入 Neo4j 数据。</div>
    <template v-else>
      <VChart class="kg__chart" :option="option" autoresize @click="onChartClick" />
      <div v-if="!compact && selected" class="kg__detail">
        <strong>{{ selected.name }}</strong>
        <p class="kg__detail-desc">{{ selected.description || '暂无描述' }}</p>
        <div class="kg__detail-edges">
          <span v-for="e in selectedEdges" :key="e.source + e.type + e.target" class="kg__edge"
                :style="{ color: EDGE_COLORS[e.type] || '#94a3b8' }">
            {{ e.source }} ─{{ e.type }}→ {{ e.target }}
          </span>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.kg { display: flex; flex-direction: column; gap: 12px; height: 100%; padding: 16px 24px; max-width: 1400px; margin: 0 auto; width: 100%; }
.kg__hd { display: flex; align-items: flex-start; justify-content: space-between; flex-shrink: 0; }
.kg__hd h2 { font-size: 18px; font-weight: 700; color: #1d2129; }
.kg__sub { font-size: 12px; color: #94a3b8; margin-top: 2px; }
.kg__refresh { padding: 7px 16px; border-radius: 10px; font-size: 12px; font-weight: 600; color: #fff; background: linear-gradient(135deg,#4F7BFF,#6D5EF9); border: none; cursor: pointer; }
.kg__chart { width: 100%; height: calc(100vh - 220px); background: #fff; border-radius: 16px; border: 1px solid #eef2f7; }
.kg__state { display: flex; align-items: center; justify-content: center; height: 320px; color: #94a3b8; font-size: 14px; }
.kg__detail { background: #f8fafc; border: 1px solid #eef2f7; border-radius: 12px; padding: 12px 16px; flex-shrink: 0; }
.kg__detail strong { font-size: 14px; color: #1d2129; }
.kg__detail-desc { font-size: 12px; color: #64748b; margin: 4px 0 8px; }
.kg__detail-edges { display: flex; flex-wrap: wrap; gap: 6px; }
.kg__edge { font-size: 11px; font-weight: 500; background: #fff; border: 1px solid #e2e8f0; border-radius: 6px; padding: 2px 8px; }

/* compact：嵌入卡片时填满容器，隐藏自带头部 */
.kg--compact { height: auto; flex: 1; min-height: 0; padding: 0 2px; max-width: none; margin: 0; }
/* 图表需要确定高度：flex 父容器里填充，auto 高度父容器（如学生端卡片）至少 340px，否则 ECharts 画布塌陷只剩底部边 */
.kg--compact .kg__chart { flex: 1; height: 340px; min-height: 340px; border-radius: 12px; }
.kg--compact .kg__state { height: 340px; }
</style>
