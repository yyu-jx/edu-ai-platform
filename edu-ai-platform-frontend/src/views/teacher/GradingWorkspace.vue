<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { get } from '@/api/request'
import { errorTypeText } from '@/utils/errorType'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { ArrowLeft, Search, ChevronLeft, ChevronRight, MessageSquare, Clock, AlertTriangle, X, FileText, Sparkles } from '@lucide/vue'

const route = useRoute()
const router = useRouter()

/** API 基础地址 — 开发环境通过 Vite proxy 转发到 localhost:8080 */
const API_BASE = '/api'
/** 任务ID：来自路由 /grading/:id */
const taskId = Number(route.params.id)
/** 任务标题（GET /task/detail） */
const taskTitle = ref('')

async function loadTaskDetail() {
  try {
    const t = await get('/task/detail', { taskId })
    taskTitle.value = t?.title || ''
  } catch (e) {
    console.error('[Grading] 任务详情加载失败:', e)
  }
}

// ═══ 提交列表（GET /task/submissions）═══
const studentFilter = ref('全部')
const studentSearch = ref('')
const submissions = ref([])
const loadingSubs = ref(false)

// ═══ 当前提交的答题记录（GET /task/answers）═══
const answers = ref([])
const loadingAnswers = ref(false)
const currentIdx = ref(0)
const savingId = ref(null)

const filteredList = computed(() => {
  let list = submissions.value.map(s => ({
    id: s.id,
    studentId: s.studentId,
    name: s.studentName || `学生 #${s.studentId}`,
    time: (s.submittedTime || '').replace('T', ' ').slice(0, 16) || '未提交',
    status: s.totalScore != null ? 'graded' : (s.status === 'submitted' ? 'pending' : s.status),
    score: s.totalScore,
  }))
  if (studentFilter.value === '待批改') list = list.filter(s => s.status === 'pending')
  if (studentFilter.value === '已批改') list = list.filter(s => s.status === 'graded')
  if (studentFilter.value === '未提交') list = list.filter(s => s.status === 'unsubmitted')
  if (studentSearch.value) {
    const kw = studentSearch.value.toLowerCase()
    list = list.filter(s => s.name.toLowerCase().includes(kw) || String(s.studentId).includes(kw))
  }
  return list
})
const currentStudent = computed(() => filteredList.value[currentIdx.value] || filteredList.value[0] || {})
const gradedCount = computed(() => submissions.value.filter(s => s.totalScore != null).length)

async function loadSubmissions() {
  loadingSubs.value = true
  try {
    const data = await get('/task/grading/submissions', { taskId })
    submissions.value = Array.isArray(data) ? data : []
    currentIdx.value = 0
    const first = submissions.value.find(s => s.id != null) || submissions.value[0]
    if (first) loadAnswers(first.id)
  } catch (e) {
    console.error('[Grading] 加载提交列表失败:', e)
  } finally {
    loadingSubs.value = false
  }
}

async function loadAnswers(submissionId) {
  loadingAnswers.value = true
  try {
    const data = await get('/task/answers', { submissionId })
    answers.value = (Array.isArray(data) ? data : []).map(a => ({
      id: a.id,
      questionId: a.questionId,
      questionType: a.questionType || '',
      questionContent: a.questionContent || '',
      standardAnswer: a.standardAnswer || '',
      answerText: formatAnswer(a.answer),
      errorType: a.errorType,
      score: a.score,
      comment: a.comment,
    }))
  } catch (e) {
    console.error('[Grading] 加载答题记录失败:', e)
    answers.value = []
  } finally {
    loadingAnswers.value = false
  }
}

function formatAnswer(ans) {
  if (ans == null) return '(无答案)'
  if (typeof ans === 'string') {
    const s = ans.trim()
    // 主观题学生答案是 JSON {"content":"..."}，提取 content 展示
    if (s.startsWith('{')) {
      try {
        const obj = JSON.parse(s)
        if (typeof obj.content === 'string') return obj.content
      } catch { /* 非 JSON 则原样展示 */ }
    }
    return s
  }
  try { return JSON.stringify(ans, null, 2) } catch { return String(ans) }
}

function formatStandardAnswer(ans) {
  if (ans == null) return '(无标准答案)'
  if (typeof ans === 'string') {
    const s = ans.trim()
    // 主观题标准答案是 JSON {"answer":"...","score_key":[...]}，提取 answer 展示
    if (s.startsWith('{')) {
      try {
        const obj = JSON.parse(s)
        if (typeof obj.answer === 'string') return obj.answer
      } catch { /* 非 JSON 则原样展示 */ }
    }
    return s
  }
  return String(ans)
}

function prevStudent() { if (currentIdx.value > 0) { currentIdx.value--; loadAnswers(filteredList.value[currentIdx.value].id) } }
function nextStudent() { if (currentIdx.value < filteredList.value.length - 1) { currentIdx.value++; loadAnswers(filteredList.value[currentIdx.value].id) } }
function selectStudent(i) {
  currentIdx.value = i
  const s = submissions.value.find(x => x.id === filteredList.value[i].id)
  if (s) loadAnswers(s.id)
}

// ═══ 打分/评语 → PUT /task/answers ═══
const saveMsg = ref('')
let saveMsgTimer = null
function showSaveMsg(msg) {
  saveMsg.value = msg
  if (saveMsgTimer) clearTimeout(saveMsgTimer)
  saveMsgTimer = setTimeout(() => { saveMsg.value = '' }, 2000)
}
async function saveAnswerField(a, field) {
  if (a.id == null) return
  savingId.value = a.id
  try {
    const body = { id: a.id }
    if (field === 'score') body.score = a.score === '' ? null : a.score
    else body.comment = a.comment
    const resp = await fetch(`${API_BASE}/task/answers`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
    const json = await resp.json()
    if (json.code !== 1) throw new Error(json.message || '保存失败')
    // 保存成功后：同步更新左侧列表里当前学生的总分/状态（后端已重算总分）
    const cur = filteredList.value[currentIdx.value]
    if (cur) {
      const src = submissions.value.find(x => x.id === cur.id)
      if (src && src.status !== 'unsubmitted') {
        src.totalScore = currentTotal.value
        src.status = 'graded'
      }
    }
    showSaveMsg(field === 'score' ? `✅ 已保存本题 ${a.score ?? '-'} 分` : '✅ 评语已保存')
  } catch (e) {
    console.error('[Grading] 保存失败:', e)
    alert('保存失败：' + (e.message || '请重试'))
  } finally {
    savingId.value = null
  }
}

// ═══ AI 一键自动批改 → POST /task/ai-grade ═══
const aiGradingAll = ref(false)
async function aiGradeAll() {
  if (aiGradingAll.value) return
  if (!window.confirm('AI 将自动批改当前任务下所有「待批改」的提交（选择题/判断题按标准答案判定，填空题/简答题由 AI 评分）。确定继续？')) return
  aiGradingAll.value = true
  try {
    const resp = await fetch(`${API_BASE}/task/ai-grade?taskId=${taskId}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
    })
    const json = await resp.json()
    if (json.code !== 1) throw new Error(json.message || '批改失败')
    showSaveMsg(`✅ AI 自动批改完成，共批改 ${json.data ?? 0} 份提交`)
    await loadSubmissions() // 刷新左侧列表与当前学生
  } catch (e) {
    console.error('[Grading] AI批改失败:', e)
    alert('AI 自动批改失败：' + (e.message || '请重试'))
  } finally {
    aiGradingAll.value = false
  }
}

const currentQIdx = ref(0)
const currentQ = computed(() => answers.value[currentQIdx.value] || {})
const currentTotal = computed(() => answers.value.reduce((s, a) => s + (a.score || 0), 0))

// ═══ 导出成绩（CSV 下载）═══
function exportScores() {
  if (!submissions.value.length) { alert('暂无数据可导出'); return }
  const rows = submissions.value.map(s => [s.studentName || ('学生 #' + s.studentId), s.studentId ?? '', s.totalScore ?? '未提交'])
  const header = ['姓名', '学号', '得分']
  const csv = [header, ...rows].map(r => r.join(',')).join('\n')
  const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${taskTitle.value || ('任务' + taskId)}-成绩.csv`
  a.click()
  URL.revokeObjectURL(url)
}

// ═══ AI 批改建议（自动加载，无按钮）═══
const aiSugMsg = ref('')
const aiSugLoading = ref(false)

async function fetchAiSuggestion() {
  const q = currentQ.value
  if (!q?.questionId || aiSugLoading.value) return
  const stu = submissions.value[currentIdx.value]
  aiSugLoading.value = true
  aiSugMsg.value = ''
  try {
    const token = localStorage.getItem('edutwin_token') || ''
    const resp = await fetch(`${API_BASE}/ai/suggestions/correcting?questionId=${q.questionId}&taskId=${taskId}&studentId=${stu?.studentId || ''}`, {
      headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
    })
    if (!resp.body) { aiSugMsg.value = 'AI 暂时无响应'; return }
    const reader = resp.body.getReader()
    const decoder = new TextDecoder()
    let text = ''
    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      // 后端为纯文本 chunk 直接拼接（非 SSE data: 格式）
      text += decoder.decode(value, { stream: true })
    }
    aiSugMsg.value = text.replace(/\[DONE\]/g, '').trim()
  } catch (e) {
    aiSugMsg.value = 'AI 建议获取失败：' + (e.message || '')
  } finally {
    aiSugLoading.value = false
  }
}

// 当前题目变化时自动拉取 AI 建议（仅主观题支持，翻题/切学生都会触发）
watch(() => currentQ.value?.questionId, () => {
  if (currentQ.value?.questionId && currentQ.value?.questionType === 'subjective') fetchAiSuggestion()
})

onMounted(() => { loadTaskDetail(); loadSubmissions() })

</script>

<template>
  <div class="gw">
    <!-- Header -->
    <header class="gw__header">
      <div class="gw__header-left">
        <button class="gw__back" @click="router.back()"><ArrowLeft :size="16"/> 返回任务列表</button>
        <div>
          <h1>作业批改</h1>
          <span>{{ taskTitle || ('任务 #' + taskId) }} · {{ answers.length }}道作答</span>
        </div>
      </div>
      <div class="gw__header-right">
        <span class="gw__badge">已批 {{ gradedCount }}/{{ submissions.length }} 份</span>
        <button class="gw__hbtn gw__hbtn--ai" :disabled="aiGradingAll" @click="aiGradeAll">
          <Sparkles :size="14"/> {{ aiGradingAll ? 'AI批改中…' : 'AI自动批改' }}
        </button>
        <button class="gw__hbtn" @click="exportScores"><FileText :size="14"/> 导出成绩</button>
      </div>
    </header>

    <!-- Body -->
    <div class="gw__body">
      <!-- Left: Student Queue -->
      <aside class="gw__left">
        <div class="gw__left-search">
          <Search :size="14" color="#94A3B8"/>
          <input v-model="studentSearch" placeholder="搜索学生姓名/学号..." class="gw__left-search-input"/>
        </div>
        <div class="gw__left-filters">
          <button v-for="f in ['全部','待批改','已批改','未提交']" :key="f" class="gw__left-filter" :class="{'gw__left-filter--active':studentFilter===f}" @click="studentFilter=f">{{ f }}</button>
        </div>
        <div class="gw__left-list">
          <div v-for="(s,i) in filteredList" :key="s.id" class="gw__stu" :class="{'gw__stu--active':i===currentIdx}" @click="selectStudent(i)">
            <span class="gw__stu-dot" :class="{'gw__stu-dot--pending':s.status==='pending','gw__stu-dot--graded':s.status==='graded','gw__stu-dot--unsub':s.status==='unsubmitted'}"/>
            <div class="gw__stu-body">
              <strong>{{ s.name }}</strong><span>{{ s.time }}</span>
            </div>
            <span v-if="s.status==='graded'" class="gw__stu-score" :class="(s.score||0)>=40?'gw__stu-score--good':'gw__stu-score--warn'">{{ s.score }}分</span>
            <span v-else-if="s.status==='unsubmitted'" class="gw__stu-tag gw__stu-tag--unsub">未提交</span>
            <span v-else class="gw__stu-tag gw__stu-tag--pending">待批改</span>
          </div>
        </div>
      </aside>

      <!-- Center: Grading Area -->
      <main class="gw__center">
        <div class="gw__stu-hd">
          <div class="gw__stu-hd-left">
            <span class="gw__stu-avatar" :style="{background:currentStudent.status==='graded'?'#24C26A':currentStudent.status==='unsubmitted'?'#FF5C6C':'#4F7BFF'}">{{ (currentStudent.name || '?').charAt(0) }}</span>
            <div><strong>{{ currentStudent.name || '—' }}</strong><span>学生ID {{ currentStudent.studentId ?? '—' }}</span></div>
            <div class="gw__stu-hd-meta"><span><Clock :size="12"/> 提交：{{ currentStudent.time }}</span></div>
          </div>
          <div class="gw__stu-hd-nav">
            <button @click="prevStudent" :disabled="currentIdx===0"><ChevronLeft :size="16"/> 上一份</button>
            <span>{{ currentIdx+1 }}/{{ filteredList.length }}</span>
            <button @click="nextStudent" :disabled="currentIdx>=filteredList.length-1">下一份 <ChevronRight :size="16"/></button>
          </div>
        </div>

        <div v-if="currentStudent.status==='unsubmitted'" class="gw__unsub"><AlertTriangle :size="20" color="#94A3B8"/><span>该学生尚未提交作业</span></div>

        <template v-else>
          <div class="gw__qnav">
            <button v-for="(q,i) in answers" :key="q.id" class="gw__qnav-btn" :class="{'gw__qnav-btn--active':i===currentQIdx,'gw__qnav-btn--done':q.score!==null&&q.score!==undefined}" @click="currentQIdx=i">第{{ i+1 }}题</button>
          </div>

          <div class="gw__qcard">
            <div class="gw__qcard-hd">
              <span class="gw__qcard-num">第{{ currentQIdx+1 }}题</span>
              <span class="gw__qcard-type">题目 #{{ currentQ.questionId ?? '-' }}</span>
              <span v-if="currentQ.errorType" class="gw__qcard-pts" style="color:#FF5C6C">错误类型：{{ errorTypeText(currentQ.errorType) }}</span>
            </div>

            <div class="gw__qcard-ques">
              <div class="gw__qcard-ques-hd">📋 题目</div>
              <div class="gw__qcard-ques-content">{{ currentQ.questionContent || '(无题目内容)' }}</div>
            </div>

            <div class="gw__qcard-answer">
              <div class="gw__qcard-answer-hd">📝 学生作答</div>
              <div class="gw__qcard-answer-content">{{ currentQ.answerText ?? '(无答案)' }}</div>
            </div>

            <div class="gw__qcard-answer gw__qcard-answer--std">
              <div class="gw__qcard-answer-hd">✅ 标准答案</div>
              <div class="gw__qcard-answer-content">{{ formatStandardAnswer(currentQ.standardAnswer) }}</div>
            </div>

            <div v-if="currentQ.questionType === 'subjective' && (aiSugLoading || aiSugMsg)" class="gw__qcard-ai-sug">
              <div class="gw__qcard-ai-sug-hd">🤖 AI 批改建议</div>
              <div v-if="aiSugLoading" class="gw__qcard-ai-sug-empty">AI 生成中…</div>
              <div v-else class="gw__qcard-ai-sug-content"><MarkdownContent :content="aiSugMsg"/>
                <AiGeneratedNotice/>
              </div>
            </div>

            <div class="gw__qcard-score-row">
              <label>本题得分</label>
              <input v-model.number="currentQ.score" type="number" min="0" class="gw__qcard-score-inp" placeholder="--" @change="saveAnswerField(currentQ,'score')"/>
              <span>分</span>
              <button class="gw__qcard-btn gw__qcard-btn--ai" :disabled="savingId===currentQ.id" @click="saveAnswerField(currentQ,'score')">{{ savingId===currentQ.id ? '保存中…' : '保存得分' }}</button>
            </div>
            <div class="gw__qcard-score-row">
              <label>评语</label>
              <input v-model="currentQ.comment" type="text" class="gw__qcard-score-inp" style="width:220px" placeholder="填写批改评语" @change="saveAnswerField(currentQ,'comment')"/>
              <button class="gw__qcard-btn gw__qcard-btn--note" :disabled="savingId===currentQ.id" @click="saveAnswerField(currentQ,'comment')">保存评语</button>
            </div>
          </div>

          <div class="gw__center-foot">
            <div class="gw__center-foot-left">
              <button @click="prevStudent" :disabled="currentIdx===0"><ChevronLeft :size="16"/> 上一份</button>
              <button class="gw__foot-qbtn" @click="currentQIdx>0&&currentQIdx--">上一题</button>
              <button class="gw__foot-qbtn" @click="currentQIdx<answers.length-1&&currentQIdx++">下一题</button>
              <button @click="nextStudent" :disabled="currentIdx>=filteredList.length-1">下一份 <ChevronRight :size="16"/></button>
            </div>
            <span class="gw__center-foot-hint">修改分数/评语后自动保存</span>
            <span v-if="saveMsg" class="gw__save-msg">{{ saveMsg }}</span>
          </div>
        </template>
      </main>

      <!-- Right: Summary -->
      <aside class="gw__right">
        <div class="gw__right-card"><div class="gw__right-score"><span class="gw__right-score-val">{{ currentTotal }}<small>分</small></span><span class="gw__right-score-lbl">当前学生已得总分</span></div></div>
        <div class="gw__right-card">
          <h3>题目列表</h3>
          <div class="gw__right-qlist">
            <div v-for="(q,i) in answers" :key="q.id" class="gw__right-qitem" :class="{'gw__right-qitem--active':i===currentQIdx}" @click="currentQIdx=i">
              <span class="gw__right-qnum">{{ i+1 }}</span>
              <div class="gw__right-qbody"><span class="gw__right-qtype">{{ (q.questionContent || '').slice(0, 10) || ('题#' + q.questionId) }}</span><span class="gw__right-qtext">{{ (q.answerText || '').slice(0, 18) }}...</span></div>
              <span class="gw__right-qscore"><input v-model.number="q.score" type="number" min="0" class="gw__right-qscore-inp" placeholder="--" @click.stop @change="saveAnswerField(q,'score')"/>分</span>
            </div>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.gw{display:flex;flex-direction:column;height:100%;overflow:hidden;background:var(--color-bg);}

.gw__header{display:flex;align-items:center;justify-content:space-between;height:60px;padding:0 20px;background:var(--color-card);border-bottom:1px solid var(--color-border);flex-shrink:0;}
.gw__header-left{display:flex;align-items:center;gap:14px;}
.gw__back{display:inline-flex;align-items:center;gap:4px;font-size:13px;font-weight:500;color:var(--color-text-secondary);cursor:pointer;border:none;background:none;}.gw__back:hover{color:var(--color-primary);}
.gw__header-left h1{font-size:16px;font-weight:700;color:var(--color-text);line-height:1.3;}.gw__header-left span{font-size:12px;color:var(--color-text-tertiary);}
.gw__header-right{display:flex;align-items:center;gap:10px;}
.gw__badge{font-size:12px;font-weight:600;padding:5px 12px;border-radius:8px;background:var(--color-primary-light);color:var(--color-primary);}
.gw__hbtn{display:inline-flex;align-items:center;gap:6px;padding:7px 14px;border-radius:8px;font-size:12px;font-weight:600;cursor:pointer;transition:all 180ms ease;background:var(--color-card);color:var(--color-text-secondary);border:1px solid var(--color-border);}.gw__hbtn:hover{color:var(--color-primary);border-color:var(--color-primary);}
.gw__hbtn--ai{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;}.gw__hbtn--ai:hover{color:#fff;box-shadow:var(--shadow-md);}.gw__hbtn--ai:disabled{opacity:.6;cursor:not-allowed;}

.gw__body{flex:1;display:flex;overflow:hidden;min-height:0;}

/* Left */
.gw__left{width:260px;display:flex;flex-direction:column;background:var(--color-card);border-right:1px solid var(--color-border);flex-shrink:0;}
.gw__left-search{display:flex;align-items:center;gap:8px;margin:12px 14px;padding:8px 12px;border-radius:10px;background:var(--color-bg);border:1px solid var(--color-border);}
.gw__left-search-input{flex:1;border:none;background:none;font-size:12px;outline:none;}
.gw__left-filters{display:flex;gap:4px;padding:0 14px 10px;}
.gw__left-filter{padding:5px 12px;border-radius:8px;font-size:11px;font-weight:500;color:var(--color-text-secondary);cursor:pointer;transition:all 150ms ease;border:none;background:none;}.gw__left-filter:hover{color:var(--color-primary);background:var(--color-primary-light);}.gw__left-filter--active{color:var(--color-primary);background:var(--color-primary-light);font-weight:600;}
.gw__left-list{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:2px;padding:0 10px 10px;}
.gw__stu{display:flex;align-items:center;gap:10px;padding:10px 12px;border-radius:10px;cursor:pointer;transition:all 150ms ease;}.gw__stu:hover{background:var(--color-bg-alt);}.gw__stu--active{background:var(--color-primary-light);}
.gw__stu-dot{width:8px;height:8px;border-radius:50%;flex-shrink:0;}.gw__stu-dot--pending{background:#F6A623;}.gw__stu-dot--graded{background:#24C26A;}.gw__stu-dot--unsub{background:#FF5C6C;}
.gw__stu-body{flex:1;min-width:0;}.gw__stu-body strong{display:block;font-size:13px;color:var(--color-text);}.gw__stu-body span{font-size:11px;color:var(--color-text-tertiary);}
.gw__stu-score{font-size:14px;font-weight:700;}.gw__stu-score--good{color:#24C26A;}.gw__stu-score--warn{color:#F6A623;}
.gw__stu-tag{font-size:10px;font-weight:600;padding:2px 8px;border-radius:6px;}.gw__stu-tag--pending{background:#FFF8ED;color:#F6A623;}.gw__stu-tag--unsub{background:#FFF0F2;color:#FF5C6C;}

/* Center */
.gw__center{flex:1;display:flex;flex-direction:column;overflow-y:auto;min-width:0;padding:16px 20px;gap:10px;}
.gw__stu-hd{display:flex;align-items:center;justify-content:space-between;padding:14px 18px;background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);}
.gw__stu-hd-left{display:flex;align-items:center;gap:12px;}
.gw__stu-avatar{width:40px;height:40px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:16px;font-weight:700;flex-shrink:0;}
.gw__stu-hd-left strong{font-size:15px;color:var(--color-text);display:block;}.gw__stu-hd-left span{font-size:11px;color:var(--color-text-tertiary);}
.gw__stu-hd-meta{display:flex;gap:14px;font-size:12px;color:var(--color-text-secondary);}
.gw__stu-hd-nav{display:flex;align-items:center;gap:10px;}
.gw__stu-hd-nav button{display:inline-flex;align-items:center;gap:4px;padding:7px 14px;border-radius:8px;font-size:12px;font-weight:500;color:var(--color-primary);background:var(--color-primary-light);cursor:pointer;transition:all 150ms ease;border:none;}.gw__stu-hd-nav button:hover{background:var(--color-primary);color:#fff;}.gw__stu-hd-nav button:disabled{opacity:.3;cursor:not-allowed;}
.gw__stu-hd-nav span{font-size:12px;font-weight:600;color:var(--color-text-secondary);}
.gw__unsub{display:flex;align-items:center;justify-content:center;gap:10px;padding:60px 0;color:var(--color-text-tertiary);font-size:15px;}

.gw__qnav{display:flex;gap:6px;}
.gw__qnav-btn{padding:7px 16px;border-radius:8px;font-size:12px;font-weight:500;color:var(--color-text-secondary);background:var(--color-card);border:1px solid var(--color-border);cursor:pointer;transition:all 150ms ease;}.gw__qnav-btn--active{background:var(--color-primary);color:#fff;border-color:var(--color-primary);}.gw__qnav-btn--done{background:#EAFBF1;border-color:#24C26A;color:#24C26A;}

.gw__qcard{background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);padding:20px 22px;display:flex;flex-direction:column;gap:14px;}
.gw__qcard-hd{display:flex;align-items:center;gap:10px;}.gw__qcard-num{font-size:14px;font-weight:700;color:var(--color-text);}.gw__qcard-type{font-size:11px;font-weight:600;padding:3px 10px;border-radius:6px;background:var(--color-primary-light);color:var(--color-primary);}.gw__qcard-pts{font-size:13px;font-weight:600;color:var(--color-text-secondary);margin-left:auto;}
.gw__qcard-q{font-size:15px;color:var(--color-text);line-height:1.7;}

.gw__qcard-answer{background:#FFF8ED;border-radius:10px;padding:14px 16px;border:1px solid rgba(246,166,35,.2);}.gw__qcard-answer-hd{font-size:12px;font-weight:700;color:#D97706;margin-bottom:6px;}.gw__qcard-answer-content{font-size:14px;color:var(--color-text);line-height:1.6;white-space:pre-wrap;}
.gw__qcard-ques{background:#F0F4FF;border-radius:10px;padding:14px 16px;border:1px solid rgba(79,123,255,.15);}.gw__qcard-ques-hd{font-size:12px;font-weight:700;color:#4F7BFF;margin-bottom:6px;}.gw__qcard-ques-content{font-size:14px;color:var(--color-text);line-height:1.6;white-space:pre-wrap;}
.gw__qcard-answer--std{background:#EAFBF1;border-color:rgba(36,194,106,.2);}.gw__qcard-answer--std .gw__qcard-answer-hd{color:#16A34A;}
.gw__qcard-ai-sug{background:#EEF2FF;border:1px solid #DFE8FF;border-radius:10px;padding:14px 16px;}.gw__qcard-ai-sug-hd{font-size:12px;font-weight:700;color:#4F7BFF;margin-bottom:6px;}.gw__qcard-ai-sug-empty{font-size:12px;color:#94A3B8;}.gw__qcard-ai-sug-content{font-size:13px;color:#475569;line-height:1.7;white-space:pre-wrap;word-break:break-word;}
.gw__qcard-ai-sug-content :deep(.markdown-content){white-space:normal;}
.gw__qcard-ai{background:#EAFBF1;border-radius:10px;padding:14px 16px;border:1px solid rgba(36,194,106,.2);}.gw__qcard-ai-hd{font-size:12px;font-weight:700;color:#16A34A;margin-bottom:8px;display:flex;align-items:center;gap:6px;}
.gw__qcard-ai-row{display:flex;gap:8px;font-size:13px;margin-bottom:4px;}.gw__qcard-ai-lbl{font-weight:600;color:var(--color-text);min-width:40px;flex-shrink:0;}.gw__qcard-ai-row span:last-child{color:var(--color-text-secondary);line-height:1.5;}
.gw__qcard-ai-meta{display:flex;gap:16px;font-size:11px;color:var(--color-text-tertiary);margin-top:2px;}

.gw__qcard-score-row{display:flex;align-items:center;gap:10px;padding-top:14px;border-top:1px solid var(--color-border);}
.gw__qcard-score-row label{font-size:13px;font-weight:600;color:var(--color-text);}
.gw__qcard-score-inp{width:72px;padding:8px 12px;border-radius:8px;border:2px solid var(--color-border);font-size:15px;font-weight:700;text-align:center;outline:none;}.gw__qcard-score-inp:focus{border-color:var(--color-primary);}
.gw__qcard-btn{display:inline-flex;align-items:center;gap:4px;padding:7px 14px;border-radius:8px;font-size:12px;font-weight:600;cursor:pointer;transition:all 150ms ease;border:none;}
.gw__qcard-btn--ai{background:var(--color-primary-light);color:var(--color-primary);margin-left:auto;}.gw__qcard-btn--ai:hover{background:var(--color-primary);color:#fff;}
.gw__qcard-btn--note{background:var(--color-bg-alt);color:var(--color-text-secondary);border:1px solid var(--color-border);}.gw__qcard-btn--note:hover{border-color:var(--color-primary);color:var(--color-primary);}

.gw__center-foot{display:flex;align-items:center;justify-content:space-between;padding:12px 0;}
.gw__center-foot-left{display:flex;align-items:center;gap:8px;}
.gw__center-foot-left button{padding:8px 16px;border-radius:8px;font-size:12px;font-weight:500;cursor:pointer;transition:all 150ms ease;border:1px solid var(--color-border);background:var(--color-card);color:var(--color-text-secondary);display:inline-flex;align-items:center;gap:4px;}.gw__center-foot-left button:hover{color:var(--color-primary);border-color:var(--color-primary);}.gw__center-foot-left button:disabled{opacity:.3;cursor:not-allowed;}
.gw__foot-qbtn{color:var(--color-primary)!important;background:var(--color-primary-light)!important;border-color:transparent!important;}.gw__foot-qbtn:hover{background:var(--color-primary)!important;color:#fff!important;}
.gw__center-foot-hint{font-size:11px;color:var(--color-text-tertiary);}
.gw__save-msg{font-size:12px;font-weight:600;color:#24C26A;margin-left:10px;}

/* Right */
.gw__right{width:280px;display:flex;flex-direction:column;gap:10px;padding:12px 14px;overflow-y:auto;background:var(--color-card);border-left:1px solid var(--color-border);flex-shrink:0;}
.gw__right-card{background:var(--color-bg-alt);border-radius:12px;padding:14px 16px;border:1px solid var(--color-border);}
.gw__right-card--ai{background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-color:rgba(79,123,255,.1);}
.gw__right-card h3{font-size:13px;font-weight:700;color:var(--color-text);margin-bottom:10px;display:flex;align-items:center;gap:6px;}
.gw__right-score{text-align:center;}.gw__right-score-val{font-size:32px;font-weight:700;color:var(--color-text);display:block;}.gw__right-score-val small{font-size:18px;color:var(--color-text-tertiary);font-weight:500;}.gw__right-score-label{font-size:12px;color:var(--color-text-secondary);}

.gw__right-qlist{display:flex;flex-direction:column;gap:6px;}
.gw__right-qitem{display:flex;align-items:center;gap:10px;padding:8px 10px;border-radius:8px;cursor:pointer;transition:all 150ms ease;border:1px solid transparent;}.gw__right-qitem:hover{background:#fff;border-color:var(--color-border);}.gw__right-qitem--active{background:var(--color-primary-light);border-color:var(--color-primary);}
.gw__right-qnum{width:24px;height:24px;border-radius:6px;background:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;color:var(--color-text-secondary);flex-shrink:0;}
.gw__right-qbody{flex:1;min-width:0;}.gw__right-qtype{display:block;font-size:10px;color:var(--color-primary);font-weight:600;}.gw__right-qtext{display:block;font-size:11px;color:var(--color-text-secondary);overflow:hidden;text-overflow:ellipsis;white-space:nowrap;}
.gw__right-qscore{display:flex;align-items:center;gap:2px;font-size:12px;color:var(--color-text);flex-shrink:0;}.gw__right-qscore-inp{width:42px;padding:4px 6px;border-radius:6px;border:1px solid var(--color-border);font-size:12px;font-weight:600;text-align:center;outline:none;background:#fff;}.gw__right-qscore-inp:focus{border-color:var(--color-primary);}

.gw__right-ai-text{font-size:12px;color:var(--color-text-secondary);line-height:1.6;margin:0;}
</style>
