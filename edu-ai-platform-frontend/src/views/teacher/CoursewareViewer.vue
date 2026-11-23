<script setup>
import {ref, reactive, computed, onMounted, onUnmounted} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {get, post} from '@/api/request'
import {useAuthStore} from '@/stores/auth'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import {ArrowLeft, Bot, Send, Sparkles, ChevronLeft, ChevronRight, Plus, Minus} from '@lucide/vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const API_BASE = '/api'

const recordId = Number(route.params.id)
const record = ref(null)
const slides = ref([])
const currentSlide = ref(0)
const loading = ref(true)
const genStatus = ref('idle') // idle | generating | success
let cwWs = null

// ═══ 幻灯片拆分：按 slide-container 顶层块切分 ═══
function splitSlides(html) {
    if (!html) return []
    const starts = []
    const re = /<div\s+class="slide-container"/g
    let m
    while ((m = re.exec(html)) !== null) starts.push(m.index)
    if (!starts.length) return html.trim() ? [html] : []
    const list = []
    for (let i = 0; i < starts.length; i++) {
        const end = i + 1 < starts.length ? starts[i + 1] : html.length
        list.push(html.slice(starts[i], end))
    }
    return list
}

/** 判断某页幻灯片是否为空内容（AI 偶发只生成空 slide-container） */
function isBlankSlide(html) {
    if (!html) return true
    const stripped = html.replace(/<[^>]+>/g, '').replace(/data-slide-note="[^"]*"/g, '').trim()
    const hasMedia = /<(img|table|svg|canvas|pre|ul|ol)[\s>]/i.test(html)
    return !stripped && !hasMedia
}

async function loadRecord() {
    try {
        const data = await get(`/course/preparing/record/${recordId}`)
        record.value = data || null
        // 只有用户已发起生成(chatStarted)后才回填历史 pptHtml 作为 WebSocket 未推送时的兜底；
        // 首次打开不展示 record 残留的旧课件（如"第1页 定积分定义、第2页 牛顿-莱布尼茨公式"），
        // 发消息前保持空白，等待 WebSocket 推送真实生成内容
        if (chatStarted && record.value?.pptHtml) {
            slides.value = splitSlides(record.value.pptHtml)
            genStatus.value = 'success'
        }
    } catch (e) {
        console.error('[CoursewareViewer] 课件加载失败:', e)
    } finally {
        loading.value = false
    }
}

/* ═══ 导出课件 ═══ */
const exporting = ref(false)
const exportMsg = ref('')

async function exportPpt() {
    try {
        const response = await fetch('/api/course/preparing/export', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ userId: authStore.userId ?? 1, coursewareRecordId: recordId }),
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(`下载失败 (${response.status}): ${errorText}`);
        }

        const blob = await response.blob();

        const contentDisposition = response.headers.get('content-disposition');
        let filename = 'export.pptx'; // 默认名称
        if (contentDisposition) {
            const match = contentDisposition.match(/filename\*?=([^;]+)/);
            if (match) {
                filename = decodeURIComponent(match[1].replace(/^UTF-8''/, ''));
            }
        }

        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = filename;
        document.body.appendChild(link);
        link.click();

        setTimeout(() => {
            document.body.removeChild(link);
            window.URL.revokeObjectURL(url);
        }, 100);
    } catch (error) {
        console.error('下载出错:', error);
        alert('下载失败，请重试');
    }
}

// ═══ 生成进度 WebSocket ═══
function connectGenWs() {
    try {
        if (cwWs) cwWs.close()
    } catch (e) { /* ignore */
    }
    const proto = location.protocol === 'https:' ? 'wss' : 'ws'
    cwWs = new WebSocket(`${proto}://${location.host}/course/preparing/preview/${recordId}`)
    cwWs.onmessage = (ev) => {
        try {
            const msg = JSON.parse(ev.data)
            if (msg && msg.status) {
                genStatus.value = msg.status
                if (msg.pptHtml) {
                    slides.value = splitSlides(msg.pptHtml)
                    if (!slides.value.length) slides.value = [msg.pptHtml]
                    currentSlide.value = 0
                }
                // 生成完成时重置发送状态：即使 SSE 流未正常关闭，也允许继续发消息
                if (msg.status === 'success') chatSending.value = false
            }
        } catch (e) { /* 忽略心跳 */
        }
    }
    cwWs.onclose = () => {
        cwWs = null
    }
}

// ═══ AI 对话（右侧）═══
const chatMessages = ref([])
const chatInput = ref('')
const chatSending = ref(false)
let chatStarted = false

async function streamChatToMessage(resp) {
    if (!resp.body) {
        chatMessages.value.push({role: 'ai', text: '(AI 无响应)'});
        return
    }
    const aiMsg = reactive({role: 'ai', text: ''})
    chatMessages.value.push(aiMsg)
    const reader = resp.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let lastData = Date.now()
    while (true) {
        // 空闲超时：180s 无数据视为流结束（AI 调工具/长生成时可能暂停较久，避免误判结束）
        if (Date.now() - lastData > 180000) break
        const timeout = setTimeout(() => reader.cancel('idle-timeout'), 180000)
        let done = false
        let value
        try {
            const r = await reader.read()
            done = r.done
            value = r.value
        } finally {
            clearTimeout(timeout)
        }
        if (done) break
        lastData = Date.now()
        buffer += decoder.decode(value, {stream: true})
        // 按行处理，末尾未完成的行（可能被 chunk 边界切断的 data: 行）留到下一块补齐，
        // 否则跨块断开的行会因为缺 data: 前缀而被丢弃，导致回复残缺
        const lines = buffer.split('\n')
        buffer = lines.pop() || ''
        for (const line of lines) {
            if (line.startsWith('data:')) {
                const d = line.slice(5).trim()
                if (d && !d.startsWith('[DONE')) aiMsg.text += d
            }
        }
    }
    // 处理流结束残留的 buffer
    if (buffer.trim()) {
        const line = buffer.trim()
        if (line.startsWith('data:')) {
            const d = line.slice(5).trim()
            if (d && !d.startsWith('[DONE')) aiMsg.text += d
        }
    }
    if (!aiMsg.text) aiMsg.text = '> AI 生成暂无输出（智能模型服务不可用或欠费），请稍后重试'
}

async function sendChat() {
    const text = chatInput.value.trim()
    if (!text || chatSending.value) return
    chatMessages.value.push({role: 'user', text})
    chatInput.value = ''
    chatSending.value = true
    genStatus.value = 'generating'
    try {
        const token = localStorage.getItem('edutwin_token') || ''
        const body = JSON.stringify({userId: authStore.userId ?? 1, message: text, additionalData: recordId})
        // 所有消息统一走 /chat（后端会基于该记录已保存的会话历史维持上下文）；
        // 不再用已废弃的 /chat/resume（无 checkpoint 必然 500，导致第二轮 AI 不回复）
        const resp = await fetch(`${API_BASE}/ai/coursepreparing/chat`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json', ...(token ? {Authorization: `Bearer ${token}`} : {})},
            body,
        })
        chatStarted = true
        if (!resp.ok) {
            // 非 2xx：读错误并给明确提示（避免显示误导性的"AI 暂无输出"）
            let errMsg = `生成失败（HTTP ${resp.status}）`
            try {
                const e = await resp.json()
                if (e && e.message) errMsg = '生成失败：' + e.message
            } catch { /* 忽略非 JSON 错误体 */
            }
            chatMessages.value.push({role: 'ai', text: errMsg})
        } else {
            // SSE 流若未正常关闭（生成轮偶发），用 300s 超时兜底，确保 chatSending 能复位、按钮可继续发消息
            // （AI 调用工具/长课件生成可能耗时较长，不能过早截断）
            await Promise.race([
                streamChatToMessage(resp),
                new Promise(resolve => setTimeout(resolve, 300000)),
            ])
        }
        await loadRecord()
    } catch (e) {
        chatMessages.value.push({role: 'ai', text: '生成失败：' + (e.message || '')})
    } finally {
        chatSending.value = false
    }
}

// ═══ 新建课件（新对话）：每个新主题应开新会话，避免混入旧历史导致 AI 串主题 ═══
async function startNew() {
    try {
        const uid = authStore.userId ?? 1
        const newRecId = await post('/course/preparing/record', {userId: uid})
        if (typeof newRecId === 'number' && newRecId > 0) {
            chatMessages.value = []
            slides.value = []
            currentSlide.value = 0
            genStatus.value = 'idle'
            chatInput.value = ''
            chatStarted = false
            router.replace(`/teacher/courseware-viewer/${newRecId}`)
        }
    } catch (e) {
        console.warn('[CoursewareViewer] 新建课件记录失败:', e)
    }
}

// ═══ 大屏缩放（粗略自适应）═══
const centerScale = ref(0.55)

function updateCenterScale() {
    const avail = Math.max(420, window.innerWidth - 250 - 360 - 40)
    centerScale.value = Math.min(1, avail / 1280)
}

const thumbW = 190 // 缩略图宽度
const thumbScale = thumbW / 1280
const thumbH = computed(() => Math.round(720 * thumbScale))

onMounted(() => {
    loadRecord()
    connectGenWs()
    updateCenterScale()
    window.addEventListener('resize', updateCenterScale)
    // 从课件生成页带过来的首条需求，自动发送给 AI
    const initialMsg = route.query.msg
    if (initialMsg && typeof initialMsg === 'string' && initialMsg.trim()) {
        router.replace({query: {}})
        chatInput.value = initialMsg
        sendChat()
    }
})
onUnmounted(() => {
    window.removeEventListener('resize', updateCenterScale);
    if (cwWs) cwWs.close()
})
</script>

<template>
    <div class="vw">
        <!-- Header -->
        <header class="vw__hd">
            <button class="vw__back" @click="router.back()">
                <ArrowLeft :size="16"/>
                返回
            </button>
            <div class="vw__title">
                <h1>
                    <Sparkles :size="16" color="#4F7BFF"/>
                    课件预览
                </h1>
                <span>记录 #{{ recordId }} · 共 {{ slides.length }} 页</span>
            </div>
            <div class="vw__hd-right">
                <button class="vw__new" @click="startNew">
                    <Plus :size="15"/>
                    新课件
                </button>
                <span v-if="genStatus === 'generating'" class="vw__gen"><span
                        class="vw__gen-spinner"/>{{ slides.length ? '更新中…' : 'AI 正在生成课件…' }}</span>
                <span v-else-if="genStatus === 'success'" class="vw__gen vw__gen--ok">✅ 已生成</span>
                <button class="vw__export" @click="exportPpt">
                    {{ exporting ? '导出中…' : '导出课件' }}
                </button>
                <span v-if="exportMsg" class="vw__export-msg">{{ exportMsg }}</span>
            </div>
        </header>

        <!-- Body: 左缩略图 | 中大屏 | 右对话 -->
        <div class="vw__body">
            <!-- 左：竖列缩略图 -->
            <aside class="vw__left">
                <div class="vw__left-hd">幻灯片</div>
                <div class="vw__left-list">
                    <div v-for="(s, i) in slides" :key="i" class="vw__thumb"
                         :class="{'vw__thumb--active': i === currentSlide}" @click="currentSlide = i">
                        <div class="vw__thumb-box" :style="{ width: thumbW + 'px', height: thumbH + 'px' }">
                            <div class="vw__slide"
                                 :style="{ width: '1280px', height: '720px', transform: 'scale(' + thumbScale + ')', transformOrigin: 'top left' }"
                                 v-html="s"/>
                            <div v-if="isBlankSlide(s)" class="vw__thumb-blank">空白页</div>
                        </div>
                        <span class="vw__thumb-num">{{ i + 1 }}</span>
                    </div>
                    <div v-if="!slides.length" class="vw__left-empty">{{ loading ? '加载中…' : '暂无课件' }}</div>
                </div>
            </aside>

            <!-- 中：大屏 -->
            <main class="vw__center">
                <div class="vw__screen">
                    <div v-if="slides.length" class="vw__screen-stage"
                         :style="{ width: (1280 * centerScale) + 'px', height: (720 * centerScale) + 'px' }">
                        <div class="vw__slide" style="width:1280px;height:720px;transform-origin:top left"
                             :style="{ transform: 'scale(' + centerScale + ')' }" v-html="slides[currentSlide]"/>
                        <div v-if="isBlankSlide(slides[currentSlide])" class="vw__blank-hint">此页暂无内容</div>
                    </div>
                    <AiGeneratedNotice v-if="slides.length"/>
                    <div v-else class="vw__screen-empty">
                        <div class="vw__screen-empty-icon">
                            <Bot :size="40"/>
                        </div>
                        <p>课件尚未生成，请在右侧对话框发送需求</p>
                    </div>
                    <!-- 翻页箭头 -->
                    <template v-if="slides.length">
                        <button class="vw__arrow vw__arrow--left" :disabled="currentSlide === 0"
                                @click="currentSlide--">
                            <ChevronLeft :size="22"/>
                        </button>
                        <button class="vw__arrow vw__arrow--right" :disabled="currentSlide >= slides.length - 1"
                                @click="currentSlide++">
                            <ChevronRight :size="22"/>
                        </button>
                        <div class="vw__pager">{{ currentSlide + 1 }} / {{ slides.length }}</div>
                    </template>
                </div>
            </main>

            <!-- 右：AI 对话 -->
            <aside class="vw__right">
                <div class="vw__right-hd">
                    <Bot :size="14" color="#6D5EF9"/>
                    AI 课件助手
                </div>
                <div class="vw__chat">
                    <div v-if="!chatMessages.length" class="vw__chat-empty">发送需求开始生成课件，例如：<br/>"为《高等数学》生成一份积分学课件"
                    </div>
                    <div v-for="(m, i) in chatMessages" :key="i" class="vw__msg" :class="'vw__msg--' + m.role">
                        <span v-if="m.role === 'ai'" class="vw__msg-avatar"><Bot :size="12"/></span>
                        <div v-if="m.role === 'ai'" class="vw__msg-text">
                            <MarkdownContent :content="m.text"
                                             :streaming="chatSending && i === chatMessages.length - 1"/>
                            <AiGeneratedNotice v-if="m.text"/>
                        </div>
                        <div v-else class="vw__msg-text">{{ m.text }}</div>
                    </div>
                </div>
                <div class="vw__input">
                    <div class="vw__input-row">
                        <input v-model="chatInput" class="vw__input-field" placeholder="输入需求或修改意见…"
                               @keyup.enter="sendChat"/>
                        <button class="vw__send" @click="sendChat" :disabled="chatSending || !chatInput.trim()">
                            <Send :size="15"/>
                        </button>
                    </div>
                </div>
            </aside>
        </div>
    </div>
</template>

<style scoped>
.vw {
    display: flex;
    flex-direction: column;
    height: 100%;
    overflow: hidden;
    background: #EDF1F7;
}

/* Header */
.vw__hd {
    display: flex;
    align-items: center;
    gap: 16px;
    height: 56px;
    padding: 0 20px;
    background: #fff;
    border-bottom: 1px solid #E2E8F0;
    flex-shrink: 0;
}

.vw__back {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: #64748B;
    cursor: pointer;
    border: none;
    background: none;
}

.vw__back:hover {
    color: #4F7BFF;
}

.vw__title {
    flex: 1;
    display: flex;
    align-items: baseline;
    gap: 10px;
}

.vw__title h1 {
    font-size: 16px;
    font-weight: 700;
    color: #1d2129;
    display: flex;
    align-items: center;
    gap: 6px;
}

.vw__title span {
    font-size: 12px;
    color: #94A3B8;
}

.vw__hd-right {
    display: flex;
    align-items: center;
}

.vw__gen {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    font-weight: 600;
    color: #4F7BFF;
    padding: 5px 12px;
    border-radius: 8px;
    background: #EEF2FF;
}

.vw__gen--ok {
    color: #16A34A;
    background: #EAFBF1;
}

.vw__export {
    padding: 6px 14px;
    border-radius: 8px;
    font-size: 12px;
    font-weight: 600;
    background: #4F7BFF;
    color: #fff;
    border: none;
    cursor: pointer;
    white-space: nowrap;
}

.vw__new {
    display: inline-flex;
    align-items: center;
    gap: 4px;
    padding: 6px 14px;
    border-radius: 8px;
    font-size: 12px;
    font-weight: 600;
    color: #4F7BFF;
    background: #EEF2FF;
    border: 1px solid #DFE8FF;
    cursor: pointer;
    white-space: nowrap;
}

.vw__new:hover {
    background: #4F7BFF;
    color: #fff;
}

.vw__export:hover {
    background: #3d63e0;
}

.vw__export:disabled {
    opacity: .45;
    cursor: not-allowed;
}

.vw__export-msg {
    font-size: 11px;
    color: #16A34A;
}

.vw__gen-spinner {
    width: 14px;
    height: 14px;
    border: 2px solid #4F7BFF;
    border-top-color: transparent;
    border-radius: 50%;
    animation: vw-spin .8s linear infinite;
}

@keyframes vw-spin {
    to {
        transform: rotate(360deg)
    }
}

/* Body */
.vw__body {
    flex: 1;
    display: flex;
    overflow: hidden;
    min-height: 0;
}

/* 左：缩略图 */
.vw__left {
    width: 250px;
    background: #fff;
    border-right: 1px solid #E2E8F0;
    display: flex;
    flex-direction: column;
    flex-shrink: 0;
}

.vw__left-hd {
    font-size: 13px;
    font-weight: 700;
    color: #1d2129;
    padding: 12px 14px;
    border-bottom: 1px solid #F1F5F9;
}

.vw__left-list {
    flex: 1;
    overflow-y: auto;
    padding: 10px;
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.vw__thumb {
    position: relative;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    border: 2px solid transparent;
    background: #fff;
    flex-shrink: 0;
}

.vw__thumb:hover {
    border-color: #CBD5E1;
}

.vw__thumb--active {
    border-color: #4F7BFF;
    box-shadow: 0 0 0 2px rgba(79, 123, 255, .2);
}

.vw__thumb-box {
    overflow: hidden;
    border: 1px solid #E2E8F0;
    border-radius: 6px;
    position: relative;
}

.vw__thumb-blank {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 10px;
    color: #94A3B8;
    background: #F8FAFC;
}

.vw__thumb-num {
    position: absolute;
    bottom: 4px;
    right: 6px;
    font-size: 10px;
    font-weight: 700;
    color: #fff;
    background: rgba(15, 23, 42, .5);
    padding: 1px 6px;
    border-radius: 4px;
}

.vw__left-empty {
    text-align: center;
    color: #94A3B8;
    font-size: 12px;
    padding: 30px 0;
}

/* 中：大屏 */
.vw__center {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20px;
    min-width: 0;
    position: relative;
}

.vw__screen {
    position: relative;
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 12px 40px rgba(15, 23, 42, .15);
    overflow: hidden;
}

.vw__screen-stage {
    overflow: hidden;
    position: relative;
}

.vw__blank-hint {
    position: absolute;
    inset: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    color: #94A3B8;
    background: #F8FAFC;
}

.vw__slide {
    position: relative;
    background: #fff;
}

/* 课件内容：重置元素默认外边距，避免每页顶部出现默认 margin 产生的空白行 */
.vw__slide :deep(h1), .vw__slide :deep(h2), .vw__slide :deep(h3),
.vw__slide :deep(h4), .vw__slide :deep(h5), .vw__slide :deep(h6),
.vw__slide :deep(p), .vw__slide :deep(blockquote) {
    margin: 0;
}

.vw__slide :deep(ul), .vw__slide :deep(ol) {
    margin: 0;
    padding-left: 1.2em;
}

.vw__slide :deep(pre) {
    margin: 0;
}

.vw__screen-empty {
    padding: 60px 80px;
    text-align: center;
    color: #94A3B8;
}

.vw__screen-empty-icon {
    margin-bottom: 12px;
    color: #CBD5E1;
}

.vw__screen-empty p {
    font-size: 14px;
}

.vw__arrow {
    position: absolute;
    top: 50%;
    transform: translateY(-50%);
    width: 40px;
    height: 40px;
    border-radius: 50%;
    background: rgba(255, 255, 255, .9);
    border: 1px solid #E2E8F0;
    color: #475569;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-shadow: 0 4px 12px rgba(15, 23, 42, .1);
}

.vw__arrow:hover {
    color: #4F7BFF;
    border-color: #4F7BFF;
}

.vw__arrow:disabled {
    opacity: .3;
    cursor: not-allowed;
}

.vw__arrow--left {
    left: -20px;
}

.vw__arrow--right {
    right: -20px;
}

.vw__pager {
    position: absolute;
    bottom: -32px;
    left: 50%;
    transform: translateX(-50%);
    font-size: 12px;
    color: #64748B;
    background: #fff;
    padding: 4px 12px;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(15, 23, 42, .08);
}

/* 右：对话 */
.vw__right {
    width: 360px;
    background: #fff;
    border-left: 1px solid #E2E8F0;
    display: flex;
    flex-direction: column;
    flex-shrink: 0;
}

.vw__right-hd {
    font-size: 13px;
    font-weight: 700;
    color: #1d2129;
    padding: 12px 14px;
    border-bottom: 1px solid #F1F5F9;
    display: flex;
    align-items: center;
    gap: 6px;
}

.vw__chat {
    flex: 1;
    overflow-y: auto;
    padding: 14px;
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.vw__chat-empty {
    font-size: 12px;
    color: #94A3B8;
    text-align: center;
    padding: 40px 10px;
    line-height: 1.7;
}

.vw__msg {
    display: flex;
    gap: 8px;
    max-width: 90%;
}

.vw__msg--user {
    align-self: flex-end;
    flex-direction: row-reverse;
}

.vw__msg--user .vw__msg-text {
    background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
    color: #fff;
    border-radius: 14px 14px 4px 14px;
}

.vw__msg--ai {
    align-self: flex-start;
}

.vw__msg--ai .vw__msg-text {
    background: #F1F5F9;
    border-radius: 4px 14px 14px 14px;
}

.vw__msg-avatar {
    width: 24px;
    height: 24px;
    border-radius: 50%;
    background: linear-gradient(135deg, #4F7BFF, #A78BFA);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}

.vw__msg-text {
    padding: 9px 13px;
    font-size: 13px;
    color: #1d2129;
    line-height: 1.55;
    white-space: pre-wrap;
    word-break: break-word;
}

.vw__input {
    padding: 12px;
    border-top: 1px solid #F1F5F9;
}

.vw__input-row {
    display: flex;
    gap: 8px;
}

.vw__input-field {
    flex: 1;
    padding: 9px 12px;
    border-radius: 10px;
    border: 1px solid #E2E8F0;
    font-size: 13px;
    outline: none;
}

.vw__input-field:focus {
    border-color: #4F7BFF;
}

.vw__send {
    width: 36px;
    height: 36px;
    border-radius: 10px;
    background: linear-gradient(135deg, #4F7BFF, #6D5EF9);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    border: none;
    flex-shrink: 0;
}

.vw__send:disabled {
    opacity: .4;
}

.vw__shortcuts {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
    margin-top: 8px;
}

.vw__shortcuts button {
    padding: 5px 10px;
    border-radius: 8px;
    font-size: 11px;
    color: #4F7BFF;
    background: #EEF2FF;
    cursor: pointer;
    border: none;
}

.vw__shortcuts button:hover {
    background: #4F7BFF;
    color: #fff;
}
</style>
