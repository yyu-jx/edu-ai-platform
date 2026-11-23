<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { get } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import { ArrowLeft, BookOpen, TrendingUp, Target, CheckCircle2, Sparkles, Star, Clock, AlertTriangle, Circle, ChevronRight } from '@lucide/vue'
import KnowledgeGraph from '@/views/shared/KnowledgeGraph.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

/** 课程ID：Courses 页跳转传数字 id；兼容旧的名字路由则回退到 1 */
const courseId = Number(route.params.id) || 1

const loading = ref(true)
const errorMsg = ref('')

/** GET /course/{courseId} — 课程信息 */
const course = ref({ id: courseId, name: '加载中…', description: '', coverUrl: '', credit: 0, status: '', teacherName: '' })
/** GET /course/statistics/student — 学习统计 */
const progress = ref({ totalProgress: 0, interactionCount: 0, avgTaskScore: 0, knowledgeCoverRate: 0, taskCompletionRate: 0 })
/** GET /course/path — 学习路径节点 */
const pathNodes = ref([])

/** 课程状态文案 */
const statusText = computed(() => {
  const map = { opening: '开课中', ended: '已结课', upcoming: '未开课', closed: '已关闭' }
  return map[course.value.status] || course.value.status || '开课中'
})

async function loadCourseDetail() {
  loading.value = true
  errorMsg.value = ''
  const uid = authStore.userId ?? 1
  // 三个接口独立加载，单个失败（如某课程暂无学习路径）不影响整页
  const results = await Promise.allSettled([
    get(`/course/${courseId}`),
    get('/course/statistics/student', { courseId, studentId: uid }),
    get('/course/path', { courseId, studentId: uid }),
    get('/task', { userId: uid, courseId, pageNum: 1, pageSize: 50 }),
  ])
  if (results[0].status === 'fulfilled' && results[0].value) {
    Object.assign(course.value, results[0].value)
  } else {
    errorMsg.value = (results[0].reason instanceof Error ? results[0].reason.message : '') || '加载课程失败'
    console.error('[CourseDetail] 课程信息加载失败:', results[0].reason)
  }
  if (results[1].status === 'fulfilled' && results[1].value) {
    Object.assign(progress.value, results[1].value)
  } else {
    console.warn('[CourseDetail] 学习统计加载失败:', results[1].reason)
  }
  if (results[2].status === 'fulfilled' && Array.isArray(results[2].value?.nodeList)) {
    pathNodes.value = results[2].value.nodeList
  } else {
    console.warn('[CourseDetail] 学习路径加载失败:', results[2].reason)
  }
  if (results[3].status === 'fulfilled') {
    const page = results[3].value
    const list = Array.isArray(page?.content) ? page.content : (Array.isArray(page) ? page : [])
    tasks.value = list.map(t => ({
      id: t.taskId,
      title: t.title || '学习任务',
      type: TASK_TYPE_TEXT[t.type] || '作业',
      deadline: t.deadline ? String(t.deadline).replace('T', ' ').slice(0, 16) : '未设置',
      status: taskStatusOf(t),
      score: t.userScore,
    }))
  } else {
    console.warn('[CourseDetail] 课程任务加载失败:', results[3].reason)
  }
  // 今日任务：等 /course/path 生成默认路径后再拉，避免新课程查不到
  try {
    const today = await get('/study/today', { userId: uid })
    todayTasks.value = (Array.isArray(today) ? today : [])
      .filter(t => Number(t.courseId) === courseId)
  } catch (e) {
    console.warn('[CourseDetail] 今日任务加载失败:', e)
  }
  loading.value = false
}

onMounted(() => { loadCourseDetail(); loadKnowledgeGraph() })

/** 后端节点状态 → 前端样式类：completed→done, proceeding→current, 其他→upcoming */
function nodeStatusClass(status) {
  if (status === 'completed') return 'done'
  if (status === 'proceeding') return 'current'
  return 'upcoming'
}

/* 知识图谱（与教师端同款）：Neo4j 真实知识点 + 关系，ECharts 力导向图、节点可拖动 */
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

/* 课程任务 — GET /task?userId&courseId */
const tasks = ref([])
const TASK_TYPE_TEXT = { homework: '作业', exam: '考试', practice: '练习' }
function taskStatusOf(t) {
  if (t.submitStatus === 'passed') return 'done'
  if (t.taskStatus === 'upcoming') return 'upcoming'
  return 'pending'
}

/* 今日任务 — GET /study/today（取本课程的学习路径当前节点） */
const todayTasks = ref([])
const STATUS_TEXT = { untested: '未开始', proceeding: '进行中', completed: '已完成' }
</script>

<template>
  <div class="cd">
    <a @click="router.push('/student/courses')" class="cd__back"><ArrowLeft :size="16"/> 返回课程列表</a>

    <!-- ═══ 课程信息卡片（GET /course/{courseId}）═══ -->
    <div class="cd__hero">
      <div class="cd__hero-left">
        <span class="cd__hero-cover">{{ course.coverUrl || '📚' }}</span>
        <div>
          <h1 class="cd__hero-name">{{ course.name }}</h1>
          <p class="cd__hero-meta">{{ course.teacherName || '未知讲师' }} · {{ course.description || '暂无简介' }}</p>
        </div>
      </div>
      <div class="cd__hero-tags">
        <span class="cd__hero-tag" style="background:#EEF2FF;color:#4F7BFF">📘 {{ course.credit }}学分</span>
        <span class="cd__hero-tag" style="background:#EAFBF1;color:#24C26A">🟢 {{ statusText }}</span>
      </div>
    </div>

    <!-- ═══ 统计数据卡片（GET /course/statistics/student）═══ -->
    <div class="cd__stats">
      <div class="cd__stat">
        <span class="cd__stat-icon" style="background:rgba(79,123,255,.08);color:#4F7BFF"><TrendingUp :size="20"/></span>
        <div class="cd__stat-val">{{ progress.totalProgress }}<span class="cd__suf">%</span></div>
        <div class="cd__stat-label">学习进度</div>
      </div>
      <div class="cd__stat">
        <span class="cd__stat-icon" style="background:rgba(36,194,106,.08);color:#24C26A"><CheckCircle2 :size="20"/></span>
        <div class="cd__stat-val">{{ progress.taskCompletionRate }}<span class="cd__suf">%</span></div>
        <div class="cd__stat-label">作业完成</div>
      </div>
      <div class="cd__stat">
        <span class="cd__stat-icon" style="background:rgba(109,94,249,.08);color:#6D5EF9"><Target :size="20"/></span>
        <div class="cd__stat-val">{{ progress.avgTaskScore }}<span class="cd__suf">分</span></div>
        <div class="cd__stat-label">平均得分</div>
      </div>
      <div class="cd__stat">
        <span class="cd__stat-icon" style="background:rgba(246,166,35,.08);color:#F6A623"><Star :size="20"/></span>
        <div class="cd__stat-val">{{ progress.knowledgeCoverRate }}<span class="cd__suf">%</span></div>
        <div class="cd__stat-label">知识覆盖</div>
      </div>
    </div>

    <!-- 加载/错误提示 -->
    <div v-if="loading" class="cd__chat-state">加载课程信息中…</div>
    <div v-else-if="errorMsg && !course.name" class="cd__chat-state cd__chat-state--error">{{ errorMsg }}</div>


    <!-- ═══ 主体 Grid ═══ -->
    <div class="cd__grid">
      <!-- 学习路径（GET /course/path） -->
      <div class="cd__card">
        <h3>📖 学习路径</h3>
        <div v-if="!pathNodes.length" class="cd__chat-state">暂无学习路径</div>
        <div v-else class="cd__chapters">
          <div v-for="node in pathNodes" :key="node.nodeId" class="cd__chapter" :class="`cd__chapter--${nodeStatusClass(node.status)}`">
            <span class="cd__chapter-dot"/>
            <div class="cd__chapter-body">
              <div class="cd__chapter-name">{{ node.nodeName }}</div>
            </div>
            <span class="cd__chapter-tag" :class="`cd__chapter-tag--${nodeStatusClass(node.status)}`">
              {{ node.status === 'completed' ? '✅' : node.status === 'proceeding' ? '进行中' : '🔒' }}
            </span>
          </div>
        </div>
      </div>


      <!-- 知识图谱（与教师端同款：Neo4j 真实数据，ECharts 力导向图） -->
      <div class="cd__card">
        <h3>🧠 知识图谱</h3>
        <KnowledgeGraph compact :nodes="kgNodes" :edges="kgEdges" />
        <p v-if="!kgNodes.length" class="cd__chat-state">暂无知识图谱数据</p>
        <p class="cd__kg-ai"><Sparkles :size="11"/> 数据来源：Neo4j 知识图谱 · 节点可拖动 · 滚轮缩放</p>
      </div>

      <!-- 课程任务 -->
      <div class="cd__card">
        <h3>📋 课程任务</h3>
        <!-- 今日任务（GET /study/today） -->
        <div v-if="todayTasks.length" class="cd__today">
          <div v-for="t in todayTasks" :key="t.knowledgeId" class="cd__today-item">
            <span class="cd__today-dot" :class="{'cd__today-dot--active':t.knowledgeStatus==='proceeding'}"/>
            <div class="cd__today-body">
              <div class="cd__today-title">{{ t.taskTitle }}</div>
              <div class="cd__today-meta">今日学习任务 · {{ STATUS_TEXT[t.knowledgeStatus] || t.knowledgeStatus }}</div>
            </div>
            <button class="cd__task-btn" @click="router.push('/student/ai-tutor?courseId=' + courseId)">去学习</button>
          </div>
        </div>
        <div class="cd__tasks">
          <div v-for="t in tasks" :key="t.id" class="cd__task">
            <span class="cd__task-dot" :class="{
              'cd__task-dot--done':t.status==='done',
              'cd__task-dot--pending':t.status==='pending',
              'cd__task-dot--upcoming':t.status==='upcoming'
            }"/>
            <div class="cd__task-body">
              <div class="cd__task-title">{{ t.title }}</div>
              <div class="cd__task-meta">{{ t.type }} · {{ t.deadline }}</div>
            </div>
            <span v-if="t.score" class="cd__task-score" :class="t.score>=80?'good':'warn'">{{ t.score }}分</span>
            <button v-if="t.status==='pending'" class="cd__task-btn" @click="router.push('/student/task/' + t.id)">去完成</button>
            <button v-if="t.status==='upcoming'" class="cd__task-btn cd__task-btn--outline">查看</button>
            <button v-if="t.status==='done'" class="cd__task-btn cd__task-btn--outline" @click="router.push('/student/task/' + t.id)">查看</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.cd{display:flex;flex-direction:column;gap:16px;max-width:1200px;margin:0 auto;width:100%;padding:12px 20px 40px;overflow-y:auto;height:100%;}
.cd__back{display:inline-flex;align-items:center;gap:6px;font-size:13px;font-weight:600;color:var(--color-primary);cursor:pointer;width:fit-content;flex-shrink:0;}
.cd__back:hover{opacity:.7;}
.cd__chat-state{padding:20px 24px;border-radius:16px;background:var(--color-card);border:1px solid var(--color-border);font-size:14px;color:var(--color-text-tertiary);text-align:center;}
.cd__chat-state--error{color:#FF5C6C;background:#FFF5F5;border-color:#FFE0E0;}

/* ═══ Hero — 课程信息 ═══ */
.cd__hero{display:flex;align-items:center;justify-content:space-between;padding:20px 24px;background:var(--color-card);border-radius:20px;border:1px solid var(--color-border);box-shadow:var(--shadow-sm);flex-shrink:0;}
.cd__hero-left{display:flex;align-items:center;gap:14px;}
.cd__hero-cover{width:56px;height:56px;border-radius:16px;background:var(--color-primary-light);display:flex;align-items:center;justify-content:center;font-size:28px;flex-shrink:0;}
.cd__hero-name{font-size:22px;font-weight:700;color:var(--color-text);}
.cd__hero-meta{font-size:13px;color:var(--color-text-tertiary);margin-top:2px;}
.cd__hero-tags{display:flex;gap:8px;}
.cd__hero-tag{font-size:12px;font-weight:500;padding:5px 14px;border-radius:20px;}

/* ═══ Stats ═══ */
.cd__stats{display:grid;grid-template-columns:repeat(4,1fr);gap:12px;flex-shrink:0;}
.cd__stat{background:var(--color-card);border-radius:16px;border:1px solid var(--color-border);padding:16px 18px;display:flex;align-items:flex-start;gap:10px;transition:all 250ms ease;}
.cd__stat:hover{transform:translateY(-2px);box-shadow:var(--shadow-md);}
.cd__stat-icon{width:38px;height:38px;border-radius:10px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cd__stat-val{font-size:24px;font-weight:700;color:var(--color-text);white-space:nowrap;}
.cd__suf{font-size:13px;color:var(--color-text-tertiary);white-space:nowrap;font-weight:500;}
.cd__stat-label{font-size:12px;color:var(--color-text-secondary);margin-top:2px;}

/* ═══ AI Banner ═══ */
.cd__ai-banner{display:flex;align-items:center;justify-content:space-between;padding:16px 20px;background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-radius:16px;border:1px solid rgba(223,232,255,.6);gap:16px;flex-shrink:0;}
.cd__ai-banner-left{display:flex;align-items:flex-start;gap:12px;flex:1;}
.cd__ai-banner-left strong{font-size:15px;color:var(--color-text);display:block;margin-bottom:2px;}
.cd__ai-banner-left p{font-size:12px;color:#475569;line-height:1.5;}
.cd__ai-banner-left p strong{font-size:12px;display:inline;}
.cd__ai-banner-btn{display:inline-flex;align-items:center;gap:6px;padding:9px 20px;border-radius:12px;font-size:13px;font-weight:600;background:var(--color-primary-gradient);color:#fff;cursor:pointer;transition:all 200ms ease;flex-shrink:0;border:none;}
.cd__ai-banner-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}

/* ═══ Grid ═══ */
.cd__grid{display:grid;grid-template-columns:1fr 1fr;gap:14px;flex-shrink:0;}
.cd__card{background:var(--color-card);border-radius:18px;border:1px solid var(--color-border);padding:20px 22px;box-shadow:var(--shadow-xs);}
.cd__card h3{font-size:15px;font-weight:700;color:var(--color-text);margin-bottom:14px;display:flex;align-items:center;gap:6px;}
.cd__card--ai{background:linear-gradient(135deg,rgba(248,250,255,.9),rgba(245,243,255,.9));border-color:rgba(223,232,255,.6);}

/* Chapters */
.cd__chapters{display:flex;flex-direction:column;gap:4px;}
.cd__chapter{display:flex;align-items:center;gap:10px;padding:7px 0;}
.cd__chapter-dot{width:7px;height:7px;border-radius:50%;flex-shrink:0;}
.cd__chapter--done .cd__chapter-dot{background:#24C26A;}
.cd__chapter--current .cd__chapter-dot{background:#4F7BFF;box-shadow:0 0 0 3px rgba(79,123,255,.15);}
.cd__chapter--upcoming .cd__chapter-dot{background:#E2E8F0;}
.cd__chapter-body{flex:1;min-width:0;}
.cd__chapter-name{font-size:13px;color:#475569;}
.cd__chapter--done .cd__chapter-name{color:#94A3B8;}
.cd__chapter-bar{height:4px;background:#EEF2F7;border-radius:2px;overflow:hidden;margin-top:3px;}
.cd__chapter-fill{height:100%;background:#4F7BFF;border-radius:2px;transition:width 1s ease;}
.cd__chapter-tag{font-size:11px;font-weight:600;flex-shrink:0;}
.cd__chapter-tag--done{color:#24C26A;}.cd__chapter-tag--current{color:#4F7BFF;}.cd__chapter-tag--upcoming{color:#CBD5E1;}

/* AI Tutor */
.cd__ai-tutor{display:flex;flex-direction:column;gap:10px;margin-bottom:12px;}
.cd__ai-tutor-item{display:flex;align-items:flex-start;gap:8px;font-size:12px;color:#475569;line-height:1.5;}
.cd__ai-tutor-btn{display:inline-flex;align-items:center;gap:6px;padding:9px 18px;border-radius:12px;font-size:13px;font-weight:600;background:var(--color-primary-gradient);color:#fff;cursor:pointer;transition:all 200ms ease;border:none;}
.cd__ai-tutor-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}

/* KG */
.cd__kg{display:flex;flex-wrap:wrap;gap:6px;margin-bottom:12px;}
.cd__kg-svg{display:block;margin:0 auto 12px;}
.cd__kg-dot{font-size:11px;padding:4px 10px;border-radius:16px;font-weight:500;}
.cd__kg--green{background:#EAFBF1;color:#24C26A;}.cd__kg--yellow{background:#FFF8ED;color:#F6A623;}
.cd__kg--red{background:#FFF0F2;color:#FF5C6C;}.cd__kg--gray{background:#F1F5F9;color:#94A3B8;}
.cd__kg-legend{display:flex;gap:14px;font-size:11px;color:#94A3B8;margin-bottom:6px;}
.cd__kg-leg{display:inline-block;width:6px;height:6px;border-radius:2px;margin-right:3px;}
.cd__kg-leg--green{background:#24C26A;}.cd__kg-leg--yellow{background:#F6A623;}.cd__kg-leg--red{background:#FF5C6C;}.cd__kg-leg--gray{background:#CBD5E1;}
.cd__kg-ai{font-size:11px;color:var(--color-primary);display:flex;align-items:center;gap:4px;}

/* 今日任务 */
.cd__today{display:flex;flex-direction:column;gap:6px;margin-bottom:12px;padding:10px 12px;background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border:1px solid #DFE8FF;border-radius:12px;}
.cd__today-item{display:flex;align-items:center;gap:10px;padding:6px 0;}
.cd__today-dot{width:8px;height:8px;border-radius:50%;background:#CBD5E1;flex-shrink:0;}
.cd__today-dot--active{background:#4F7BFF;box-shadow:0 0 0 3px rgba(79,123,255,.15);}
.cd__today-body{flex:1;min-width:0;}.cd__today-title{font-size:13px;font-weight:600;color:#1d2129;}.cd__today-meta{font-size:11px;color:#64748b;margin-top:2px;}

/* Tasks */
.cd__tasks{display:flex;flex-direction:column;gap:6px;}
.cd__task{display:flex;align-items:center;gap:10px;padding:8px 0;border-bottom:1px solid #F1F5F9;}
.cd__task:last-child{border-bottom:none;}
.cd__task-dot{width:6px;height:6px;border-radius:50%;flex-shrink:0;}
.cd__task-dot--done{background:#24C26A;}.cd__task-dot--pending{background:#F6A623;}.cd__task-dot--upcoming{background:#6D5EF9;}
.cd__task-body{flex:1;min-width:0;}.cd__task-title{font-size:13px;font-weight:600;color:var(--color-text);}.cd__task-meta{font-size:11px;color:var(--color-text-tertiary);}
.cd__task-score{font-size:13px;font-weight:700;}.cd__task-score.good{color:#24C26A;}.cd__task-score.warn{color:#F6A623;}
.cd__task-btn{padding:5px 12px;border-radius:8px;font-size:11px;font-weight:600;background:var(--color-primary-light);color:var(--color-primary);cursor:pointer;transition:all 200ms ease;border:none;}
.cd__task-btn:hover{background:var(--color-primary);color:#fff;}
.cd__task-btn--outline{background:var(--color-card);border:1px solid var(--color-border);color:var(--color-text-secondary);}
.cd__task-btn--outline:hover{background:var(--color-bg-alt);color:var(--color-primary);}

@media(max-width:900px){.cd__grid{grid-template-columns:1fr}.cd__stats{grid-template-columns:repeat(2,1fr)}.cd__ai-banner{flex-direction:column}}
</style>
