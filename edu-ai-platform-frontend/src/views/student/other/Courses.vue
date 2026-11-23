<script setup>
import { ref, onMounted } from 'vue'
import { apiFetch } from '@/api/apiFetch'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { Sparkles, Target, BookOpen, CheckCircle2, AlertTriangle, X, Circle, Plus } from '@lucide/vue'

const router = useRouter()
const authStore = useAuthStore()

/** 课程列表 — GET /course/list（直接用后端返回的真实课程 id；进度/掌握度由 /course/statistics/student 补充，知识点掌握度由 /course/{id}/mastery 补充） */
const courses = ref([])
const COURSE_COLORS = ['#4F7BFF', '#6D5EF9', '#24C26A', '#F6A623', '#06B6D4', '#FF5C6C', '#8B5CF6', '#3B82F6', '#10B981']

async function fetchCourses() {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/course/list?userId=${uid}`)
    const list = json.code === 1 && Array.isArray(json.data) ? json.data : []
    courses.value = list.map((c, i) => ({
      courseId: c.id,
      name: c.name,
      teacher: c.teacherName || '讲师',
      mastery: 0,
      progress: 0,
      mastered: [],
      weak: [],
      ai: c.description || 'AI学习建议待生成',
      color: COURSE_COLORS[i % COURSE_COLORS.length],
    }))
    fetchCourseStats(courses.value)
    fetchCourseMastery(courses.value)
  } catch (e) {
    console.error('[Courses] 课程加载失败:', e)
  }
}

/** 每门课进度/掌握度 — GET /course/statistics/student */
async function fetchCourseStats(list) {
  const uid = authStore.userId ?? 1
  await Promise.all(list.map(async c => {
    try {
      const json = await apiFetch(`/course/statistics/student?courseId=${c.courseId}&studentId=${uid}`)
      if (json.code === 1 && json.data) {
        c.mastery = Math.round(json.data.knowledgeCoverRate || 0)
        c.progress = Math.round(json.data.totalProgress || 0)
      }
    } catch (e) { /* 单门课统计失败忽略 */ }
  }))
}

/** 每门课知识点掌握度 — GET /course/{courseId}/mastery?studentId=（已掌握 masterRate>=60，待学习 <60） */
async function fetchCourseMastery(list) {
  const uid = authStore.userId ?? 1
  const MASTERED_THRESHOLD = 60
  await Promise.all(list.map(async c => {
    try {
      const json = await apiFetch(`/course/${c.courseId}/mastery?studentId=${uid}`)
      if (json.code === 1 && Array.isArray(json.data)) {
        c.mastered = json.data
          .filter(m => (m.masterRate ?? 0) >= MASTERED_THRESHOLD)
          .sort((a, b) => b.masterRate - a.masterRate)
          .map(m => m.knowledgeId)
          .slice(0, 4)
        c.weak = json.data
          .filter(m => (m.masterRate ?? 0) < MASTERED_THRESHOLD)
          .sort((a, b) => a.masterRate - b.masterRate)
          .map(m => m.knowledgeId)
          .slice(0, 4)
      }
    } catch (e) { /* 单门课掌握度失败忽略 */ }
  }))
}

onMounted(() => {
  fetchCourses()
  fetchOverview()
})

/* ── 统计概览：GET /task/overview（已完成任务、平均掌握率） ── */
const finishedTaskCount = ref(null)
const avgAccuracyPct = ref(null)

async function fetchOverview() {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/task/overview?userId=${uid}`)
    if (json.code === 1 && json.data) {
      finishedTaskCount.value = json.data.finishedTaskCount
      avgAccuracyPct.value = json.data.averageAccuracy != null ? Math.round(json.data.averageAccuracy * 100) : null
    }
  } catch (e) {
    console.error('[Courses] 任务概览加载失败:', e)
  }
}

/* ── 加入课程：POST /course/join?courseId=&studentId= ── */
const API_BASE = '/api'
const showJoin = ref(false)
const joinInput = ref('')
const joinMsg = ref('')
const joining = ref(false)

async function doJoinCourse() {
  const cid = Number(joinInput.value)
  if (!cid || !Number.isInteger(cid) || cid < 1) {
    joinMsg.value = '请输入有效的课程ID（正整数）'
    return
  }
  joining.value = true
  joinMsg.value = ''
  try {
    const qs = new URLSearchParams({ courseId: String(cid), studentId: String(authStore.userId ?? 1) })
    const json = await apiFetch(`/course/join?${qs}`, { method: 'POST' })
    if (json.code !== 1) throw new Error(json.message || '加入失败')
    joinMsg.value = '✅ 加入成功，正在进入课程...'
    fetchCourses()  // 刷新课程列表，让新课程立即出现
    setTimeout(() => {
      showJoin.value = false
      joinInput.value = ''
      joinMsg.value = ''
      router.push('/student/courses/' + cid)
    }, 800)
  } catch (e) {
    joinMsg.value = '❌ ' + (e instanceof Error ? e.message : '加入失败')
  } finally {
    joining.value = false
  }
}

</script>

<template>
  <div class="sc">
    <!-- 顶部操作栏 -->
    <div class="sc__topbar">
      <button class="sc__btn sc__btn--primary" @click="showJoin = true"><Plus :size="14"/> 加入课程</button>
    </div>

    <!-- 数据卡片 -->
    <div class="sc__stats">
      <div class="sc__stat">
        <span class="sc__stat-icon" style="background:#EEF2FF;color:#4F7BFF"><BookOpen :size="20"/></span>
        <div class="sc__stat-info">
          <span class="sc__stat-val">{{ courses.length }}<small>门</small></span>
          <span class="sc__stat-label">学习课程</span>
        </div>
      </div>
      <div class="sc__stat">
        <span class="sc__stat-icon" style="background:#EAFBF1;color:#24C26A"><CheckCircle2 :size="20"/></span>
        <div class="sc__stat-info">
          <span class="sc__stat-val">{{ finishedTaskCount ?? '--' }}<small>项</small></span>
          <span class="sc__stat-label">已完成任务</span>
        </div>
      </div>
      <div class="sc__stat">
        <span class="sc__stat-icon" style="background:#F0EEFF;color:#6D5EF9"><Target :size="20"/></span>
        <div class="sc__stat-info">
          <span class="sc__stat-val">{{ avgAccuracyPct ?? '--' }}<small>%</small></span>
          <span class="sc__stat-label">平均掌握率</span>
        </div>
      </div>
    </div>

    <!-- Middle: Tasks + Courses Grid -->
    <div class="sc__grid">
      <div class="sc__main">
        <!-- 学习进度 -->
        <div class="sc__card">
          <div class="sc__card-hd"><Target :size="15"/> 学习进度</div>
          <div class="sc__tasks">
            <div v-for="c in courses" :key="c.name" class="sc__task">
              <span class="sc__task-dot sc__task-dot--progress" :style="{background:c.color}"/>
              <div class="sc__task-body">
                <span class="sc__task-label">{{ c.name }}</span>
                <div class="sc__task-path">
                  <span v-for="(m,i) in c.mastered" :key="m" class="sc__task-node sc__task-node--done"><CheckCircle2 :size="10"/> {{ m }}</span>
                  <span v-for="(w,i) in c.weak" :key="w" class="sc__task-node sc__task-node--next"><Circle :size="10"/> {{ w }}</span>
                </div>
              </div>
              <div class="sc__task-right">
                <span class="sc__task-pct">{{ c.progress }}%</span>
                <button class="sc__task-btn" @click="router.push('/student/ai-tutor?courseId=' + c.courseId)">继续学习</button>
              </div>
            </div>
          </div>
        </div>

        <!-- Course Cards -->
        <div class="sc__courses">
          <div v-for="c in courses" :key="c.name" class="sc__course" :style="{'--cc':c.color}">
            <!-- Header -->
            <div class="sc__course-hd">
              <span class="sc__course-icon" :style="{background:c.color+'18',color:c.color}"><BookOpen :size="20"/></span>
              <div>
                <strong>{{ c.name }}</strong>
                <span class="sc__course-meta">掌握程度 {{ c.mastery }}%</span>
              </div>
            </div>

            <!-- Progress -->
            <div class="sc__course-progress">
              <span class="sc__course-progress-label">学习进度</span>
              <div class="sc__course-bar">
                <div class="sc__course-bar-fill" :style="{width:c.progress+'%',background:c.color}"/>
              </div>
              <span class="sc__course-pct">{{ c.progress }}%</span>
            </div>

            <!-- Tags -->
            <div class="sc__course-tags">
              <span v-for="m in c.mastered" :key="m" class="sc__course-tag sc__course-tag--good"><CheckCircle2 :size="11"/> {{ m }}</span>
              <span v-for="w in c.weak" :key="w" class="sc__course-tag sc__course-tag--weak"><AlertTriangle :size="11"/> {{ w }}</span>
            </div>

            <!-- AI Suggestion -->
            <div class="sc__course-ai-card">
              <div class="sc__course-ai-top">
                <span class="sc__course-ai-icon"><Sparkles :size="12"/></span>
                <span class="sc__course-ai-title">AI学习建议</span>
              </div>
              <p class="sc__course-ai-text">{{ c.ai }}</p>
            </div>

            <!-- Buttons -->
            <div class="sc__course-btns">
              <button class="sc__course-enter" @click="router.push('/student/courses/' + c.courseId)">进入课程</button>
            </div>
          </div>
        </div>
      </div>

    </div>

    <!-- 加入课程弹窗（POST /course/join） -->
    <Transition name="sc-slide">
      <div v-if="showJoin" class="sc__overlay" @click.self="showJoin = false">
        <div class="sc__join">
          <div class="sc__panel-hd">
            <div>
              <h2><BookOpen :size="20"/> 加入课程</h2>
              <p>填写课程ID，加入后即可开始学习</p>
            </div>
            <button @click="showJoin = false"><X :size="20"/></button>
          </div>
          <div class="sc__join-body">
            <input
              v-model="joinInput"
              type="text"
              inputmode="numeric"
              pattern="[0-9]*"
              placeholder="请输入课程ID，如 6"
              class="sc__join-input"
              @keyup.enter="doJoinCourse()"
            />
            <p v-if="joinMsg" class="sc__join-msg" :class="{ 'sc__join-msg--err': joinMsg.startsWith('❌') }">{{ joinMsg }}</p>
            <button class="sc__join-btn" :disabled="joining || joinInput.trim() === ''" @click="doJoinCourse()">
              {{ joining ? '加入中…' : '确认加入' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.sc{display:flex;flex-direction:column;gap:10px;height:100%;overflow:hidden;padding:12px 24px 8px;max-width:1400px;margin:0 auto;width:100%;}

.sc__btn{display:inline-flex;align-items:center;gap:4px;padding:7px 16px;border-radius:10px;font-size:12px;font-weight:600;cursor:pointer;transition:all 200ms ease;}
.sc__btn--primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;}.sc__btn--primary:hover{box-shadow:0 4px 12px rgba(79,123,255,.3);}
.sc__btn--ghost{background:#FFFFFF;color:#64748B;border:1px solid #EEF2F7;}.sc__btn--ghost:hover{color:#4F7BFF;}
.sc__topbar{display:flex;justify-content:flex-end;flex-shrink:0;}

/* 加入课程弹窗 */
.sc__join{width:360px;max-width:92vw;background:#FFFFFF;border-radius:18px;box-shadow:0 24px 80px rgba(15,23,42,.15);overflow:hidden;}
.sc__join-body{display:flex;flex-direction:column;gap:10px;padding:16px 24px 24px;}
.sc__join-input{padding:11px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:14px;outline:none;}
.sc__join-input:focus{border-color:#4F7BFF;}
.sc__join-msg{font-size:12px;color:#24C26A;}
.sc__join-msg--err{color:#FF5C6C;}
.sc__join-btn{padding:10px;border-radius:10px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:13px;font-weight:600;cursor:pointer;border:none;transition:all 200ms ease;}
.sc__join-btn:hover{box-shadow:0 4px 12px rgba(79,123,255,.3);}
.sc__join-btn:disabled{opacity:.5;cursor:not-allowed;}
.sc__btn--sm{padding:5px 10px;font-size:11px;border-radius:8px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;flex-shrink:0;}

/* Card */
.sc__card{background:var(--color-card);border-radius:16px;border:1px solid var(--color-border);padding:14px 18px;}
.sc__card--ai{background:linear-gradient(135deg,rgba(238,242,255,.9),rgba(245,243,255,.9));border-color:rgba(79,123,255,.12);}
.sc__card-hd{font-size:14px;font-weight:700;color:var(--color-text);display:flex;align-items:center;gap:8px;margin-bottom:10px;}

/* ═══ Stats — compact ═══ */
.sc__stats{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;flex-shrink:0;}
.sc__stat{display:flex;align-items:center;gap:10px;padding:12px 16px;background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);}
.sc__stat-icon{width:32px;height:32px;border-radius:8px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.sc__stat-info{flex:1;}
.sc__stat-val{font-size:24px;font-weight:700;color:var(--color-text);line-height:1.1;display:block;}
.sc__stat-val small{font-size:13px;font-weight:500;color:var(--color-text-tertiary);}
.sc__stat-label{font-size:11px;color:var(--color-text-secondary);}

/* ═══ Grid ═══ */
.sc__grid{display:flex;flex:1;min-height:0;overflow:hidden;}
.sc__main{flex:1;display:flex;flex-direction:column;gap:10px;overflow-y:auto;min-width:0;}

/* ═══ 学习进度 ═══ */
.sc__tasks{display:flex;flex-direction:column;gap:8px;}
.sc__task{display:flex;align-items:center;gap:14px;padding:12px 16px;border-radius:12px;background:var(--color-bg-alt);transition:all var(--transition-base);}
.sc__task:hover{border-color:var(--color-primary);}
.sc__task-dot{width:8px;height:8px;border-radius:50%;flex-shrink:0;}
.sc__task-body{flex:1;min-width:0;display:flex;align-items:center;gap:12px;}
.sc__task-label{font-size:13px;font-weight:600;color:var(--color-text);white-space:nowrap;min-width:90px;}
.sc__task-path{display:flex;flex-wrap:wrap;gap:4px;flex:1;}
.sc__task-node{display:inline-flex;align-items:center;gap:3px;padding:3px 8px;border-radius:6px;font-size:10px;font-weight:500;}
.sc__task-node--done{background:#EAFBF1;color:#16A34A;}
.sc__task-node--next{background:var(--color-primary-light);color:var(--color-primary);}
.sc__task-right{display:flex;align-items:center;gap:10px;flex-shrink:0;}
.sc__task-pct{font-size:18px;font-weight:700;color:var(--color-text);min-width:38px;text-align:right;}
.sc__task-btn{padding:6px 14px;border-radius:8px;font-size:11px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;transition:all var(--transition-base);border:none;white-space:nowrap;}
.sc__task-btn:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}

/* ═══ 课程卡片 — 2-col ═══ */
.sc__courses{display:grid;grid-template-columns:1fr 1fr 1fr;gap:10px;}
.sc__course{display:flex;flex-direction:column;gap:16px;padding:20px 22px;background:var(--color-card);border-radius:20px;border:1px solid var(--color-border);box-shadow:var(--shadow-sm);transition:all 300ms ease;}
.sc__course:hover{transform:translateY(-4px);box-shadow:var(--shadow-lg);border-color:var(--cc);}

/* Header */
.sc__course-hd{display:flex;align-items:center;gap:12px;}
.sc__course-icon{width:44px;height:44px;border-radius:12px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.sc__course-hd strong{font-size:16px;font-weight:700;color:var(--color-text);display:block;line-height:1.2;}
.sc__course-meta{font-size:11px;color:var(--color-text-tertiary);}

/* Progress */
.sc__course-progress{display:flex;align-items:center;gap:10px;}
.sc__course-progress-label{font-size:11px;color:var(--color-text-secondary);flex-shrink:0;}
.sc__course-bar{flex:1;height:6px;background:var(--color-border);border-radius:3px;overflow:hidden;}
.sc__course-bar-fill{height:100%;border-radius:3px;transition:width 1s cubic-bezier(0.23,1,0.32,1);}
.sc__course-pct{font-size:12px;font-weight:600;color:var(--color-text);}

/* Tags */
.sc__course-tags{display:flex;flex-wrap:wrap;gap:6px;}
.sc__course-tag{display:inline-flex;align-items:center;gap:4px;font-size:11px;font-weight:500;padding:3px 10px;border-radius:20px;}
.sc__course-tag--good{background:#EAFBF1;color:#16A34A;}.sc__course-tag--weak{background:#FFF8ED;color:#D97706;}

/* AI Suggestion */
.sc__course-ai-card{background:linear-gradient(135deg,#EEF2FF,#F0EEFF);border-radius:14px;padding:14px 16px;}
.sc__course-ai-top{display:flex;align-items:center;gap:6px;margin-bottom:6px;}
.sc__course-ai-icon{width:22px;height:22px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.sc__course-ai-title{font-size:12px;font-weight:600;color:var(--color-primary);}
.sc__course-ai-text{font-size:12px;color:#475569;line-height:1.5;margin:0;}

/* Buttons */
.sc__course-btns{display:flex;}
.sc__course-enter{flex:1;padding:10px;border-radius:12px;font-size:13px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;transition:all var(--transition-base);border:none;text-align:center;}
.sc__course-enter:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);transform:translateY(-1px);}

/* ═══ AI分析 ═══ */
.sc__analysis-item{display:flex;align-items:flex-start;gap:8px;padding:10px 12px;border-radius:10px;background:rgba(255,255,255,.7);margin-bottom:6px;font-size:12px;color:var(--color-text-secondary);line-height:1.5;}
.sc__analysis-item strong{color:var(--color-text);}

/* ═══════ 弹窗通用 ═══════ */
.sc__overlay{position:fixed;inset:0;background:rgba(15,23,42,.35);backdrop-filter:blur(8px);z-index:600;display:flex;justify-content:flex-end;}
.sc__panel-hd{display:flex;align-items:flex-start;justify-content:space-between;padding:24px 28px 20px;border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.sc__panel-hd h2{font-size:19px;font-weight:700;color:#1d2129;display:flex;align-items:center;gap:8px;}
.sc__panel-hd p{font-size:13px;color:#94A3B8;margin-top:4px;}
.sc__panel-hd button{color:#94A3B8;cursor:pointer;padding:6px;border-radius:10px;transition:all 200ms ease;}
.sc__panel-hd button:hover{background:#F1F5F9;color:#475569;}

/* Slide */
.sc-slide-enter-active{transition:all .3s cubic-bezier(.23,1,.32,1);}
.sc-slide-leave-active{transition:all .25s ease-in;}
.sc-slide-enter-from,.sc-slide-leave-to{transform:translateX(100%);}

@media(max-width:1000px){.sc__grid{flex-direction:column}}
</style>
