<script setup>
import { ref, reactive, computed, nextTick, watch, onMounted } from 'vue'
import { get } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import { useTeacherName } from '@/composables/useTeacherName'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import SelectionContinue from '@/components/common/SelectionContinue.vue'
import { Bot, Send, X } from '@lucide/vue'

const authStore = useAuthStore()
const { teacherName } = useTeacherName()
const API_BASE = '/api'
const uid = computed(() => authStore.userId ?? 1)

/* ═══════════ 聊天（GET /ai/teacher/chat SSE）═══════════ */
const messages = ref([])
const input = ref('')
const sending = ref(false)
const chatError = ref('')
const chatBody = ref(null)

// 发送消息 / AI 流式回复时自动滚动到底部：用户上翻看历史时不强制拉回，滚回底部后恢复跟随
let userAtBottom = true
watch(messages, () => {
  nextTick(() => {
    const el = chatBody.value
    if (el && userAtBottom) requestAnimationFrame(() => { el.scrollTop = el.scrollHeight })
  })
}, { deep: true })

/** 追加 SSE 流文本（兼容 data: 前缀与纯文本） */
function appendSSEText(raw, aiMsg) {
  const cleaned = raw.replace(/\r/g, '')
  const lines = cleaned.split('\n')
  for (const line of lines) {
    const t = line.trim()
    if (!t) continue
    if (t.startsWith('data:')) {
      const d = t.slice(5).trim()
      if (d && !d.startsWith('[DONE')) aiMsg.message += d
    } else if (!t.startsWith('[')) {
      aiMsg.message += t
    }
  }
}

async function loadHistory() {
  try {
    const data = await get(`/ai/teacher/history/${uid.value}`)
    messages.value = Array.isArray(data?.messages) ? data.messages : []
  } catch (e) {
    chatError.value = e.message || '加载历史失败'
  }
}

let chatController = null

async function sendMessage(text) {
  const content = (text ?? input.value).trim()
  if (!content || sending.value) return
  messages.value.push({ id: null, msgSeq: messages.value.length + 1, role: 'user', message: content, sentAt: new Date().toISOString() })
  const aiMsg = reactive({ id: null, role: 'ai', message: '', sentAt: '' })
  messages.value.push(aiMsg)
  input.value = ''
  sending.value = true
  chatError.value = ''
  chatController = new AbortController()
  const timeoutId = setTimeout(() => chatController.abort(), 60000) // 60s 超时保护
  try {
    const token = localStorage.getItem('edutwin_token') || ''
    const resp = await fetch(`${API_BASE}/ai/teacher/chat`, {
      method: 'POST',
      signal: chatController.signal,
      headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
      body: JSON.stringify({ userId: uid.value, message: content, additionalData: null }),
    })
    if (!resp.body) { aiMsg.message = '(AI 无响应)'; return }
    const reader = resp.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let done = false
    while (!done) {
      const { done: isDone, value } = await reader.read()
      if (isDone) break
      buffer += decoder.decode(value, { stream: true })
      const doneIdx = buffer.indexOf('[DONE')
      if (doneIdx !== -1) {
        const tail = buffer.slice(doneIdx + 5)
        const m = tail.match(/\d+/)
        if (m) aiMsg.id = Number(m[0])
        buffer = buffer.slice(0, doneIdx)
        done = true
      }
      appendSSEText(buffer, aiMsg)
      buffer = ''
    }
    if (!aiMsg.message) aiMsg.message = '(AI 暂无输出)'
  } catch (e) {
    if (e.name === 'AbortError') {
      aiMsg.message = aiMsg.message ? aiMsg.message + '\n\n（已停止生成）' : '⏹ 已停止生成'
    } else {
      aiMsg.message = '发送失败：' + (e.message || '')
    }
  } finally {
    clearTimeout(timeoutId)
    chatController = null
    sending.value = false
  }
}

/** 停止当前生成 */
function stopSending() {
  if (chatController) chatController.abort()
}

function sendQuick(t) { sendMessage(t) }

/* ═══════════ 历史抽屉 ═══════════ */
const showHistory = ref(false)
const historyLoading = ref(false)
const historyError = ref('')
const historyMessages = ref([])

async function openHistory() {
  showHistory.value = true
  historyLoading.value = true
  historyError.value = ''
  try {
    const data = await get(`/ai/teacher/history/${uid.value}`)
    historyMessages.value = data?.messages || []
  } catch (e) {
    historyError.value = e.message || '加载失败'
  } finally {
    historyLoading.value = false
  }
}

/* ═══════════ 右侧数据面板 ═══════════ */
const courseStats = ref([])   // GET /course/overview
const taskStats = ref([])     // GET /task/teacher
const classStats = ref([])    // GET /course/class-overview

async function loadSidebarData() {
  try {
    const [courses, tasks, classes] = await Promise.allSettled([
      get('/course/overview', { teacherId: uid.value }),
      get('/task/teacher', { teacherId: uid.value }),
      get('/course/class-overview', { teacherId: uid.value }),
    ])
    if (courses.status === 'fulfilled') {
      courseStats.value = (Array.isArray(courses.value) ? courses.value : []).map(c => ({
        id: c.courseId,
        name: c.courseName || '课程',
        progress: Math.min(100, Math.round(c.avgProgress || 0)),
        scoreRate: Math.min(100, Math.round(c.avgScoreRate || 0)),
        submitRate: Math.min(100, Math.round(c.avgSubmitRate || 0)),
        weakest: c.weakestKnowledge || '',
      }))
    }
    if (tasks.status === 'fulfilled') {
      taskStats.value = (Array.isArray(tasks.value) ? tasks.value : []).map(t => ({
        id: t.taskId,
        title: t.title,
        course: t.courseName,
        submitted: t.submittedCount ?? 0,
        total: t.totalStudents ?? 0,
        graded: t.gradedCount ?? 0,
        pending: t.pendingCount ?? 0,
        deadline: t.deadline ? String(t.deadline).replace('T', ' ').slice(0, 10) : '',
      }))
    }
    if (classes.status === 'fulfilled') {
      classStats.value = (Array.isArray(classes.value) ? classes.value : []).map(c => ({
        name: c.className,
        students: c.studentCount ?? 0,
      }))
    }
  } catch (e) {
    console.error('[Workbench] 右侧数据加载失败:', e)
  }
}

const totalStudents = computed(() => classStats.value.reduce((s, c) => s + (c.students || 0), 0))
const pendingGrading = computed(() => taskStats.value.reduce((s, t) => s + (t.pending || 0), 0))
const gradedCount = computed(() => taskStats.value.reduce((s, t) => s + (t.graded || 0), 0))
const avgProgress = computed(() => {
  if (!courseStats.value.length) return 0
  return Math.round(courseStats.value.reduce((s, c) => s + c.progress, 0) / courseStats.value.length)
})

onMounted(() => {
  loadHistory(); loadSidebarData()
  // 记录用户是否停在底部：上翻即暂停自动跟随，滚回底部恢复
  const el = chatBody.value
  if (el) el.addEventListener('scroll', () => {
    userAtBottom = el.scrollHeight - el.scrollTop - el.clientHeight < 40
  }, { passive: true })
})
</script>

<template>
  <div class="wt">
    <!-- ═══ 主聊天区 ═══ -->
    <div class="wt__main">
      <header class="wt__topbar">
        <div class="wt__topbar-left">
          <h1>智能教学助手</h1>
        </div>
        <div class="wt__topbar-right">
          <button class="wt__topbar-btn" @click="openHistory()">📋 对话记录</button>
        </div>
      </header>

      <!-- 聊天 -->
      <div class="wt__chat" ref="chatBody">
        <div v-if="!messages.length" class="wt__greeting">
          <div class="wt__greeting-left">
            <h2>{{ teacherName }}，您好！👋</h2>
            <p>我是您的 AI 教学助手，可以帮助您备课、出题、分析学情、批改作业等</p>
          </div>
        </div>

        <div v-for="(m, i) in messages" :key="i" class="wt__msg" :class="m.role === 'user' ? 'wt__msg--user' : 'wt__msg--ai'">
          <span v-if="m.role !== 'user'" class="wt__msg-avatar"><Bot :size="18"/></span>
          <div class="wt__msg-content">
            <div v-if="m.role === 'user'" class="wt__msg-bubble wt__msg-bubble--user">{{ m.message }}</div>
            <div v-else class="wt__msg-bubble wt__msg-bubble--ai">
              <MarkdownContent :content="m.message" :streaming="sending && i === messages.length - 1"/>
              <AiGeneratedNotice v-if="m.message"/>
            </div>
          </div>
        </div>
        <p v-if="chatError" class="wt__chat-error">{{ chatError }}</p>
      </div>

      <!-- 选中 AI 文字 → 继续讲解 -->
      <SelectionContinue
        ai-msg-selector=".wt__msg--ai"
        :streaming="sending"
        color="#4F7BFF"
        @continue="sendMessage"
      />

      <!-- 输入 -->
      <div class="wt__input-area">
        <div class="wt__input-row">
          <div class="wt__input-wrap">
            <input v-model="input" placeholder="输入您的教学问题，按Enter发送" class="wt__input-field" @keyup.enter="sendMessage()"/>
            <button class="wt__input-send" :disabled="!input.trim() && !sending" @click="sending ? stopSending() : sendMessage()">
              <span v-if="sending" class="stop-icon"></span>
              <Send v-else :size="18"/>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- ═══ 右侧数据面板 ═══ -->
    <aside class="wt__right">
      <!-- Card 1: 教学概览 -->
      <div class="wt__card">
        <div class="wt__card-hd"><span>📊 教学概览</span></div>
        <div class="wt__stat-grid">
          <div class="wt__stat"><strong>{{ courseStats.length }}</strong><span>课程</span></div>
          <div class="wt__stat"><strong>{{ totalStudents }}</strong><span>在学学生</span></div>
          <div class="wt__stat" :class="{'wt__stat--warn': pendingGrading > 0}"><strong>{{ pendingGrading }}</strong><span>待批改</span></div>
          <div class="wt__stat"><strong>{{ gradedCount }}</strong><span>已批改</span></div>
        </div>
        <div class="wt__avg"><span>平均课程进度</span><strong>{{ avgProgress }}%</strong></div>
      </div>

      <!-- Card 2: 课程学情 -->
      <div class="wt__card wt__card--fill">
        <div class="wt__card-hd"><span>📚 课程学情</span></div>
        <div class="wt__scroll">
          <div v-if="!courseStats.length" class="wt__empty">暂无课程学情数据</div>
          <div v-for="c in courseStats" :key="c.id" class="wt__course">
            <div class="wt__course-top"><strong>{{ c.name }}</strong><span>{{ c.progress }}%</span></div>
            <div class="wt__course-bar"><div class="wt__course-fill" :style="{width: c.progress + '%'}"/></div>
            <div class="wt__course-meta"><span>均分 {{ c.scoreRate }}</span><span>提交率 {{ c.submitRate }}%</span></div>
            <p v-if="c.weakest" class="wt__course-weak">薄弱：{{ c.weakest }}</p>
          </div>
        </div>
      </div>

      <!-- Card 3: 教学任务 -->
      <div class="wt__card wt__card--fill">
        <div class="wt__card-hd"><span>📋 教学任务</span></div>
        <div class="wt__scroll">
          <div v-if="!taskStats.length" class="wt__empty">暂无任务数据</div>
          <div v-for="t in taskStats" :key="t.id" class="wt__task" :class="{'wt__task--pending': t.pending > 0}">
            <div class="wt__task-top">
              <strong>{{ t.title }}</strong>
              <span v-if="t.pending > 0" class="wt__task-tag">待批改 {{ t.pending }}</span>
            </div>
            <div class="wt__task-meta">
              <span>{{ t.course }}</span>
              <span>提交 {{ t.submitted }}/{{ t.total }}</span>
              <span>已批 {{ t.graded }}</span>
            </div>
            <div class="wt__task-foot"><span>截止 {{ t.deadline || '—' }}</span></div>
          </div>
        </div>
      </div>
    </aside>

    <!-- ═══ 历史抽屉 ═══ -->
    <Transition name="wt-slide">
      <div v-if="showHistory" class="wt__history-overlay" @click.self="showHistory = false">
        <div class="wt__history">
          <div class="wt__history-hd">
            <h2>📋 对话记录</h2>
            <button @click="showHistory = false"><X :size="18"/></button>
          </div>
          <div class="wt__history-body">
            <div v-if="historyLoading" class="wt__hempty">加载中…</div>
            <div v-else-if="historyError" class="wt__hempty">{{ historyError }}</div>
            <div v-else-if="!historyMessages.length" class="wt__hempty">暂无对话记录</div>
            <div v-else class="wt__hmsg" v-for="m in historyMessages" :key="m.msgSeq">
              <span class="wt__hmsg-badge" :class="m.role === 'user' ? 'wt__hmsg-badge--user' : 'wt__hmsg-badge--ai'">{{ m.role === 'user' ? '我' : 'AI' }}</span>
              <div class="wt__hmsg-content">
                <div v-if="m.role === 'user'" class="wt__hmsg-text">{{ m.message }}</div>
                <MarkdownContent v-else :content="m.message" />
                <AiGeneratedNotice v-if="m.role === 'ai' && m.message"/>
                <span class="wt__hmsg-time">{{ m.sentAt ? String(m.sentAt).replace('T', ' ').slice(0, 16) : '' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.wt{display:flex;height:100%;overflow:hidden;background:#F7F9FC;}

/* ═══ Main ═══ */
.wt__main{flex:1;display:flex;flex-direction:column;overflow:hidden;min-width:0;}

.wt__topbar{display:flex;align-items:center;justify-content:space-between;height:56px;padding:0 24px;background:rgba(255,255,255,.72);backdrop-filter:blur(18px);border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.wt__topbar-left{display:flex;align-items:center;gap:10px;}
.wt__topbar-left h1{font-size:16px;font-weight:700;color:#1d2129;}
.wt__topbar-right{display:flex;align-items:center;gap:12px;}
.wt__topbar-btn{display:inline-flex;align-items:center;gap:4px;font-size:13px;color:#64748B;cursor:pointer;padding:6px 12px;border-radius:8px;transition:all 200ms ease;}
.wt__topbar-btn:hover{background:#F1F5F9;color:#4F7BFF;}

.wt__chat{flex:1;overflow-y:auto;padding:20px 32px;display:flex;flex-direction:column;gap:20px;}
.wt__chat-error{color:#FF5C6C;font-size:13px;}

.wt__greeting{display:flex;align-items:center;justify-content:space-between;padding:16px 24px;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;}
.wt__greeting-left h2{font-size:18px;font-weight:700;color:#1d2129;}
.wt__greeting-left p{font-size:13px;color:#64748B;margin-top:4px;}

.wt__msg{display:flex;gap:12px;max-width:96%;}
.wt__msg--user{margin-left:auto;flex-direction:row-reverse;}
.wt__msg--ai{align-items:flex-start;}
.wt__msg-avatar{width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#A78BFA);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.wt__msg-content{flex:1;min-width:0;}
.wt__msg-bubble{padding:12px 18px;border-radius:14px;font-size:14px;color:#1d2129;line-height:1.7;word-break:break-word;}
.wt__msg-bubble--user{background:#EEF2FF;color:#1d2129;border-radius:14px 14px 4px 14px;}
.wt__msg-bubble--ai{background:transparent;border:none;border-radius:0;padding:2px 0;}

.wt__input-area{padding:12px 32px 18px;border-top:1px solid #EEF2F7;background:#FFFFFF;flex-shrink:0;}
.wt__input-hint{font-size:12px;color:#94A3B8;margin-bottom:6px;}
.wt__input-tags{display:flex;gap:6px;margin-bottom:8px;flex-wrap:wrap;}
.wt__input-tag{padding:5px 12px;border-radius:20px;font-size:12px;color:#4F7BFF;background:#EEF2FF;border:none;cursor:pointer;transition:all 200ms ease;}
.wt__input-tag:hover{background:#4F7BFF;color:#fff;}
.wt__input-row{display:flex;flex-direction:column;gap:8px;}
.wt__input-wrap{display:flex;align-items:center;gap:8px;}
.wt__input-field{flex:1;padding:11px 16px;border-radius:12px;border:1px solid #EEF2F7;font-size:14px;outline:none;}
.wt__input-field:focus{border-color:#4F7BFF;}
.wt__input-field::placeholder{color:#CBD5E1;}
.wt__input-send{width:42px;height:42px;border-radius:50%;display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;cursor:pointer;transition:all 200ms ease;border:none;flex-shrink:0;}
.wt__input-send:hover{background:#4A6FEF;}.wt__input-send:disabled{opacity:.4;}
.stop-icon{width:14px;height:14px;border-radius:2px;background:currentColor;display:block;}

/* ═══ History / 通用 ═══ */
.wt__history-overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(6px);z-index:500;display:flex;justify-content:flex-end;}
.wt__history{width:520px;height:100%;background:#FFFFFF;display:flex;flex-direction:column;box-shadow:-8px 0 40px rgba(15,23,42,.1);}
.wt__history-hd{display:flex;align-items:center;justify-content:space-between;padding:20px 24px;border-bottom:1px solid #EEF2F7;}
.wt__history-hd h2{font-size:18px;font-weight:700;color:#1d2129;}
.wt__history-hd button{color:#94A3B8;cursor:pointer;padding:4px;border-radius:8px;}.wt__history-hd button:hover{background:#F1F5F9;}
.wt__history-body{flex:1;overflow-y:auto;padding:16px 24px;}
.wt__hempty{color:#94A3B8;font-size:13px;text-align:center;padding:40px 0;}
.wt__hmsg{display:flex;align-items:flex-start;gap:10px;padding:12px 0;border-bottom:1px solid #F1F5F9;}
.wt__hmsg-badge{flex-shrink:0;font-size:11px;font-weight:700;padding:3px 8px;border-radius:6px;}
.wt__hmsg-badge--ai{background:#EEF2FF;color:#4F7BFF;}
.wt__hmsg-badge--user{background:#EAFBF1;color:#16A34A;}
.wt__hmsg-content{flex:1;min-width:0;}
.wt__hmsg-text{font-size:13px;color:#475569;white-space:pre-wrap;}
.wt__hmsg-time{display:block;font-size:10px;color:#CBD5E1;margin-top:4px;}

.wt-slide-enter-active{transition:all .3s cubic-bezier(.23,1,.32,1);}.wt-slide-leave-active{transition:all .25s ease-in;}
.wt-slide-enter-from,.wt-slide-leave-to{transform:translateX(100%);}

/* ═══════ Right Sidebar ═══════ */
.wt__right{width:320px;padding:16px;display:flex;flex-direction:column;gap:14px;flex-shrink:0;background:#FFFFFF;border-left:1px solid #EEF2F7;overflow:hidden;}
.wt__card{background:#F8FAFC;border-radius:14px;padding:16px;}
.wt__card--fill{flex:1;display:flex;flex-direction:column;overflow:hidden;min-height:0;}
.wt__card-hd{display:flex;align-items:center;justify-content:space-between;font-size:14px;font-weight:700;color:#1d2129;margin-bottom:12px;}
.wt__scroll{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:10px;}
.wt__empty{color:#94A3B8;font-size:12px;text-align:center;padding:20px 0;}

.wt__stat-grid{display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:12px;}
.wt__stat{background:#FFFFFF;border:1px solid #EEF2F7;border-radius:10px;padding:10px;text-align:center;}
.wt__stat strong{display:block;font-size:20px;font-weight:700;color:#1d2129;}
.wt__stat span{font-size:11px;color:#94A3B8;}
.wt__stat--warn strong{color:#F6A623;}
.wt__avg{display:flex;align-items:center;justify-content:space-between;font-size:12px;color:#64748B;}
.wt__avg strong{font-size:16px;color:#4F7BFF;}

.wt__course{background:#FFFFFF;border:1px solid #EEF2F7;border-radius:10px;padding:10px 12px;}
.wt__course-top{display:flex;align-items:center;justify-content:space-between;font-size:13px;color:#1d2129;margin-bottom:6px;}
.wt__course-top span{font-weight:700;color:#4F7BFF;}
.wt__course-bar{height:5px;background:#EEF2F7;border-radius:3px;overflow:hidden;margin-bottom:6px;}
.wt__course-fill{height:100%;background:linear-gradient(90deg,#4F7BFF,#6D5EF9);border-radius:3px;}
.wt__course-meta{display:flex;gap:12px;font-size:11px;color:#94A3B8;}
.wt__course-weak{font-size:11px;color:#FF5C6C;margin:4px 0 0;}

.wt__task{background:#FFFFFF;border:1px solid #EEF2F7;border-radius:10px;padding:10px 12px;}
.wt__task--pending{border-color:#F6A623;background:#FFFBF2;}
.wt__task-top{display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:6px;}
.wt__task-top strong{font-size:13px;color:#1d2129;}
.wt__task-tag{flex-shrink:0;font-size:10px;font-weight:600;color:#F6A623;background:#FFF1D6;padding:2px 8px;border-radius:8px;}
.wt__task-meta{display:flex;gap:10px;font-size:11px;color:#64748B;flex-wrap:wrap;}
.wt__task-foot{font-size:10px;color:#CBD5E1;margin-top:4px;}

@media(max-width:1100px){.wt__right{display:none}}
</style>
