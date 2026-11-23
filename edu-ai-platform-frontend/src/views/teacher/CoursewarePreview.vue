<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { get } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { ArrowLeft, Bot, Send, Sparkles, Download } from '@lucide/vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const API_BASE = '/api'

const recordId = Number(route.params.id) || 1
const record = ref(null)
const wordHtml = ref('')
const loading = ref(true)
const genStatus = ref('idle') // idle | generating | success
let cwWs = null

async function loadRecord() {
  try {
    const data = await get(`/course/preparing/record/${recordId}`)
    record.value = data || null
    if (record.value?.wordHtml) {
      wordHtml.value = record.value.wordHtml
      // 有教案内容即标记已生成（不依赖 WebSocket 推送 success）
      genStatus.value = 'success'
    }
  } catch (e) {
    console.error('[CoursewarePreview] 教案加载失败:', e)
  } finally {
    loading.value = false
  }
}

// ═══ 生成进度 WebSocket ═══
function connectGenWs() {
  try { if (cwWs) cwWs.close() } catch (e) { /* ignore */ }
  const proto = location.protocol === 'https:' ? 'wss' : 'ws'
  cwWs = new WebSocket(`${proto}://${location.host}/course/preparing/preview/${recordId}`)
  cwWs.onmessage = (ev) => {
    try {
      const msg = JSON.parse(ev.data)
      if (msg && msg.status) {
        genStatus.value = msg.status
        if (msg.wordHtml) {
          wordHtml.value = msg.wordHtml
          genStatus.value = 'success'
        }
        // 生成完成时重置发送状态：即使 SSE 流未正常关闭，也允许继续发消息（否则按钮永久禁用，只能发一次）
        if (msg.status === 'success') chatSending.value = false
      }
    } catch (e) { /* 忽略心跳 */ }
  }
  cwWs.onclose = () => { cwWs = null }
}

// ═══ AI 对话（右侧）═══
const chatMessages = ref([])
const chatInput = ref('')
const chatSending = ref(false)
let chatStarted = false

async function streamChatToMessage(resp) {
  if (!resp.body) { chatMessages.value.push({ role: 'ai', text: '(AI 无响应)' }); return }
  const aiMsg = reactive({ role: 'ai', text: '' })
  chatMessages.value.push(aiMsg)
  const reader = resp.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''
  let lastData = Date.now()
  while (true) {
    // 空闲超时：90s 无数据视为流结束，避免 SSE 未正常关闭导致永久阻塞（按钮禁用、无法再发消息）
    if (Date.now() - lastData > 90000) break
    const timeout = setTimeout(() => reader.cancel('idle-timeout'), 90000)
    let done = false
    let value
    try {
      const r = await reader.read()
      done = r.done
      value = r.value
    } finally { clearTimeout(timeout) }
    if (done) break
    lastData = Date.now()
    buffer += decoder.decode(value, { stream: true })
    // 保留末尾未完成的行（可能被 chunk 边界切断的 data: 行）到下一块补齐，避免回复残缺
    const lines = buffer.split('\n')
    buffer = lines.pop() || ''
    for (const line of lines) {
      if (line.startsWith('data:')) {
        const d = line.slice(5).trim()
        if (d && !d.startsWith('[DONE')) aiMsg.text += d
      }
    }
  }
  if (buffer.trim()) {
    const line = buffer.trim()
    if (line.startsWith('data:')) {
      const d = line.slice(5).trim()
      if (d && !d.startsWith('[DONE')) aiMsg.text += d
    }
  }
  if (!aiMsg.text) aiMsg.text = '(AI 暂无输出)'
}

async function sendChat() {
  const text = chatInput.value.trim()
  if (!text || chatSending.value) return
  chatMessages.value.push({ role: 'user', text })
  chatInput.value = ''
  chatSending.value = true
  genStatus.value = 'generating'
  try {
    const token = localStorage.getItem('edutwin_token') || ''
    const body = JSON.stringify({ userId: authStore.userId ?? 1, message: text, additionalData: recordId })
    const resp = await fetch(`${API_BASE}/ai/coursepreparing/${chatStarted ? 'chat/resume' : 'chat'}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: `Bearer ${token}` } : {}) },
      body,
    })
    chatStarted = true
    // SSE 流若未正常关闭（生成轮偶发），用 100s 超时兜底，确保 chatSending 能复位、按钮可继续发消息
    await Promise.race([
      streamChatToMessage(resp),
      new Promise(resolve => setTimeout(resolve, 100000)),
    ])
    await loadRecord()
  } catch (e) {
    chatMessages.value.push({ role: 'ai', text: '生成失败：' + (e.message || '') })
  } finally {
    chatSending.value = false
  }
}

// ═══ 导出教案 ═══
const exporting = ref(false)
const exportMsg = ref('')
async function exportPlan() {
  if (!record.value?.wordHtml) { exportMsg.value = '暂无已生成的教案可导出'; return }
  exporting.value = true
  exportMsg.value = ''
  try {
    const response = await fetch(`${API_BASE}/course/preparing/export/word`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId: authStore.userId ?? 1, coursewareRecordId: recordId }),
    })
    if (!response.ok) {
      const errorText = await response.text()
      throw new Error(`下载失败 (${response.status}): ${errorText}`)
    }
    const blob = await response.blob()
    const contentDisposition = response.headers.get('content-disposition')
    let filename = `教案_${recordId}.docx`
    if (contentDisposition) {
      const match = contentDisposition.match(/filename\*?=([^;]+)/)
      if (match) filename = decodeURIComponent(match[1].replace(/^UTF-8''/, ''))
    }
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = filename
    document.body.appendChild(a)
    a.click()
    setTimeout(() => { document.body.removeChild(a); URL.revokeObjectURL(url) }, 100)
    exportMsg.value = `✅ 已导出 ${filename}`
  } catch (e) {
    exportMsg.value = '导出失败：' + (e.message || '')
  } finally {
    exporting.value = false
  }
}

onMounted(() => { loadRecord(); connectGenWs() })
onUnmounted(() => { if (cwWs) cwWs.close() })
</script>

<template>
  <div class="cp">
    <!-- Header -->
    <header class="cp__hd">
      <button class="cp__back" @click="router.back()"><ArrowLeft :size="16"/> 返回备课</button>
      <div class="cp__title">
        <h1><Sparkles :size="16" color="#6D5EF9"/> AI 教案生成</h1>
        <span>记录 #{{ recordId }}</span>
      </div>
      <div class="cp__hd-right">
        <span v-if="genStatus === 'generating'" class="cp__gen"><span class="cp__gen-spinner"/>AI 正在生成教案…</span>
        <span v-else-if="genStatus === 'success'" class="cp__gen cp__gen--ok">✅ 已生成</span>
        <button class="cp__export" @click="exportPlan" :disabled="!record?.wordHtml || exporting">{{ exporting ? '导出中…' : '导出教案' }}</button>
        <span v-if="exportMsg" class="cp__export-msg">{{ exportMsg }}</span>
      </div>
    </header>

    <!-- Body -->
    <div class="cp__body">
      <!-- 左：教案文档 -->
      <main class="cp__main">
        <div v-if="wordHtml" class="cp__doc">
          <iframe :srcdoc="wordHtml" class="cp__doc-frame" title="教案"/>
          <AiGeneratedNotice/>
        </div>
        <div v-else class="cp__empty">
          <div class="cp__empty-icon"><Bot :size="40"/></div>
          <p>{{ loading ? '加载中…' : '教案尚未生成，请在右侧对话框发送需求' }}</p>
        </div>
      </main>

      <!-- 右：AI 对话 -->
      <aside class="cp__right">
        <div class="cp__right-hd"><Bot :size="14" color="#6D5EF9"/> AI 教案助手</div>
        <div class="cp__chat">
          <div v-if="!chatMessages.length" class="cp__chat-empty">发送需求开始生成教案，例如：<br/>"为《高等数学》定积分章节生成一份教案"</div>
          <div v-for="(m, i) in chatMessages" :key="i" class="cp__msg" :class="'cp__msg--' + m.role">
            <span v-if="m.role === 'ai'" class="cp__msg-avatar"><Bot :size="12"/></span>
            <div v-if="m.role === 'ai'" class="cp__msg-text"><MarkdownContent :content="m.text" :streaming="chatSending && i === chatMessages.length - 1"/>
              <AiGeneratedNotice v-if="m.text"/>
            </div>
            <div v-else class="cp__msg-text">{{ m.text }}</div>
          </div>
        </div>
        <div class="cp__input">
          <div class="cp__input-row">
            <input v-model="chatInput" class="cp__input-field" placeholder="输入需求或修改意见…" @keyup.enter="sendChat"/>
            <button class="cp__send" @click="sendChat" :disabled="chatSending || !chatInput.trim()"><Send :size="15"/></button>
          </div>
          <div class="cp__shortcuts">
            <button @click="chatInput='增加教学过程细节';sendChat()">增加教学过程</button>
            <button @click="chatInput='补充课后作业与拓展';sendChat()">补充课后作业</button>
            <button @click="chatInput='调整教学重难点';sendChat()">调整重难点</button>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.cp{display:flex;flex-direction:column;height:100%;overflow:hidden;background:#EDF1F7;}
.cp__hd{display:flex;align-items:center;gap:16px;height:56px;padding:0 20px;background:#fff;border-bottom:1px solid #E2E8F0;flex-shrink:0;}
.cp__back{display:inline-flex;align-items:center;gap:4px;font-size:13px;color:#64748B;cursor:pointer;border:none;background:none;}.cp__back:hover{color:#6D5EF9;}
.cp__title{flex:1;display:flex;align-items:baseline;gap:10px;}
.cp__title h1{font-size:16px;font-weight:700;color:#1d2129;display:flex;align-items:center;gap:6px;}
.cp__title span{font-size:12px;color:#94A3B8;}
.cp__hd-right{display:flex;align-items:center;gap:10px;}
.cp__gen{display:inline-flex;align-items:center;gap:6px;font-size:12px;font-weight:600;color:#6D5EF9;padding:5px 12px;border-radius:8px;background:#F5F3FF;}
.cp__gen--ok{color:#16A34A;background:#EAFBF1;}
.cp__gen-spinner{width:14px;height:14px;border:2px solid #6D5EF9;border-top-color:transparent;border-radius:50%;animation:cp-spin .8s linear infinite;flex-shrink:0;}
@keyframes cp-spin{to{transform:rotate(360deg)}}
.cp__export{padding:6px 14px;border-radius:8px;font-size:12px;font-weight:600;background:#6D5EF9;color:#fff;border:none;cursor:pointer;white-space:nowrap;}
.cp__export:hover{background:#5748d9;}
.cp__export:disabled{opacity:.45;cursor:not-allowed;}
.cp__export-msg{font-size:11px;color:#16A34A;}

.cp__body{flex:1;display:flex;overflow:hidden;min-height:0;}
.cp__main{flex:1;display:flex;align-items:stretch;justify-content:center;padding:20px;min-width:0;overflow:auto;}
.cp__doc{width:100%;max-width:1000px;background:#fff;border-radius:12px;box-shadow:0 12px 40px rgba(15,23,42,.12);overflow:hidden;}
.cp__doc-frame{width:100%;height:100%;min-height:600px;border:none;}
.cp__empty{flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;color:#94A3B8;gap:12px;}
.cp__empty-icon{color:#CBD5E1;}
.cp__empty p{font-size:14px;}

.cp__right{width:360px;background:#fff;border-left:1px solid #E2E8F0;display:flex;flex-direction:column;flex-shrink:0;}
.cp__right-hd{font-size:13px;font-weight:700;color:#1d2129;padding:12px 14px;border-bottom:1px solid #F1F5F9;display:flex;align-items:center;gap:6px;}
.cp__chat{flex:1;overflow-y:auto;padding:14px;display:flex;flex-direction:column;gap:10px;}
.cp__chat-empty{font-size:12px;color:#94A3B8;text-align:center;padding:40px 10px;line-height:1.7;}
.cp__msg{display:flex;gap:8px;max-width:90%;}
.cp__msg--user{align-self:flex-end;flex-direction:row-reverse;}
.cp__msg--user .cp__msg-text{background:linear-gradient(135deg,#6D5EF9,#9A7BFF);color:#fff;border-radius:14px 14px 4px 14px;}
.cp__msg--ai{align-self:flex-start;}
.cp__msg--ai .cp__msg-text{background:#F1F5F9;border-radius:4px 14px 14px 14px;}
.cp__msg-avatar{width:24px;height:24px;border-radius:50%;background:linear-gradient(135deg,#6D5EF9,#A78BFA);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cp__msg-text{padding:9px 13px;font-size:13px;color:#1d2129;line-height:1.55;white-space:pre-wrap;word-break:break-word;}
.cp__input{padding:12px;border-top:1px solid #F1F5F9;}
.cp__input-row{display:flex;gap:8px;}
.cp__input-field{flex:1;padding:9px 12px;border-radius:10px;border:1px solid #E2E8F0;font-size:13px;outline:none;}
.cp__input-field:focus{border-color:#6D5EF9;}
.cp__send{width:36px;height:36px;border-radius:10px;background:linear-gradient(135deg,#6D5EF9,#9A7BFF);color:#fff;display:flex;align-items:center;justify-content:center;cursor:pointer;border:none;flex-shrink:0;}
.cp__send:disabled{opacity:.4;}
.cp__shortcuts{display:flex;flex-wrap:wrap;gap:6px;margin-top:8px;}
.cp__shortcuts button{padding:5px 10px;border-radius:8px;font-size:11px;color:#6D5EF9;background:#F5F3FF;cursor:pointer;border:none;}
.cp__shortcuts button:hover{background:#6D5EF9;color:#fff;}
</style>
