<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '@/api/apiFetch'
import { useAuthStore } from '@/stores/auth'
import { errorTypeText } from '@/utils/errorType'
import { TrendingUp, Target, XCircle, ChevronRight, AlertTriangle, Brain } from '@lucide/vue'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'

const router = useRouter()
const authStore = useAuthStore()
const API_BASE = '/api'

/* 整体统计（GET /study/overview + /error/question 计算） */
const overviewStats = ref({ mastery: 0, accuracy: 0, wrongCount: 0 })

/* 薄弱知识点 — GET /weakests */
const weakPoints = ref([])

/* 错题 — GET /error/question */
const wrongQuestions = ref([])

/* AI 学情诊断 — GET /ai/student/diagnose */
const aiReport = ref('')

/* 能力维度雷达 — 部分来自 /study/overview */
const radarData = ref([
  { label:'概念理解', value:0, color:'#4F7BFF' },
  { label:'计算能力', value:0, color:'#6D5EF9' },
  { label:'逻辑推理', value:0, color:'#F6A623' },
  { label:'应用分析', value:0, color:'#FF5C6C' },
  { label:'综合创新', value:0, color:'#06B6D4' },
])

async function fetchProgress() {
  try {
    const uid = authStore.userId ?? 1
    const [overJson, weakJson, errJson, aiJson] = await Promise.all([
      apiFetch(`/study/overview?userId=${uid}`),
      apiFetch(`/weakests?userId=${uid}`),
      apiFetch(`/error/question?userId=${uid}`),
      apiFetch(`/ai/student/diagnose?studentId=${uid}`),
    ])
    const over = overJson.code === 1 ? overJson.data : null
    if (over) {
      overviewStats.value.mastery = Math.round(over.avgTotalProgress || 0)
      overviewStats.value.accuracy = Math.round(over.avgTaskScore || 0)
      radarData.value = [
        { label:'概念理解', value: Math.round(over.avgKnowledgeCoverRate || 0), color:'#4F7BFF' },
        { label:'计算能力', value: Math.round(over.avgTaskScore || 0), color:'#6D5EF9' },
        { label:'任务完成', value: Math.round(over.avgTaskCompletionRate || 0), color:'#F6A623' },
        { label:'互动参与', value: Math.round(Math.min(over.avgInteractionCount || 0, 100)), color:'#FF5C6C' },
        { label:'综合掌握', value: Math.round(over.avgTotalProgress || 0), color:'#06B6D4' },
      ]
    }
    const weak = weakJson.code === 1 ? weakJson.data : []
    weakPoints.value = (Array.isArray(weak) ? weak : []).map(w => ({
      name: w.knowledgeName || '知识点',
      errorRate: Math.round(w.errorRate || 0),
      scene: '知识点',
      count: Math.round((w.errorRate || 0) / 5),
    }))
    const errList = errJson.code === 1 ? (errJson.data || []) : []
    wrongQuestions.value = (Array.isArray(errList) ? errList : []).map(w => ({
      id: w.questionId,
      title: w.questionContent || '错题',
      course: w.sourceTaskName || '课程',
      type: errorTypeText(w.errorType) || '错误',
      courseColor: '#4F7BFF',
    }))
    overviewStats.value.wrongCount = wrongQuestions.value.length
    if (aiJson.code === 1 && aiJson.data) aiReport.value = aiJson.data
  } catch (e) {
    console.error('[Progress] 学习进度加载失败:', e)
  }
}

onMounted(fetchProgress)
</script>

<template>
  <div class="sp">
    <!-- Stats -->
    <div class="sp__stats">
      <div class="sp__stat"><span class="sp__stat-icon" style="background:#4F7BFF14;color:#4F7BFF"><TrendingUp :size="20"/></span><div class="sp__stat-val">{{ overviewStats.mastery }}<span class="sp__suf">%</span></div><div class="sp__stat-label">整体掌握度</div><div class="sp__stat-sub">全部课程平均</div></div>
      <div class="sp__stat"><span class="sp__stat-icon" style="background:#6D5EF914;color:#6D5EF9"><Target :size="20"/></span><div class="sp__stat-val">{{ overviewStats.accuracy }}<span class="sp__suf">%</span></div><div class="sp__stat-label">答题准确率</div><div class="sp__stat-sub">平均作业得分率</div></div>
      <div class="sp__stat"><span class="sp__stat-icon" style="background:#FF5C6C14;color:#FF5C6C"><XCircle :size="20"/></span><div class="sp__stat-val">{{ overviewStats.wrongCount }}<span class="sp__suf">题</span></div><div class="sp__stat-label">错题总数</div><div class="sp__stat-sub">累计错题记录</div></div>
    </div>

    <!-- Grid -->
    <div class="sp__grid">
      <!-- 能力维度雷达图 -->
      <div class="sp__card">
        <h3>🎯 能力维度分析</h3>
        <div class="sp__radar">
          <svg viewBox="0 0 240 240" class="sp__radar-svg">
            <!-- Grid pentagons -->
            <polygon v-for="lvl in [1,2,3,4]" :key="lvl" :points="radarData.map((_,i)=>{
              const angle = (i*72 - 90) * Math.PI / 180
              const r = 25 + lvl*22
              return `${120 + r*Math.cos(angle)},${120 + r*Math.sin(angle)}`
            }).join(' ')" fill="none" stroke="#EEF2F7" stroke-width="1"/>
            <!-- Axes -->
            <line v-for="(_,i) in radarData" :key="i" :x1="120" :y1="120" :x2="120 + 105 * Math.cos((i*72 - 90) * Math.PI / 180)" :y2="120 + 105 * Math.sin((i*72 - 90) * Math.PI / 180)" stroke="#EEF2F7" stroke-width="1"/>
            <!-- Data polygon -->
            <polygon :points="radarData.map((d,i)=>{
              const angle = (i*72 - 90) * Math.PI / 180
              const r = 25 + d.value/100 * 88
              return `${120 + r*Math.cos(angle)},${120 + r*Math.sin(angle)}`
            }).join(' ')" fill="rgba(79,123,255,.12)" stroke="#4F7BFF" stroke-width="2"/>
            <!-- Labels -->
            <text v-for="(d,i) in radarData" :key="d.label" :x="120 + 115 * Math.cos((i*72 - 90) * Math.PI / 180)" :y="120 + 115 * Math.sin((i*72 - 90) * Math.PI / 180)" text-anchor="middle" dominant-baseline="middle" font-size="11" fill="#64748B">{{ d.label }}</text>
            <!-- Values -->
            <text v-for="(d,i) in radarData" :key="'v'+i" :x="120 + (25 + d.value/100 * 88) * Math.cos((i*72 - 90) * Math.PI / 180)" :y="120 + (25 + d.value/100 * 88) * Math.sin((i*72 - 90) * Math.PI / 180)" text-anchor="middle" dominant-baseline="middle" font-size="10" font-weight="700" :fill="d.color">{{ d.value }}%</text>
          </svg>
        </div>
      </div>

      <!-- 薄弱知识点 Top5 -->
      <div class="sp__card">
        <h3><AlertTriangle :size="16" color="#F6A623"/> 薄弱知识点 Top5</h3>
        <div class="sp__weak">
          <div v-if="!weakPoints.length" class="sp__empty">🎉 暂无薄弱知识点，继续保持</div>
          <div v-for="(w,i) in weakPoints" :key="w.name" class="sp__weak-item">
            <span class="sp__weak-rank" :class="i===0?'sp__weak-rank--top':''">{{ i+1 }}</span>
            <div class="sp__weak-body">
              <div class="sp__weak-name">{{ w.name }}</div>
              <div class="sp__weak-meta">错误率{{ w.errorRate }}% · {{ w.scene }} · {{ w.count }}题</div>
            </div>
            <div class="sp__weak-bar"><div class="sp__weak-fill" :style="{width:w.errorRate+'%',background:w.errorRate>=60?'#FF5C6C':'#F6A623'}"/></div>
          </div>
        </div>
      </div>

      <!-- 错题集 -->
      <div class="sp__card">
        <h3>📝 错题集</h3>
        <div class="sp__wrong">
          <div v-if="!wrongQuestions.length" class="sp__empty">✅ 暂无错题记录</div>
          <div v-for="w in wrongQuestions" :key="w.id" class="sp__wrong-item">
            <span class="sp__wrong-dot" :style="{background:w.courseColor}"/>
            <div class="sp__wrong-body">
              <div class="sp__wrong-title">{{ w.title }}</div>
              <div class="sp__wrong-meta">{{ w.course }} · {{ w.type }}</div>
            </div>
            <button class="sp__wrong-btn" @click="router.push('/student/practice')">复习 <ChevronRight :size="12"/></button>
          </div>
        </div>
      </div>

      <!-- AI 学情诊断 -->
      <div class="sp__card sp__card--ai">
        <div class="sp__ai-hd"><Brain :size="18" color="#4F7BFF"/><h3>AI 学情诊断报告</h3></div>
        <div v-if="aiReport" class="sp__ai-text"><MarkdownContent :content="aiReport"/></div>
        <AiGeneratedNotice v-if="aiReport"/>
        <p v-else class="sp__ai-text">暂无诊断数据，先完成一些练习后再来看看吧。</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sp{display:flex;flex-direction:column;gap:20px;max-width:1200px;margin:0 auto;width:100%;padding-bottom:60px;}

.sp__stats{display:grid;grid-template-columns:repeat(3,1fr);gap:16px;}
.sp__stat{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:18px 20px;box-shadow:0 8px 30px rgba(15,23,42,.05);display:flex;align-items:flex-start;gap:12px;transition:all 250ms ease;}
.sp__stat:hover{transform:translateY(-4px);box-shadow:0 16px 40px rgba(15,23,42,.1);}
.sp__stat-icon{width:40px;height:40px;border-radius:12px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.sp__stat-val{font-size:26px;font-weight:700;color:#1d2129;white-space:nowrap;}.sp__suf{font-size:14px;color:#94A3B8;white-space:nowrap;}
.sp__stat-label{font-size:13px;color:#64748B;}.sp__stat-sub{font-size:11px;color:#94A3B8;}

.sp__grid{display:grid;grid-template-columns:1fr 1fr;gap:20px;}
.sp__card{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:24px;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.sp__card h3{font-size:16px;font-weight:700;color:#1d2129;margin-bottom:16px;display:flex;align-items:center;gap:6px;}
.sp__card--ai{background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-color:#DFE8FF;}

/* Radar */
.sp__radar{display:flex;justify-content:center;padding:10px 0;}
.sp__radar-svg{width:240px;height:240px;}

/* Weak */
.sp__weak{display:flex;flex-direction:column;gap:10px;}
.sp__empty{padding:30px 0;text-align:center;font-size:13px;color:#94A3B8;}
.sp__weak-item{display:flex;align-items:center;gap:10px;}
.sp__weak-rank{width:24px;height:24px;border-radius:50%;background:#F1F5F9;color:#64748B;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;flex-shrink:0;}
.sp__weak-rank--top{background:#FFF0F2;color:#FF5C6C;}
.sp__weak-body{width:130px;flex-shrink:0;}.sp__weak-name{font-size:13px;font-weight:600;color:#1d2129;}.sp__weak-meta{font-size:10px;color:#94A3B8;}
.sp__weak-bar{flex:1;height:6px;background:#EEF2F7;border-radius:3px;overflow:hidden;}
.sp__weak-fill{height:100%;border-radius:3px;transition:width 1s ease;}

/* Filters */
.sp__filters{display:flex;gap:6px;margin-bottom:14px;flex-wrap:wrap;}
.sp__filter{padding:5px 12px;border-radius:20px;font-size:12px;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.sp__filter:hover{background:#EEF2FF;color:#4F7BFF;}.sp__filter--active{background:#4F7BFF;color:#FFFFFF;border-color:#4F7BFF;}

/* Wrong */
.sp__wrong{display:flex;flex-direction:column;gap:6px;}
.sp__wrong-item{display:flex;align-items:center;gap:10px;padding:10px 0;border-bottom:1px solid #F1F5F9;}
.sp__wrong-dot{width:6px;height:6px;border-radius:50%;flex-shrink:0;}
.sp__wrong-body{flex:1;min-width:0;}.sp__wrong-title{font-size:12px;color:#475569;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}.sp__wrong-meta{font-size:11px;color:#94A3B8;}
.sp__wrong-btn{display:inline-flex;align-items:center;gap:3px;padding:4px 10px;border-radius:6px;font-size:11px;color:#4F7BFF;cursor:pointer;transition:all 200ms ease;}
.sp__wrong-btn:hover{background:#EEF2FF;}

/* AI */
.sp__ai-hd{display:flex;align-items:center;gap:8px;margin-bottom:12px;}
.sp__ai-hd h3{font-size:16px;font-weight:700;color:#1d2129;margin:0;}
.sp__ai-text{font-size:14px;color:#475569;line-height:1.7;margin-bottom:14px;}
.sp__ai-text strong{color:#1d2129;}
.sp__ai-sugs{display:flex;flex-direction:column;gap:6px;margin-bottom:14px;}
.sp__ai-sug{font-size:13px;color:#4F7BFF;display:flex;align-items:center;gap:6px;}
.sp__ai-btn{display:inline-flex;align-items:center;gap:4px;padding:10px 20px;border-radius:12px;font-size:13px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;cursor:pointer;transition:all 200ms ease;}
.sp__ai-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}
@media(max-width:900px){.sp__grid{grid-template-columns:1fr}.sp__stats{grid-template-columns:repeat(2,1fr)}}
</style>
