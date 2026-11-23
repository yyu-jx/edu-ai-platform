<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { get, post, del } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import {
  Bot, Download, Plus, Eye, X, Trash2, Sparkles, Info, Minus,
} from '@lucide/vue'

const authStore = useAuthStore()
const API_BASE = '/api'

const route = useRoute()
const router = useRouter()
const activeSubTab = ref('bank')

/* 题库管理 — GET /course/preparing/questions（真实数据） */
const courses = ref([])
const selectedCourseId = ref(null)
const questions = ref([])
const qLoading = ref(false)
const TYPE_TEXT = { choice: '选择题', fill: '填空题', subjective: '主观题', true_false: '判断题' }

/* AI 智能出题（POST /course/preparing/questions/ai-generate） */
const showAIQuestion = ref(false)
const aiGenerating = ref(false)
const aiGenerated = ref([])
const aiMsg = ref('')
const aiForm = ref({ topic: '', difficulty: '中等', count: 5, types: ['choice', 'fill'] })
const aiTopics = ref([])
const aiDifficulties = ['简单', '中等', '困难']
const aiTypeOptions = [
  { label: '选择题', value: 'choice' },
  { label: '填空题', value: 'fill' },
  { label: '判断题', value: 'true_false' },
  { label: '简答题', value: 'subjective' },
]

function toggleAIType(t) {
  const idx = aiForm.value.types.indexOf(t.value)
  if (idx >= 0) aiForm.value.types.splice(idx, 1)
  else aiForm.value.types.push(t.value)
}

async function loadCourses() {
  try {
    const list = await get('/course/list', { userId: authStore.userId ?? 1 })
    courses.value = Array.isArray(list) ? list : []
    if (courses.value.length) { selectedCourseId.value = courses.value[0].id; loadQuestions() }
  } catch (e) { console.error('[QuestionBank] 课程加载失败:', e) }
}

async function loadQuestions() {
  if (!selectedCourseId.value) return
  qLoading.value = true
  try {
    const list = await get('/course/preparing/questions', { userId: authStore.userId ?? 1, courseId: selectedCourseId.value })
    questions.value = Array.isArray(list) ? list : []
  } catch (e) { console.error('[QuestionBank] 题目加载失败:', e) }
  finally { qLoading.value = false }
  // 知识点随课程切换而变化
  loadCourseKnowledge()
}

/** 加载当前课程的知识点，供 AI 智能出题选择 — GET /course/{id}/knowledge */
async function loadCourseKnowledge() {
  if (!selectedCourseId.value) return
  try {
    const list = await get(`/course/${selectedCourseId.value}/knowledge`)
    const topics = Array.isArray(list) ? list : []
    aiTopics.value = topics
    // 重置默认知识点为当前课程的第一个（原选择不在新课程里则切换）
    if (topics.length && !topics.includes(aiForm.value.topic)) {
      aiForm.value.topic = topics[0]
    } else if (!topics.length) {
      aiForm.value.topic = ''
    }
  } catch (e) { console.error('[QuestionBank] 课程知识点加载失败:', e) }
}

async function startAIGenerate() {
  if (!selectedCourseId.value) { aiMsg.value = '请先选择课程'; return }
  if (!aiForm.value.types.length) { aiMsg.value = '请至少选择一种题型'; return }
  aiGenerating.value = true
  aiGenerated.value = []
  aiMsg.value = ''
  try {
    const list = await post('/course/preparing/questions/ai-generate', {
      courseId: selectedCourseId.value,
      teacherId: authStore.userId ?? 1,
      topic: aiForm.value.topic,
      difficulty: aiForm.value.difficulty,
      count: aiForm.value.count,
      types: aiForm.value.types,
    })
    aiGenerated.value = Array.isArray(list) ? list : []
    loadQuestions()
  } catch (e) {
    aiMsg.value = 'AI 出题失败：' + (e.message || '')
  } finally {
    aiGenerating.value = false
  }
}

async function removeQuestion(q) {
  if (!window.confirm('删除这道题？')) return
  try { await del('/course/preparing/questions', { id: q.id }); loadQuestions() }
  catch (e) { console.error('[QuestionBank] 删除失败:', e) }
}

onMounted(() => {
  loadCourses()
  loadCoursewareData()
  connectGenWs()
  if (route.query.tab === 'courseware') activeSubTab.value = 'courseware'
  if (route.query.tab === 'plan') activeSubTab.value = 'plan'
})

// ═══ 课件生成（/course/preparing/files·refs·record + /ai/coursepreparing/chat）═══
const cwRecordId = ref(1)
const cwFiles = ref([])
const cwRecord = ref(null)
const cwRefs = ref([])
const cwMessages = ref([])
const cwInput = ref('')
const cwSending = ref(false)
const cwMsg = ref('')
const cwStarted = ref(false)

// ═══ 生成进度 + 已生成课件（WebSocket /course/preparing/preview/{id}）═══
const genStatus = ref('idle') // idle | generating | success
const genPptHtml = ref('')
let cwWs = null

function connectGenWs() {
  try { if (cwWs) cwWs.close() } catch (e) { /* ignore */ }
  const proto = location.protocol === 'https:' ? 'wss' : 'ws'
  cwWs = new WebSocket(`${proto}://${location.host}/course/preparing/preview/${cwRecordId.value}`)
  cwWs.onmessage = (ev) => {
    try {
      const msg = JSON.parse(ev.data)
      if (msg && msg.status) {
        genStatus.value = msg.status
        if (msg.pptHtml) genPptHtml.value = msg.pptHtml
      }
    } catch (e) { /* 忽略心跳 pong 等非 JSON */ }
  }
  cwWs.onclose = () => { cwWs = null }
}

async function loadCoursewareData() {
  const uid = authStore.userId ?? 1
  try {
    const [files, record, refs] = await Promise.allSettled([
      get(`/course/preparing/files/${uid}`),
      get(`/course/preparing/record/${cwRecordId.value}`),
      get(`/course/preparing/refs/${cwRecordId.value}`),
    ])
    cwFiles.value = files.status === 'fulfilled' ? (Array.isArray(files.value) ? files.value : []) : []
    cwRecord.value = record.status === 'fulfilled' ? record.value : null
    cwRefs.value = refs.status === 'fulfilled' ? (Array.isArray(refs.value) ? refs.value : []) : []
    // 注意：不要因历史记录就进入"生成完成"态——否则备课面板一直显示"✅ 课件生成完成"并塞满旧课件预览，
    // 输入表单被挤出视野。genStatus 保持 idle，等待 WebSocket 推送真实生成状态。
  } catch (e) { console.error('[QuestionBank] 课件数据加载失败:', e) }
}

async function streamChatToMessage(resp) {
  if (!resp.body) { cwMessages.value.push({ role: 'ai', text: '(AI 无响应)' }); return }
  const aiMsg = reactive({ role: 'ai', text: '' })
  cwMessages.value.push(aiMsg)
  const reader = resp.body.getReader()
  const decoder = new TextDecoder()
  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    const chunk = decoder.decode(value, { stream: true })
    for (const line of chunk.split('\n')) {
      if (line.startsWith('data:')) {
        const d = line.slice(5).trim()
        if (d && !d.startsWith('[DONE')) aiMsg.text += d
      }
    }
  }
  if (!aiMsg.text) aiMsg.text = '(AI 暂无输出)'
}

// 发送需求 → 新建课件记录(新对话) → 丝滑过渡到 WPS 风格课件查看页（CoursewareViewer）
async function sendCwMsg() {
  const text = cwInput.value.trim()
  if (!text || cwSending.value) return
  cwInput.value = ''
  try {
    // 每次生成都新建一个课件记录，不再复用旧记录1，保证是"新对话"
    const uid = authStore.userId ?? 1
    const newRecId = await post('/course/preparing/record', { userId: uid })
    if (typeof newRecId === 'number' && newRecId > 0) cwRecordId.value = newRecId
  } catch (e) {
    console.warn('[QuestionBank] 新建课件记录失败，沿用当前记录:', e)
  }
  router.push({ path: `/teacher/courseware-viewer/${cwRecordId.value}`, query: { msg: text } })
}

async function exportCourseware() {
  cwMsg.value = ''
  try {
    const response = await fetch(`${API_BASE}/course/preparing/export`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId: authStore.userId ?? 1, coursewareRecordId: cwRecordId.value }),
    })
    if (!response.ok) {
      const errorText = await response.text()
      throw new Error(`下载失败 (${response.status}): ${errorText}`)
    }
    const blob = await response.blob()
    const contentDisposition = response.headers.get('content-disposition')
    let filename = 'export.pptx'
    if (contentDisposition) {
      const match = contentDisposition.match(/filename\*?=([^;]+)/)
      if (match) filename = decodeURIComponent(match[1].replace(/^UTF-8''/, ''))
    }
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = filename
    document.body.appendChild(a)
    a.click()
    setTimeout(() => { document.body.removeChild(a); window.URL.revokeObjectURL(url) }, 100)
    cwMsg.value = '导出成功'
  } catch (e) {
    cwMsg.value = '导出失败：' + (e.message || '')
  }
}

const subTabs = [
  { key:'bank', label:'题库管理' }, { key:'courseware', label:'课件生成' }, { key:'plan', label:'教案管理' },
]

function openFile(f) {
  const url = f.fileUrl || f.url
  if (url) window.open(url, '_blank')
}
function downloadFile(f) {
  const url = f.fileUrl || f.url
  if (!url) return
  const a = document.createElement('a')
  a.href = url
  a.download = f.fileName || f.originalName || 'file'
  a.click()
}
</script>

<template>
  <div class="qb">
    <!-- Sub Tabs -->
    <div class="qb__subtabs">
      <button v-for="t in subTabs" :key="t.key" class="qb__subtab" :class="{'qb__subtab--active':activeSubTab===t.key}" @click="activeSubTab=t.key">{{ t.label }}</button>
    </div>

    <!-- === TAB: 题库管理（GET /course/preparing/questions）=== -->
    <template v-if="activeSubTab==='bank'">
      <div class="qb__card">
        <div class="qb__card-hd">
          <h2>📋 题目列表</h2>
          <div class="qb__card-btns">
            <select v-model="selectedCourseId" @change="loadQuestions" class="qb__course-select">
              <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
            <button class="qb__primary-btn" @click="showAIQuestion = true"><Sparkles :size="14"/> AI 智能出题</button>
          </div>
        </div>
        <div v-if="qLoading" class="qb__empty">加载中…</div>
        <div v-else-if="!questions.length" class="qb__empty">该课程暂无题目，点击右上角「AI 智能出题」</div>
        <table v-else class="qb__table">
          <thead><tr><th>题型</th><th>题目内容</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="q in questions" :key="q.id">
              <td><span class="qb__type-tag">{{ TYPE_TEXT[q.type] || q.type }}</span></td>
              <td class="qb__content">{{ q.content }}</td>
              <td><button class="qb__icon-btn" style="color:#FF5C6C" @click="removeQuestion(q)"><Trash2 :size="13"/></button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>

    <!-- === TAB: 课件生成 === -->
    <template v-if="activeSubTab==='courseware'">
      <div class="cw">
        <!-- Left: 对话式生成 -->
        <div class="cw__left">
          <div class="cw__card">
            <div class="cw__card-hd"><span class="cw__card-hd-icon"><Bot :size="16" color="#6D5EF9"/></span><h2>AI 课件生成对话</h2><span class="cw__card-hd-tag">对话式</span></div>
            <!-- 生成进度 -->
            <div v-if="genStatus !== 'idle'" class="cw__gen-status" :class="'cw__gen-status--' + genStatus">
              <span v-if="genStatus === 'generating'" class="cw__gen-spinner"></span>
              {{ genStatus === 'generating' ? 'AI 正在生成课件…（PPT 与教案并行生成中，请稍候）' : '✅ 课件生成完成' }}
            </div>
            <div class="cw__chat-list">
              <div v-if="!cwMessages.length" class="cw__chat-empty">输入需求开始生成，例如：<br/>"请为《操作系统》第3章生成一份课件，包含概念讲解和例题。"</div>
              <div v-for="(m,i) in cwMessages" :key="i" class="cw__chat-msg" :class="m.role === 'user' ? 'cw__chat-msg--user' : 'cw__chat-msg--ai'">
                <div v-if="m.role === 'user'" class="cw__chat-bubble">{{ m.text }}</div>
                <div v-else class="cw__chat-bubble cw__chat-bubble--md"><MarkdownContent :content="m.text"/><AiGeneratedNotice v-if="m.text"/></div>
              </div>
            </div>
            <!-- 已生成课件预览 -->
            <div v-if="genPptHtml" class="cw__preview">
              <div class="cw__preview-hd">📊 已生成课件预览</div>
              <iframe :srcdoc="genPptHtml" class="cw__preview-frame" title="课件预览"/>
              <AiGeneratedNotice/>
            </div>
            <div class="cw__chat-input-row">
              <input v-model="cwInput" class="cw__chat-input" placeholder="输入课件需求或回答 AI 的问题…" @keyup.enter="sendCwMsg"/>
              <button class="cw__chat-send" @click="sendCwMsg" :disabled="cwSending || !cwInput.trim()">{{ cwSending ? '生成中…' : '发送' }}</button>
            </div>
            <p v-if="cwMsg" style="font-size:12px;color:#FF5C6C;margin:6px 0 0;">{{ cwMsg }}</p>
          </div>
        </div>
        <!-- Right -->
        <div class="cw__right">
          <div class="cw__card">
            <div class="cw__card-hd"><span class="cw__card-hd-icon"><Info :size="16" color="#4F7BFF"/></span><h2>课件记录 · 参考</h2></div>
            <div class="cw__notes">
              <p><strong>📄 课件记录</strong><span v-if="cwRecord"> 记录#{{ cwRecord.id }}（chat#{{ cwRecord.chatId }}）</span><span v-else> 无</span></p>
              <p><strong>📎 参考链接</strong></p>
              <div v-if="!cwRefs.length" class="cw__ref-empty">暂无参考链接</div>
              <div v-for="r in cwRefs" :key="r.id" class="cw__ref-item">{{ r.title || r.name || ('链接 #' + r.id) }}</div>
              <p><strong>🗂 我的文件</strong></p>
              <div v-if="!cwFiles.length" class="cw__ref-empty">暂无文件</div>
              <div v-for="f in cwFiles" :key="f.id" class="cw__ref-item">{{ f.fileName || f.originalName || ('文件 #' + f.id) }}</div>
              <button class="cw__export-btn" @click="exportCourseware">导出课件</button>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- === TAB: 教案管理 === -->
    <template v-if="activeSubTab==='plan'">
      <div class="qb__card">
        <div class="qb__card-hd"><h2>📚 教案列表</h2><div class="qb__card-btns"><button class="qb__primary-btn" @click="router.push('/teacher/courseware-preview/' + cwRecordId)"><Sparkles :size="14"/> AI 生成教案</button></div></div>
        <div v-if="!cwFiles.length" class="qb__empty">暂无教案/课件文件，先在「课件生成」里生成</div>
        <table v-else class="qb__table">
          <thead><tr><th>文件名称</th><th>格式</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="f in cwFiles" :key="f.id">
              <td class="qb__plan-name">{{ f.fileName || f.originalName || ('文件 #' + f.id) }}</td>
              <td><span class="qb__format pptx">{{ (f.fileName || f.originalName || '').split('.').pop().toUpperCase() || 'FILE' }}</span></td>
              <td><button class="qb__icon-btn" @click="openFile(f)"><Eye :size="13"/></button><button class="qb__icon-btn" @click="downloadFile(f)"><Download :size="13"/></button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>
  </div>

  <!-- AI出题 Modal -->
  <Teleport to="body">
    <Transition name="qb-modal">
      <div v-if="showAIQuestion" class="qb__overlay" @click.self="showAIQuestion = false">
        <div class="qb__aigen">
          <div class="qb__aigen-hd">
            <div>
              <h2><Sparkles :size="20" color="var(--color-primary)"/> AI 智能出题</h2>
              <p>设置参数，AI自动生成高质量题目</p>
            </div>
            <button @click="showAIQuestion = false"><X :size="20"/></button>
          </div>
          <div class="qb__aigen-body">
            <!-- Form -->
            <div class="qb__aigen-form">
              <div class="qb__aigen-field">
                <label>知识点</label>
                <select v-model="aiForm.topic" class="qb__aigen-select">
                  <option v-for="t in aiTopics" :key="t" :value="t">{{ t }}</option>
                </select>
              </div>
              <div class="qb__aigen-field">
                <label>难度</label>
                <div class="qb__aigen-chips">
                  <button v-for="d in aiDifficulties" :key="d" class="qb__aigen-chip" :class="{'qb__aigen-chip--active':aiForm.difficulty===d}" @click="aiForm.difficulty=d">{{ d }}</button>
                </div>
              </div>
              <div class="qb__aigen-field">
                <label>数量</label>
                <div class="qb__aigen-qty">
                  <button @click="aiForm.count>3&&aiForm.count--"><Minus :size="14"/></button>
                  <span>{{ aiForm.count }} 道</span>
                  <button @click="aiForm.count<10&&aiForm.count++"><Plus :size="14"/></button>
                </div>
              </div>
              <div class="qb__aigen-field">
                <label>题型</label>
                <div class="qb__aigen-chips">
                  <button v-for="t in aiTypeOptions" :key="t.value" class="qb__aigen-chip" :class="{'qb__aigen-chip--active':aiForm.types.includes(t.value)}" @click="toggleAIType(t)">{{ t.label }}</button>
                </div>
              </div>
              <button class="qb__aigen-submit" @click="startAIGenerate" :disabled="aiGenerating">
                <Sparkles :size="16"/> {{ aiGenerating?'AI正在生成题目...':'开始生成题目' }}
              </button>
            </div>

            <!-- Loading -->
            <div v-if="aiGenerating" class="qb__aigen-loading">
              <div class="qb__aigen-loading-dot"/>
              <span>AI正在分析知识点，生成高质量题目...</span>
            </div>

            <!-- Results -->
            <div v-if="aiGenerated.length" class="qb__aigen-results">
              <div class="qb__aigen-results-hd">
                <span>✅ 已生成 {{ aiGenerated.length }} 道题目并加入题库</span>
                <button class="qb__aigen-results-btn" @click="showAIQuestion=false">完成</button>
              </div>
              <div class="qb__aigen-list">
                <div v-for="q in aiGenerated" :key="q.id" class="qb__aigen-item">
                  <div class="qb__aigen-item-top">
                    <span class="qb__aigen-type">{{ TYPE_TEXT[q.type] || q.type }}</span>
                  </div>
                  <p class="qb__aigen-text">{{ q.content }}</p>
                </div>
              </div>
              <AiGeneratedNotice/>
            </div>
            <p v-if="aiMsg" style="font-size:12px;color:#FF5C6C;margin:0">{{ aiMsg }}</p>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>

</template>

<style scoped>
.qb{display:flex;flex-direction:column;gap:20px;max-width:1440px;margin:0 auto;width:100%;padding-bottom:60px;}

.qb__subtabs{display:flex;gap:4px;background:#F1F5F9;border-radius:14px;padding:4px;width:fit-content;}
.qb__subtab{padding:10px 22px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.qb__subtab--active{background:#4F7BFF;color:#FFFFFF;font-weight:600;}

.qb__empty{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:80px;color:#94A3B8;gap:12px;font-size:15px;}

/* Stats / Actions / Card — 题库管理共用 */
.qb__card{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;box-shadow:0 8px 30px rgba(15,23,42,.05);padding:24px;}
.qb__card-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:16px;}
.qb__card-hd h2{font-size:20px;font-weight:700;color:#1d2129;}
.qb__card-btns{display:flex;gap:8px;}
.qb__course-select{padding:8px 12px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;background:#fff;}
.qb__ghost-btn{display:inline-flex;align-items:center;gap:5px;padding:7px 14px;border-radius:10px;font-size:13px;color:#64748B;border:1px solid #EEF2F7;background:#FFFFFF;cursor:pointer;transition:all 200ms ease;}
.qb__ghost-btn:hover{background:#F8FAFC;color:#4F7BFF;}
.qb__primary-btn{display:inline-flex;align-items:center;gap:5px;padding:7px 16px;border-radius:10px;font-size:13px;font-weight:600;background:#4F7BFF;color:#fff;cursor:pointer;transition:all 200ms ease;}
.qb__primary-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}
.qb__filters{display:flex;align-items:center;gap:16px;margin-bottom:16px;flex-wrap:wrap;}
.qb__search{display:flex;align-items:center;gap:8px;padding:8px 14px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;width:280px;}
.qb__search-input{flex:1;border:none;background:none;font-size:13px;outline:none;}.qb__search-input::placeholder{color:#CBD5E1;}
.qb__filter-group{display:flex;align-items:center;gap:6px;}.qb__filter-label{font-size:12px;color:#94A3B8;}
.qb__chip{padding:6px 14px;border-radius:20px;font-size:12px;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.qb__chip:hover{background:#EEF2FF;color:#4F7BFF;}.qb__chip--active{background:#4F7BFF;color:#FFFFFF;border-color:#4F7BFF;}
.qb__table{width:100%;border-collapse:collapse;font-size:13px;}
.qb__table th{text-align:left;padding:10px 12px;font-size:12px;font-weight:600;color:#94A3B8;border-bottom:2px solid #EEF2F7;}
.qb__table td{padding:14px 12px;border-bottom:1px solid #F1F5F9;color:#475569;vertical-align:middle;}
.qb__table tbody tr:hover{background:#F8FAFC;}.qb__content{max-width:320px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;}
.qb__type-tag{font-size:11px;font-weight:600;padding:3px 8px;border-radius:6px;}
.qb__type--choice{background:#EEF2FF;color:#4F7BFF;}.qb__type--fill{background:#EAFBF1;color:#24C26A;}.qb__type--essay{background:#F0EEFF;color:#6D5EF9;}.qb__type--code{background:#FFF8ED;color:#F6A623;}
.qb__know-tag{font-size:11px;padding:3px 8px;border-radius:6px;background:#F1F5F9;color:#64748B;}
.qb__diff-tag{font-size:11px;font-weight:600;padding:3px 8px;border-radius:6px;}
.qb__diff--easy{background:#EAFBF1;color:#24C26A;}.qb__diff--medium{background:#FFF8ED;color:#F6A623;}.qb__diff--hard{background:#FFF0F2;color:#FF6B6B;}
.qb__usage{font-size:12px;color:#64748B;}.qb__ai-tag{display:inline-flex;align-items:center;gap:3px;color:#6D5EF9;font-weight:500;}
.qb__icon-btn{width:28px;height:28px;border-radius:6px;display:inline-flex;align-items:center;justify-content:center;color:#94A3B8;cursor:pointer;transition:all 150ms ease;margin-right:4px;}
.qb__icon-btn:hover{background:#EEF2F7;color:#4F7BFF;}
.qb__pager{display:flex;align-items:center;justify-content:space-between;margin-top:16px;padding-top:16px;border-top:1px solid #EEF2F7;}
.qb__pager-info{font-size:12px;color:#94A3B8;}.qb__pager-btns{display:flex;align-items:center;gap:4px;}
.qb__pager-btn{width:32px;height:32px;border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:13px;color:#64748B;cursor:pointer;}
.qb__pager-btn:hover{background:#EEF2F7;}.qb__pager-btn--active{background:#4F7BFF;color:#FFFFFF;}

/* === 课件生成 === */
.cw{display:flex;gap:20px;align-items:flex-start;}
.cw__left{width:55%;display:flex;flex-direction:column;gap:16px;}
.cw__right{width:45%;display:flex;flex-direction:column;gap:16px;}
.cw__card{background:#FFFFFF;border-radius:12px;border:1px solid #EEF2F7;padding:24px;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.cw__card-hd{display:flex;align-items:center;gap:10px;margin-bottom:20px;}
.cw__card-hd-icon{width:32px;height:32px;border-radius:8px;background:#F0EEFF;display:flex;align-items:center;justify-content:center;}
.cw__card-hd h2{font-size:18px;font-weight:700;color:#1d2129;flex:1;}
.cw__card-hd-tag{font-size:11px;font-weight:500;padding:4px 10px;border-radius:20px;background:#F0EEFF;color:#6D5EF9;}
.cw__card-link{font-size:13px;color:#4F7BFF;font-weight:500;text-decoration:none;}.cw__card-link:hover{text-decoration:underline;}
.cw__field{margin-bottom:16px;}
.cw__field label{display:flex;align-items:center;gap:6px;font-size:13px;font-weight:600;color:#1d2129;margin-bottom:6px;}
.cw__required{color:#FF6B6B;}
.cw__select{width:100%;padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;color:#1d2129;outline:none;background:#FFFFFF;cursor:pointer;}
.cw__select:focus{border-color:#4F7BFF;}
.cw__styles{display:grid;grid-template-columns:1fr 1fr;gap:8px;}
.cw__style{display:flex;flex-direction:column;align-items:center;gap:4px;padding:14px 10px;border-radius:8px;background:#F8FAFC;border:2px solid transparent;cursor:pointer;transition:all 200ms ease;text-align:center;}
.cw__style:hover{border-color:#DFE8FF;}
.cw__style--active{border-color:#4F7BFF;background:#EEF2FF;}
.cw__style-title{font-size:13px;font-weight:600;color:#1d2129;}.cw__style-sub{font-size:11px;color:#94A3B8;}
.cw__checks{display:flex;flex-wrap:wrap;gap:8px;}
.cw__check{display:flex;align-items:center;gap:4px;font-size:13px;color:#475569;cursor:pointer;}
.cw__check input[type=checkbox]{accent-color:#4F7BFF;}
.cw__textarea{width:100%;min-height:80px;padding:12px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;resize:vertical;}
.cw__textarea:focus{border-color:#4F7BFF;}
.cw__btn{display:flex;align-items:center;justify-content:center;gap:8px;width:100%;padding:14px;border-radius:12px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:15px;font-weight:600;cursor:pointer;transition:all 200ms ease;margin-top:8px;}
.cw__btn:hover{box-shadow:0 8px 24px rgba(79,123,255,.3);transform:scale(1.01);}
.cw__tpl-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;}
.cw__tpl{display:flex;flex-direction:column;align-items:center;gap:8px;padding:18px 10px;border-radius:8px;cursor:pointer;transition:all 200ms ease;}
.cw__tpl:hover{transform:translateY(-2px);box-shadow:0 4px 12px rgba(0,0,0,.06);}
.cw__tpl-name{font-size:12px;font-weight:600;color:#475569;text-align:center;}
.cw__notes p{font-size:13px;color:#475569;line-height:1.6;margin-bottom:8px;}
.cw__output{margin-top:12px;padding:12px 14px;background:#F8FAFC;border:1px solid #EEF2F7;border-radius:10px;font-size:12px;color:#475569;line-height:1.7;white-space:pre-wrap;max-height:220px;overflow-y:auto;}
.cw__chat-list{display:flex;flex-direction:column;gap:8px;height:340px;overflow-y:auto;padding:4px;margin-bottom:10px;}
.cw__chat-empty{font-size:12px;color:#94A3B8;text-align:center;padding:60px 10px;line-height:1.8;}
.cw__chat-msg{display:flex;}
.cw__chat-msg--user{justify-content:flex-end;}
.cw__chat-bubble{max-width:85%;padding:9px 13px;border-radius:12px;font-size:13px;line-height:1.6;white-space:pre-wrap;word-break:break-word;}
.cw__chat-msg--ai .cw__chat-bubble{background:#F5F8FF;border:1px solid #DFE8FF;color:#475569;}
.cw__chat-msg--user .cw__chat-bubble{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;}
.cw__chat-input-row{display:flex;gap:8px;}
.cw__chat-input{flex:1;padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;}
.cw__chat-input:focus{border-color:#4F7BFF;}
.cw__chat-send{padding:10px 18px;border-radius:10px;font-size:13px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;cursor:pointer;white-space:nowrap;}
.cw__chat-send:disabled{opacity:.5;cursor:not-allowed;}
.cw__export-btn{margin-top:12px;width:100%;padding:9px;border-radius:9px;font-size:13px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;cursor:pointer;}
/* 生成进度 + 已生成课件预览 */
.cw__gen-status{display:flex;align-items:center;gap:8px;padding:10px 14px;border-radius:10px;font-size:13px;font-weight:600;margin-bottom:10px;}
.cw__gen-status--generating{background:#EEF2FF;color:#4F7BFF;}
.cw__gen-status--success{background:#EAFBF1;color:#16A34A;}
.cw__gen-spinner{width:16px;height:16px;border:2px solid #4F7BFF;border-top-color:transparent;border-radius:50%;animation:cw-spin .8s linear infinite;flex-shrink:0;}
@keyframes cw-spin{to{transform:rotate(360deg)}}
.cw__preview{margin-top:10px;border:1px solid #DFE8FF;border-radius:10px;overflow:hidden;background:#fff;}
.cw__preview-hd{font-size:13px;font-weight:700;color:#4F7BFF;padding:8px 14px;background:#F5F8FF;border-bottom:1px solid #DFE8FF;}
.cw__preview-frame{width:100%;height:360px;border:none;background:#fff;}
.cw__ref-empty{font-size:12px;color:#94A3B8;padding:6px 0;}
.cw__ref-item{font-size:12px;color:#4F7BFF;padding:5px 0;border-bottom:1px dashed #EEF2F7;}
.qb__plan-name{font-weight:600;color:#1d2129;}
.qb__format{font-size:10px;font-weight:700;padding:2px 6px;border-radius:4px;}
.qb__format.pptx{background:#FFF0F2;color:#FF6B6B;}
.qb__format.pdf{background:#FFF0F2;color:#FF5C6C;}
.qb__source-up{font-size:12px;color:#64748B;}
/* AI出题 Modal */
.qb__overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(8px);z-index:600;display:flex;align-items:center;justify-content:center;}
.qb__aigen{width:560px;max-height:85vh;background:#FFFFFF;border-radius:24px;display:flex;flex-direction:column;box-shadow:0 24px 64px rgba(15,23,42,.12);overflow:hidden;}
.qb__aigen-hd{display:flex;align-items:flex-start;justify-content:space-between;padding:24px 28px 20px;border-bottom:1px solid #EDF2F7;flex-shrink:0;}
.qb__aigen-hd h2{font-size:18px;font-weight:600;color:var(--color-text);display:flex;align-items:center;gap:8px;}
.qb__aigen-hd p{font-size:13px;color:var(--color-text-secondary);margin-top:4px;}
.qb__aigen-hd button{color:var(--color-text-secondary);cursor:pointer;padding:4px;border-radius:8px;}.qb__aigen-hd button:hover{background:#F1F5F9;}
.qb__aigen-body{flex:1;overflow-y:auto;padding:20px 28px 28px;display:flex;flex-direction:column;gap:16px;}

.qb__aigen-form{display:flex;flex-direction:column;gap:14px;}
.qb__aigen-field{display:flex;flex-direction:column;gap:6px;}
.qb__aigen-field label{font-size:13px;font-weight:600;color:var(--color-text);}
.qb__aigen-select{width:100%;padding:10px 12px;border-radius:12px;border:1px solid #EDF2F7;font-size:14px;color:var(--color-text);outline:none;background:#F8FAFC;}.qb__aigen-select:focus{border-color:var(--color-primary);}
.qb__aigen-chips{display:flex;gap:8px;flex-wrap:wrap;}
.qb__aigen-chip{padding:7px 16px;border-radius:20px;font-size:13px;font-weight:500;color:var(--color-text-secondary);background:#F1F5F9;border:none;cursor:pointer;transition:all 180ms ease;}
.qb__aigen-chip:hover{background:#EEF2FF;color:var(--color-primary);}
.qb__aigen-chip--active{background:var(--color-primary);color:#fff;}
.qb__aigen-qty{display:flex;align-items:center;gap:16px;}
.qb__aigen-qty button{width:32px;height:32px;border-radius:8px;border:1px solid #EDF2F7;background:#fff;color:var(--color-text-secondary);display:flex;align-items:center;justify-content:center;cursor:pointer;}.qb__aigen-qty button:hover{background:#EEF2FF;border-color:var(--color-primary);color:var(--color-primary);}
.qb__aigen-qty span{font-size:16px;font-weight:600;color:var(--color-text);min-width:48px;text-align:center;}
.qb__aigen-submit{display:inline-flex;align-items:center;justify-content:center;gap:8px;padding:12px 24px;border-radius:14px;font-size:15px;font-weight:600;background:linear-gradient(135deg,var(--color-primary),var(--color-secondary));color:#fff;border:none;cursor:pointer;transition:all 200ms ease;}
.qb__aigen-submit:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);transform:translateY(-1px);}
.qb__aigen-submit:disabled{opacity:.5;cursor:not-allowed;transform:none;}

.qb__aigen-loading{display:flex;align-items:center;gap:12px;padding:20px;border-radius:16px;background:linear-gradient(135deg,#EEF2FF,#F5F3FF);}
.qb__aigen-loading-dot{width:8px;height:8px;border-radius:50%;background:var(--color-primary);animation:qb-pulse 1.4s ease-in-out infinite;}
@keyframes qb-pulse{0%,100%{opacity:1}50%{opacity:.2}}
.qb__aigen-loading span{font-size:13px;color:var(--color-text-secondary);}

.qb__aigen-results{display:flex;flex-direction:column;gap:10px;}
.qb__aigen-results-hd{display:flex;align-items:center;justify-content:space-between;}
.qb__aigen-results-hd span{font-size:15px;font-weight:600;color:var(--color-text);}
.qb__aigen-results-btn{padding:8px 16px;border-radius:10px;font-size:13px;font-weight:600;background:var(--color-primary);color:#fff;border:none;cursor:pointer;}.qb__aigen-results-btn:hover{box-shadow:0 4px 12px rgba(79,123,255,.3);}
.qb__aigen-list{display:flex;flex-direction:column;gap:8px;}
.qb__aigen-item{padding:14px 16px;border-radius:14px;background:#F8FAFC;border:1px solid #EDF2F7;}
.qb__aigen-item-top{display:flex;align-items:center;justify-content:space-between;margin-bottom:6px;}
.qb__aigen-type{font-size:10px;font-weight:600;padding:3px 8px;border-radius:6px;background:#EEF2FF;color:var(--color-primary);}
.qb__aigen-type--code{background:#FFF3E0;color:var(--color-warning);}
.qb__aigen-diff{font-size:11px;font-weight:500;}
.qb__aigen-text{font-size:13px;color:var(--color-text-secondary);line-height:1.6;margin-bottom:6px;}
.qb__aigen-points{font-size:11px;color:var(--color-text-secondary);display:flex;align-items:center;gap:4px;}

.qb-modal-enter-active{transition:all .25s cubic-bezier(.23,1,.32,1);}
.qb-modal-leave-active{transition:all .2s ease-in;}
.qb-modal-enter-from,.qb-modal-leave-to{opacity:0;}
.qb-modal-enter-from .qb__aigen,.qb-modal-leave-to .qb__aigen{transform:scale(.95);}

@media(max-width:1000px){.cw{flex-direction:column}.cw__left,.cw__right{width:100%}}
</style>
