<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { get, post } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import { Users, TrendingUp, CheckCircle2, AlertTriangle, Lightbulb, X, BookOpen, Search, Star, MessageSquare, Plus, Trash2 } from '@lucide/vue'
import KnowledgeGraph from '@/views/shared/KnowledgeGraph.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const courseId = Number(route.params.id)
const teacherId = authStore.userId ?? 1

const selectedStudent = ref(null)

/* ═══ 课程信息 + 统计 ═══ */
const course = ref(null)
const analysis = ref(null)

const stats = computed(() => {
  const a = analysis.value || {}
  return [
    { label:'课程人数', value: a.totalStudents ?? 0, suffix:'人', icon:Users, color:'var(--color-primary)' },
    { label:'掌握率', value: Math.min(100, Math.round(a.avgProgress ?? 0)), suffix:'%', icon:TrendingUp, color:'var(--color-success)' },
    { label:'提交率', value: Math.min(100, Math.round(a.submissionRate ?? 0)), suffix:'%', icon:CheckCircle2, color:'var(--color-secondary)' },
    { label:'风险学生', value: a.alertStudentCount ?? 0, suffix:'人', icon:AlertTriangle, color:'var(--color-warning)' },
  ]
})

/* ═══ 知识图谱 ═══ */
const kgNodes = ref([])
const kgEdges = ref([])

async function loadKnowledgeGraph() {
  try {
    const [kgRes, kpRes] = await Promise.allSettled([
      get('/kdb/graph'),
      get(`/course/${courseId}/knowledge`),
    ])
    const graph = kgRes.status === 'fulfilled' ? kgRes.value : null
    const kp = kpRes.status === 'fulfilled' ? kpRes.value : []
    const names = new Set(Array.isArray(kp) ? kp : [])
    const nodes = Array.isArray(graph?.nodes) ? graph.nodes : []
    const edges = Array.isArray(graph?.edges) ? graph.edges : []
    // 只保留该课程的知识点及其关系，交给 ECharts 图谱组件渲染（力导向布局 + 节点可拖动）
    kgNodes.value = nodes.filter(n => names.has(n.name)).map(n => ({
      id: n.id || n.name, name: n.name, description: n.description || '',
    }))
    kgEdges.value = edges
      .filter(e => names.has(e.source) && names.has(e.target))
      .map(e => ({ source: e.source, target: e.target, type: e.type }))
  } catch (e) {
    console.error('[CourseDetail] 知识图谱加载失败:', e)
  }
}

/* ═══ 学生列表 ═══ */
const students = ref([])

function masteryColor(v) {
  if (v >= 80) return 'var(--color-success)'
  if (v >= 60) return 'var(--color-warning)'
  return 'var(--color-danger)'
}

/* ═══ AI 洞察 ═══ */
const aiInsights = ref([])

/* ═══ 课程任务 ═══ */
const courseTasks = ref([])
const TYPE_TEXT = { homework: '作业', exam: '考试', qna: '问答' }

/* ═══ 布置任务：题库 ═══ */
const showAssignModal = ref(false)
const activeTab = ref('bank')
const questionSearch = ref('')
const questionFilter = ref('全部')
const questionBank = ref([])
const selectedQuestions = ref([])
const TYPE_TEXT_Q = { choice: '选择题', fill: '填空题', subjective: '主观题', true_false: '判断题' }
const typeFilters = ['全部', '选择题', '填空题', '主观题', '判断题']
const assignForm = ref({
  type: 'homework', title: '', dueDate: '', dueTime: '23:59', description: '',
  publishMode: 'now',
})
const publishing = ref(false)

function toggleQuestion(q) {
  const idx = selectedQuestions.value.findIndex(s => s.id === q.id)
  if (idx >= 0) selectedQuestions.value.splice(idx, 1)
  else selectedQuestions.value.push({ ...q, score: 5 })
}
function removeQuestion(id) {
  selectedQuestions.value = selectedQuestions.value.filter(q => q.id !== id)
}
const filteredQuestions = computed(() => {
  const typeMap = { '选择题': 'choice', '填空题': 'fill', '主观题': 'subjective', '判断题': 'true_false' }
  return questionBank.value.filter(q => {
    if (questionSearch.value && !q.content?.includes(questionSearch.value)) return false
    if (questionFilter.value !== '全部' && q.type !== typeMap[questionFilter.value]) return false
    return true
  })
})
const totalScore = computed(() => selectedQuestions.value.reduce((s, q) => s + (q.score || 0), 0))

/* ═══ AI 智能出题（POST /course/preparing/questions/ai-generate）═══ */
const aiTab = ref('bank') // bank | ai
const aiForm = ref({ topic: '导数', difficulty: '中等', count: 5, types: ['choice', 'fill'] })
const aiTopics = ['导数', '极限', '积分', '线性表', '栈与队列', '二叉树', '图', '排序算法']
const aiDifficulties = ['简单', '中等', '困难']
const aiTypeOptions = [
  { label: '选择题', value: 'choice' },
  { label: '填空题', value: 'fill' },
  { label: '判断题', value: 'true_false' },
  { label: '简答题', value: 'subjective' },
]
const aiGenerating = ref(false)
const aiGenerated = ref([])
const aiMsg = ref('')

function toggleAIType(t) {
  const idx = aiForm.value.types.indexOf(t.value)
  if (idx >= 0) aiForm.value.types.splice(idx, 1)
  else aiForm.value.types.push(t.value)
}

async function generateAIQuestions() {
  if (!aiForm.value.types.length) { aiMsg.value = '请至少选择一种题型'; return }
  aiGenerating.value = true
  aiGenerated.value = []
  aiMsg.value = ''
  try {
    const token = localStorage.getItem('edutwin_token') || ''
    const controller = new AbortController()
    const timer = setTimeout(() => controller.abort(), 90000) // 90s，避免 post 封装 15s 超时
    const resp = await fetch('/api/course/preparing/questions/ai-generate', {
      method: 'POST',
      signal: controller.signal,
      headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
      body: JSON.stringify({ courseId, teacherId, topic: aiForm.value.topic, difficulty: aiForm.value.difficulty, count: aiForm.value.count, types: aiForm.value.types }),
    })
    clearTimeout(timer)
    const json = await resp.json()
    if (json.code !== 1) throw new Error(json.message || '出题失败')
    const generated = Array.isArray(json.data) ? json.data : []
    aiGenerated.value = generated
    // 生成的题目合并进题库列表（可直接勾选）
    generated.forEach(q => { if (!questionBank.value.some(x => x.id === q.id)) questionBank.value.push(q) })
  } catch (e) {
    aiMsg.value = 'AI 出题失败：' + (e.name === 'AbortError' ? '生成超时，请重试' : (e.message || ''))
  } finally {
    aiGenerating.value = false
  }
}

/* ═══ 加载 ═══ */
async function loadAll() {
  const [c, a, stu, taskRes, sug, ques] = await Promise.allSettled([
    get(`/course/${courseId}`),
    get('/course/analysis', { courseId }),
    get(`/course/${courseId}/students`),
    get('/task/teacher', { teacherId }),
    get('/ai/suggestions/teacher', { teacherId }),
    get('/course/preparing/questions', { userId: teacherId, courseId }),
  ])
  course.value = c.status === 'fulfilled' ? c.value : null
  analysis.value = a.status === 'fulfilled' ? a.value : null
  students.value = stu.status === 'fulfilled' ? (Array.isArray(stu.value) ? stu.value : []) : []
  questionBank.value = ques.status === 'fulfilled' ? (Array.isArray(ques.value) ? ques.value : []) : []

  // 任务：取该课程的任务（按课程名过滤）
  const tasks = taskRes.status === 'fulfilled' ? (Array.isArray(taskRes.value) ? taskRes.value : []) : []
  const courseName = course.value?.name
  courseTasks.value = courseName ? tasks.filter(t => t.courseName === courseName) : tasks

  // AI 洞察
  const sugText = sug.status === 'fulfilled' ? (sug.value || '') : ''
  aiInsights.value = sugText ? [{ title: 'AI 教学建议', detail: sugText, color: 'var(--color-primary)' }] : []

  loadKnowledgeGraph()
}

/** 任务是否已全部批改：必须有提交且没有待批改（新任务无提交时不算已批改） */
function isTaskGraded(t) {
  return (t.submittedCount ?? 0) > 0 && (t.pendingCount ?? 0) === 0
}

function enterGrading(taskId) {
  router.push(`/teacher/grading/${taskId}`)
}

/** 发布任务（POST /task） */
async function publishTask() {
  if (!assignForm.value.title.trim()) { alert('请填写任务标题'); return }
  if (!selectedQuestions.value.length) { alert('请至少选择一道题目'); return }
  publishing.value = true
  try {
    const deadline = assignForm.value.dueDate ? `${assignForm.value.dueDate}T${assignForm.value.dueTime || '23:59'}` : null
    await post('/task', {
      courseId,
      assignerId: teacherId,
      title: assignForm.value.title.trim(),
      description: assignForm.value.description.trim(),
      type: assignForm.value.type,
      totalScore: totalScore.value,
      startTime: new Date().toISOString(),
      deadline,
      status: 'published',
      afterSubmitStrategy: 'auto_all',
      questionRelInfos: selectedQuestions.value.map((q, i) => ({ questionId: q.id, questionSort: i + 1, score: q.score || 5 })),
    })
    showAssignModal.value = false
    assignForm.value = { type: 'homework', title: '', dueDate: '', dueTime: '23:59', description: '', publishMode: 'now' }
    selectedQuestions.value = []
    loadAll()
  } catch (e) {
    alert('发布失败：' + (e.message || '请重试'))
  } finally {
    publishing.value = false
  }
}

onMounted(loadAll)
</script>

<template>
  <div class="cd">
    <!-- Hero -->
    <div class="cd__hero">
      <div class="cd__hero-left">
        <span class="cd__hero-icon"><BookOpen :size="24"/></span>
        <div>
          <h1>{{ course?.name || '加载中…' }}</h1>
          <p>{{ course?.description || course?.credit ? '学分 ' + course?.credit : '课程详情' }}</p>
        </div>
      </div>
      <div class="cd__hero-right">
        <div class="cd__hero-stat" v-for="s in stats" :key="s.label">
          <span class="cd__hero-stat-val" :style="{color:s.color}">{{ s.value }}<small>{{ s.suffix }}</small></span>
          <span class="cd__hero-stat-lbl">{{ s.label }}</span>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="cd__main">
      <!-- Left Column -->
      <div class="cd__left">
        <!-- 知识图谱（ECharts 力导向，节点可拖动、滚轮缩放） -->
        <div class="cd__card cd__card--fill">
          <div class="cd__card-hd"><Star :size="16"/> 知识图谱</div>
          <KnowledgeGraph compact :nodes="kgNodes" :edges="kgEdges" />
          <div class="cd__kg-legend">
            <span><span class="cd__kg-dot" style="background:#4F7BFF"/> 课程知识点 · 节点可拖动 · 滚轮缩放</span>
          </div>
        </div>

        <!-- Students -->
        <div class="cd__card cd__card--fill">
          <div class="cd__card-hd">
            <Users :size="16"/> 学生列表
            <div class="cd__search"><Search :size="12"/><input placeholder="搜索学生..." class="cd__search-input"/></div>
          </div>
          <div class="cd__students">
            <div v-if="!students.length" class="cd__student-empty">暂无学生</div>
            <div v-for="s in students" :key="s.studentId" class="cd__student" @click="selectedStudent = s">
              <span class="cd__student-avatar" :style="{background:masteryColor(Number(s.totalProgress)||0)}">{{ (s.studentName || '?').charAt(0) }}</span>
              <div class="cd__student-info">
                <strong>{{ s.studentName }}</strong>
                <span>ID {{ s.studentId }}</span>
              </div>
              <div class="cd__student-mastery">
                <div class="cd__student-bar"><div class="cd__student-bar-fill" :style="{width:(Number(s.totalProgress)||0)+'%',background:masteryColor(Number(s.totalProgress)||0)}"/></div>
                <span :style="{color:masteryColor(Number(s.totalProgress)||0)}">{{ Math.round(Number(s.totalProgress)||0) }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Column -->
      <div class="cd__right">
        <!-- AI Insights -->
        <div class="cd__card cd__card--ai">
          <div class="cd__card-hd"><Lightbulb :size="16"/> AI教学洞察</div>
          <div class="cd__insights">
            <div v-if="!aiInsights.length" class="cd__insight-empty">暂无 AI 建议</div>
            <div v-for="ins in aiInsights" :key="ins.title" class="cd__insight">
              <span class="cd__insight-dot" :style="{background:ins.color}"/>
              <div>
                <strong :style="{color:ins.color}">{{ ins.title }}</strong>
                <p>{{ ins.detail }}</p>
              </div>
            </div>
            <AiGeneratedNotice v-if="aiInsights.length"/>
          </div>
        </div>

        <!-- 课程任务 -->
        <div class="cd__card cd__card--fill">
          <div class="cd__card-hd">
            📋 课程任务
            <button class="cd__assign-btn" @click="showAssignModal = true">+ 布置任务</button>
          </div>
          <div class="cd__tasks">
            <div v-if="!courseTasks.length" class="cd__task-empty">暂无任务</div>
            <div v-for="t in courseTasks" :key="t.taskId" class="cd__task" @click="enterGrading(t.taskId)">
              <span class="cd__task-dot" :class="isTaskGraded(t) ? 'cd__task-dot--done' : 'cd__task-dot--pending'"/>
              <div class="cd__task-body">
                <strong>{{ t.title }}</strong>
                <span>{{ TYPE_TEXT[t.type] || t.type }} · {{ t.deadline ? String(t.deadline).replace('T',' ').slice(0,10) : '' }}</span>
              </div>
              <div class="cd__task-right">
                <span class="cd__task-count">{{ t.submittedCount ?? 0 }}/{{ t.totalStudents ?? 0 }} 已提交</span>
                <span class="cd__task-badge" :class="isTaskGraded(t) ? 'cd__task-badge--done' : 'cd__task-badge--pending'">
                  {{ isTaskGraded(t) ? '已批改' : '待批改' }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Student Detail Modal -->
    <Teleport to="body">
      <Transition name="cd-modal">
        <div v-if="selectedStudent" class="cd__overlay" @click.self="selectedStudent = null">
          <div class="cd__modal cd__modal--student">
            <div class="cd__modal-hd">
              <div>
                <h2>{{ selectedStudent.studentName }} · 学习详情</h2>
                <p>学生ID {{ selectedStudent.studentId }}</p>
              </div>
              <button @click="selectedStudent = null"><X :size="20"/></button>
            </div>
            <div class="cd__modal-body">
              <div class="cd__sstats">
                <div class="cd__sstat"><strong>{{ Math.round(Number(selectedStudent.totalProgress)||0) }}%</strong><span>学习进度</span></div>
                <div class="cd__sstat"><strong>{{ Math.round(Number(selectedStudent.avgTaskScore)||0) }}</strong><span>作业均分</span></div>
              </div>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>

    <!-- Assign Task Modal -->
    <Teleport to="body">
      <Transition name="cd-modal">
        <div v-if="showAssignModal" class="cd__overlay" @click.self="showAssignModal = false">
          <div class="cd__assign-panel">
            <div class="cd__assign-hd">
              <h2>📝 布置任务 · {{ course?.name }}</h2>
              <button @click="showAssignModal = false"><X :size="20"/></button>
            </div>
            <div class="cd__assign-body">
              <div class="cd__assign-left">
                <div class="cd__assign-section">
                  <h3>任务基本信息</h3>
                  <div class="cd__assign-form">
                    <div class="cd__assign-field">
                      <label>任务标题</label>
                      <input v-model="assignForm.title" placeholder="请输入任务标题" class="cd__assign-input"/>
                    </div>
                    <div class="cd__assign-row">
                      <div class="cd__assign-field">
                        <label>任务类型</label>
                        <div class="cd__assign-chips">
                          <button v-for="tp in ['homework','exam']" :key="tp" class="cd__assign-chip" :class="{'cd__assign-chip--active':assignForm.type===tp}" @click="assignForm.type=tp">{{ tp==='homework'?'作业':'考试' }}</button>
                        </div>
                      </div>
                      <div class="cd__assign-field">
                        <label>截止日期</label>
                        <input v-model="assignForm.dueDate" type="date" class="cd__assign-input"/>
                      </div>
                    </div>
                    <div class="cd__assign-field">
                      <label>任务说明</label>
                      <textarea v-model="assignForm.description" placeholder="请输入任务说明..." class="cd__assign-textarea" rows="2"/>
                    </div>
                  </div>
                </div>
                <div class="cd__assign-section cd__assign-section--fill">
                  <!-- 选题方式 -->
                  <div class="cd__assign-tabs">
                    <button class="cd__assign-tab" :class="{'cd__assign-tab--active':aiTab==='bank'}" @click="aiTab='bank'">从题库选择</button>
                    <button class="cd__assign-tab" :class="{'cd__assign-tab--active':aiTab==='ai'}" @click="aiTab='ai'">AI 智能出题</button>
                  </div>

                  <!-- 从题库 -->
                  <template v-if="aiTab==='bank'">
                    <div class="cd__assign-toolbar">
                      <div class="cd__assign-search">
                        <Search :size="14" color="#94A3B8"/>
                        <input v-model="questionSearch" placeholder="搜索试题..." class="cd__assign-search-input"/>
                      </div>
                      <div class="cd__assign-filters">
                        <button v-for="f in typeFilters" :key="f" class="cd__assign-filter" :class="{'cd__assign-filter--active':questionFilter===f}" @click="questionFilter=f">{{ f }}</button>
                      </div>
                    </div>
                    <div class="cd__assign-qlist">
                      <div v-if="!filteredQuestions.length" class="cd__assign-empty"><span>📭</span><p>题库暂无题目</p></div>
                      <div v-for="q in filteredQuestions" :key="q.id" class="cd__assign-qitem">
                        <div class="cd__assign-qbody">
                          <span class="cd__assign-qtype">{{ TYPE_TEXT_Q[q.type] || q.type }}</span>
                          <span class="cd__assign-qtext">{{ q.content }}</span>
                        </div>
                        <button class="cd__assign-qadd" :class="{'cd__assign-qadd--done':selectedQuestions.some(s=>s.id===q.id)}" @click="toggleQuestion(q)">
                          <CheckCircle2 v-if="selectedQuestions.some(s=>s.id===q.id)" :size="18"/>
                          <Plus v-else :size="18"/>
                        </button>
                      </div>
                    </div>
                  </template>

                  <!-- AI 智能出题 -->
                  <template v-else>
                    <div class="cd__assign-ai-form">
                      <div class="cd__assign-row">
                        <div class="cd__assign-field">
                          <label>知识点</label>
                          <select v-model="aiForm.topic" class="cd__assign-select">
                            <option v-for="t in aiTopics" :key="t" :value="t">{{ t }}</option>
                          </select>
                        </div>
                        <div class="cd__assign-field">
                          <label>难度</label>
                          <select v-model="aiForm.difficulty" class="cd__assign-select">
                            <option v-for="d in aiDifficulties" :key="d" :value="d">{{ d }}</option>
                          </select>
                        </div>
                        <div class="cd__assign-field">
                          <label>数量</label>
                          <input v-model.number="aiForm.count" type="number" min="1" max="10" class="cd__assign-input"/>
                        </div>
                      </div>
                      <div class="cd__assign-field">
                        <label>题型</label>
                        <div class="cd__assign-chips">
                          <button v-for="t in aiTypeOptions" :key="t.value" class="cd__assign-chip" :class="{'cd__assign-chip--active':aiForm.types.includes(t.value)}" @click="toggleAIType(t)">{{ t.label }}</button>
                        </div>
                      </div>
                      <button class="cd__assign-ai-gen" :disabled="aiGenerating" @click="generateAIQuestions">
                        {{ aiGenerating ? 'AI 生成中…' : '✨ AI 生成题目' }}
                      </button>
                      <p v-if="aiMsg" class="cd__assign-ai-msg">{{ aiMsg }}</p>
                    </div>
                    <!-- 生成的题目（可勾选） -->
                    <div class="cd__assign-qlist">
                      <div v-if="!aiGenerated.length" class="cd__assign-empty"><span>🤖</span><p>设置参数生成 AI 题目，生成后可直接勾选加入任务</p></div>
                      <div v-for="q in aiGenerated" :key="q.id" class="cd__assign-qitem">
                        <div class="cd__assign-qbody">
                          <span class="cd__assign-qtype">{{ TYPE_TEXT_Q[q.type] || q.type }}</span>
                          <span class="cd__assign-qtext">{{ q.content }}</span>
                        </div>
                        <button class="cd__assign-qadd" :class="{'cd__assign-qadd--done':selectedQuestions.some(s=>s.id===q.id)}" @click="toggleQuestion(q)">
                          <CheckCircle2 v-if="selectedQuestions.some(s=>s.id===q.id)" :size="18"/>
                          <Plus v-else :size="18"/>
                        </button>
                      </div>
                    </div>
                    <AiGeneratedNotice v-if="aiGenerated.length"/>
                  </template>
                </div>
              </div>
              <div class="cd__assign-right">
                <div class="cd__assign-right-hd">
                  <h3>已选题目</h3>
                  <span class="cd__assign-count">{{ selectedQuestions.length }}</span>
                </div>
                <div class="cd__assign-selected">
                  <div v-for="(q,i) in selectedQuestions" :key="q.id" class="cd__assign-sitem">
                    <span class="cd__assign-snum">{{ i+1 }}</span>
                    <div class="cd__assign-sbody">
                      <div class="cd__assign-stop">
                        <span class="cd__assign-stype">{{ TYPE_TEXT_Q[q.type] || q.type }}</span>
                      </div>
                      <p class="cd__assign-stext">{{ q.content }}</p>
                    </div>
                    <button class="cd__assign-sdel" @click="removeQuestion(q.id)"><Trash2 :size="14"/></button>
                  </div>
                  <div v-if="!selectedQuestions.length" class="cd__assign-empty">
                    <span>📭</span><p>暂未选择题目</p>
                  </div>
                </div>
                <div class="cd__assign-right-foot">
                  <div class="cd__assign-summary">
                    <span>题目总数：<strong>{{ selectedQuestions.length }}</strong></span>
                  </div>
                  <div class="cd__assign-actions">
                    <button class="cd__assign-btn-publish" :disabled="publishing" @click="publishTask">{{ publishing ? '保存中…' : '发布任务' }}</button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<style scoped>
.cd{display:flex;flex-direction:column;gap:16px;max-width:1440px;margin:0 auto;width:100%;height:100%;overflow:hidden;}

/* Hero */
.cd__hero{display:flex;align-items:center;justify-content:space-between;padding:20px 28px;background:linear-gradient(135deg,rgba(238,242,255,.8),rgba(255,255,255,.8));border-radius:28px;border:1px solid rgba(223,232,255,.8);flex-shrink:0;backdrop-filter:blur(20px);gap:24px;}
.cd__hero-left{display:flex;align-items:center;gap:16px;}
.cd__hero-icon{width:48px;height:48px;border-radius:14px;background:rgba(79,123,255,.08);color:var(--color-primary);display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cd__hero-left h1{font-size:24px;font-weight:600;color:var(--color-text);}
.cd__hero-left p{font-size:14px;color:var(--color-text-secondary);margin-top:2px;}
.cd__hero-right{display:flex;gap:32px;}
.cd__hero-stat{text-align:center;}
.cd__hero-stat-val{font-size:24px;font-weight:600;line-height:1;} .cd__hero-stat-val small{font-size:13px;font-weight:500;color:var(--color-text-secondary);}
.cd__hero-stat-lbl{font-size:12px;color:var(--color-text-secondary);display:block;margin-top:4px;}

/* Main */
.cd__main{display:flex;gap:16px;flex:1;min-height:0;}
.cd__left{flex:1;display:flex;flex-direction:column;gap:12px;min-width:0;overflow:hidden;}
.cd__right{width:300px;display:flex;flex-direction:column;gap:12px;flex-shrink:0;overflow-y:auto;}

/* Cards */
.cd__card{background:rgba(255,255,255,.75);border-radius:20px;border:1px solid rgba(238,242,247,.8);padding:16px 20px;backdrop-filter:blur(16px);}
.cd__card--fill{flex:1;display:flex;flex-direction:column;overflow:hidden;min-height:0;}
.cd__card--ai{background:linear-gradient(135deg,rgba(238,242,255,.8),rgba(245,243,255,.8));border-color:rgba(223,232,255,.6);}
.cd__card-hd{font-size:15px;font-weight:600;color:var(--color-text);display:flex;align-items:center;gap:8px;margin-bottom:12px;flex-shrink:0;}

/* Knowledge Graph */
.cd__kg{flex:1;display:flex;align-items:center;justify-content:center;min-height:0;}
.cd__kg svg{width:100%;height:100%;max-height:260px;}
.cd__kg-empty{color:var(--color-text-tertiary);font-size:13px;}
.cd__kg-legend{display:flex;gap:12px;justify-content:center;font-size:11px;color:var(--color-text-secondary);padding-top:8px;}
.cd__kg-dot{display:inline-block;width:6px;height:6px;border-radius:50%;margin-right:3px;}

/* Students */
.cd__search{display:flex;align-items:center;gap:4px;padding:4px 8px;border-radius:8px;background:rgba(248,250,252,.8);border:1px solid rgba(238,242,247,.8);margin-left:auto;}
.cd__search-input{width:96px;border:none;background:none;font-size:12px;outline:none;}.cd__search-input::placeholder{color:#CBD5E1;}
.cd__students{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:4px;min-height:0;}
.cd__student-empty,.cd__task-empty,.cd__insight-empty{color:var(--color-text-tertiary);font-size:12px;text-align:center;padding:20px 0;}
.cd__student{display:flex;align-items:center;gap:12px;padding:8px;border-radius:12px;transition:background 200ms ease;}
.cd__student:hover{background:rgba(248,250,252,.8);}
.cd__student-avatar{width:32px;height:32px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:600;flex-shrink:0;}
.cd__student-info{flex:1;min-width:0;}
.cd__student-info strong{display:block;font-size:13px;color:var(--color-text);line-height:1.3;}
.cd__student-info span{font-size:11px;color:var(--color-text-secondary);}
.cd__student-mastery{display:flex;align-items:center;gap:8px;width:128px;flex-shrink:0;}
.cd__student-bar{flex:1;height:4px;background:rgba(238,242,247,.8);border-radius:2px;overflow:hidden;}
.cd__student-bar-fill{height:100%;border-radius:2px;}
.cd__student-mastery span{font-size:12px;font-weight:600;}

/* AI Insights — 内容过长时卡片内滚动，避免撑高右栏 */
.cd__insights{display:flex;flex-direction:column;gap:8px;margin-bottom:12px;max-height:280px;overflow-y:auto;}
.cd__insight{display:flex;gap:8px;}
.cd__insight-dot{width:6px;height:6px;border-radius:3px;flex-shrink:0;margin-top:4px;}
.cd__insight strong{display:block;font-size:13px;}
.cd__insight p{font-size:12px;color:var(--color-text-secondary);line-height:1.5;}
.cd__ai-btn{font-size:13px;font-weight:600;color:var(--color-primary);cursor:pointer;display:inline-flex;align-items:center;gap:4px;}

/* Course Tasks */
.cd__tasks{display:flex;flex-direction:column;gap:6px;flex:1;overflow-y:auto;}
.cd__task{display:flex;align-items:center;gap:12px;padding:10px 12px;border-radius:10px;background:rgba(248,250,252,.8);}
.cd__task-dot{width:7px;height:7px;border-radius:50%;flex-shrink:0;}
.cd__task-dot--pending{background:#F6A623;}.cd__task-dot--done{background:#24C26A;}
.cd__task-body{flex:1;min-width:0;}
.cd__task-body strong{display:block;font-size:13px;color:var(--color-text);}
.cd__task-body span{font-size:11px;color:var(--color-text-secondary);}
.cd__task-right{display:flex;flex-direction:column;align-items:flex-end;gap:4px;flex-shrink:0;}
.cd__task-count{font-size:11px;color:var(--color-text-secondary);}
.cd__task-badge{font-size:10px;font-weight:600;padding:2px 8px;border-radius:6px;}
.cd__task-badge--pending{background:#FFF8ED;color:#F6A623;}
.cd__task-badge--done{background:#EAFBF1;color:#24C26A;}

/* Modal */
.cd__overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(8px);z-index:600;display:flex;align-items:center;justify-content:center;}
.cd__modal{width:480px;max-height:80vh;background:#FFFFFF;border-radius:24px;display:flex;flex-direction:column;box-shadow:0 24px 64px rgba(15,23,42,.12);overflow:hidden;}
.cd__modal-hd{display:flex;align-items:flex-start;justify-content:space-between;padding:20px 24px 16px;border-bottom:1px solid #EDF2F7;flex-shrink:0;}
.cd__modal-hd h2{font-size:18px;font-weight:600;color:var(--color-text);display:flex;align-items:center;gap:8px;}
.cd__modal-hd p{font-size:13px;color:var(--color-text-secondary);margin-top:4px;}
.cd__modal-hd button{color:var(--color-text-secondary);cursor:pointer;padding:4px;border-radius:8px;}.cd__modal-hd button:hover{background:rgba(241,245,249,.8);}
.cd__modal-body{flex:1;overflow-y:auto;padding:16px 24px 24px;display:flex;flex-direction:column;gap:16px;}
.cd__modal-stats{display:grid;grid-template-columns:repeat(3,1fr);gap:12px;}
.cd__modal-stat{display:flex;align-items:center;gap:12px;padding:16px;border-radius:12px;background:#F8FAFC;}
.cd__modal-stat strong{display:block;font-size:20px;color:var(--color-text);line-height:1.2;}
.cd__modal-stat span{font-size:12px;color:var(--color-text-secondary);}
.cd__modal-section{background:#F8FAFC;border-radius:12px;padding:16px;}
.cd__modal-section h3{font-size:14px;font-weight:600;color:var(--color-text);margin-bottom:8px;display:flex;align-items:center;gap:8px;}
.cd__modal-insights{display:flex;flex-direction:column;gap:8px;}
.cd__modal-insight{display:flex;gap:8px;}
.cd__modal-dot{width:6px;height:6px;border-radius:3px;flex-shrink:0;margin-top:4px;}
.cd__modal-insight strong{display:block;font-size:13px;color:var(--color-text);}
.cd__modal-insight p{font-size:12px;color:var(--color-text-secondary);line-height:1.5;}

.cd__assign-btn{margin-left:auto;padding:6px 14px;border-radius:10px;font-size:12px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;border:none;transition:all var(--transition-base);}
.cd__assign-btn:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}

/* Student Modal */
.cd__modal--student{width:520px;}
.cd__sstats{display:grid;grid-template-columns:repeat(2,1fr);gap:10px;}
.cd__sstat{text-align:center;padding:14px 8px;border-radius:12px;background:#F8FAFC;}
.cd__sstat strong{display:block;font-size:22px;font-weight:700;color:var(--color-text);line-height:1.2;}
.cd__sstat span{font-size:11px;color:var(--color-text-secondary);}

/* Task Modal */
.cd__modal--task{width:550px;}
.cd__task-full{padding:14px 16px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;}
.cd__task-full-hd{display:flex;align-items:center;gap:8px;margin-bottom:4px;}
.cd__task-full-hd strong{font-size:14px;color:var(--color-text);}
.cd__task-full-type{font-size:10px;font-weight:600;padding:2px 8px;border-radius:6px;background:var(--color-primary-light);color:var(--color-primary);}
.cd__task-full-type--exam{background:#FFF8ED;color:#F6A623;}
.cd__task-full-meta{font-size:11px;color:var(--color-text-tertiary);margin-bottom:10px;}
.cd__task-full-stats{display:flex;gap:20px;margin-bottom:10px;}
.cd__task-full-stat{text-align:center;}
.cd__task-full-stat-val{display:block;font-size:16px;font-weight:700;color:var(--color-text);}
.cd__task-full-stat-val.text-green{color:#24C26A;}.cd__task-full-stat-val.text-orange{color:#F6A623;}.cd__task-full-stat-val.text-blue{color:var(--color-primary);}
.cd__task-full-stat-lbl{font-size:10px;color:var(--color-text-tertiary);}
.cd__task-full-btn{padding:7px 18px;border-radius:8px;font-size:12px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;border:none;transition:all var(--transition-base);}
.cd__task-full-btn:hover{box-shadow:var(--shadow-md);}
.cd__task-full-done{font-size:12px;color:#24C26A;font-weight:600;}

/* Assign Panel */
.cd__assign-panel{width:calc(100vw - 80px);max-width:1000px;height:90vh;background:#FFFFFF;border-radius:24px;display:flex;flex-direction:column;box-shadow:0 24px 80px rgba(15,23,42,.15);overflow:hidden;}
.cd__assign-hd{display:flex;align-items:center;justify-content:space-between;padding:20px 28px;border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.cd__assign-hd h2{font-size:20px;font-weight:700;color:var(--color-text);}
.cd__assign-hd button{color:var(--color-text-tertiary);cursor:pointer;padding:6px;border-radius:10px;border:none;background:none;}
.cd__assign-hd button:hover{background:#F1F5F9;}
.cd__assign-body{flex:1;display:flex;overflow:hidden;min-height:0;}
.cd__assign-left{flex:1;display:flex;flex-direction:column;gap:0;overflow-y:auto;padding:16px 20px 20px;min-width:0;}
.cd__assign-section{background:#F8FAFC;border-radius:14px;padding:16px 18px;border:1px solid #EEF2F7;margin-bottom:12px;flex-shrink:0;}
.cd__assign-section--fill{flex:1;display:flex;flex-direction:column;overflow:hidden;min-height:0;}
.cd__assign-section h3{font-size:15px;font-weight:700;color:var(--color-text);margin-bottom:12px;}
.cd__assign-form{display:flex;flex-direction:column;gap:12px;}
.cd__assign-row{display:flex;gap:12px;}
.cd__assign-row .cd__assign-field{flex:1;}
.cd__assign-field{display:flex;flex-direction:column;gap:6px;}
.cd__assign-field label{font-size:13px;font-weight:600;color:var(--color-text);}
.cd__assign-input,.cd__assign-textarea{width:100%;padding:10px 14px;border-radius:10px;border:1px solid var(--color-border);background:#fff;font-size:13px;outline:none;font-family:inherit;box-sizing:border-box;}
.cd__assign-textarea{resize:vertical;}
.cd__assign-chips{display:flex;gap:6px;flex-wrap:wrap;}
.cd__assign-chip{padding:6px 14px;border-radius:20px;font-size:12px;font-weight:500;color:var(--color-text-secondary);background:#fff;border:1px solid var(--color-border);cursor:pointer;transition:all 180ms ease;}
.cd__assign-chip--active{background:var(--color-primary);color:#fff;border-color:var(--color-primary);}
.cd__assign-tabs{display:flex;gap:6px;margin-bottom:12px;}
.cd__assign-tab{padding:7px 16px;border-radius:10px;font-size:13px;font-weight:500;color:var(--color-text-secondary);cursor:pointer;transition:all 180ms ease;border:none;background:none;}
.cd__assign-tab:hover{color:var(--color-primary);}
.cd__assign-tab--active{background:var(--color-primary);color:#fff;}
.cd__assign-ai-form{display:flex;flex-direction:column;gap:10px;margin-bottom:12px;flex-shrink:0;}
.cd__assign-select{width:100%;padding:8px 12px;border-radius:8px;border:1px solid var(--color-border);background:#fff;font-size:13px;outline:none;}
.cd__assign-ai-gen{padding:10px;border-radius:10px;font-size:13px;font-weight:600;background:var(--color-primary-gradient);color:#fff;cursor:pointer;border:none;transition:all 180ms ease;}
.cd__assign-ai-gen:hover{box-shadow:var(--shadow-md);}
.cd__assign-ai-gen:disabled{opacity:.5;cursor:not-allowed;}
.cd__assign-ai-msg{color:#FF5C6C;font-size:12px;margin:0;}
.cd__assign-toolbar{display:flex;align-items:center;gap:10px;margin-bottom:10px;flex-shrink:0;}
.cd__assign-search{display:flex;align-items:center;gap:8px;flex:1;padding:8px 12px;border-radius:10px;background:#fff;border:1px solid var(--color-border);}
.cd__assign-search-input{flex:1;border:none;background:none;font-size:13px;outline:none;}
.cd__assign-filters{display:flex;gap:6px;flex-wrap:wrap;}
.cd__assign-filter{padding:5px 12px;border-radius:8px;font-size:12px;font-weight:500;color:var(--color-text-secondary);background:#fff;border:1px solid var(--color-border);cursor:pointer;transition:all 180ms ease;}
.cd__assign-filter--active{background:var(--color-primary-light);color:var(--color-primary);border-color:var(--color-primary);}
.cd__assign-qlist{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:6px;min-height:0;}
.cd__assign-qitem{display:flex;align-items:center;gap:12px;padding:12px 14px;border-radius:10px;background:#fff;border:1px solid #EEF2F7;transition:all 180ms ease;}
.cd__assign-qbody{flex:1;display:flex;align-items:center;gap:10px;min-width:0;}
.cd__assign-qtype{font-size:10px;font-weight:600;padding:3px 8px;border-radius:6px;background:var(--color-primary-light);color:var(--color-primary);flex-shrink:0;}
.cd__assign-qtext{font-size:13px;color:var(--color-text);flex:1;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}
.cd__assign-qadd{width:34px;height:34px;border-radius:8px;display:flex;align-items:center;justify-content:center;color:var(--color-primary);background:var(--color-primary-light);cursor:pointer;transition:all 180ms ease;border:none;flex-shrink:0;}
.cd__assign-qadd--done{background:#EAFBF1;color:#24C26A;}
.cd__assign-right{width:320px;display:flex;flex-direction:column;border-left:1px solid #EEF2F7;background:#F8FAFC;flex-shrink:0;}
.cd__assign-right-hd{display:flex;align-items:center;justify-content:space-between;padding:16px 18px;border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.cd__assign-right-hd h3{font-size:15px;font-weight:700;color:var(--color-text);}
.cd__assign-count{width:28px;height:28px;border-radius:50%;background:var(--color-primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;}
.cd__assign-selected{flex:1;overflow-y:auto;padding:12px 14px;display:flex;flex-direction:column;gap:8px;}
.cd__assign-sitem{display:flex;gap:10px;padding:12px;border-radius:10px;background:#fff;border:1px solid #EEF2F7;}
.cd__assign-snum{width:24px;height:24px;border-radius:6px;background:var(--color-primary-light);color:var(--color-primary);display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;flex-shrink:0;}
.cd__assign-sbody{flex:1;min-width:0;}
.cd__assign-stype{font-size:10px;font-weight:600;padding:2px 8px;border-radius:4px;background:var(--color-primary-light);color:var(--color-primary);}
.cd__assign-stext{font-size:12px;color:var(--color-text-secondary);line-height:1.4;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}
.cd__assign-sdel{width:28px;height:28px;border-radius:6px;display:flex;align-items:center;justify-content:center;color:var(--color-text-tertiary);cursor:pointer;border:none;background:none;flex-shrink:0;}
.cd__assign-sdel:hover{background:#FFF0F2;color:#FF5C6C;}
.cd__assign-empty{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:40px 0;gap:6px;color:var(--color-text-tertiary);}
.cd__assign-empty span{font-size:32px;}.cd__assign-empty p{font-size:13px;}
.cd__assign-right-foot{padding:14px 18px;border-top:1px solid #EEF2F7;flex-shrink:0;display:flex;flex-direction:column;gap:10px;}
.cd__assign-summary{display:flex;justify-content:space-between;font-size:13px;color:var(--color-text-secondary);}
.cd__assign-actions{display:flex;gap:8px;}
.cd__assign-btn-publish{flex:1;padding:10px;border-radius:10px;font-size:14px;font-weight:600;color:#fff;background:var(--color-primary-gradient);border:none;cursor:pointer;}

.cd-modal-enter-active{transition:all .25s cubic-bezier(.23,1,.32,1);}
.cd-modal-leave-active{transition:all .2s ease-in;}
.cd-modal-enter-from,.cd-modal-leave-to{opacity:0;}
.cd-modal-enter-from .cd__modal,.cd-modal-leave-to .cd__modal{transform:scale(.95);}
</style>
