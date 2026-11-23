<script setup>
import { ref, reactive, computed, watch, nextTick, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { apiFetch } from '@/api/apiFetch'
import { Bot, Send, History, CheckCircle2, Circle, Cpu, X, BookOpen, ChevronDown, Bookmark, Clock, Monitor } from '@lucide/vue'
import { get } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import SelectionContinue from '@/components/common/SelectionContinue.vue'

const route = useRoute()

const authStore = useAuthStore()

/** API 基础地址 — 开发环境通过 Vite proxy 转发到 localhost:8080 */
const API_BASE = '/api'

const input = ref('')
const showHistory = ref(false)
const showCourseSwitcher = ref(false)

/* ── 对话历史：GET /ai/student/history/{studentId}?courseId= ──
 * 后端 AiTutorController 类上有 @RequestMapping("/ai/student")，路径必须带该前缀
 */
const HISTORY_PATH = '/ai/student/history'
const historyLoading = ref(false)
const historyError = ref('')
const chatSessionId = ref(null)
/** 聊天消息列表：{ id, msgSeq, msgType, message, role, sentAt } */
const messages = ref([])

/* 引用来源（GET /ai/citication?messageId=） */
const citationFor = ref(null)
const citationList = ref([])
const citationLoading = ref(false)

async function fetchCitation(msg) {
  if (!msg.id) return
  citationFor.value = citationFor.value === msg.id ? null : msg.id
  citationLoading.value = true
  citationList.value = []
  try {
    const json = await apiFetch(`/ai/citication?messageId=${msg.id}`)
    citationList.value = json.code === 1 && Array.isArray(json.data) ? json.data : []
  } catch (e) {
    citationList.value = []
  } finally {
    citationLoading.value = false
  }
}

/** 拉取指定课程的对话历史；无会话时后端会自动新建会话 */
async function fetchHistory(courseId, silent = false) {
  const uid = authStore.userId ?? 1
  if (!silent) historyLoading.value = true
  historyError.value = ''
  try {
    const data = await get(`${HISTORY_PATH}/${uid}`, { courseId })
    chatSessionId.value = data?.id ?? null
    messages.value = Array.isArray(data?.messages) ? data.messages : []
  } catch (e) {
    historyError.value = e instanceof Error ? e.message : '加载对话历史失败'
    console.error('[AITutor] 获取对话历史失败:', e)
  } finally {
    if (!silent) historyLoading.value = false
  }
}

const sending = ref(false)
const CHAT_PATH = '/ai/student/chat'
let chatController = null
const chatBody = ref(null)

// AI 流式回复时自动滚动到底部：用户上翻看历史时不强制拉回，滚回底部后恢复跟随
let userAtBottom = true
watch(messages, () => {
  nextTick(() => {
    const el = chatBody.value
    if (el && userAtBottom) requestAnimationFrame(() => { el.scrollTop = el.scrollHeight })
  })
}, { deep: true })

/** 追加 SSE 流文本（兼容 data: 前缀与纯文本 chunk；过滤 [DONE 结束标记及其后内容） */
function appendSSEText(raw, aiMsg) {
  const cleaned = raw.replace(/\r/g, '')
  const lines = cleaned.split('\n')
  for (const line of lines) {
    const t = line.trim()
    if (!t) continue
    if (t.startsWith('data:')) {
      const d = t.slice(5)
      // 不 trim 内容：保留 chunk 之间的空格，否则英文单词跨 chunk 拼接会丢空格（如 "First Out" → "FirstOut"）
      if (d.trim() && !d.trim().startsWith('[DONE')) aiMsg.message += d
    } else if (!t.startsWith('[')) {
      aiMsg.message += t
    }
  }
}

/** 发送消息：POST /ai/student/chat，SSE 流式接收 AI 回复（text 可传参，缺省取输入框） */
async function sendMessage(text) {
  const content = (text ?? input.value).trim()
  if (!content || sending.value) return
  const uid = authStore.userId ?? 1
  const courseId = currentCourse.value.courseId

  // 本地立即追加用户消息 + 一个待填充的 AI 气泡
  messages.value.push({ msgSeq: messages.value.length + 1, msgType: 'text', role: 'user', message: content, sentAt: new Date().toISOString() })
  const aiMsg = reactive({ msgSeq: messages.value.length + 1, msgType: 'text', role: 'ai', message: '', sentAt: new Date().toISOString() })
  messages.value.push(aiMsg)

  input.value = ''
  sending.value = true
  historyError.value = ''
  let finished = false
  chatController = new AbortController()
  // 120s 超时保护：掌握度评测是循环内同步 LLM 调用，整体可能较慢，60s 不够
  const timeoutId = setTimeout(() => chatController.abort(), 120000)

  try {
    const token = localStorage.getItem('edutwin_token')
    const resp = await fetch(`${API_BASE}${CHAT_PATH}`, {
      method: 'POST',
      signal: chatController.signal,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify({ userId: uid, message: content, additionalData: courseId }),
    })
    if (!resp.ok || !resp.body) throw new Error(`请求失败 HTTP ${resp.status}`)

    const reader = resp.body.getReader()
    const decoder = new TextDecoder('utf-8')
    let buffer = ''

    for (;;) {
      const { done, value } = await reader.read()
      if (done) {
        // 流关闭：把遗留的 buffer 追加完（防止没有 [DONE 结束标记时丢内容）
        appendSSEText(buffer, aiMsg)
        break
      }
      buffer += decoder.decode(value, { stream: true })
      const doneIdx = buffer.indexOf('[DONE')
      if (doneIdx !== -1) {
        // 收到结束标记（可能带引用数据 [DONE:...]），截掉其后内容
        appendSSEText(buffer.slice(0, doneIdx), aiMsg)
        finished = true
        break
      }
      // 兼容 data: 前缀（SSE）与纯文本 chunk；末尾若可能是 [DONE 开头则留到下一块再处理
      let keepLen = 0
      for (const p of ['[DONE', '[DON', '[DO', '[D']) {
        if (buffer.endsWith(p)) { keepLen = p.length; break }
      }
      const cut = buffer.length - keepLen
      appendSSEText(buffer.slice(0, cut), aiMsg)
      buffer = buffer.slice(cut)
    }
  } catch (e) {
    if (e.name === 'AbortError') {
      aiMsg.message = aiMsg.message ? aiMsg.message + '\n\n（已停止生成）' : '⏹ 已停止生成'
    } else {
      aiMsg.message = (e instanceof Error ? e.message : '发送失败') + '（AI 暂时无法回复，请稍后重试）'
      console.error('[AITutor] 发送消息失败:', e)
    }
  } finally {
    clearTimeout(timeoutId)
    chatController = null
    sending.value = false
    // 等后端落库后静默同步一次 msgSeq/会话ID + 刷新学习路径（反映掌握度推进）；
    // 无条件执行（不只依赖 finished），靠"服务端快照条数 ≥ 当前显示"作保护，避免旧快照冲掉刚流式完的消息
    setTimeout(async () => {
      try {
        const data = await get(`${HISTORY_PATH}/${uid}`, { courseId })
        if (data?.messages && data.messages.length >= messages.value.length) {
          chatSessionId.value = data?.id ?? null
          messages.value = data.messages
        }
      } catch (e) { /* 静默忽略同步失败 */ }
      // 刷新学习路径面板，反映AI评判推进/完成的节点状态
      fetchLearningPath(courseId)
    }, 600)
  }
}

/** 停止当前生成 */
function stopSending() {
  if (chatController) chatController.abort()
}

/* 课程列表 — GET /course/list（id 为 null 的后端 bug，前端用固定 id 映射补上） */
const studentCourses = ref([])
const currentCourse = ref({ courseId: 1, name: '加载中…', chapter: '', progress: 0, icon: Cpu, color: '#5B7FFF' })

const COURSE_NAME_ID = { '操作系统': 1, '数据结构': 2, '计算机网络': 3, '算法设计': 4, '数据库原理': 5, 'Compilers': 6, 'AI Intro': 7, 'Software Eng': 8, 'Computer Arch': 9 }
const COURSE_META = [
  { icon: Cpu, color: '#5B7FFF' }, { icon: Monitor, color: '#6D5EF9' },
  { icon: Monitor, color: '#06B6D4' }, { icon: Bookmark, color: '#24C26A' },
  { icon: Monitor, color: '#F6A623' }, { icon: Cpu, color: '#8B5CF6' },
  { icon: Cpu, color: '#FF5C6C' }, { icon: Monitor, color: '#3B82F6' },
  { icon: Cpu, color: '#10B981' },
]

async function fetchStudentCourses() {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/course/list?userId=${uid}`)
    const list = json.code === 1 && Array.isArray(json.data) ? json.data : []
    const items = list
      .map(c => {
        // 优先用后端返回的真实课程 id（新后端已返回 id）；COURSE_NAME_ID 仅作旧后端缺 id 时的兜底
        const id = Number(c.id) || COURSE_NAME_ID[c.name]
        if (!id) return null
        const meta = COURSE_META[(id - 1) % COURSE_META.length] || { icon: Cpu, color: '#4F7BFF' }
        return { id: 'c' + id, courseId: id, name: c.name, chapter: c.description || '进入学习', progress: 0, icon: meta.icon, color: meta.color }
      })
      .filter(Boolean)
    if (items.length) {
      studentCourses.value = items
      fetchCourseProgress(items)
      // 预选课程：路由 ?courseId= 优先，其次 localStorage 记住的上次选择，兜底第一门课
      const routeId = Number(route.query.courseId)
      const savedId = Number(localStorage.getItem('edutwin_last_course'))
      const target = items.find(c => c.courseId === (routeId || savedId)) || items[0]
      currentCourse.value = target
      localStorage.setItem('edutwin_last_course', String(target.courseId))
      fetchHistory(target.courseId)
      fetchLearningPath(target.courseId)
    }
  } catch (e) {
    console.error('[AITutor] 课程列表加载失败:', e)
  }
}

/** 每门课学习进度 — GET /course/statistics/student */
async function fetchCourseProgress(list) {
  const uid = authStore.userId ?? 1
  await Promise.all(list.map(async c => {
    try {
      const json = await apiFetch(`/course/statistics/student?courseId=${c.courseId}&studentId=${uid}`)
      if (json.code === 1 && json.data) c.progress = Math.round(json.data.totalProgress || 0)
    } catch (e) { /* 单门课统计失败忽略 */ }
  }))
}

function switchCourse(course) {
  currentCourse.value = course
  localStorage.setItem('edutwin_last_course', String(course.courseId))
  showCourseSwitcher.value = false
  fetchHistory(course.courseId)
  fetchLearningPath(course.courseId)
}

onMounted(() => {
  fetchStudentCourses()
  // 记录用户是否停在底部：上翻即暂停自动跟随，滚回底部恢复
  const el = chatBody.value
  if (el) el.addEventListener('scroll', () => {
    userAtBottom = el.scrollHeight - el.scrollTop - el.clientHeight < 40
  }, { passive: true })
})

/** 最近一条消息时间（学习记录摘要用） */
const lastMsgTime = computed(() => {
  if (!messages.value.length) return '-'
  const last = messages.value[messages.value.length - 1]
  const t = last?.sentAt ? String(last.sentAt) : ''
  return t ? t.replace('T', ' ').slice(0, 16) : '-'
})

/** 打开学习记录：先静默刷新一次当前课程的对话历史（对应 GET /history/{studentId}） */
function openHistory() {
  fetchHistory(currentCourse.value.courseId, true)
  showHistory.value = true
}

/* 学习路径导航 — GET /course/path?courseId=&studentId=（nodeList） */
const knowledgePoints = ref([])
/** 当前进行中的节点（proceeding），用于学习路径卡片头部展示 */
const activeNode = computed(() => knowledgePoints.value.find(kp => kp.active) || null)
async function fetchLearningPath(courseId) {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/course/path?courseId=${courseId}&studentId=${uid}`)
    const nodeList = json.code === 1 && Array.isArray(json.data?.nodeList) ? json.data.nodeList : []
    knowledgePoints.value = nodeList.map(n => ({
      nodeId: n.nodeId,
      name: n.nodeName || ('知识点 #' + n.nodeId),
      done: n.status === 'completed',
      active: n.status === 'proceeding',
    }))
  } catch (e) {
    console.error('[AITutor] 学习路径加载失败:', e)
  }
}

/* AI 评判当前节点是否学会：确定性调用后端，不依赖LLM是否调工具 */
const evaluating = ref(false)
const evalResult = ref('')
async function evaluateNode() {
  if (!activeNode.value || evaluating.value) return
  evaluating.value = true
  evalResult.value = ''
  try {
    const uid = authStore.userId ?? 1
    const courseId = currentCourse.value.courseId
    const json = await apiFetch(`/ai/student/evaluate-node?studentId=${uid}&courseId=${courseId}`, { method: 'POST' })
    evalResult.value = json.code === 1 ? (json.data?.message || '') : (json.message || '评判失败')
    // 刷新路径 + 历史，反映推进结果
    fetchLearningPath(courseId)
    fetchHistory(courseId, true)
  } catch (e) {
    evalResult.value = '评判失败：' + (e.message || e)
  } finally {
    evaluating.value = false
  }
}

</script>

<template>
  <div class="at">
    <!-- Main Area -->
    <div class="at__main">
      <!-- Top Nav -->
      <header class="at__topnav">
        <h1 class="at__topnav-title">AI 导师 - 计算机科学智能学习助手</h1>
        <div class="at__topnav-right">
          <button class="at__topnav-btn" @click="openHistory()"><History :size="16"/> 学习记录</button>
        </div>
      </header>

      <!-- Chat Area -->
      <div class="at__chat" ref="chatBody">
        <!-- Greeting / 空状态（无历史对话时显示） -->
        <div v-if="!historyLoading && !historyError && messages.length === 0" class="at__greeting">
          <div class="at__greeting-left">
            <h2>你好，{{ authStore.userName || '同学' }}！</h2>
            <p>我可以帮你解答问题、讲解知识、写代码、制定学习计划等</p>
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="historyLoading" class="at__chat-state">正在加载对话历史…</div>

        <!-- 加载失败（且无历史可显示） -->
        <div v-else-if="historyError && messages.length === 0" class="at__chat-state at__chat-state--error">{{ historyError }}</div>

        <!-- 历史消息列表 -->
        <template v-else>
          <div
            v-for="(m, i) in messages"
            :key="m.msgSeq"
            class="at__msg"
            :class="m.role === 'user' ? 'at__msg--user' : 'at__msg--ai'"
          >
            <span v-if="m.role !== 'user'" class="at__msg-avatar"><Bot :size="18"/></span>
            <div class="at__msg-content">
              <div v-if="m.role === 'user'" class="at__msg-bubble at__msg-bubble--user">{{ m.message }}</div>
              <div v-else class="at__msg-bubble at__msg-bubble--ai">
                <MarkdownContent :content="m.message" :streaming="sending && i === messages.length - 1"/>
                <AiGeneratedNotice v-if="m.message"/>
                <div v-if="m.id" class="at__cite">
                  <button class="at__cite-btn" @click="fetchCitation(m)">{{ citationFor === m.id ? '收起引用' : '查看引用' }}</button>
                  <div v-if="citationFor === m.id" class="at__cite-list">
                    <div v-if="citationLoading" class="at__cite-empty">加载中…</div>
                    <div v-else-if="!citationList.length" class="at__cite-empty">暂无引用来源</div>
                    <div v-else v-for="c in citationList" :key="c.id" class="at__cite-item">
                      <span class="at__cite-type">{{ c.dataType }}</span>
                      <span class="at__cite-text">{{ c.title || (c.data?.text || c.data?.name || c.data?.url || '') }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
      </div>

      <!-- 选中 AI 文字 → 继续讲解 -->
      <SelectionContinue
        ai-msg-selector=".at__msg--ai"
        :streaming="sending"
        color="#5B7FFF"
        @continue="sendMessage"
      />

      <!-- Input Area -->
      <div class="at__input-area">
        <div class="at__input-row">
          <div class="at__input-field-wrap">
            <input v-model="input" placeholder="输入你的问题，按Enter发送" class="at__input-field" @keyup.enter="sendMessage()"/>
            <button class="at__input-send" :disabled="!input.trim() && !sending" @click="sending ? stopSending() : sendMessage()">
              <span v-if="sending" class="stop-icon"></span>
              <Send v-else :size="18"/>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Right Panel -->
    <aside class="at__right">
      <!-- Card 1: Current Study -->
      <div class="at__card" style="position:relative">
        <div class="at__card-hd"><span>📚 当前学习</span><button class="at__card-link" @click="showCourseSwitcher = !showCourseSwitcher"><ChevronDown :size="14"/> 切换课程</button></div>
        <div class="at__course-info">
          <span class="at__course-icon" :style="{background:currentCourse.color+'18',color:currentCourse.color}"><component :is="currentCourse.icon" :size="20"/></span>
          <div><strong>《{{ currentCourse.name }}》</strong><span>{{ currentCourse.chapter }}</span></div>
        </div>
        <div class="at__progress">
          <div class="at__progress-bar"><div class="at__progress-fill" :style="{width:currentCourse.progress+'%'}"/></div>
          <span class="at__progress-pct">{{ currentCourse.progress }}%</span>
        </div>
        <!-- Course Switcher Dropdown -->
        <Transition name="at-drop">
          <div v-if="showCourseSwitcher" class="at__course-drop">
            <div class="at__course-drop-hd">选择课程</div>
            <div
              v-for="c in studentCourses" :key="c.id"
              class="at__course-drop-item"
              :class="{'at__course-drop-item--active':currentCourse.id===c.id}"
              @click="switchCourse(c)"
            >
              <span class="at__course-drop-icon" :style="{background:c.color+'14',color:c.color}"><component :is="c.icon" :size="16"/></span>
              <div class="at__course-drop-body">
                <strong>{{ c.name }}</strong>
                <span>{{ c.chapter }} · 进度 {{ c.progress }}%</span>
              </div>
              <div v-if="currentCourse.id===c.id" class="at__course-drop-check">✓</div>
            </div>
          </div>
        </Transition>
      </div>

      <!-- Card 2: Knowledge Nav -->
      <div class="at__card at__card--fill">
        <div class="at__card-hd">
          <span>📖 学习路径</span>
          <span class="at__card-hd-right">
            <span v-if="activeNode" class="at__card-hd-sub">当前：{{ activeNode.name }}</span>
            <button class="at__card-hd-btn" :disabled="!activeNode || evaluating" @click="evaluateNode()">{{ evaluating ? '评判中…' : 'AI评判' }}</button>
          </span>
        </div>
        <div v-if="evalResult" class="at__eval-result">{{ evalResult }}</div>
        <AiGeneratedNotice v-if="evalResult"/>
        <div class="at__knav">
          <div v-for="kp in knowledgePoints" :key="kp.name" class="at__knav-item" :class="{'at__knav-item--active':kp.active}">
            <CheckCircle2 v-if="kp.done" :size="14" color="#22C55E"/>
            <Circle v-else :size="14" :color="kp.active?'#5B7FFF':'#CBD5E1'"/>
            <span>{{ kp.name }}</span>
          </div>
        </div>
      </div>

    </aside>

    <!-- History Panel -->
    <Transition name="at-slide">
      <div v-if="showHistory" class="at__history-overlay" @click.self="showHistory = false">
        <div class="at__history">
          <div class="at__history-hd">
            <h2><BookOpen :size="18"/> 学习记录</h2>
            <button @click="showHistory = false"><X :size="18"/></button>
          </div>
          <div class="at__history-body">
            <!-- 当前课程会话摘要（来自 GET /history/{studentId}?courseId=） -->
            <div class="at__hlist">
              <div class="at__hitem">
                <span class="at__hitem-icon"><BookOpen :size="16"/></span>
                <div class="at__hitem-body">
                  <strong>{{ currentCourse.name }}</strong>
                  <p>会话 #{{ chatSessionId ?? '-' }} · {{ messages.length }}条对话 · 最近 {{ lastMsgTime }}</p>
                </div>
              </div>
            </div>

            <!-- 对话消息记录 -->
            <div v-if="messages.length" class="at__hmsgs">
              <div
                v-for="m in messages" :key="m.msgSeq"
                class="at__hmsg"
                :class="'at__hmsg--' + (m.role === 'user' ? 'user' : 'ai')"
              >
                <span class="at__hmsg-badge">{{ m.role === 'user' ? '我' : 'AI' }}</span>
                <span v-if="m.role === 'user'" class="at__hmsg-text">{{ m.message }}</span>
                <span v-else class="at__hmsg-text"><MarkdownContent :content="m.message"/></span>
                <AiGeneratedNotice v-if="m.role === 'ai' && m.message"/>
              </div>
            </div>
            <div v-else class="at__hempty">暂无学习记录，去和 AI 导师聊聊吧</div>
          </div>
        </div>
      </div>
    </Transition>

  </div>
</template>

<style scoped>
.at{display:flex;height:100vh;overflow:hidden;background:#F7F9FC;}

/* ═══════ Main ═══════ */
.at__main{flex:1;display:flex;flex-direction:column;overflow:hidden;min-width:0;}

/* Top Nav */
.at__topnav{display:flex;align-items:center;justify-content:space-between;height:64px;padding:0 24px;background:rgba(255,255,255,.72);backdrop-filter:blur(18px);border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.at__topnav-title{font-size:15px;font-weight:600;color:#1d2129;}
.at__topnav-right{display:flex;align-items:center;gap:12px;}
.at__topnav-btn{display:inline-flex;align-items:center;gap:4px;font-size:13px;color:#64748B;cursor:pointer;padding:6px 12px;border-radius:8px;transition:all 200ms ease;}
.at__topnav-btn:hover{background:#F1F5F9;color:#5B7FFF;}
.at__topnav-user{display:flex;align-items:center;gap:8px;font-size:13px;color:#1d2129;font-weight:600;}
.at__topnav-avatar{width:30px;height:30px;border-radius:50%;background:linear-gradient(135deg,#5B7FFF,#A78BFA);color:#fff;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;}
.at__topnav-badge{font-size:11px;color:#94A3B8;background:#F1F5F9;padding:3px 10px;border-radius:10px;}

/* Chat */
.at__chat{flex:1;overflow-y:auto;padding:24px 32px;display:flex;flex-direction:column;gap:24px;}

.at__greeting{display:flex;align-items:center;justify-content:space-between;padding:20px 24px;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;}
.at__chat-state{padding:20px 24px;border-radius:16px;background:#FFFFFF;border:1px solid #EEF2F7;font-size:14px;color:#94A3B8;text-align:center;}
.at__chat-state--error{color:#FF5C6C;background:#FFF5F5;border-color:#FFE0E0;}
.at__greeting-left h2{font-size:20px;font-weight:700;color:#1d2129;}.at__greeting-left p{font-size:13px;color:#64748B;margin-top:2px;}
.at__greeting-btn{display:inline-flex;align-items:center;gap:4px;padding:8px 16px;border-radius:8px;font-size:13px;color:#5B7FFF;background:#EEF2FF;cursor:pointer;transition:all 200ms ease;}
.at__greeting-btn:hover{background:#5B7FFF;color:#fff;}

/* Messages */
.at__msg{display:flex;gap:12px;max-width:96%;}
.at__msg--user{margin-left:auto;flex-direction:row-reverse;}
.at__msg--ai{align-items:flex-start;}
.at__msg-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#5B7FFF,#A78BFA);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.at__msg-content{flex:1;min-width:0;}
.at__msg-bubble{padding:12px 18px;border-radius:14px;font-size:15px;color:#1d2129;line-height:1.75;white-space:pre-wrap;word-break:break-word;}
.at__msg-bubble--user{background:#EEF2FF;color:#1d2129;border-radius:14px 14px 4px 14px;}
.at__msg-bubble--ai{background:transparent;border:none;border-radius:0;padding:2px 0;white-space:normal;}
.at__cite{margin-top:8px;border-top:1px dashed #EEF2F7;padding-top:6px;}
.at__cite-btn{font-size:11px;color:#4F7BFF;cursor:pointer;background:none;border:none;padding:0;}
.at__cite-list{margin-top:6px;display:flex;flex-direction:column;gap:4px;}
.at__cite-empty{font-size:11px;color:#94a3b8;}
.at__cite-item{display:flex;align-items:center;gap:6px;font-size:11px;color:#64748b;background:#F8FAFC;border:1px solid #EEF2F7;border-radius:6px;padding:3px 8px;}
.at__cite-type{flex-shrink:0;font-size:10px;font-weight:600;color:#4F7BFF;background:#EEF2FF;padding:1px 6px;border-radius:4px;}
.at__cite-text{overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}
.at__msg-bubble h3{font-size:17px;font-weight:700;color:#1d2129;margin-bottom:10px;}
.at__msg-bubble p{margin-bottom:8px;}

.at__quote{background:#EEF2FF;border-left:3px solid #5B7FFF;padding:12px 16px;border-radius:0 8px 8px 0;font-size:14px;color:#475569;margin:12px 0;font-style:italic;}

.at__check-list{display:flex;flex-direction:column;gap:10px;}
.at__check-item{display:flex;align-items:flex-start;gap:8px;font-size:14px;color:#475569;line-height:1.5;}
.at__check-item strong{color:#1d2129;}

.at__workflow{display:flex;align-items:center;gap:12px;flex-wrap:wrap;padding:16px 0;}
.at__wf-box{padding:8px 16px;border-radius:10px;background:#F1F5F9;font-size:13px;font-weight:600;color:#475569;}
.at__wf-box--hl{background:#5B7FFF;color:#fff;}
.at__wf-box--disk{border:2px dashed #CBD5E1;background:#FFFFFF;}
.at__wf-arrow{font-size:18px;color:#94A3B8;font-weight:700;}

.at__msg-actions{display:flex;gap:8px;margin-top:10px;}
.at__msg-actions button{padding:8px 16px;border-radius:8px;font-size:13px;color:#5B7FFF;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.at__msg-actions button:hover{background:#EEF2FF;border-color:#5B7FFF;}

/* Input */
.at__input-area{padding:16px 32px 24px;border-top:1px solid #EEF2F7;background:#FFFFFF;flex-shrink:0;}
.at__input-hint{font-size:13px;color:#94A3B8;margin-bottom:8px;}
.at__input-tags{display:flex;gap:8px;margin-bottom:10px;flex-wrap:wrap;}
.at__input-tag{padding:6px 14px;border-radius:20px;font-size:12px;color:#5B7FFF;background:#EEF2FF;border:none;cursor:pointer;transition:all 200ms ease;}
.at__input-tag:hover{background:#5B7FFF;color:#fff;}
.at__input-row{display:flex;flex-direction:column;gap:8px;}
.at__input-field-wrap{display:flex;align-items:center;gap:8px;}
.at__input-field{flex:1;padding:12px 16px;border-radius:12px;border:1px solid #EEF2F7;font-size:15px;outline:none;}
.at__input-field:focus{border-color:#5B7FFF;}
.at__input-field::placeholder{color:#CBD5E1;}
.at__input-send{width:44px;height:44px;border-radius:50%;display:flex;align-items:center;justify-content:center;background:#5B7FFF;color:#fff;cursor:pointer;transition:all 200ms ease;}
.at__input-send:hover{background:#4A6FEF;}.at__input-send:disabled{opacity:.4;}
.stop-icon{width:14px;height:14px;border-radius:2px;background:currentColor;display:block;}

/* ═══════ Right ═══════ */
.at__right{width:340px;overflow:hidden;padding:16px;display:flex;flex-direction:column;gap:14px;flex-shrink:0;background:#FFFFFF;border-left:1px solid #EEF2F7;}
.at__card{background:#F8FAFC;border-radius:14px;padding:16px;}
.at__card--fill{flex:1;display:flex;flex-direction:column;overflow:hidden;}
.at__card--fill .at__card-hd{flex-shrink:0;}
.at__card--fill > *:not(.at__card-hd){flex:1;overflow-y:auto;}

.at__card-hd{display:flex;align-items:center;justify-content:space-between;font-size:14px;font-weight:700;color:#1d2129;margin-bottom:12px;}
.at__card-link{font-size:11px;color:#5B7FFF;cursor:pointer;}
.at__card-hd-sub{font-size:11px;font-weight:500;color:#94A3B8;max-width:200px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}
.at__card-hd-right{display:flex;align-items:center;gap:8px;min-width:0;}
.at__card-hd-btn{font-size:11px;font-weight:600;color:#fff;background:#5B7FFF;border:none;border-radius:8px;padding:4px 10px;cursor:pointer;flex-shrink:0;transition:all 200ms ease;}
.at__card-hd-btn:hover{background:#4A6FEF;}
.at__card-hd-btn:disabled{opacity:.45;cursor:not-allowed;}
.at__eval-result{font-size:11px;line-height:1.5;color:#475569;background:#F1F5F9;border:1px solid #EEF2F7;border-radius:8px;padding:8px 10px;margin-bottom:10px;white-space:pre-wrap;word-break:break-word;max-height:120px;overflow-y:auto;}

.at__course-info{display:flex;align-items:center;gap:10px;margin-bottom:10px;}
.at__course-icon{width:40px;height:40px;border-radius:12px;background:rgba(91,127,255,.1);color:#5B7FFF;display:flex;align-items:center;justify-content:center;}
.at__course-info strong{display:block;font-size:14px;color:#1d2129;}.at__course-info span{font-size:11px;color:#94A3B8;}
.at__progress{display:flex;align-items:center;gap:10px;}
.at__progress-bar{flex:1;height:6px;background:#EEF2F7;border-radius:3px;overflow:hidden;}
.at__progress-fill{height:100%;background:linear-gradient(90deg,#5B7FFF,#A78BFA);border-radius:3px;}
.at__progress-pct{font-size:13px;font-weight:700;color:#5B7FFF;}

.at__knav{display:flex;flex-direction:column;gap:4px;}
.at__knav-item{display:flex;align-items:center;gap:8px;padding:6px 8px;border-radius:8px;font-size:12px;color:#475569;cursor:pointer;transition:all 200ms ease;}
.at__knav-item:hover{background:#EEF2FF;}
.at__knav-item--active{background:rgba(91,127,255,.08);color:#5B7FFF;font-weight:600;}

/* Course Switcher Dropdown */
.at__course-drop{position:absolute;top:100%;left:0;right:0;margin-top:4px;background:#FFFFFF;border:1px solid #EEF2F7;border-radius:14px;box-shadow:0 16px 48px rgba(15,23,42,.12);z-index:100;overflow:hidden;}
.at__course-drop-hd{font-size:12px;font-weight:600;color:#94A3B8;padding:12px 16px 8px;letter-spacing:.5px;}
.at__course-drop-item{display:flex;align-items:center;gap:10px;padding:10px 16px;cursor:pointer;transition:all 160ms ease;}
.at__course-drop-item:hover{background:#F5F8FF;}
.at__course-drop-item--active{background:#EEF2FF;}
.at__course-drop-icon{width:34px;height:34px;border-radius:10px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.at__course-drop-body{flex:1;min-width:0;}
.at__course-drop-body strong{display:block;font-size:13px;color:#1d2129;}
.at__course-drop-body span{font-size:11px;color:#94A3B8;}
.at__course-drop-check{width:20px;height:20px;border-radius:50%;background:#5B7FFF;color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;}
.at-drop-enter-active{transition:all .22s cubic-bezier(.23,1,.32,1);}
.at-drop-leave-active{transition:all .16s ease-in;}
.at-drop-enter-from,.at-drop-leave-to{opacity:0;transform:translateY(-6px);}

/* History Panel */
.at__history-overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(6px);z-index:500;display:flex;align-items:center;justify-content:center;}
.at__history{width:520px;max-height:80vh;background:#FFFFFF;border-radius:20px;display:flex;flex-direction:column;box-shadow:0 24px 80px rgba(15,23,42,.15);overflow:hidden;}
.at__history-hd{display:flex;align-items:center;justify-content:space-between;padding:20px 24px;border-bottom:1px solid #EEF2F7;}
.at__history-hd h2{font-size:18px;font-weight:700;color:#1d2129;display:flex;align-items:center;gap:8px;}
.at__history-hd button{color:#94A3B8;cursor:pointer;padding:4px;border-radius:8px;}.at__history-hd button:hover{background:#F1F5F9;}
.at__history-body{flex:1;overflow-y:auto;padding:16px 24px;}
.at__hlist{display:flex;flex-direction:column;gap:8px;}
.at__hitem{display:flex;align-items:flex-start;gap:12px;padding:14px 16px;border-radius:14px;background:#F8FAFC;border:1px solid #EEF2F7;transition:all 200ms ease;cursor:pointer;}
.at__hitem:hover{border-color:#5B7FFF;background:#F5F8FF;}
.at__hitem-icon{width:36px;height:36px;border-radius:10px;background:#EEF2FF;color:#5B7FFF;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.at__hitem-body{flex:1;}.at__hitem-body strong{font-size:14px;color:#1d2129;display:block;}.at__hitem-body p{font-size:12px;color:#94A3B8;margin-top:2px;}
.at__hitem-tags{display:flex;gap:4px;margin-top:6px;flex-wrap:wrap;}
.at__hitem-tag{font-size:10px;padding:2px 8px;border-radius:8px;background:#EEF2FF;color:#5B7FFF;}
.at__hitem-preview{font-size:12px;color:#64748B;margin-top:4px!important;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;}
.at__hitem-btn{font-size:12px;font-weight:500;color:#5B7FFF;cursor:pointer;flex-shrink:0;margin-top:4px;}
.at__hmsgs{display:flex;flex-direction:column;gap:8px;margin-top:12px;}
.at__hmsg{display:flex;align-items:flex-start;gap:8px;padding:10px 12px;border-radius:10px;background:#F8FAFC;border:1px solid #EEF2F7;font-size:13px;color:#475569;}
.at__hmsg--user{background:#EEF2FF;border-color:#DCE4FF;}
.at__hmsg-badge{flex-shrink:0;font-size:11px;font-weight:700;color:#5B7FFF;background:#FFFFFF;border:1px solid #DCE4FF;padding:2px 8px;border-radius:8px;}
.at__hmsg-text{line-height:1.6;white-space:pre-wrap;word-break:break-word;}
.at__hempty{padding:40px 0;text-align:center;font-size:13px;color:#94A3B8;}
.at-slide-enter-active{transition:all .25s cubic-bezier(.23,1,.32,1);}.at-slide-leave-active{transition:all .2s ease-in;}
.at-slide-enter-from,.at-slide-leave-to{opacity:0;transform:scale(.95) translateY(8px);}
.at__history{transition:transform .25s cubic-bezier(.23,1,.32,1);}
@media(max-width:1100px){.at__right{display:none}}
</style>
