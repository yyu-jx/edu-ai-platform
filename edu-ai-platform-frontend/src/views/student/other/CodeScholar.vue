<script setup>
import { ref, nextTick } from 'vue'
import { Sparkles, Send, Bot, Lightbulb, Brain, BookOpen, Beaker, Compass, GraduationCap, Clock, Target, Code2, FileText, Video, Layers, ArrowRight, History, GitBranch, Cpu } from '@lucide/vue'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'

const chatRef = ref()
const input = ref('')
const msgList = ref([])
const showWelcome = ref(true)

const knowledgeTree = [
  { name:'计算机系统', progress:72, children:[
    { name:'进程管理', status:'done' },{ name:'内存管理', status:'current', progress:68 },
    { name:'文件系统', status:'upcoming' },{ name:'I/O系统', status:'upcoming' },
  ]},
  { name:'数据结构', progress:85, children:[
    { name:'线性表', status:'done' },{ name:'树与图', status:'done' },
    { name:'查找排序', status:'current', progress:60 },
  ]},
  { name:'计算机网络', progress:45, children:[
    { name:'物理层', status:'done' },{ name:'数据链路层', status:'current', progress:45 },
    { name:'网络层', status:'upcoming' },
  ]},
]

const suggestions = [
  { icon: Lightbulb, label:'概念解释', text:'为什么操作系统需要虚拟内存？' },
  { icon: Brain, label:'算法分析', text:'快速排序的时间复杂度如何推导？' },
  { icon: Code2, label:'代码调试', text:'帮我分析这段C代码的内存泄漏问题' },
  { icon: GitBranch, label:'知识关联', text:'进程调度和内存管理有什么关系？' },
]

function scrollBottom() { nextTick(() => { if (chatRef.value) chatRef.value.scrollTop = chatRef.value.scrollHeight }) }

function send(text) {
  const msg = text || input.value.trim()
  if (!msg) return
  msgList.value.push({ role:'user', content: msg })
  input.value = ''; showWelcome.value = false; scrollBottom()

  setTimeout(() => {
    if (msg.includes('虚拟内存')) {
      msgList.value.push({
        role:'ai', content: '**虚拟内存**是操作系统内存管理的核心技术，它让每个进程以为自己拥有连续完整的地址空间。',
        code: '// C语言示例：观察虚拟地址\n#include <stdio.h>\nint main() {\n    int x = 42;\n    printf("变量x的虚拟地址: %p\\n", &x);\n    return 0;\n}',
        formula: '$$物理地址 = f(虚拟地址, 页表)$$',
        diagram: '虚拟地址 ──[页表]──→ 物理地址\n  页号+偏移      帧号+偏移'
      })
    } else {
      msgList.value.push({
        role:'ai', content: '让我为你详细讲解这个问题...',
        code: '// 示例代码\nint main() {\n    printf("Hello, CodeScholar!");\n}',
        diagram: '输入 → [算法] → 输出\n       ↑\n    数据结构'
      })
    }
    scrollBottom()
  }, 800)
}
</script>

<template>
  <div class="cs">
    <!-- Top Nav -->
    <header class="cs__topnav">
      <div class="cs__topnav-left">
        <span class="cs__logo"><Cpu :size="22"/></span>
        <span class="cs__brand">CodeScholar AI</span>
        <span class="cs__divider"/>
        <span class="cs__subtitle">AI导师 · 计算机学科学习助手</span>
      </div>
      <div class="cs__topnav-right">
        <button class="cs__topnav-btn"><BookOpen :size="16"/> 知识图谱</button>
        <button class="cs__topnav-btn"><History :size="16"/> 学习记录</button>
        <span class="cs__topnav-status"><span class="cs__status-dot"/> 深度学习中</span>
        <span class="cs__topnav-avatar">张</span>
      </div>
    </header>

    <div class="cs__body">
      <!-- Left Sidebar -->
      <nav class="cs__sidebar">
        <div class="cs__sidebar-section">
          <span class="cs__sidebar-label">AI 学习空间</span>
          <button class="cs__sidebar-item cs__sidebar-item--active"><Sparkles :size="16"/> 学习首页</button>
          <button class="cs__sidebar-item"><Bot :size="16"/> AI导师</button>
          <button class="cs__sidebar-item"><BookOpen :size="16"/> 我的课程</button>
          <button class="cs__sidebar-item"><Compass :size="16"/> 知识图谱</button>
          <button class="cs__sidebar-item"><Target :size="16"/> 学习计划</button>
          <button class="cs__sidebar-item"><Beaker :size="16"/> 编程实验</button>
          <button class="cs__sidebar-item"><GraduationCap :size="16"/> 科研探索</button>
        </div>
        <div class="cs__sidebar-footer">
          <div class="cs__sidebar-user"><span class="cs__sidebar-avatar">张</span><div><span class="cs__sidebar-name">张明</span><span class="cs__sidebar-class">计科2101班</span></div></div>
        </div>
      </nav>

      <!-- Center: AI Tutor -->
      <main class="cs__main">
        <div class="cs__chat" ref="chatRef">
          <div v-if="showWelcome" class="cs__welcome">
            <div class="cs__welcome-icon"><Bot :size="36"/></div>
            <h1>你好，张明同学 👋</h1>
            <p>我是你的计算机学科 <strong>AI 导师</strong>，可以帮助你理解知识、解决问题、规划学习路径。</p>
            <div class="cs__quick-suggestions">
              <button v-for="s in suggestions" :key="s.label" class="cs__quick-sug" @click="send(s.text)">
                <component :is="s.icon" :size="16"/><div><strong>{{ s.label }}</strong><span>{{ s.text }}</span></div>
              </button>
            </div>
          </div>

          <div v-for="(m,i) in msgList" :key="i" class="cs__msg-wrap">
            <div v-if="m.role==='user'" class="cs__msg cs__msg--user"><div class="cs__msg-text">{{ m.content }}</div></div>
            <div v-else class="cs__msg cs__msg--ai">
              <span class="cs__msg-avatar"><Bot :size="18"/></span>
              <div class="cs__msg-content">
                <div class="cs__msg-text"><MarkdownContent :content="m.content"/></div>
                <div v-if="m.diagram" class="cs__msg-diagram">{{ m.diagram }}</div>
                <div v-if="m.code" class="cs__msg-code"><code>{{ m.code }}</code></div>
                <div v-if="m.formula" class="cs__msg-formula">{{ m.formula }}</div>
                <div v-if="m.role==='ai'" class="cs__msg-actions">
                  <button>🧠 深度讲解</button><button>💡 举个例子</button><button>✏️ 生成练习</button><button>🔗 查看知识关联</button>
                </div>
                <AiGeneratedNotice v-if="m.content"/>
              </div>
            </div>
          </div>
        </div>

        <div class="cs__input-area">
          <input v-model="input" placeholder="请输入你的计算机学习问题..." @keyup.enter="send()" class="cs__input"/>
          <button class="cs__send" @click="send()" :disabled="!input.trim()"><Send :size="18"/></button>
        </div>
      </main>

      <!-- Right Panel -->
      <aside class="cs__right">
        <!-- Current Study -->
        <div class="cs__glass">
          <div class="cs__glass-hd"><Clock :size="15"/> 当前学习</div>
          <div class="cs__current-course">
            <span class="cs__course-icon"><Cpu :size="20"/></span>
            <div><strong>操作系统</strong><span>当前章节：虚拟内存</span></div>
            <div class="cs__course-bar"><div class="cs__course-fill" style="width:68%"/></div>
            <span class="cs__course-pct">68%</span>
          </div>
        </div>

        <!-- Knowledge Tree -->
        <div class="cs__glass">
          <div class="cs__glass-hd"><GitBranch :size="15"/> 知识导航</div>
          <div class="cs__ktree">
            <div v-for="t in knowledgeTree" :key="t.name" class="cs__ktree-branch">
              <div class="cs__ktree-root"><span class="cs__ktree-dot" :style="{background:t.progress>=70?'#24C26A':'#F6A623'}"/><span>{{ t.name }}</span><span class="cs__ktree-pct">{{ t.progress }}%</span></div>
              <div class="cs__ktree-leaves" v-if="true">
                <div v-for="ch in t.children" :key="ch.name" class="cs__ktree-leaf">
                  <span :class="['cs__ktree-leaf-dot',`cs__ktree-leaf-dot--${ch.status}`]"/><span>{{ ch.name }}</span>
                  <span v-if="ch.status==='current'" class="cs__ktree-leaf-progress">{{ (ch).progress }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- AI Suggestions -->
        <div class="cs__glass cs__glass--ai">
          <div class="cs__glass-hd"><Sparkles :size="15"/> AI 学习建议</div>
          <div class="cs__sugs">
            <div class="cs__sug"><Target :size="13"/> 复习：页面置换算法</div>
            <div class="cs__sug"><BookOpen :size="13"/> 学习：Linux内存管理</div>
            <div class="cs__sug"><Beaker :size="13"/> 完成：3道实践题</div>
          </div>
          <AiGeneratedNotice/>
        </div>

        <!-- Resources -->
        <div class="cs__glass">
          <div class="cs__glass-hd"><Layers :size="15"/> 资源推荐</div>
          <div class="cs__resources">
            <div class="cs__res"><FileText :size="13"/> 教材：《现代操作系统》第3章</div>
            <div class="cs__res"><GraduationCap :size="13"/> 论文：Virtual Memory Revisited</div>
            <div class="cs__res"><Beaker :size="13"/> 实验：实现简单页表</div>
            <div class="cs__res"><Video :size="13"/> 视频：MIT 6.828 Lecture 5</div>
          </div>
        </div>

        <!-- Daily Summary -->
        <div class="cs__glass cs__glass--summary">
          <div class="cs__glass-hd">📊 今日学习总结</div>
          <div class="cs__summary">
            <div class="cs__summary-item">✅ 已掌握：<strong>虚拟内存基本机制</strong></div>
            <div class="cs__summary-item">🔄 待提升：<strong>页面置换算法</strong></div>
            <button class="cs__summary-btn"><Sparkles :size="13"/> AI 生成下一步学习路线 <ArrowRight :size="13"/></button>
          </div>
        </div>
      </aside>
    </div>
  </div>
</template>

<style scoped>
.cs{display:flex;flex-direction:column;height:100vh;overflow:hidden;background:#F5F6FA;}

/* Top Nav */
.cs__topnav{display:flex;align-items:center;justify-content:space-between;height:60px;padding:0 24px;background:rgba(255,255,255,.72);backdrop-filter:blur(20px);-webkit-backdrop-filter:blur(20px);border-bottom:1px solid rgba(0,0,0,.04);flex-shrink:0;z-index:10;}
.cs__topnav-left{display:flex;align-items:center;gap:10px;}
.cs__logo{width:34px;height:34px;border-radius:10px;background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;display:flex;align-items:center;justify-content:center;}
.cs__brand{font-size:17px;font-weight:700;color:#1d2129;letter-spacing:-.02em;}
.cs__divider{width:1px;height:18px;background:#EEF2F7;}
.cs__subtitle{font-size:12px;color:#94A3B8;}
.cs__topnav-right{display:flex;align-items:center;gap:10px;}
.cs__topnav-btn{display:inline-flex;align-items:center;gap:5px;padding:6px 14px;border-radius:10px;font-size:12px;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.cs__topnav-btn:hover{background:#F1F5F9;color:#4F7BFF;}
.cs__topnav-status{font-size:12px;color:#24C26A;display:flex;align-items:center;gap:5px;}
.cs__status-dot{width:7px;height:7px;border-radius:50%;background:#24C26A;box-shadow:0 0 0 3px rgba(36,194,106,.15);animation:pulse-dot 2s ease-in-out infinite;}
@keyframes pulse-dot{0%,100%{box-shadow:0 0 0 3px rgba(36,194,106,.15)}50%{box-shadow:0 0 0 8px rgba(36,194,106,.05)}}
.cs__topnav-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;cursor:pointer;}

/* Body */
.cs__body{display:flex;flex:1;overflow:hidden;}

/* Sidebar */
.cs__sidebar{width:220px;background:#FFFFFF;border-right:1px solid #EEF2F7;display:flex;flex-direction:column;padding:16px 12px;overflow-y:auto;}
.cs__sidebar-label{font-size:10px;font-weight:700;text-transform:uppercase;letter-spacing:.08em;color:#CBD5E1;padding:0 8px;margin-bottom:6px;}
.cs__sidebar-section{display:flex;flex-direction:column;gap:2px;flex:1;}
.cs__sidebar-item{display:flex;align-items:center;gap:10px;padding:9px 12px;border-radius:10px;font-size:14px;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.cs__sidebar-item:hover{background:#F5F8FF;color:#667eea;}
.cs__sidebar-item--active{background:linear-gradient(135deg,rgba(102,126,234,.1),rgba(118,75,162,.08));color:#667eea;font-weight:600;}
.cs__sidebar-footer{padding-top:12px;border-top:1px solid #EEF2F7;margin-top:8px;}
.cs__sidebar-user{display:flex;align-items:center;gap:10px;padding:8px;}
.cs__sidebar-avatar{width:32px;height:32px;border-radius:50%;background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;}
.cs__sidebar-name{font-size:13px;font-weight:600;color:#1d2129;}.cs__sidebar-class{font-size:10px;color:#94A3B8;}

/* Main Chat */
.cs__main{flex:1;display:flex;flex-direction:column;overflow:hidden;background:#F8FAFD;}
.cs__chat{flex:1;overflow-y:auto;padding:24px 32px;display:flex;flex-direction:column;gap:20px;}
.cs__welcome{text-align:center;padding:40px 0;}
.cs__welcome-icon{width:72px;height:72px;border-radius:20px;background:linear-gradient(135deg,#EEF2FF,#F0EEFF);display:flex;align-items:center;justify-content:center;margin:0 auto 16px;}
.cs__welcome h1{font-size:26px;font-weight:700;color:#1d2129;}.cs__welcome p{font-size:15px;color:#64748B;margin:8px 0 24px;}.cs__welcome strong{color:#667eea;}
.cs__quick-suggestions{display:grid;grid-template-columns:1fr 1fr;gap:10px;max-width:600px;margin:0 auto;text-align:left;}
.cs__quick-sug{display:flex;align-items:flex-start;gap:12px;padding:14px 16px;border-radius:16px;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.cs__quick-sug:hover{border-color:#667eea;box-shadow:0 8px 24px rgba(102,126,234,.08);}
.cs__quick-sug strong{display:block;font-size:13px;color:#1d2129;margin-bottom:2px;}.cs__quick-sug span{font-size:11px;color:#94A3B8;}

.cs__msg-wrap{margin-bottom:4px;}
.cs__msg{display:flex;gap:12px;max-width:85%;}
.cs__msg--user{justify-content:flex-end;margin-left:auto;max-width:70%;}
.cs__msg--user .cs__msg-text{background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;border-radius:18px 18px 4px 18px;padding:12px 18px;}
.cs__msg--ai .cs__msg-text{padding:14px 18px;background:#FFFFFF;border:1px solid #EEF2F7;border-radius:18px 18px 18px 4px;}
.cs__msg-avatar{width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.cs__msg-text{font-size:15px;color:#475569;line-height:1.7;}
.cs__msg-content{flex:1;min-width:0;}
.cs__msg-diagram{background:#F8FAFC;padding:12px 16px;border-radius:12px;font-family:monospace;font-size:12px;color:#667eea;margin-top:10px;line-height:1.8;}
.cs__msg-code{background:#1E293B;padding:14px 18px;border-radius:12px;font-family:'Fira Code',monospace;font-size:13px;color:#E2E8F0;margin-top:10px;overflow-x:auto;}
.cs__msg-formula{background:#F8FAFC;padding:12px 16px;border-radius:12px;font-size:15px;color:#667eea;margin-top:10px;text-align:center;}
.cs__msg-actions{display:flex;gap:8px;margin-top:10px;flex-wrap:wrap;}
.cs__msg-actions button{padding:6px 14px;border-radius:10px;font-size:12px;color:#667eea;background:#EEF2FF;border:none;cursor:pointer;transition:all 200ms ease;}
.cs__msg-actions button:hover{background:#667eea;color:#fff;}

.cs__input-area{display:flex;align-items:center;gap:12px;padding:16px 32px 24px;flex-shrink:0;}
.cs__input{flex:1;padding:14px 20px;border-radius:18px;border:1px solid #EEF2F7;font-size:15px;color:#1d2129;outline:none;background:#FFFFFF;box-shadow:0 4px 16px rgba(15,23,42,.03);}
.cs__input:focus{border-color:#667eea;box-shadow:0 0 0 4px rgba(102,126,234,.06);}
.cs__input::placeholder{color:#CBD5E1;}
.cs__send{width:48px;height:48px;border-radius:50%;display:flex;align-items:center;justify-content:center;background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;cursor:pointer;transition:all 200ms ease;flex-shrink:0;}
.cs__send:hover{transform:scale(1.05);box-shadow:0 8px 24px rgba(102,126,234,.3);}
.cs__send:disabled{opacity:.4;cursor:not-allowed;box-shadow:none;transform:none;}

/* Right Panel */
.cs__right{width:320px;overflow-y:auto;padding:16px;display:flex;flex-direction:column;gap:14px;}
.cs__glass{background:rgba(255,255,255,.72);backdrop-filter:blur(16px);-webkit-backdrop-filter:blur(16px);border:1px solid rgba(255,255,255,.6);border-radius:18px;padding:16px;}
.cs__glass-hd{font-size:13px;font-weight:700;color:#64748B;display:flex;align-items:center;gap:6px;margin-bottom:12px;}
.cs__glass--ai{background:rgba(102,126,234,.04);border-color:rgba(102,126,234,.1);}
.cs__glass--summary{background:linear-gradient(135deg,rgba(102,126,234,.04),rgba(118,75,162,.04));border-color:rgba(102,126,234,.1);}

.cs__current-course{display:flex;flex-direction:column;gap:8px;}
.cs__course-icon{width:40px;height:40px;border-radius:12px;background:rgba(102,126,234,.1);color:#667eea;display:flex;align-items:center;justify-content:center;}
.cs__current-course strong{display:block;font-size:14px;color:#1d2129;}.cs__current-course span{font-size:11px;color:#94A3B8;}
.cs__course-bar{height:4px;background:#EEF2F7;border-radius:2px;overflow:hidden;}.cs__course-fill{height:100%;background:linear-gradient(90deg,#667eea,#764ba2);border-radius:2px;}
.cs__course-pct{font-size:13px;font-weight:700;color:#667eea;}

.cs__ktree-branch{margin-bottom:10px;}
.cs__ktree-root{display:flex;align-items:center;gap:6px;font-size:13px;font-weight:600;color:#1d2129;margin-bottom:4px;}
.cs__ktree-dot{width:7px;height:7px;border-radius:50%;}.cs__ktree-pct{font-size:11px;color:#94A3B8;margin-left:auto;}
.cs__ktree-leaves{margin-left:16px;display:flex;flex-direction:column;gap:2px;}
.cs__ktree-leaf{display:flex;align-items:center;gap:6px;font-size:12px;color:#64748B;}
.cs__ktree-leaf-dot{width:5px;height:5px;border-radius:50%;}
.cs__ktree-leaf-dot--done{background:#24C26A;}.cs__ktree-leaf-dot--current{background:#667eea;}.cs__ktree-leaf-dot--upcoming{background:#E2E8F0;}
.cs__ktree-leaf-progress{font-size:10px;color:#667eea;margin-left:auto;}

.cs__sugs{display:flex;flex-direction:column;gap:6px;}
.cs__sug{display:flex;align-items:center;gap:6px;font-size:12px;color:#475569;cursor:pointer;padding:6px 8px;border-radius:8px;transition:all 200ms ease;}
.cs__sug:hover{background:rgba(102,126,234,.06);}

.cs__resources{display:flex;flex-direction:column;gap:6px;}
.cs__res{display:flex;align-items:center;gap:6px;font-size:12px;color:#64748B;cursor:pointer;padding:6px 8px;border-radius:8px;transition:all 200ms ease;}
.cs__res:hover{background:rgba(102,126,234,.04);}

.cs__summary{display:flex;flex-direction:column;gap:6px;}
.cs__summary-item{font-size:12px;color:#475569;}.cs__summary-item strong{color:#1d2129;}
.cs__summary-btn{display:inline-flex;align-items:center;gap:6px;padding:8px 14px;border-radius:10px;font-size:12px;font-weight:600;background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;cursor:pointer;transition:all 200ms ease;margin-top:6px;}
.cs__summary-btn:hover{box-shadow:0 4px 12px rgba(102,126,234,.3);}
@media(max-width:1100px){.cs__right{display:none}.cs__sidebar{width:60px}}
</style>
