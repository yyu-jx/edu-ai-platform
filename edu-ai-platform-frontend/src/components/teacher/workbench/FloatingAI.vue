<script setup>
import { ref, nextTick } from 'vue'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import { Sparkles, X, Send, Bot, Lightbulb, FileText, Brain, BarChart3, BookOpen, Mic, Zap, Copy, ThumbsUp, RefreshCw } from '@lucide/vue'

const open = ref(false)
const input = ref('')
const chatRef = ref()
const showSuggestions = ref(true)


const messages = ref([{
  role: 'ai',
  content: '',
}])

const suggestions = [
  { icon: BarChart3, label: '分析班级学情', prompt: '帮我分析2101班最近的学情数据，给出教学建议' },
  { icon: FileText, label: '生成课堂测验', prompt: '帮我生成一份重积分章节的课堂测验，10道题，包含选择题和计算题' },
  { icon: Brain, label: '推荐教学方法', prompt: '重积分这个知识点学生普遍掌握不好，有什么好的教学方法推荐？' },
  { icon: BookOpen, label: '备课助手', prompt: '帮我准备第8章重积分的教案大纲' },
  { icon: Lightbulb, label: '出题建议', prompt: '针对重积分变量替换这个考点，帮我出3道不同难度的题目' },
  { icon: Zap, label: '快速批改', prompt: '帮我批改最近提交的作业，给出评语建议' },
]

const quickChips = ['学情分析', '生成题目', '备课建议', '批改辅助', '教学方法']

function scrollBottom() {
  nextTick(() => { if (chatRef.value) chatRef.value.scrollTop = chatRef.value.scrollHeight })
}

function send(text) {
  const msg = text || input.value.trim()
  if (!msg) return
  messages.value.push({ role: 'user', content: msg })
  input.value = ''
  showSuggestions.value = false
  scrollBottom()

  setTimeout(() => {
    messages.value.push({
      role: 'ai',
      content: '根据你的需求，我为你整理了以下内容：',
      cards: [
        { title: '📊 学情数据', desc: '2101班重积分掌握率64%，低于年级平均12个百分点', action: '查看详情' },
        { title: '📝 推荐题目', desc: '已生成3道针对性练习题，难度梯度合理', action: '预览题目' },
        { title: '💡 教学建议', desc: '建议从极坐标几何意义入手，配合可视化演示', action: '展开方案' },
      ],
    })
    scrollBottom()
  }, 800)
}

function selectSuggestion(prompt) {
  send(prompt)
}
</script>

<template>
  <div class="fa">
    <!-- Chat Panel -->
    <Transition name="fa-slide">
      <div v-if="open" class="fa__panel">
        <!-- Header -->
        <div class="fa__hd">
          <div class="fa__hd-left">
            <span class="fa__hd-icon"><Sparkles :size="20"/></span>
            <div>
              <span class="fa__hd-title">AI 教学导师</span>
              <span class="fa__hd-sub">您的智能教学伙伴</span>
            </div>
          </div>
          <div class="fa__hd-right">
            <button class="fa__hd-action" title="新对话"><RefreshCw :size="16"/></button>
            <button class="fa__hd-close" @click="open = false"><X :size="18"/></button>
          </div>
        </div>

        <!-- Body -->
        <div class="fa__body" ref="chatRef">
          <!-- Welcome -->
          <div class="fa__welcome">
            <div class="fa__welcome-avatar"><Sparkles :size="28"/></div>
            <h2 class="fa__welcome-title">你好，我是 AI 教学导师</h2>
            <p class="fa__welcome-desc">我可以帮你分析学情、生成题目、备课建议、批改辅助。试试问我：</p>
          </div>

          <!-- Suggestions Grid -->
          <div v-if="showSuggestions" class="fa__suggestions">
            <button
              v-for="s in suggestions" :key="s.label"
              class="fa__suggestion"
              @click="selectSuggestion(s.prompt)"
            >
              <span class="fa__suggestion-icon"><component :is="s.icon" :size="18"/></span>
              <span class="fa__suggestion-label">{{ s.label }}</span>
            </button>
          </div>

          <!-- Messages -->
          <div v-for="(m,i) in messages" :key="i" class="fa__msg-wrap">
            <div v-if="m.role==='user'" class="fa__msg fa__msg--user">
              <div class="fa__msg-text">{{ m.content }}</div>
            </div>
            <div v-else class="fa__msg fa__msg--ai">
              <span class="fa__msg-avatar"><Bot :size="16"/></span>
              <div class="fa__msg-content">
                <div v-if="m.content" class="fa__msg-text"><MarkdownContent :content="m.content"/></div>
                <!-- Rich Cards -->
                <div v-if="m.cards" class="fa__cards">
                  <div v-for="c in m.cards" :key="c.title" class="fa__card">
                    <div class="fa__card-title">{{ c.title }}</div>
                    <div class="fa__card-desc">{{ c.desc }}</div>
                    <button class="fa__card-btn">{{ c.action }} →</button>
                  </div>
                </div>
                <!-- Actions -->
                <div v-if="m.role==='ai'" class="fa__msg-actions">
                  <button class="fa__msg-action"><Copy :size="13"/> 复制</button>
                  <button class="fa__msg-action"><ThumbsUp :size="13"/> 有用</button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Footer -->
        <div class="fa__footer">
          <div class="fa__chips">
            <button v-for="c in quickChips" :key="c" class="fa__chip" @click="send(c)">{{ c }}</button>
          </div>
          <div class="fa__input-row">
            <button class="fa__mic-btn"><Mic :size="18"/></button>
            <input v-model="input" placeholder="随时问我教学相关问题..." class="fa__input" @keyup.enter="send()"/>
            <button class="fa__send-btn" @click="send()" :disabled="!input.trim()"><Send :size="18"/></button>
          </div>
        </div>
      </div>
    </Transition>

    <!-- Floating Button -->
    <button class="fa__btn" @click="open = !open">
      <Sparkles :size="22"/>
      <span class="fa__btn-pulse"/>
    </button>
  </div>
</template>

<style scoped>
.fa{position:fixed;bottom:32px;right:32px;z-index:400;}
.fa__btn{width:56px;height:56px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;box-shadow:0 8px 32px rgba(79,123,255,.35);cursor:pointer;transition:all 250ms ease;position:relative;}
.fa__btn:hover{transform:scale(1.08);box-shadow:0 14px 44px rgba(79,123,255,.45);}
.fa__btn-pulse{position:absolute;inset:-4px;border-radius:50%;border:2px solid rgba(79,123,255,.3);animation:pulse 2s ease-out infinite;}
@keyframes pulse{0%{transform:scale(1);opacity:1}100%{transform:scale(1.4);opacity:0}}

/* Panel */
.fa__panel{position:fixed;top:0;right:0;bottom:0;width:440px;background:#FFFFFF;border-left:1px solid #EEF2F7;display:flex;flex-direction:column;box-shadow:-8px 0 40px rgba(15,23,42,.08);}

/* Header */
.fa__hd{display:flex;align-items:center;justify-content:space-between;padding:18px 24px;border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.fa__hd-left{display:flex;align-items:center;gap:12px;}
.fa__hd-icon{width:44px;height:44px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.fa__hd-title{display:block;font-size:17px;font-weight:700;color:#1d2129;}
.fa__hd-sub{font-size:12px;color:#24C26A;}
.fa__hd-right{display:flex;align-items:center;gap:4px;}
.fa__hd-action{width:36px;height:36px;border-radius:10px;display:flex;align-items:center;justify-content:center;color:#94A3B8;cursor:pointer;transition:all 200ms ease;}
.fa__hd-action:hover{background:#F1F5F9;color:#1d2129;}
.fa__hd-close{width:36px;height:36px;border-radius:10px;display:flex;align-items:center;justify-content:center;color:#94A3B8;cursor:pointer;transition:all 200ms ease;}
.fa__hd-close:hover{background:#F1F5F9;color:#1d2129;}

/* Body */
.fa__body{flex:1;overflow-y:auto;padding:20px 24px;display:flex;flex-direction:column;gap:16px;}

/* Welcome */
.fa__welcome{text-align:center;padding:8px 0 4px;}
.fa__welcome-avatar{width:64px;height:64px;border-radius:18px;background:linear-gradient(135deg,#EEF2FF,#F0EEFF);display:flex;align-items:center;justify-content:center;margin:0 auto 12px;}
.fa__welcome-title{font-size:18px;font-weight:700;color:#1d2129;margin-bottom:6px;}
.fa__welcome-desc{font-size:13px;color:#64748B;line-height:1.6;}

/* Suggestions */
.fa__suggestions{display:grid;grid-template-columns:1fr 1fr;gap:8px;}
.fa__suggestion{display:flex;align-items:center;gap:10px;padding:12px 14px;border-radius:14px;background:#F8FAFC;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;text-align:left;}
.fa__suggestion:hover{background:#EEF2FF;border-color:#4F7BFF;transform:translateY(-1px);}
.fa__suggestion-icon{width:34px;height:34px;border-radius:10px;background:#EEF2FF;color:#4F7BFF;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.fa__suggestion-label{font-size:13px;font-weight:600;color:#1d2129;}

/* Messages */
.fa__msg-wrap{margin-bottom:4px;}
.fa__msg{display:flex;gap:10px;}
.fa__msg--user{justify-content:flex-end;}
.fa__msg--user .fa__msg-text{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border-radius:16px 16px 4px 16px;max-width:80%;}
.fa__msg--ai{gap:10px;}
.fa__msg-text{padding:12px 16px;border-radius:16px 16px 16px 4px;font-size:14px;color:#475569;line-height:1.6;background:#F8FAFC;}
.fa__msg-avatar{width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.fa__msg-content{flex:1;min-width:0;}

/* Rich Cards */
.fa__cards{display:flex;flex-direction:column;gap:8px;margin-top:10px;}
.fa__card{background:#FFFFFF;border:1px solid #EEF2F7;border-radius:14px;padding:14px 16px;transition:all 200ms ease;}
.fa__card:hover{border-color:#4F7BFF;box-shadow:0 4px 12px rgba(79,123,255,.08);}
.fa__card-title{font-size:14px;font-weight:700;color:#1d2129;margin-bottom:4px;}
.fa__card-desc{font-size:12px;color:#64748B;margin-bottom:8px;}
.fa__card-btn{font-size:12px;font-weight:600;color:#4F7BFF;cursor:pointer;transition:gap 200ms ease;}
.fa__card-btn:hover{text-decoration:underline;}

/* Message Actions */
.fa__msg-actions{display:flex;gap:8px;margin-top:8px;}
.fa__msg-action{display:inline-flex;align-items:center;gap:4px;font-size:11px;color:#94A3B8;cursor:pointer;padding:3px 8px;border-radius:6px;transition:all 150ms ease;}
.fa__msg-action:hover{background:#F1F5F9;color:#64748B;}

/* Footer */
.fa__footer{padding:14px 24px 20px;border-top:1px solid #EEF2F7;flex-shrink:0;}
.fa__chips{display:flex;gap:6px;margin-bottom:10px;overflow-x:auto;padding-bottom:2px;}
.fa__chip{padding:6px 14px;border-radius:20px;font-size:12px;font-weight:500;color:#4F7BFF;background:#EEF2FF;border:none;cursor:pointer;transition:all 200ms ease;white-space:nowrap;}
.fa__chip:hover{background:#4F7BFF;color:#fff;}
.fa__input-row{display:flex;align-items:center;gap:8px;}
.fa__mic-btn{width:42px;height:42px;border-radius:12px;display:flex;align-items:center;justify-content:center;color:#94A3B8;cursor:pointer;transition:all 200ms ease;border:1px solid #EEF2F7;background:#FFFFFF;flex-shrink:0;}
.fa__mic-btn:hover{color:#4F7BFF;border-color:#4F7BFF;}
.fa__input{flex:1;padding:10px 16px;border-radius:12px;border:1px solid #EEF2F7;font-size:14px;color:#1d2129;outline:none;}
.fa__input:focus{border-color:#4F7BFF;}
.fa__input::placeholder{color:#CBD5E1;}
.fa__send-btn{width:42px;height:42px;border-radius:12px;display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;cursor:pointer;transition:all 200ms ease;flex-shrink:0;}
.fa__send-btn:hover{box-shadow:0 4px 12px rgba(79,123,255,.3);}
.fa__send-btn:disabled{opacity:.4;cursor:not-allowed;box-shadow:none;}

.fa-slide-enter-active{transition:all .3s cubic-bezier(.23,1,.32,1);}
.fa-slide-leave-active{transition:all .25s ease-in;}
.fa-slide-enter-from,.fa-slide-leave-to{transform:translateX(100%);}
</style>
