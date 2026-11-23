<script setup>
import { ref, computed, watch, onBeforeUnmount, onMounted } from 'vue'
import { apiFetch } from '@/api/apiFetch'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { errorTypeText } from '@/utils/errorType'
import { ArrowLeft, Clock, Sparkles, Bot, ChevronLeft, ChevronRight, Bookmark, BookmarkCheck, Flag, Lightbulb, CheckCircle2 } from '@lucide/vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const API_BASE = '/api'
const taskId = Number(route.params.id)

// ═══ 计时器 ═══
const elapsed = ref(0)
const timerInterval = setInterval(() => { elapsed.value++ }, 1000)
onBeforeUnmount(() => clearInterval(timerInterval))
const timerDisplay = computed(() => {
  const m = Math.floor(elapsed.value / 60)
  const s = elapsed.value % 60
  return `${String(m).padStart(2,'0')}:${String(s).padStart(2,'0')}`
})

// ═══ 作业信息 + 题目（GET /task/question?taskId=）═══
const assignment = ref({ name: '任务', course: '课程', teacher: '—', totalQuestions: 0, totalScore: 0 })
const questions = ref([])

/** 解析题目选项：AI 生成的 JSON options / 题干内联 A.xxx B.xxx / 判断题固定选项 */
function extractOptions(q) {
  // 1. 答案 JSON 里带 options（AI 生成的题）
  if (typeof q.answer === 'string' && q.answer.trim().startsWith('{')) {
    try {
      const obj = JSON.parse(q.answer)
      if (Array.isArray(obj.options)) return obj.options.map(o => (o && o.text != null) ? o.text : o)
    } catch (e) { /* 忽略 */ }
  }
  // 2. 从题干内联解析 A.xxx B.xxx C.xxx D.xxx
  if (q.type === 'choice') {
    const parts = (q.content || '').split(/(?=[A-D][.、．)])/).filter(p => /^[A-D][.、．)]/.test(p.trim()))
    if (parts.length >= 2) return parts.map(p => p.trim().replace(/^[A-D][.、．)]/, '').trim())
  }
  // 3. 判断题固定「正确 / 错误」
  if (q.type === 'true_false') return ['正确', '错误']
  return []
}

async function fetchTask() {
  try {
    // 任务标题（GET /task/detail?taskId=）
    const detailJson = await apiFetch(`/task/detail?taskId=${taskId}`).catch(() => null)
    assignment.value.name = detailJson?.code === 1 ? (detailJson.data?.title || '任务') : '任务'

    const json = await apiFetch(`/task/question?taskId=${taskId}`)
    const data = json.code === 1 ? json.data : null
    if (!data) return
    // 后端 /task/question 的 data 直接是题目数组（兼容历史 questionList 结构）
    const list = Array.isArray(data) ? data : (Array.isArray(data?.questionList) ? data.questionList : [])
    questions.value = list.map(q => ({
      id: q.id,
      type: ({ choice: '选择题', fill: '填空题', true_false: '判断题', subjective: '简答题' }[q.type]) || '选择题',
      content: q.content || '题目',
      score: q.score || 0,
      options: extractOptions(q),
      answer: null,
    }))
    assignment.value = {
      ...assignment.value,
      course: '课程',
      teacher: '—',
      totalQuestions: questions.value.length,
      totalScore: questions.value.reduce((s, q) => s + (q.score || 0), 0),
    }
  } catch (e) {
    console.error('[TaskDo] 题目加载失败:', e)
  }
}

onMounted(() => {
  fetchTask()
  checkSubmitted()
})

/* ═══ 已提交任务 → 显示结果视图（不再进入答题界面）═══ */
const resultView = ref(false)
const resultLoading = ref(false)
const submission = ref(null)
const answerRecords = ref([])

/** 读取提交记录 + 答题结果 — GET /task/submissions + /task/answers */
async function checkSubmitted() {
  resultLoading.value = true
  const uid = authStore.userId ?? 1
  try {
    const subJson = await apiFetch(`/task/submissions?taskId=${taskId}`)
    const subs = subJson.code === 1 ? (subJson.data || []) : []
    const mine = subs.find(s => Number(s.studentId) === uid)
    // 存在非草稿的提交（submitted/passed/returned/pending）→ 已完成，展示结果
    if (mine && mine.status !== 'draft') {
      submission.value = mine
      const ansJson = await apiFetch(`/task/answers?submissionId=${mine.id}`)
      answerRecords.value = ansJson.code === 1 ? (ansJson.data || []) : []
      resultView.value = true
    }
  } catch (e) {
    console.error('[TaskDo] 检查提交状态失败:', e)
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

/* ── 提交作业：PUT /task/submissions（body 传 taskId/studentId/status）── */
const submitting = ref(false)
const submitted = ref(false)
const submitMsg = ref('')
/** 把前端答案转成后端要求的 JSON 格式（选择题=索引转字母，判断=0/1转true/false） */
function buildAnswerPayload(q) {
  const ans = q.answer
  if (ans == null || ans === '') return null
  if (q.type === '选择题') {
    const letters = ['A', 'B', 'C', 'D']
    return JSON.stringify({ select: letters[ans] })
  }
  if (q.type === '判断题') {
    return JSON.stringify({ choose: ans === 0 })
  }
  if (q.type === '填空题') {
    return JSON.stringify({ blanks: [{ index: '1', answer: String(ans) }] })
  }
  // 简答题
  return JSON.stringify({ content: String(ans) })
}

async function submitTask() {
  if (submitting.value || submitted.value) return
  submitting.value = true
  submitMsg.value = ''
  const uid = authStore.userId ?? 1
  try {
    // 1. 先建草稿提交，拿到 submissionId
    const draft = await apiFetch('/task/submissions', {
      method: 'PUT',
      body: JSON.stringify({ taskId, studentId: uid, status: 'draft' }),
    })
    if (draft.code !== 1 || !draft.data) throw new Error(draft.message || '创建提交失败')
    const submissionId = draft.data

    // 2. 逐题保存答案（否则批改没有依据）
    for (const q of questions.value) {
      const payload = buildAnswerPayload(q)
      if (!payload) continue
      await apiFetch('/task/answers', {
        method: 'PUT',
        body: JSON.stringify({ submissionId, questionId: q.id, answer: payload }),
      })
    }

    // 3. 标记已提交 → 触发自动批改
    const final = await apiFetch('/task/submissions', {
      method: 'PUT',
      body: JSON.stringify({ id: submissionId, taskId, studentId: uid, status: 'submitted' }),
    })
    if (final.code !== 1) throw new Error(final.message || '提交失败')
    submitted.value = true
    submitMsg.value = '✅ 提交成功，1.5秒后返回任务列表'
    setTimeout(() => router.back(), 1500)
  } catch (e) {
    submitMsg.value = '❌ ' + (e instanceof Error ? e.message : '提交失败')
  } finally {
    submitting.value = false
  }
}

/* 保存进度：答案在本地 questions 里，提示即可 */
function saveProgress() {
  submitMsg.value = '💾 答案已保存在本地（提交后才会正式记录）'
}

// ═══ 当前题目 ═══
const currentIdx = ref(0)
const markedQuestions = ref(new Set())
const currentQ = computed(() => questions.value[currentIdx.value] || {})
const isFirst = computed(() => currentIdx.value === 0)
const isLast = computed(() => currentIdx.value === questions.value.length - 1)
const answeredCount = computed(() => questions.value.filter(q => q.answer !== null).length)
const markedCount = computed(() => markedQuestions.value.size)

function prevQuestion() { if (!isFirst.value) currentIdx.value-- }
function nextQuestion() { if (!isLast.value) currentIdx.value++ }
function jumpTo(idx) { currentIdx.value = idx }
function toggleMark(id) {
  if (markedQuestions.value.has(id)) markedQuestions.value.delete(id)
  else markedQuestions.value.add(id)
}
function isMarked(id) { return markedQuestions.value.has(id) }
function sheetClass(id) {
  const q = questions.value[id - 1]
  if (isMarked(id) && id === currentIdx.value + 1) return 'tsa__sheet-num--mark'
  if (id === currentIdx.value + 1) return 'tsa__sheet-num--current'
  if (isMarked(id)) return 'tsa__sheet-num--mark'
  if (q.answer !== null && q.type !== '填空题') return 'tsa__sheet-num--done'
  if (q.answer !== null) return 'tsa__sheet-num--done'
  return ''
}

// ═══ AI求助（GET /ai/suggestions/help，SSE 流式）═══
const showAIHint = ref(false)
const aiHintMsg = ref('')
const aiHintLoading = ref(false)

// 切换题目时重置 AI 求助，并取消仍在请求中的上一题的流（否则上一题结果会落到当前题目上）
let aiHintController = null
watch(currentIdx, () => {
  aiHintMsg.value = ''
  showAIHint.value = false
  if (aiHintController) { aiHintController.abort(); aiHintController = null }
})

async function fetchAIHint() {
  if (aiHintLoading.value) return
  const q = currentQ.value
  if (!q || !q.id) { aiHintMsg.value = '当前题目不可用'; return }
  aiHintLoading.value = true
  aiHintMsg.value = ''
  const uid = authStore.userId ?? 1
  const qid = q.id // 记录发起求助的题目，异步结果只允许落到当前题目上
  aiHintController = new AbortController()
  try {
    const token = localStorage.getItem('edutwin_token') || ''
    let text = ''
    // 兼容 data: 前缀与纯文本流，过滤 [DONE 标记；偶发 LLM 返回空时重试一次
    for (let attempt = 0; attempt < 2 && !text; attempt++) {
      const resp = await fetch(`${API_BASE}/ai/suggestions/help?questionId=${q.id}&taskId=${taskId}&studentId=${uid}`, {
        headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
        signal: aiHintController.signal,
      })
      if (!resp.body) break
      const reader = resp.body.getReader()
      const decoder = new TextDecoder()
      let buf = ''
      while (true) {
        const { done, value } = await reader.read()
        if (done) break
        buf += decoder.decode(value, { stream: true })
        const doneIdx = buf.indexOf('[DONE')
        if (doneIdx !== -1) buf = buf.slice(0, doneIdx)
        const lines = buf.split('\n')
        buf = lines.pop() // 保留未完成行
        for (const line of lines) {
          const t = line.trim()
          if (!t || t.startsWith('[DONE')) continue
          text += t.startsWith('data:') ? t.slice(5).trim() : t
        }
        if (doneIdx !== -1) break
      }
    }
    // 请求期间可能已切换到其他题目，此时丢弃上一题的结果
    if (currentQ.value.id === qid) aiHintMsg.value = text || 'AI 求助失败：未获取到内容'
  } catch (e) {
    if (e && e.name === 'AbortError') {
      // 用户已切换题目主动取消，忽略
    } else if (currentQ.value.id === qid) {
      aiHintMsg.value = 'AI 求助失败：' + (e.message || '')
    }
  } finally {
    aiHintController = null
    aiHintLoading.value = false
  }
}
</script>

<template>
  <div class="tsa">
    <!-- ═══ 已提交：结果视图（替代答题界面）═══ -->
    <template v-if="resultView">
      <div class="tsa__result">
        <header class="tsa__result-hd">
          <div>
            <h2><CheckCircle2 :size="18" color="#24C26A"/> {{ assignment.name }}</h2>
            <p class="tsa__result-meta">
              已完成 · 得分 <strong>{{ submission?.totalScore ?? '未批改' }}</strong>分
              <template v-if="submission?.gradedTime"> · {{ String(submission.gradedTime).replace('T',' ').slice(0, 16) }}</template>
            </p>
          </div>
          <button class="tsa__back" @click="router.back()"><ArrowLeft :size="16"/> 返回</button>
        </header>
        <div class="tsa__result-body">
          <div v-if="submission?.comment" class="tsa__result-comment">💬 评语：{{ submission.comment }}</div>
          <AiGeneratedNotice v-if="submission?.comment"/>
          <div v-if="resultLoading" class="tsa__empty">正在加载答题结果...</div>
          <div v-else-if="!answerRecords.length" class="tsa__empty">暂无答题记录</div>
          <div v-else class="tsa__result-list">
            <div v-for="a in answerRecords" :key="a.id" class="tsa__result-item">
              <div class="tsa__result-item-hd">
                <span class="tsa__result-q">题目 #{{ a.questionId }}</span>
                <span class="tsa__result-score" :class="{ 'tsa__result-score--bad': (a.score ?? 0) < (a.fullScore ?? 100) }">{{ a.score != null ? (a.score + '分') : '未评分' }}</span>
              </div>
              <p class="tsa__result-answer">作答：{{ answerText(a.answer) }}</p>
              <p v-if="a.comment" class="tsa__result-comment">评语：{{ a.comment }}</p>
              <AiGeneratedNotice v-if="a.comment"/>
              <p v-if="a.errorType" class="tsa__result-err">错误类型：{{ errorTypeText(a.errorType) }}</p>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 未提交：答题视图 -->
    <template v-else>
    <!-- ═══ 顶部 Header ═══ -->
    <header class="tsa__header">
      <div class="tsa__header-left">
        <button class="tsa__back" @click="router.back()"><ArrowLeft :size="16"/> 返回</button>
        <div class="tsa__header-info">
          <div class="tsa__header-name">{{ assignment.name }}</div>
          <div class="tsa__header-meta">
            <span>{{ assignment.course }}</span>
            <span>·</span>
            <span>{{ assignment.teacher }}</span>
            <span>·</span>
            <span>共{{ assignment.totalQuestions }}题</span>
            <span>·</span>
            <span>{{ assignment.totalScore }}分</span>
          </div>
        </div>
      </div>
      <div class="tsa__header-right">
        <div class="tsa__timer">
          <Clock :size="18"/><span>{{ timerDisplay }}</span>
        </div>
      </div>
    </header>

    <!-- ═══ 主体区域 ═══ -->
    <div class="tsa__body">
      <!-- 左侧：答题区 75% -->
      <div class="tsa__main">
        <div v-if="!questions.length" class="tsa__empty">📭 该任务暂无题目，等待老师配置</div>
        <div v-else class="tsa__question-card">
          <!-- 题号栏 -->
          <div class="tsa__q-top">
            <div class="tsa__q-top-left">
              <span class="tsa__q-num">{{ currentQ.id }}</span>
              <span class="tsa__q-type">{{ currentQ.type }}</span>
            </div>
            <div class="tsa__q-top-right">
              <span class="tsa__q-score">{{ currentQ.score }}分</span>
            </div>
          </div>

          <!-- 题目内容 -->
          <div class="tsa__q-content">{{ currentQ.content }}</div>

          <!-- 选项（选择题/判断题） -->
          <div v-if="currentQ.options.length" class="tsa__options">
            <button
              v-for="(opt, oi) in currentQ.options"
              :key="oi"
              class="tsa__option"
              :class="{ 'tsa__option--selected': currentQ.answer === oi }"
              @click="currentQ.answer = oi"
            >
              <span class="tsa__option-letter">{{ ['A','B','C','D'][oi] }}</span>
              <span class="tsa__option-text">{{ opt.text || opt }}</span>
            </button>
          </div>

          <!-- 填空题 -->
          <div v-else class="tsa__blank">
            <input v-model="currentQ.answer" placeholder="请输入答案..." class="tsa__blank-input"/>
          </div>

          <!-- AI 提示入口 -->
          <div class="tsa__ai-hint">
            <div class="tsa__ai-hint-left">
              <span class="tsa__ai-hint-icon">🤖</span>
              <span>选中题目文字，可向AI提问相关知识点</span>
            </div>
            <button class="tsa__ai-hint-btn" @click="showAIHint = !showAIHint; if(!aiHintMsg) fetchAIHint()">
              <Lightbulb :size="14"/> AI求助
            </button>
          </div>

          <!-- AI提示内容（GET /ai/suggestions/help，SSE） -->
          <div v-if="showAIHint" class="tsa__ai-hint-card">
            <div class="tsa__ai-hint-msg">
              <Bot :size="14" color="#4F7BFF"/>
              <span v-if="aiHintLoading">AI 正在分析题目，请稍候…</span>
              <span v-else-if="aiHintMsg" class="tsa__ai-hint-md"><MarkdownContent :content="aiHintMsg"/></span>
              <span v-else>点击"AI求助"获取解题思路</span>
            </div>
            <AiGeneratedNotice v-if="aiHintMsg"/>
          </div>

          <!-- 分页导航 -->
          <div class="tsa__pagination">
            <button class="tsa__page-btn" :disabled="isFirst" @click="prevQuestion">
              <ChevronLeft :size="16"/> 上一题
            </button>
            <span class="tsa__page-info">{{ currentIdx + 1 }} / {{ questions.length }}</span>
            <button class="tsa__page-btn tsa__page-btn--primary" :disabled="isLast" @click="nextQuestion">
              下一题 <ChevronRight :size="16"/>
            </button>
          </div>
        </div>
      </div>

      <!-- 右侧辅助面板 25% -->
      <aside class="tsa__right">
        <!-- 答题卡 -->
        <div class="tsa__card">
          <h3>📋 答题卡</h3>
          <div class="tsa__sheet">
            <button
              v-for="i in questions.length"
              :key="i"
              class="tsa__sheet-num"
              :class="sheetClass(i)"
              @click="jumpTo(i - 1)"
            >{{ i }}</button>
          </div>
        </div>

        <!-- 题目概览 -->
        <div class="tsa__card">
          <h3>📊 题目概览</h3>
          <div class="tsa__overview">
            <div class="tsa__overview-item">
              <span class="tsa__overview-dot" style="background:#24C26A"/>
              <span>已作答</span>
              <strong>{{ answeredCount }}</strong>
            </div>
            <div class="tsa__overview-item">
              <span class="tsa__overview-dot" style="background:#CBD5E1"/>
              <span>未作答</span>
              <strong>{{ questions.length - answeredCount }}</strong>
            </div>
            <div class="tsa__overview-item">
              <span class="tsa__overview-dot" style="background:#F6A623"/>
              <span>已标记</span>
              <strong>{{ markedCount }}</strong>
            </div>
          </div>
          <button class="tsa__mark-btn" @click="toggleMark(currentQ.id)">
            <BookmarkCheck v-if="isMarked(currentQ.id)" :size="14"/>
            <Bookmark v-else :size="14"/>
            {{ isMarked(currentQ.id) ? '取消标记' : '标记题目' }}
          </button>
        </div>

        <!-- AI答题助手 -->
        <div class="tsa__card tsa__card--ai">
          <h3><Sparkles :size="14"/> AI答题助手</h3>
          <p class="tsa__ai-desc">遇到困难？<br/>AI可以帮助分析题目，<br/>提供解题思路。</p>
          <button class="tsa__ai-btn" @click="showAIHint = true">
            <Sparkles :size="14"/> 获取解题思路
          </button>
          <span class="tsa__ai-note">AI不会直接给出答案</span>
        </div>
      </aside>
    </div>

    <!-- ═══ 底部操作栏 ═══ -->
    <footer class="tsa__footer">
      <div class="tsa__footer-left">
        <button class="tsa__mark-btn tsa__mark-btn--ghost" @click="toggleMark(currentQ.id)">
          <Flag :size="14"/> {{ isMarked(currentQ.id) ? '已标记' : '标记' }}
        </button>
      </div>
      <div class="tsa__footer-right">
        <span v-if="submitMsg" class="tsa__submit-msg" :class="{ 'tsa__submit-msg--err': submitMsg.startsWith('❌') }">{{ submitMsg }}</span>
        <button class="tsa__footer-btn tsa__footer-btn--ghost" @click="saveProgress">💾 保存进度</button>
        <button class="tsa__footer-btn tsa__footer-btn--primary" :disabled="submitting || submitted" @click="submitTask">
          {{ submitting ? '提交中…' : (submitted ? '已提交' : '提交作业') }}
        </button>
      </div>
    </footer>
    </template>
  </div>
</template>

<style scoped>
.tsa{display:flex;flex-direction:column;height:100%;overflow:hidden;background:var(--color-bg);}

/* ═══ 顶部 Header ═══ */
.tsa__header{display:flex;align-items:center;justify-content:space-between;height:64px;padding:0 24px;background:var(--color-card);border-bottom:1px solid var(--color-border);flex-shrink:0;}
.tsa__header-left{display:flex;align-items:center;gap:16px;}
.tsa__back{display:inline-flex;align-items:center;gap:4px;font-size:13px;font-weight:500;color:var(--color-text-secondary);cursor:pointer;border:none;background:none;padding:4px 0;}
.tsa__back:hover{color:var(--color-primary);}
.tsa__header-name{font-size:16px;font-weight:700;color:var(--color-text);line-height:1.3;}
.tsa__header-meta{display:flex;align-items:center;gap:6px;font-size:12px;color:var(--color-text-tertiary);}
.tsa__header-right{flex-shrink:0;}
.tsa__timer{display:inline-flex;align-items:center;gap:8px;padding:8px 18px;border-radius:24px;background:var(--color-primary-light);color:var(--color-primary);font-size:16px;font-weight:700;font-variant-numeric:tabular-nums;}

/* ═══ 主体 ═══ */
.tsa__body{flex:1;display:flex;overflow:hidden;min-height:0;}
.tsa__main{flex:3;padding:16px 16px 16px 24px;overflow-y:auto;min-width:0;}
.tsa__right{flex:1;min-width:260px;max-width:320px;padding:16px 20px 16px 8px;display:flex;flex-direction:column;gap:12px;overflow-y:auto;}

/* ═══ 题目卡片 ═══ */
.tsa__question-card{background:var(--color-card);border-radius:16px;border:1px solid var(--color-border);padding:24px 28px;display:flex;flex-direction:column;min-height:100%;}
.tsa__empty{padding:60px 0;text-align:center;font-size:14px;color:#94A3B8;}

/* ═══ 结果视图（已提交）═══ */
.tsa__result{display:flex;flex-direction:column;height:100%;overflow:hidden;background:var(--color-bg);}
.tsa__result-hd{display:flex;align-items:center;justify-content:space-between;height:64px;padding:0 24px;background:var(--color-card);border-bottom:1px solid var(--color-border);flex-shrink:0;}
.tsa__result-hd h2{display:flex;align-items:center;gap:8px;font-size:16px;font-weight:700;color:var(--color-text);}
.tsa__result-meta{font-size:13px;color:var(--color-text-secondary);margin-top:4px;}
.tsa__result-meta strong{color:#24C26A;font-size:16px;}
.tsa__result-body{flex:1;overflow-y:auto;padding:20px 24px;max-width:960px;margin:0 auto;width:100%;}
.tsa__result-list{display:flex;flex-direction:column;gap:12px;}
.tsa__result-item{background:var(--color-card);border:1px solid var(--color-border);border-radius:14px;padding:14px 18px;}
.tsa__result-item-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:8px;}
.tsa__result-q{font-size:13px;font-weight:600;color:var(--color-text);}
.tsa__result-score{font-size:15px;font-weight:700;color:#24C26A;}
.tsa__result-score--bad{color:#F6A623;}
.tsa__result-answer{font-size:14px;color:var(--color-text);line-height:1.6;margin:4px 0;}
.tsa__result-comment{font-size:13px;color:var(--color-text-secondary);background:var(--color-bg-alt);border-radius:8px;padding:8px 12px;margin-top:6px;}
.tsa__result-err{font-size:12px;color:#FF5C6C;margin-top:6px;}

/* 题号栏 */
.tsa__q-top{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px;}
.tsa__q-top-left{display:flex;align-items:center;gap:10px;}
.tsa__q-num{width:36px;height:36px;border-radius:10px;background:var(--color-primary);color:#fff;display:flex;align-items:center;justify-content:center;font-size:16px;font-weight:700;}
.tsa__q-type{font-size:12px;font-weight:600;padding:5px 12px;border-radius:8px;background:var(--color-primary-light);color:var(--color-primary);}
.tsa__q-score{font-size:14px;font-weight:600;color:var(--color-text-secondary);}

/* 题目内容 */
.tsa__q-content{font-size:16px;color:var(--color-text);line-height:1.8;margin-bottom:24px;}

/* 选项 */
.tsa__options{display:flex;flex-direction:column;gap:10px;margin-bottom:24px;}
.tsa__option{display:flex;align-items:center;gap:14px;padding:14px 18px;border-radius:12px;background:var(--color-card);border:2px solid var(--color-border);cursor:pointer;transition:all 180ms ease;text-align:left;}
.tsa__option:hover{border-color:var(--color-primary);background:var(--color-primary-light);}
.tsa__option--selected{border-color:var(--color-primary);background:var(--color-primary-light);}
.tsa__option-letter{width:32px;height:32px;border-radius:50%;background:var(--color-bg);display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;color:var(--color-text-secondary);flex-shrink:0;transition:all 180ms ease;}
.tsa__option--selected .tsa__option-letter{background:var(--color-primary);color:#fff;}
.tsa__option-text{font-size:15px;color:var(--color-text);}

/* 填空 */
.tsa__blank{margin-bottom:24px;}
.tsa__blank-input{width:100%;padding:14px 18px;border-radius:12px;border:2px solid var(--color-border);font-size:15px;outline:none;background:var(--color-bg-alt);}
.tsa__blank-input:focus{border-color:var(--color-primary);}

/* AI 提示 */
.tsa__ai-hint{display:flex;align-items:center;justify-content:space-between;padding:14px 18px;border-radius:12px;background:var(--color-bg-alt);border:1px solid var(--color-border);margin-bottom:4px;}
.tsa__ai-hint-left{display:flex;align-items:center;gap:10px;font-size:13px;color:var(--color-text-secondary);}
.tsa__ai-hint-btn{display:inline-flex;align-items:center;gap:6px;padding:7px 16px;border-radius:10px;font-size:12px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;transition:all 180ms ease;border:none;flex-shrink:0;}
.tsa__ai-hint-btn:hover{box-shadow:var(--shadow-md);}

.tsa__ai-hint-card{padding:14px 18px;border-radius:12px;background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border:1px solid rgba(79,123,255,.12);margin-bottom:16px;}
.tsa__ai-hint-msg{display:flex;align-items:flex-start;gap:10px;font-size:13px;color:var(--color-text);line-height:1.6;}
.tsa__ai-hint-msg strong{color:var(--color-primary);}
.tsa__ai-hint-md{flex:1;min-width:0;}

/* 分页 */
.tsa__pagination{display:flex;align-items:center;justify-content:space-between;margin-top:auto;padding-top:20px;border-top:1px solid var(--color-border);}
.tsa__page-btn{display:inline-flex;align-items:center;gap:4px;padding:9px 18px;border-radius:10px;font-size:13px;font-weight:500;color:var(--color-text-secondary);background:var(--color-bg-alt);cursor:pointer;transition:all 180ms ease;border:1px solid var(--color-border);}
.tsa__page-btn:hover{color:var(--color-primary);border-color:var(--color-primary);}
.tsa__page-btn:disabled{opacity:.35;cursor:not-allowed;}
.tsa__page-btn--primary{color:#fff;background:var(--color-primary-gradient);border:none;}
.tsa__page-btn--primary:hover{box-shadow:var(--shadow-md);color:#fff;}
.tsa__page-info{font-size:13px;font-weight:600;color:var(--color-text-secondary);}

/* ═══ 右侧卡片 ═══ */
.tsa__card{background:var(--color-card);border-radius:16px;border:1px solid var(--color-border);padding:18px 18px;}
.tsa__card h3{font-size:14px;font-weight:700;color:var(--color-text);margin-bottom:14px;display:flex;align-items:center;gap:6px;}
.tsa__card--ai{background:linear-gradient(135deg,rgba(238,242,255,.8),rgba(245,243,255,.8));border-color:rgba(79,123,255,.12);text-align:center;}

/* 答题卡编号 */
.tsa__sheet{display:flex;flex-wrap:wrap;gap:10px;}
.tsa__sheet-num{width:44px;height:44px;border-radius:12px;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:600;color:var(--color-text-secondary);background:var(--color-bg-alt);border:2px solid var(--color-border);cursor:pointer;transition:all 180ms ease;}
.tsa__sheet-num:hover{border-color:var(--color-primary);color:var(--color-primary);}
.tsa__sheet-num--current{border-color:var(--color-primary);background:var(--color-primary-light);color:var(--color-primary);}
.tsa__sheet-num--done{background:#EAFBF1;border-color:#24C26A;color:#24C26A;}
.tsa__sheet-num--mark{background:#FFF8ED;border-color:#F6A623;color:#F6A623;}
.tsa__sheet-num--done.tsa__sheet-num--current,
.tsa__sheet-num--mark.tsa__sheet-num--current{border-color:var(--color-primary);box-shadow:0 0 0 3px rgba(79,123,255,.2);}

/* 题目概览 */
.tsa__overview{display:flex;flex-direction:column;gap:10px;margin-bottom:14px;}
.tsa__overview-item{display:flex;align-items:center;gap:8px;font-size:13px;color:var(--color-text-secondary);}
.tsa__overview-dot{width:7px;height:7px;border-radius:50%;flex-shrink:0;}
.tsa__overview-item strong{color:var(--color-text);margin-left:auto;}

.tsa__mark-btn{display:inline-flex;align-items:center;gap:6px;width:100%;justify-content:center;padding:9px;border-radius:10px;font-size:12px;font-weight:600;color:var(--color-primary);background:var(--color-primary-light);cursor:pointer;transition:all 180ms ease;border:none;}
.tsa__mark-btn:hover{background:var(--color-primary);color:#fff;}
.tsa__mark-btn--ghost{width:auto;padding:8px 14px;background:var(--color-bg-alt);color:var(--color-text-secondary);}
.tsa__mark-btn--ghost:hover{background:var(--color-bg-alt);color:var(--color-primary);}

/* AI卡片 */
.tsa__ai-desc{font-size:12px;color:var(--color-text-secondary);line-height:1.7;margin-bottom:14px;}
.tsa__ai-btn{display:inline-flex;align-items:center;justify-content:center;gap:6px;width:100%;padding:10px;border-radius:10px;font-size:13px;font-weight:600;color:#fff;background:var(--color-primary-gradient);cursor:pointer;transition:all 180ms ease;border:none;margin-bottom:8px;}
.tsa__ai-btn:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}
.tsa__ai-note{font-size:11px;color:var(--color-text-tertiary);}

/* ═══ 底部操作栏 ═══ */
.tsa__footer{display:flex;align-items:center;justify-content:space-between;height:64px;padding:0 24px;background:var(--color-card);border-top:1px solid var(--color-border);flex-shrink:0;}
.tsa__footer-left{display:flex;align-items:center;gap:8px;}
.tsa__footer-right{display:flex;align-items:center;gap:10px;}
.tsa__footer-btn{padding:10px 24px;border-radius:12px;font-size:14px;font-weight:600;cursor:pointer;transition:all 180ms ease;border:none;}
.tsa__footer-btn--ghost{background:var(--color-card);color:var(--color-text-secondary);border:1px solid var(--color-border);}
.tsa__footer-btn--ghost:hover{color:var(--color-primary);border-color:var(--color-primary);}
.tsa__footer-btn--primary{background:var(--color-primary-gradient);color:#fff;}
.tsa__submit-msg{font-size:12px;color:#24C26A;margin-right:8px;}
.tsa__submit-msg--err{color:#FF5C6C;}
.tsa__footer-btn--primary:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}

@media(max-width:900px){
  .tsa__right{display:none}
  .tsa__main{flex:1}
}
</style>
