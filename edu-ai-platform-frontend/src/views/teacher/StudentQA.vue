<script setup>
import { ref, computed } from 'vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { ArrowLeft, Bell, Search, ChevronDown, ChevronUp, Sparkles, Send, MessageSquare, Bold, Italic, Code, Paperclip } from '@lucide/vue'


const questions = [
  { id:'q1', studentName:'张明', className:'计科2101班', title:'重积分变量替换中dxdy的转换关系', content:'王老师您好，我在做重积分变量替换的题目时，一直不太理解dxdy变成rdrdθ的过程。书上说是雅可比行列式，但是我对行列式的几何意义不太清楚。能不能请您讲解一下这个r的几何来源？另外在球坐标变换中也有类似的情况。', tags:['重积分','变量替换'], priority:'high', status:'pending', time:'10分钟前' },
  { id:'q2', studentName:'李华', className:'计科2101班', title:'二重积分交换积分次序的上下限确定', content:'老师好，二重积分交换积分次序这道题我做了好几遍都不对。主要是不知道交换以后积分上下限怎么确定。', tags:['重积分','积分次序'], priority:'medium', status:'pending', time:'25分钟前' },
  { id:'q3', studentName:'王芳', className:'计科2102班', title:'球坐标变换中参数范围问题', content:'王老师，三重积分用球坐标变换的时候，我老是搞混φ和θ的范围。', tags:['重积分','球坐标'], priority:'medium', status:'pending', time:'1小时前' },
  { id:'q4', studentName:'陈伟', className:'计科2102班', title:'定积分几何意义的理解', content:'已经理解了，谢谢老师上次的解答。', tags:['积分基础'], priority:'low', status:'answered', time:'3小时前' },
  { id:'q5', studentName:'刘洋', className:'计科2101班', title:'重积分应用题建模思路', content:'重积分的计算我会做，但是碰到应用题就不知道从哪下手。', tags:['重积分','应用'], priority:'high', status:'pending', time:'2小时前' },
]

const activeTab = ref('all')
const selectedId = ref('q1')
const showAI = ref(true)
const replyText = ref('')
const autoSaved = ref(true)

const selected = computed(() => questions.find(q=>q.id===selectedId.value))
const filteredQuestions = computed(() => {
  if (activeTab.value==='all') return questions
  if (activeTab.value==='pending') return questions.filter(q=>q.status==='pending')
  if (activeTab.value==='answered') return questions.filter(q=>q.status==='answered')
  if (activeTab.value==='high') return questions.filter(q=>q.priority==='high')
  return questions
})

function selectQuestion(id) { selectedId.value=id; replyText.value=''; autoSaved.value=true }

const tabs = ['全部','待回复','已回复','高优先级']
</script>

<template>
  <div class="qa">
    <!-- Header -->
    <header class="qa__header">
      <div class="qa__header-left">
        <router-link to="/teacher/course/c1" class="qa__back"><ArrowLeft :size="18"/> 返回课程详情</router-link>
        <span class="qa__header-divider"/>
        <span class="qa__header-title">学生答疑</span>
        <span class="qa__header-tag">高等数学A</span>
        <span class="qa__header-teacher">教师 · 王慧教授</span>
      </div>
      <div class="qa__header-right">
        <button class="qa__header-btn"><Bell :size="18"/></button>
        <span class="qa__header-avatar">王</span>
      </div>
    </header>

    <!-- Toolbar -->
    <div class="qa__toolbar">
      <div class="qa__search"><Search :size="16" color="#94A3B8"/><input placeholder="搜索学生姓名、问题标题、知识点..." class="qa__search-input"/></div>
      <div class="qa__tabs">
        <button v-for="t in tabs" :key="t" class="qa__tab" :class="{'qa__tab--active':activeTab===t}" @click="activeTab=t">{{ t }}</button>
        <div class="qa__tab-slider" :style="{transform:`translateX(${tabs.indexOf(activeTab)*100}%)`,width:`${100/tabs.length}%`}"/>
      </div>
      <div class="qa__chips">
        <span class="qa__chip"><strong>5</strong> 今日提问</span>
        <span class="qa__chip"><strong>5</strong> 待回复</span>
        <span class="qa__chip"><strong>12</strong> 已回复</span>
        <span class="qa__chip"><strong>8分钟</strong> 平均回复</span>
      </div>
    </div>

    <!-- Workspace -->
    <div class="qa__body">
      <!-- Left -->
      <div class="qa__left">
        <div class="qa__left-hd"><h3>问题列表</h3><button class="qa__refresh">🔄</button></div>
        <div class="qa__qlist">
          <button v-for="q in filteredQuestions" :key="q.id" class="qa__qcard" :class="{'qa__qcard--active':selectedId===q.id,'qa__qcard--high':q.priority==='high'}" @click="selectQuestion(q.id)">
            <div class="qa__qbar"/>
            <span class="qa__qavatar">{{ q.studentName.charAt(0) }}</span>
            <div class="qa__qbody">
              <div class="qa__qname">{{ q.studentName }}<span class="qa__qclass"> · {{ q.className }}</span></div>
              <div class="qa__qtitle">{{ q.title }}</div>
              <div class="qa__qbottom">
                <span class="qa__qtag" v-for="t in q.tags" :key="t">{{ t }}</span>
                <span class="qa__qtime">{{ q.time }}</span>
              </div>
            </div>
            <span class="qa__qstatus" :class="q.status==='pending'?'qa__qstatus--pending':'qa__qstatus--done'">{{ q.status==='pending'?'待回复':'已回复' }}</span>
          </button>
        </div>
      </div>

      <!-- Right -->
      <div class="qa__right" v-if="selected">
        <div class="qa__detail-hd">
          <div>
            <h2 class="qa__detail-title">{{ selected.title }}</h2>
            <div class="qa__detail-meta">
              <span class="qa__detail-avatar-sm">{{ selected.studentName.charAt(0) }}</span>
              {{ selected.studentName }} · {{ selected.className }} · 高等数学A · {{ selected.time }}
            </div>
          </div>
          <div class="qa__detail-tags"><span v-for="t in selected.tags" :key="t" class="qa__dtag">{{ t }}</span></div>
        </div>

        <div class="qa__bubble">
          <p>{{ selected.content }}</p>
        </div>

        <div class="qa__ai">
          <button class="qa__ai-toggle" @click="showAI=!showAI">
            <Sparkles :size="16"/><span>🤖 AI智能分析</span>
            <ChevronUp v-if="showAI" :size="14" class="qa__ai-chev"/>
            <ChevronDown v-else :size="14" class="qa__ai-chev"/>
          </button>
          <div v-if="showAI" class="qa__ai-body">
            <p><strong>学生真正困惑：</strong>雅可比行列式的几何意义——坐标变换前后面积微元的缩放比例</p>
            <p><strong>推荐讲解思路：</strong>从"面积缩放"直观概念入手，再引入行列式计算推导</p>
            <p><strong>建议知识点：</strong>雅可比行列式</p>
            <p><strong>预计讲解时间：</strong>3分钟</p>
            <AiGeneratedNotice/>
          </div>
        </div>

        <div class="qa__editor">
          <div class="qa__editor-tb">
            <button class="qa__editor-tb-btn"><Bold :size="14"/></button>
            <button class="qa__editor-tb-btn"><Italic :size="14"/></button>
            <button class="qa__editor-tb-btn"><Code :size="14"/></button>
            <span class="qa__editor-tb-divider"/>
            <button class="qa__editor-tb-btn"><Paperclip :size="14"/></button>
            <div class="qa__editor-ai-btns">
              <button class="qa__editor-ai-btn"><Sparkles :size="13"/> AI生成回复</button>
              <button class="qa__editor-ai-btn"><Sparkles :size="13"/> 润色回复</button>
              <button class="qa__editor-ai-btn"><Sparkles :size="13"/> 生成讲解</button>
            </div>
          </div>
          <textarea v-model="replyText" class="qa__editor-text" placeholder="输入回复内容... 支持 Markdown、LaTeX 公式、代码块"/>
        </div>

        <div class="qa__footer">
          <span class="qa__footer-save">{{ autoSaved ? '✅ 已自动保存' : '💾 保存中...' }}</span>
          <div class="qa__footer-actions">
            <button class="qa__btn-cancel">取消</button>
            <button class="qa__btn-send" :disabled="!replyText.trim()"><Send :size="14"/> 发送回复</button>
          </div>
        </div>
      </div>

      <div v-else class="qa__right qa__right--empty">
        <MessageSquare :size="40" color="#CBD5E1"/>
        <p>选择左侧问题开始回复</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.qa{display:flex;flex-direction:column;height:100vh;overflow:hidden;background:#F7F9FC;}

/* Header */
.qa__header{display:flex;align-items:center;justify-content:space-between;height:72px;padding:0 24px;background:rgba(255,255,255,.72);backdrop-filter:blur(18px);-webkit-backdrop-filter:blur(18px);border-bottom:1px solid #EEF2F7;flex-shrink:0;z-index:10;}
.qa__header-left{display:flex;align-items:center;gap:12px;}
.qa__back{display:flex;align-items:center;gap:6px;font-size:14px;font-weight:600;color:#4F7BFF;text-decoration:none;}
.qa__back:hover{opacity:.7;}
.qa__header-divider{width:1px;height:20px;background:#EEF2F7;}
.qa__header-title{font-size:18px;font-weight:700;color:#1d2129;}
.qa__header-tag{font-size:12px;font-weight:500;padding:4px 12px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.qa__header-teacher{font-size:13px;color:#94A3B8;}
.qa__header-right{display:flex;align-items:center;gap:8px;}
.qa__header-btn{width:36px;height:36px;border-radius:10px;display:flex;align-items:center;justify-content:center;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.qa__header-btn:hover{background:#F1F5F9;}
.qa__header-avatar{width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;cursor:pointer;}

/* Toolbar */
.qa__toolbar{display:flex;align-items:center;gap:16px;height:72px;padding:0 24px;background:#FFFFFF;border-bottom:1px solid #EEF2F7;flex-shrink:0;}
.qa__search{display:flex;align-items:center;gap:8px;padding:8px 14px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;width:300px;flex-shrink:0;}
.qa__search-input{flex:1;border:none;background:none;font-size:13px;outline:none;}
.qa__search-input::placeholder{color:#CBD5E1;}
.qa__tabs{display:flex;position:relative;gap:0;background:#F1F5F9;border-radius:12px;padding:3px;}
.qa__tab{position:relative;z-index:1;padding:8px 16px;border-radius:10px;font-size:13px;font-weight:500;color:#64748B;cursor:pointer;transition:all 300ms ease;white-space:nowrap;}
.qa__tab--active{color:#1d2129;font-weight:600;}
.qa__tab-slider{position:absolute;top:3px;left:0;height:calc(100% - 6px);background:#FFFFFF;border-radius:10px;box-shadow:0 1px 3px rgba(0,0,0,.08);transition:transform 300ms cubic-bezier(.23,1,.32,1);}
.qa__chips{display:flex;gap:8px;margin-left:auto;}
.qa__chip{font-size:12px;color:#64748B;padding:6px 12px;border-radius:10px;background:#F8FAFC;white-space:nowrap;}
.qa__chip strong{color:#1d2129;}

/* Body */
.qa__body{display:flex;gap:20px;flex:1;padding:16px 24px;min-height:0;overflow:hidden;}
.qa__left{width:30%;display:flex;flex-direction:column;overflow:hidden;}
.qa__left-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:10px;flex-shrink:0;}
.qa__left-hd h3{font-size:15px;font-weight:600;color:#1d2129;}
.qa__refresh{font-size:14px;cursor:pointer;}
.qa__qlist{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:6px;padding-right:4px;}
.qa__qcard{display:flex;align-items:flex-start;gap:10px;padding:14px;min-height:90px;background:#FFFFFF;border-radius:14px;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;text-align:left;position:relative;overflow:hidden;}
.qa__qcard:hover{border-color:#4F7BFF;box-shadow:0 4px 12px rgba(0,0,0,.06);transform:translateY(-2px);}
.qa__qcard--active{border-color:#4F7BFF;box-shadow:0 4px 16px rgba(79,123,255,.1);}
.qa__qbar{position:absolute;left:0;top:0;bottom:0;width:3px;}
.qa__qcard--high .qa__qbar{background:#FF5C6C;}
.qa__qavatar{width:38px;height:38px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;flex-shrink:0;}
.qa__qbody{flex:1;min-width:0;}
.qa__qname{font-size:13px;font-weight:600;color:#1d2129;}.qa__qclass{font-weight:400;color:#94A3B8;}
.qa__qtitle{font-size:13px;color:#475569;margin:4px 0 6px;line-height:1.4;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;}
.qa__qbottom{display:flex;align-items:center;gap:6px;flex-wrap:wrap;}
.qa__qtag{font-size:10px;padding:2px 7px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.qa__qtime{font-size:10px;color:#94A3B8;}
.qa__qstatus{font-size:10px;font-weight:600;padding:2px 8px;border-radius:20px;flex-shrink:0;}
.qa__qstatus--pending{background:#FFF8ED;color:#F6A623;}.qa__qstatus--done{background:#EAFBF1;color:#24C26A;}

/* Right */
.qa__right{width:70%;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;padding:28px 32px;overflow-y:auto;display:flex;flex-direction:column;}
.qa__right--empty{display:flex;align-items:center;justify-content:center;color:#94A3B8;gap:8px;font-size:15px;}
.qa__detail-hd{margin-bottom:20px;}
.qa__detail-title{font-size:20px;font-weight:700;color:#1d2129;margin-bottom:8px;}
.qa__detail-meta{font-size:13px;color:#64748B;display:flex;align-items:center;gap:6px;}
.qa__detail-avatar-sm{width:24px;height:24px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;}
.qa__detail-tags{display:flex;gap:6px;margin-top:10px;}
.qa__dtag{font-size:11px;padding:4px 10px;border-radius:20px;background:#EEF2FF;color:#4F7BFF;}

.qa__bubble{padding:20px 24px;background:#F8FAFC;border-radius:16px;margin-bottom:16px;max-width:800px;}
.qa__bubble p{font-size:16px;color:#475569;line-height:1.8;}

.qa__ai{margin-bottom:16px;border-radius:14px;overflow:hidden;border:1px solid #EEF2F7;}
.qa__ai-toggle{display:flex;align-items:center;gap:8px;width:100%;padding:12px 16px;background:#F8FAFC;font-size:14px;font-weight:600;color:#4F7BFF;cursor:pointer;transition:background 200ms ease;}
.qa__ai-toggle:hover{background:#EEF2FF;}
.qa__ai-chev{margin-left:auto;}
.qa__ai-body{padding:16px 20px;font-size:14px;color:#475569;line-height:1.8;background:#FFFFFF;}
.qa__ai-body p{margin-bottom:4px;}
.qa__ai-body strong{color:#1d2129;}

.qa__editor{flex:1;display:flex;flex-direction:column;border-radius:14px;border:1px solid #EEF2F7;overflow:hidden;min-height:240px;}
.qa__editor-tb{display:flex;align-items:center;gap:4px;padding:8px 12px;border-bottom:1px solid #EEF2F7;background:#FAFBFC;}
.qa__editor-tb-btn{width:30px;height:30px;border-radius:6px;display:flex;align-items:center;justify-content:center;color:#64748B;cursor:pointer;transition:all 150ms ease;}
.qa__editor-tb-btn:hover{background:#EEF2F7;color:#1d2129;}
.qa__editor-tb-divider{width:1px;height:20px;background:#EEF2F7;margin:0 8px;}
.qa__editor-ai-btns{display:flex;gap:6px;margin-left:auto;}
.qa__editor-ai-btn{display:inline-flex;align-items:center;gap:4px;padding:6px 12px;border-radius:8px;font-size:12px;color:#4F7BFF;border:1px solid #DFE8FF;background:#FFFFFF;cursor:pointer;transition:all 200ms ease;}
.qa__editor-ai-btn:hover{background:#EEF2FF;}
.qa__editor-text{flex:1;padding:16px;border:none;font-size:15px;color:#1d2129;line-height:1.7;resize:none;outline:none;font-family:inherit;}
.qa__editor-text::placeholder{color:#CBD5E1;}

.qa__footer{display:flex;align-items:center;justify-content:space-between;padding-top:14px;flex-shrink:0;}
.qa__footer-save{font-size:12px;color:#94A3B8;}
.qa__footer-actions{display:flex;gap:10px;}
.qa__btn-cancel{padding:10px 20px;border-radius:12px;font-size:14px;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.qa__btn-cancel:hover{background:#F8FAFC;}
.qa__btn-send{display:inline-flex;align-items:center;gap:6px;padding:10px 28px;border-radius:12px;font-size:14px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;cursor:pointer;transition:all 200ms ease;}
.qa__btn-send:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);transform:scale(1.02);}
.qa__btn-send:disabled{opacity:.4;cursor:not-allowed;box-shadow:none;transform:none;}
@media(max-width:1000px){.qa__body{flex-direction:column}.qa__left,.qa__right{width:100%}.qa__toolbar{flex-wrap:wrap;height:auto;padding:12px 16px;gap:10px}}
</style>
