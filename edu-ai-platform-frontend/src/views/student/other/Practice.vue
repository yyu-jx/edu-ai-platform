<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '@/api/apiFetch'
import { useAuthStore } from '@/stores/auth'
import { errorTypeText } from '@/utils/errorType'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'

const router = useRouter()
import { Search, Sparkles, Bot, ChevronRight, X, Clock, Brain, Filter, CheckCircle2, Circle, ArrowUp } from '@lucide/vue'

const authStore = useAuthStore()
const API_BASE = '/api'

// ═══ 统计（GET /task/overview）═══
const stats = ref({ pending: 0, completed: 0, avgAccuracy: 0 })
const statCards = computed(() => [
  { label:'待完成任务', value:stats.value.pending, suffix:'个', trend:'', trendUp:true, icon:Circle, color:'#4F7BFF', bg:'#EEF2FF' },
  { label:'已完成任务', value:stats.value.completed, suffix:'个', trend:'', trendUp:true, icon:CheckCircle2, color:'#24C26A', bg:'#EAFBF1' },
  { label:'平均正确率', value:stats.value.avgAccuracy, suffix:'%', trend:'', trendUp:true, icon:ArrowUp, color:'#6D5EF9', bg:'#F0EEFF' },
])

// ═══ Tabs ═══
const activeTab = ref('tasks')

// ═══ 全部任务（GET /task）═══
const searchQuery = ref('')
const filterType = ref('')
const filterCourse = ref('')
const filterStatus = ref('')

const allTasks = ref([])

function mapTaskStatus(submit, task) {
  if (submit === 'passed' || submit === 'submitted') return 'completed'
  return 'pending'
}

async function fetchTasks() {
  try {
    const uid = authStore.userId ?? 1
    const [taskResp, overResp] = await Promise.all([
      fetch(`${API_BASE}/task?userId=${uid}&pageNum=1&pageSize=50`),
      fetch(`${API_BASE}/task/overview?userId=${uid}`),
    ])
    const taskJson = await taskResp.json()
    const raw = taskJson.code === 1 ? (taskJson.data?.content || taskJson.data || []) : []
    allTasks.value = (Array.isArray(raw) ? raw : []).map(t => ({
      id: t.taskId,
      title: t.title || '学习任务',
      course: t.courseName || '课程',
      from: ({ homework: '作业', exam: '测试', practice: '练习' }[t.type]) || '作业',
      type: ({ homework: '作业', exam: '测试', practice: '练习' }[t.type]) || '作业',
      due: t.deadline ? String(t.deadline).slice(0, 10) : '未设置',
      status: mapTaskStatus(t.submitStatus, t.taskStatus),
    }))
    const overJson = await overResp.json()
    if (overJson.code === 1 && overJson.data) {
      stats.value = {
        pending: Math.max(0, overJson.data.todoTaskCount ?? allTasks.value.filter(x => x.status === 'pending').length),
        completed: Math.max(0, overJson.data.finishedTaskCount ?? allTasks.value.filter(x => x.status === 'completed').length),
        avgAccuracy: Math.max(0, Math.min(100, Math.round((overJson.data.averageAccuracy ?? 0) * 100))),
      }
    }
  } catch (e) {
    console.error('[Practice] 任务加载失败:', e)
  }
}

const filteredTasks = computed(() => {
  return allTasks.value.filter(t => {
    if (searchQuery.value && !t.title.includes(searchQuery.value) && !t.course.includes(searchQuery.value) && !t.from.includes(searchQuery.value)) return false
    if (filterType.value && t.type !== filterType.value) return false
    if (filterCourse.value && t.course !== filterCourse.value) return false
    if (filterStatus.value === '未完成' && t.status !== 'pending') return false
    if (filterStatus.value === '已完成' && t.status !== 'completed') return false
    return true
  })
})

const typeOptions = ['作业','测试','练习']
const courseOptions = ['操作系统','数据结构','计算机网络','高等数学','数据库原理']
const statusOptions = ['未完成','已完成']

const statusText = { pending:'待完成', completed:'已完成' }

// ═══ 错题记录 ═══
/* 错题记录 — GET /error/question */
const wrongStats = ref({ total: 0, recent: 0, weakPoint: '-' })
const wrongRecords = ref([])
async function fetchWrongQuestions() {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/error/question?userId=${uid}`)
    const list = json.code === 1 ? (json.data || []) : []
    wrongRecords.value = (Array.isArray(list) ? list : []).map(w => ({
      id: w.questionId,
      topic: w.questionContent || '错题',
      course: w.sourceTaskName || '课程',
      type: w.questionType || '未知',
      date: w.wrongTime ? String(w.wrongTime).slice(0, 10) : '',
      reason: errorTypeText(w.errorType) || '',
    }))
    wrongStats.value = {
      total: wrongRecords.value.length,
      recent: wrongRecords.value.length,
      weakPoint: wrongRecords.value[0]?.reason || '-',
    }
  } catch (e) {
    console.error('[Practice] 错题加载失败:', e)
  }
}

/* AI 诊断学情报告 — GET /ai/student/diagnose（返回一段诊断文字） */
const diagnoseLoading = ref(false)
const diagnoseText = ref('')
async function loadDiagnose() {
  diagnoseLoading.value = true
  diagnoseText.value = ''
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/ai/student/diagnose?studentId=${uid}`)
    diagnoseText.value = json.code === 1 ? (json.data || '') : (json.message || '')
  } catch (e) {
    diagnoseText.value = e instanceof Error ? e.message : '诊断失败'
  } finally {
    diagnoseLoading.value = false
  }
}

/* 查看任务结果 — GET /task/submissions?taskId= + /task/answers?submissionId= */
const showResult = ref(false)
const resultLoading = ref(false)
const resultData = ref(null)
async function openResult(t) {
  showResult.value = true
  resultLoading.value = true
  resultData.value = null
  try {
    const uid = authStore.userId ?? 1
    const subJson = await apiFetch(`/task/submissions?taskId=${t.id}`)
    const subs = subJson.code === 1 ? (subJson.data || []) : []
    const mine = subs.find(s => Number(s.studentId) === uid) || subs[0] || null
    let answers = []
    if (mine?.id) {
      const ansJson = await apiFetch(`/task/answers?submissionId=${mine.id}`)
      answers = ansJson.code === 1 ? (ansJson.data || []) : []
    }
    resultData.value = { task: t, submission: mine, answers }
  } catch (e) {
    resultData.value = { task: t, submission: null, answers: [], error: e instanceof Error ? e.message : '加载失败' }
  } finally {
    resultLoading.value = false
  }
}

function answerText(ans) {
  if (ans == null) return '（未作答）'
  if (typeof ans !== 'string') { try { return JSON.stringify(ans) } catch { return String(ans) } }
  const t = ans.trim()
  if (!t.startsWith('{')) return t
  try {
    const obj = JSON.parse(t)
    if (obj.select != null) return String(obj.select)                        // 选择题
    if (obj.choose != null) return obj.choose ? '正确' : '错误'               // 判断题
    if (Array.isArray(obj.blanks)) return obj.blanks.map(b => b.answer).filter(Boolean).join('、') // 填空
    if (obj.content != null) return String(obj.content)                       // 主观题
    if (Array.isArray(obj.correct)) return obj.correct.join('、')             // 选择题(correct)
    return t
  } catch { return t }
}

/** 去完成 → 跳转答题页（TaskDo） */
function goTask(t) {
  router.push('/student/task/' + t.id)
}

onMounted(() => {
  fetchTasks()
  fetchWrongQuestions()
  loadDiagnose()
})
</script>

<template>
  <div class="ts">
    <!-- ═══ 主内容区 ═══ -->
    <div class="ts__main">

      <!-- 页面Header -->
      <div class="ts__header">
        <div>
          <h1>任务列表</h1>
          <p>查看教师和 AI 布置的学习任务，完成任务提升知识掌握度</p>
        </div>
      </div>

      <!-- AI 诊断学情报告卡片（GET /ai/student/diagnose） -->
      <div class="ts__diag-card">
        <div class="ts__diag-card-hd">
          <span class="ts__diag-card-icon"><Sparkles :size="16"/></span>
          <strong>AI 诊断学情报告</strong>
          <button class="ts__diag-card-btn" @click="loadDiagnose" :disabled="diagnoseLoading">
            {{ diagnoseLoading ? '诊断中…' : (diagnoseText ? '重新生成' : '生成报告') }}
          </button>
        </div>
        <div v-if="diagnoseLoading" class="ts__diag-card-body ts__diag-card-empty">AI 正在诊断中，分析你的错题与薄弱知识点…</div>
        <div v-else-if="!diagnoseText" class="ts__diag-card-body ts__diag-card-empty">暂无诊断报告，点击右上角"生成报告"</div>
        <div v-else class="ts__diag-card-body"><MarkdownContent :content="diagnoseText"/></div>
        <AiGeneratedNotice v-if="diagnoseText"/>
      </div>

      <!-- 统计卡片 -->
      <div class="ts__stats">
        <div v-for="s in statCards" :key="s.label" class="ts__stat">
          <span class="ts__stat-icon" :style="{ background: s.bg, color: s.color }">
            <component :is="s.icon" :size="20"/>
          </span>
          <div class="ts__stat-info">
            <span class="ts__stat-val">{{ s.value }}<small>{{ s.suffix }}</small></span>
            <span class="ts__stat-label">{{ s.label }}</span>
          </div>
          <span class="ts__stat-trend" :style="{ color: s.color }">较昨日 {{ s.trend }}</span>
        </div>
      </div>

      <!-- Tabs -->
      <div class="ts__tabs">
        <button class="ts__tab" :class="{ 'ts__tab--active': activeTab === 'tasks' }" @click="activeTab = 'tasks'">
          全部任务
        </button>
        <button class="ts__tab" :class="{ 'ts__tab--active': activeTab === 'wrong' }" @click="activeTab = 'wrong'">
          错题记录
        </button>
      </div>

      <!-- ═══ Tab1: 全部任务 ═══ -->
      <template v-if="activeTab === 'tasks'">
        <!-- 搜索筛选 -->
        <div class="ts__filters">
          <div class="ts__search">
            <Search :size="15" color="#94A3B8"/>
            <input v-model="searchQuery" placeholder="搜索任务名称、课程或教师..." class="ts__search-input"/>
          </div>
          <select v-model="filterType" class="ts__select">
            <option value="">全部类型</option>
            <option v-for="t in typeOptions" :key="t" :value="t">{{ t }}</option>
          </select>
          <select v-model="filterCourse" class="ts__select">
            <option value="">全部课程</option>
            <option v-for="c in courseOptions" :key="c" :value="c">{{ c }}</option>
          </select>
          <select v-model="filterStatus" class="ts__select">
            <option value="">全部状态</option>
            <option v-for="s in statusOptions" :key="s" :value="s">{{ s }}</option>
          </select>
        </div>

        <!-- 任务列表 -->
        <div class="ts__list">
          <div v-for="t in filteredTasks" :key="t.id" class="ts__task">
            <div class="ts__task-body">
              <span class="ts__task-title">{{ t.title }}</span>
              <div class="ts__task-meta">
                <span>课程：<strong>{{ t.course }}</strong></span>
                <span>布置者：<strong>{{ t.from }}</strong></span>
                <span>类型：<strong>{{ t.type }}</strong></span>
              </div>
            </div>
            <div class="ts__task-right">
              <span class="ts__task-due"><Clock :size="12"/> {{ t.due }}</span>
              <span v-if="t.status === 'completed'" class="ts__task-status ts__task-status--done">已完成</span>
              <span v-else class="ts__task-status ts__task-status--pending">待完成</span>
            </div>
            <div class="ts__task-action">
              <button v-if="t.status === 'completed'" class="ts__task-btn ts__task-btn--ghost" @click="openResult(t)">查看结果</button>
              <button v-else class="ts__task-btn" @click="goTask(t)">去完成</button>
            </div>
          </div>
          <div v-if="!filteredTasks.length" class="ts__empty">
            <span>📭</span><p>暂无匹配的任务</p>
          </div>
        </div>
      </template>

      <!-- ═══ Tab2: 错题记录 ═══ -->
      <template v-if="activeTab === 'wrong'">
        <!-- 错题统计 -->
        <div class="ts__wrong-stats">
          <div class="ts__wrong-stat"><span class="ts__wrong-stat-val">{{ wrongStats.total }}</span><span class="ts__wrong-stat-lbl">累计错题</span></div>
          <div class="ts__wrong-stat"><span class="ts__wrong-stat-val">{{ wrongStats.recent }}</span><span class="ts__wrong-stat-lbl">最近错题</span></div>
          <div class="ts__wrong-stat"><span class="ts__wrong-stat-val" style="color:#FF5C6C">{{ wrongStats.weakPoint }}</span><span class="ts__wrong-stat-lbl">薄弱知识点</span></div>
        </div>

        <!-- 错题列表 -->
        <div class="ts__list">
          <div v-for="w in wrongRecords" :key="w.id" class="ts__wrong-card">
            <div class="ts__wrong-body">
              <span class="ts__wrong-topic">{{ w.topic }}</span>
              <div class="ts__wrong-meta">
                <span>课程：<strong>{{ w.course }}</strong></span>
                <span>类型：<strong>{{ w.type }}</strong></span>
                <span>错误时间：<strong>{{ w.date }}</strong></span>
              </div>
              <p class="ts__wrong-reason">错误原因：{{ w.reason }}</p>
            </div>
            <div class="ts__wrong-actions">
              <button class="ts__task-btn ts__task-btn--ghost">查看解析</button>
            </div>
          </div>
        </div>
      </template>

    </div>

    <!-- 任务结果弹窗 -->
    <Transition name="ts-modal">
      <div v-if="showResult" class="ts__overlay" @click.self="showResult = false">
        <div class="ts__modal">
          <div class="ts__modal-hd">
            <div>
              <h2><CheckCircle2 :size="20"/> 任务结果</h2>
              <p v-if="resultData">{{ resultData.task?.title }} · {{ resultData.submission?.totalScore ?? '未批改' }}分</p>
            </div>
            <button @click="showResult = false"><X :size="20"/></button>
          </div>
          <div class="ts__modal-body">
            <div v-if="resultLoading" class="ts__analyzing">
              <span class="ts__analyzing-icon"><Clock :size="28"/></span>
              <strong>正在加载答题结果...</strong>
            </div>
            <div v-else-if="resultData?.error" class="ts__diag-report">{{ resultData.error }}</div>
            <div v-else-if="!resultData?.answers.length" class="ts__diag-report">暂无答题记录</div>
            <div v-else class="ts__result-list">
              <div v-for="a in resultData.answers" :key="a.id" class="ts__result-item">
                <div class="ts__result-hd">
                  <span>题目 #{{ a.questionId }}</span>
                  <span class="ts__result-score" :class="{ 'ts__result-score--bad': (a.score ?? 0) < (a.fullScore ?? 100) }">
                    {{ a.score != null ? (a.score + (a.fullScore != null ? '/' + a.fullScore : '') + '分') : '未评分' }}
                  </span>
                </div>
                <p class="ts__result-answer">作答：{{ answerText(a.answer) }}</p>
                <p v-if="a.comment" class="ts__result-comment">评语：{{ a.comment }}</p>
                <AiGeneratedNotice v-if="a.comment"/>
                <p v-if="a.errorType" class="ts__result-err">错误类型：{{ errorTypeText(a.errorType) }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>

  </div>
</template>

<style scoped>
.ts{display:flex;gap:20px;height:100%;overflow:hidden;padding:20px 24px;max-width:1400px;margin:0 auto;width:100%;}

/* ═══ 主内容区 ═══ */
.ts__main{flex:1;display:flex;flex-direction:column;gap:14px;min-width:0;overflow-y:auto;}

/* Header */
.ts__header{display:flex;align-items:center;justify-content:space-between;gap:12px;flex-shrink:0;}
.ts__header h1{font-size:24px;font-weight:700;color:var(--color-text);}
.ts__header p{font-size:13px;color:var(--color-text-secondary);margin-top:4px;}
.ts__diag-card{display:flex;flex-direction:column;background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border:1px solid #DFE8FF;border-radius:16px;padding:16px 20px;}
.ts__diag-card-hd{display:flex;align-items:center;gap:8px;margin-bottom:10px;}
.ts__diag-card-icon{width:30px;height:30px;border-radius:9px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.ts__diag-card-hd strong{font-size:15px;font-weight:700;color:#1d2129;flex:1;}
.ts__diag-card-btn{padding:6px 14px;border-radius:8px;font-size:12px;font-weight:600;color:#4F7BFF;background:#fff;border:1px solid #DFE8FF;cursor:pointer;transition:all 200ms ease;flex-shrink:0;}
.ts__diag-card-btn:hover{background:#4F7BFF;color:#fff;}
.ts__diag-card-btn:disabled{opacity:.5;cursor:not-allowed;}
.ts__diag-card-body{padding:14px 16px;background:#fff;border-radius:10px;font-size:13px;color:#475569;line-height:1.7;}
.ts__diag-card-empty{color:#94A3B8;text-align:center;}
.ts__diag-report{padding:18px 20px;background:#F8FAFC;border:1px solid #EEF2F7;border-radius:12px;font-size:14px;color:#475569;line-height:1.8;white-space:pre-wrap;}
.ts__result-list{display:flex;flex-direction:column;gap:10px;}
.ts__result-item{padding:14px 16px;background:#F8FAFC;border:1px solid #EEF2F7;border-radius:12px;}
.ts__result-hd{display:flex;align-items:center;justify-content:space-between;font-size:13px;font-weight:600;color:#1d2129;}
.ts__result-score{font-weight:700;color:#24C26A;}
.ts__result-score--bad{color:#FF5C6C;}
.ts__result-answer{font-size:13px;color:#475569;margin-top:6px;}
.ts__result-comment{font-size:12px;color:#64748B;margin-top:4px;}
.ts__result-err{font-size:12px;color:#FF5C6C;margin-top:4px;}

/* ═══ 统计卡片 ═══ */
.ts__stats{display:grid;grid-template-columns:repeat(3,1fr);gap:12px;flex-shrink:0;}
.ts__stat{display:flex;align-items:center;gap:14px;padding:18px 20px;background:var(--color-card);border-radius:16px;border:1px solid var(--color-border);}
.ts__stat-icon{width:44px;height:44px;border-radius:12px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.ts__stat-info{flex:1;}
.ts__stat-val{font-size:28px;font-weight:700;color:var(--color-text);line-height:1.1;display:block;}
.ts__stat-val small{font-size:16px;font-weight:500;color:var(--color-text-tertiary);}
.ts__stat-label{font-size:12px;color:var(--color-text-secondary);}
.ts__stat-trend{font-size:12px;font-weight:500;flex-shrink:0;}

/* ═══ Tabs ═══ */
.ts__tabs{display:flex;gap:6px;flex-shrink:0;border-bottom:1px solid var(--color-border);padding-bottom:0;}
.ts__tab{padding:10px 22px;border-radius:10px 10px 0 0;font-size:14px;font-weight:500;color:var(--color-text-secondary);cursor:pointer;transition:all var(--transition-base);border:none;background:none;position:relative;}
.ts__tab:hover{color:var(--color-primary);}
.ts__tab--active{color:var(--color-primary);font-weight:600;}
.ts__tab--active::after{content:'';position:absolute;bottom:-1px;left:0;right:0;height:2px;background:var(--color-primary);border-radius:1px;}

/* ═══ 筛选 ═══ */
.ts__filters{display:flex;align-items:center;gap:10px;flex-shrink:0;flex-wrap:wrap;}
.ts__search{display:flex;align-items:center;gap:8px;flex:1;min-width:200px;padding:9px 14px;border-radius:12px;background:var(--color-card);border:1px solid var(--color-border);}
.ts__search-input{flex:1;border:none;background:none;font-size:13px;outline:none;color:var(--color-text);}
.ts__search-input::placeholder{color:var(--color-text-tertiary);}
.ts__select{padding:9px 12px;border-radius:10px;border:1px solid var(--color-border);background:var(--color-card);font-size:13px;color:var(--color-text);outline:none;cursor:pointer;}
.ts__select:focus{border-color:var(--color-primary);}

/* ═══ 任务列表 ═══ */
.ts__list{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:8px;min-height:0;}
.ts__task{display:flex;align-items:center;gap:16px;padding:16px 18px;background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);transition:all var(--transition-base);}
.ts__task:hover{border-color:var(--color-primary);}
.ts__task-body{flex:1;min-width:0;}
.ts__task-title{display:block;font-size:14px;font-weight:600;color:var(--color-text);margin-bottom:6px;}
.ts__task-meta{display:flex;align-items:center;gap:14px;font-size:12px;color:var(--color-text-secondary);}
.ts__task-meta strong{color:var(--color-text);font-weight:500;}
.ts__task-right{display:flex;flex-direction:column;align-items:center;gap:6px;flex-shrink:0;}
.ts__task-due{display:flex;align-items:center;gap:4px;font-size:11px;color:var(--color-text-tertiary);}
.ts__task-status{font-size:11px;font-weight:600;padding:3px 10px;border-radius:8px;}
.ts__task-status--pending{background:var(--color-primary-light);color:var(--color-primary);}
.ts__task-status--done{background:#EAFBF1;color:#24C26A;}
.ts__task-action{flex-shrink:0;}
.ts__task-btn{padding:8px 18px;border-radius:10px;font-size:12px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;transition:all var(--transition-base);border:none;}
.ts__task-btn:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}
.ts__task-btn--ghost{background:var(--color-card);color:var(--color-text-secondary);border:1px solid var(--color-border);}
.ts__task-btn--ghost:hover{color:var(--color-primary);border-color:var(--color-primary);transform:none;box-shadow:none;}
.ts__task-btn--ai{background:linear-gradient(135deg,#6D5EF9,#A78BFA);color:#fff;}

/* 错题操作区 */
.ts__wrong-actions{display:flex;align-items:center;gap:8px;flex-shrink:0;}

/* ═══ 错题统计 ═══ */
.ts__wrong-stats{display:flex;align-items:center;gap:20px;padding:16px 20px;background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);flex-shrink:0;}
.ts__wrong-stat{text-align:center;}
.ts__wrong-stat-val{display:block;font-size:20px;font-weight:700;color:var(--color-text);}
.ts__wrong-stat-lbl{font-size:11px;color:var(--color-text-tertiary);}
.ts__ai-btn{display:inline-flex;align-items:center;gap:6px;margin-left:auto;padding:10px 20px;border-radius:10px;font-size:13px;font-weight:600;color:#fff;background:linear-gradient(135deg,#6D5EF9,#A78BFA);cursor:pointer;transition:all var(--transition-base);border:none;white-space:nowrap;}
.ts__ai-btn:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}

/* ═══ 错题卡片 ═══ */
.ts__wrong-card{display:flex;align-items:center;gap:16px;padding:16px 18px;background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);}
.ts__wrong-body{flex:1;min-width:0;}
.ts__wrong-topic{display:block;font-size:14px;font-weight:600;color:var(--color-text);margin-bottom:6px;}
.ts__wrong-meta{display:flex;gap:14px;font-size:12px;color:var(--color-text-secondary);margin-bottom:4px;}
.ts__wrong-meta strong{color:var(--color-text);font-weight:500;}
.ts__wrong-reason{font-size:12px;color:#FF5C6C;margin:0;}

/* ═══ 空状态 ═══ */
.ts__empty{display:flex;flex-direction:column;align-items:center;padding:48px;gap:8px;color:var(--color-text-tertiary);}
.ts__empty span{font-size:36px;}.ts__empty p{font-size:14px;}

/* ═══ AI分析弹窗 ═══ */
.ts__analyzing{display:flex;flex-direction:column;align-items:center;text-align:center;padding:32px 0;gap:12px;}
.ts__analyzing-icon{width:64px;height:64px;border-radius:16px;background:linear-gradient(135deg,#4F7BFF,#A78BFA);color:#fff;display:flex;align-items:center;justify-content:center;animation:ts-bounce 1.5s ease-in-out infinite;}
@keyframes ts-bounce{0%,100%{transform:translateY(0)}50%{transform:translateY(-8px)}}
.ts__analyzing strong{font-size:16px;color:var(--color-text);}
.ts__analyzing p{font-size:13px;color:var(--color-text-secondary);}
.ts__analyzing-bar{width:200px;height:4px;background:#EEF2F7;border-radius:2px;overflow:hidden;}
.ts__analyzing-bar-fill{height:100%;background:linear-gradient(90deg,#4F7BFF,#A78BFA);border-radius:2px;animation:ts-bar 1.8s ease-in-out infinite;}
@keyframes ts-bar{0%{width:10%}50%{width:90%}100%{width:10%}}

/* 分析结果 */
.ts__result-target{text-align:center;padding:10px 16px;border-radius:12px;background:var(--color-primary-light);font-size:13px;color:var(--color-text);}
.ts__result-target strong{color:var(--color-primary);}
.ts__modal-section{padding:16px 18px;border-radius:14px;background:#F8FAFC;border:1px solid #EEF2F7;}
.ts__modal-section--gen{background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-color:rgba(79,123,255,.15);}
.ts__modal-section h3{font-size:14px;font-weight:700;color:var(--color-text);margin-bottom:10px;}
.ts__result-weak-list{display:flex;flex-direction:column;gap:6px;}
.ts__result-weak{display:flex;align-items:center;gap:8px;font-size:13px;color:var(--color-text);}
.ts__result-weak-dot{width:5px;height:5px;border-radius:50%;background:#FF5C6C;flex-shrink:0;}
.ts__result-sugs{display:flex;flex-direction:column;gap:8px;}
.ts__result-sug{display:flex;gap:10px;font-size:13px;color:var(--color-text-secondary);line-height:1.5;}
.ts__result-sug-num{width:22px;height:22px;border-radius:50%;background:var(--color-primary-gradient);color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;flex-shrink:0;}
.ts__result-gen-info{display:flex;align-items:center;gap:8px;font-size:13px;color:var(--color-text);margin-bottom:12px;}
.ts__result-gen-info strong{color:var(--color-primary);}

.ts__overlay
.ts__overlay{position:fixed;inset:0;background:rgba(15,23,42,.35);backdrop-filter:blur(8px);z-index:600;display:flex;align-items:center;justify-content:center;}
.ts__modal{width:520px;background:#FFFFFF;border-radius:24px;display:flex;flex-direction:column;box-shadow:0 24px 80px rgba(15,23,42,.15);overflow:hidden;}
.ts__modal-hd{display:flex;align-items:flex-start;justify-content:space-between;padding:24px 28px 20px;border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.ts__modal-hd h2{font-size:18px;font-weight:700;color:var(--color-text);display:flex;align-items:center;gap:8px;}
.ts__modal-hd p{font-size:13px;color:var(--color-text-tertiary);margin-top:4px;}
.ts__modal-hd button{color:var(--color-text-tertiary);cursor:pointer;padding:6px;border-radius:10px;transition:all 200ms ease;border:none;background:none;}
.ts__modal-hd button:hover{background:#F1F5F9;color:var(--color-text);}
.ts__modal-body{flex:1;overflow-y:auto;padding:20px 28px;display:flex;flex-direction:column;gap:16px;}
.ts__modal-field{display:flex;flex-direction:column;gap:8px;}
.ts__modal-field label{font-size:13px;font-weight:600;color:var(--color-text);}
.ts__modal-select{width:100%;padding:10px 14px;border-radius:10px;border:1px solid var(--color-border);background:#F8FAFC;font-size:13px;color:var(--color-text);outline:none;cursor:pointer;}
.ts__modal-select:focus{border-color:var(--color-primary);}
.ts__modal-chips{display:flex;gap:8px;flex-wrap:wrap;}
.ts__modal-chip{padding:7px 16px;border-radius:20px;font-size:12px;font-weight:500;color:var(--color-text-secondary);background:#F1F5F9;border:none;cursor:pointer;transition:all 180ms ease;}
.ts__modal-chip:hover{background:var(--color-primary-light);color:var(--color-primary);}
.ts__modal-chip--active{background:var(--color-primary);color:#fff;}
.ts__modal-foot{display:flex;gap:10px;padding:16px 28px 24px;border-top:1px solid #EEF2F7;flex-shrink:0;}
.ts__modal-btn-cancel{padding:10px 24px;border-radius:12px;font-size:14px;font-weight:500;color:var(--color-text-secondary);background:#F1F5F9;border:none;cursor:pointer;transition:all 200ms ease;}
.ts__modal-btn-cancel:hover{background:#E2E8F0;}
.ts__modal-btn-submit{flex:1;padding:10px 24px;border-radius:12px;font-size:14px;font-weight:600;color:#fff;background:var(--color-primary-gradient);border:none;cursor:pointer;transition:all var(--transition-base);}
.ts__modal-btn-submit:hover{box-shadow:var(--shadow-md);}

/* Modal Transition */
.ts-modal-enter-active{transition:all .25s cubic-bezier(.23,1,.32,1);}
.ts-modal-leave-active{transition:all .2s ease-in;}
.ts-modal-enter-from,.ts-modal-leave-to{opacity:0;}
.ts-modal-enter-from .ts__modal{transform:scale(.95) translateY(12px);}
.ts-modal-leave-to .ts__modal{transform:scale(.95) translateY(12px);}
.ts__modal{transition:transform .25s cubic-bezier(.23,1,.32,1);}

@media(max-width:1000px){
  .ts__stats{grid-template-columns:repeat(3,1fr)}
}
@media(max-width:700px){
  .ts__stats{grid-template-columns:1fr}
  .ts__task{flex-direction:column;align-items:flex-start;}
  .ts__task-right{flex-direction:row;align-items:center;gap:12px;}
}
</style>
