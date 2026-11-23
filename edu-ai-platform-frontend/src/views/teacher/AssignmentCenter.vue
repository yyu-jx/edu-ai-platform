<script setup>
import { ref } from 'vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import { heroData, timelineSteps, questions, aiSummary, aiResources, aiReplyDraft, homeworkList, aiGrading, examList, examStats } from '../../mock/assignment'
import { ChevronRight, Play, Search, User, Sparkles, Send, Copy, Lightbulb, BookOpen, CheckCircle, AlertTriangle, TrendingUp } from '@lucide/vue'

const activeTab = ref('questions')
const selectedQuestion = ref(questions[0])
const selectedHomework = ref(homeworkList[0])
const selectedExam = ref(examList[0])
const wizardStep = ref(1)

const tabs = [
  { key: 'questions', label: '学生提问', icon: '💬' },
  { key: 'homework', label: '作业批改', icon: '📝' },
  { key: 'exam', label: '考试阅卷', icon: '📄' },
  { key: 'tasks', label: '任务布置', icon: '📢' },
]

</script>

<template>
  <div class="ac">
    <!-- Hero -->
    <div class="ac__hero">
      <div class="ac__hero-bg"><div class="ac__orb ac__orb--1" /><div class="ac__orb ac__orb--2" /></div>
      <div class="ac__hero-left">
        <h1 class="ac__hero-title">🤖 {{ heroData.title }}</h1>
        <p class="ac__hero-sub">{{ heroData.subtitle }}</p>
        <div class="ac__timeline">
          <template v-for="(s,i) in timelineSteps" :key="s.id">
            <div class="ac__tl-card" :style="{animationDelay:(i*100)+'ms'}">
              <span class="ac__tl-num" :style="{background:s.color}">{{ s.step }}</span>
              <div class="ac__tl-title">{{ s.title }}</div>
              <div class="ac__tl-sub">{{ s.subtitle }}</div>
              <div class="ac__tl-time">{{ s.time }}</div>
            </div>
            <ChevronRight v-if="i<3" :size="16" class="ac__tl-arrow" />
          </template>
        </div>
        <p class="ac__hero-ai">💡 {{ heroData.aiSummary }}</p>
        <AiGeneratedNotice/>
      </div>
      <div class="ac__hero-right">
        <div class="ac__robot"><div class="ac__robot-head"><Sparkles :size="20" color="#fff" /></div><div class="ac__robot-body" /></div>
        <button class="ac__hero-btn"><Play :size="16" />开始今天工作</button>
      </div>
    </div>


    <!-- Tabs -->
    <div class="ac__tabs">
      <button v-for="t in tabs" :key="t.key" class="ac__tab" :class="{'ac__tab--active':activeTab===t.key}" @click="activeTab=t.key">{{ t.icon }} {{ t.label }}</button>
      <div class="ac__tab-slider" :style="{transform:`translateX(${tabs.findIndex(t=>t.key===activeTab)*100}%)`,width:`${100/tabs.length}%`}" />
    </div>

    <!-- === TAB: 学生提问 === -->
    <div v-if="activeTab==='questions'" class="ac__body">
      <div class="ac__left">
        <div class="ac__search"><Search :size="16" color="#94A3B8" /><input placeholder="搜索提问..." class="ac__input" /></div>
        <div class="ac__qlist">
          <div v-for="q in questions" :key="q.id" class="ac__qcard" :class="{'ac__qcard--active':selectedQuestion?.id===q.id,'ac__qcard--high':q.priority==='high'}" @click="selectedQuestion=q">
            <div class="ac__qbar" />
            <span class="ac__qavatar">{{ q.studentName.charAt(0) }}</span>
            <div class="ac__qbody">
              <div class="ac__qtitle">{{ q.title }}</div>
              <div class="ac__qmeta">{{ q.studentName }} · {{ q.className }} · {{ q.time }}</div>
              <div class="ac__qtags"><span v-for="t in q.tags" :key="t" class="ac__qtag">{{ t }}</span></div>
            </div>
            <span class="ac__qchip" :class="q.status==='pending'?'ac__qchip--pending':'ac__qchip--done'">{{ q.status==='pending'?'待回答':'已回答' }}</span>
          </div>
        </div>
      </div>
      <div class="ac__center" v-if="selectedQuestion">
        <div class="ac__center-hd">
          <h3>{{ selectedQuestion.title }}</h3>
          <div class="ac__center-meta"><span class="ac__avatar-sm">{{ selectedQuestion.studentName.charAt(0) }}</span> {{ selectedQuestion.studentName }} · {{ selectedQuestion.className }}</div>
        </div>
        <div class="ac__bubble"><User :size="18" /><p>{{ selectedQuestion.fullContent }}</p></div>
        <div class="ac__ai-card">
          <div class="ac__ai-hd"><Sparkles :size="16" /> AI智能摘要</div>
          <p><strong>困惑：</strong>{{ aiSummary.confusion }}</p>
          <p><strong>推荐知识：</strong>{{ aiSummary.recommendKnowledge }} · {{ aiSummary.estimatedTime }}分钟</p>
          <AiGeneratedNotice/>
        </div>
        <div class="ac__center-actions">
          <button class="ac__btn-outline"><Sparkles :size="14" />AI生成回复</button>
          <button class="ac__btn-outline"><Sparkles :size="14" />AI生成讲解</button>
          <button class="ac__btn-primary"><Send :size="14" />立即回复</button>
        </div>
      </div>
      <div class="ac__right">
        <div class="ac__aw-card"><div class="ac__aw-hd"><Lightbulb :size="16" color="#4F7BFF" />推荐知识点</div><p class="ac__aw-text">雅可比行列式的几何意义是理解重积分变量替换的核心。</p></div>
        <div class="ac__aw-card"><div class="ac__aw-hd"><BookOpen :size="16" color="#6D5EF9" />推荐资源</div><div v-for="r in aiResources" :key="r.title" class="ac__aw-res"><span class="ac__aw-res-icon"><BookOpen :size="14" /></span><div><div class="ac__aw-res-t">{{ r.title }}</div><div class="ac__aw-res-d">{{ r.description }}</div></div></div></div>
        <div class="ac__aw-card"><div class="ac__aw-hd"><Sparkles :size="16" color="#24C26A" />回复草稿</div><p class="ac__aw-text">{{ aiReplyDraft.content }}</p><button class="ac__btn-outline"><Copy :size="13" />复制</button></div>
      </div>
    </div>

    <!-- === TAB: 作业批改 === -->
    <div v-if="activeTab==='homework'" class="ac__body">
      <div class="ac__left">
        <div class="ac__search"><Search :size="16" color="#94A3B8" /><input placeholder="搜索学生..." class="ac__input" /></div>
        <div class="ac__qlist">
          <div v-for="h in homeworkList" :key="h.id" class="ac__hcard" :class="{'ac__hcard--active':selectedHomework?.id===h.id}" @click="selectedHomework=h">
            <span class="ac__havatar">{{ h.studentName.charAt(0) }}</span>
            <div class="ac__hbody"><div class="ac__hname">{{ h.studentName }}</div><div class="ac__hmeta">提交 {{ h.submitTime }}</div></div>
            <span class="ac__hscore" :class="h.status==='graded'?'ac__hscore--done':''">{{ h.status==='graded'?h.score+'分':'待批改' }}</span>
          </div>
        </div>
      </div>
      <div class="ac__center" v-if="selectedHomework">
        <div class="ac__center-hd"><h3>作业详情</h3><span class="ac__center-student">{{ selectedHomework.studentName }} · {{ selectedHomework.submitTime }}</span></div>
        <div class="ac__hw-section"><strong>题目：</strong>{{ selectedHomework.question }}</div>
        <div class="ac__hw-section"><strong>学生答案：</strong><div class="ac__hw-answer">{{ selectedHomework.studentAnswer }}</div></div>
        <div class="ac__hw-section"><strong>标准答案：</strong><div class="ac__hw-correct">{{ selectedHomework.correctAnswer }}</div></div>
        <div class="ac__ai-card"><div class="ac__ai-hd"><Sparkles :size="16" />AI识别结果</div><p>{{ selectedHomework.aiDetection }}</p><AiGeneratedNotice/></div>
      </div>
      <div class="ac__right">
        <div class="ac__aw-card"><div class="ac__aw-hd"><CheckCircle :size="16" color="#24C26A" />AI评分</div><div class="ac__grade-num">{{ aiGrading.score }}<span>/{{ aiGrading.totalScore }}</span></div></div>
        <div class="ac__aw-card"><div class="ac__aw-hd"><AlertTriangle :size="16" color="#F6A623" />扣分建议</div><div v-for="d in aiGrading.deductions" :key="d" class="ac__deduct">{{ d }}</div></div>
        <div class="ac__aw-card"><div class="ac__aw-hd"><Sparkles :size="16" color="#4F7BFF" />AI评语</div><p class="ac__aw-text">{{ aiGrading.comment }}</p><AiGeneratedNotice/></div>
        <div class="ac__right-actions"><button class="ac__btn-primary">一键采纳</button><button class="ac__btn-outline">重新评分</button></div>
      </div>
    </div>

    <!-- === TAB: 考试阅卷 === -->
    <div v-if="activeTab==='exam'" class="ac__body">
      <div class="ac__left">
        <div class="ac__exam-stats">
          <div class="ac__exam-stat"><span class="ac__exam-stat-num">{{ examStats.avgScore }}</span><span>班级均分</span></div>
          <div class="ac__exam-stat"><span class="ac__exam-stat-num">{{ examStats.excellentRate }}%</span><span>优秀率</span></div>
          <div class="ac__exam-stat"><span class="ac__exam-stat-num">{{ examStats.passRate }}%</span><span>及格率</span></div>
        </div>
        <div class="ac__exam-weak"><strong>薄弱知识点：</strong><span v-for="w in examStats.weakPoints" :key="w" class="ac__exam-tag">{{ w }}</span></div>
        <div class="ac__qlist" style="margin-top:12px">
          <div v-for="e in examList" :key="e.id" class="ac__hcard" :class="{'ac__hcard--active':selectedExam?.id===e.id}" @click="selectedExam=e">
            <span class="ac__havatar">{{ e.studentName.charAt(0) }}</span>
            <div class="ac__hbody"><div class="ac__hname">{{ e.studentName }}</div><div class="ac__hmeta">{{ e.answeredCount }}/{{ e.questionCount }}题</div></div>
            <span class="ac__hscore" :class="e.status==='graded'?'ac__hscore--done':''">{{ e.status==='graded'?e.score+'分':'待阅卷' }}</span>
          </div>
        </div>
      </div>
      <div class="ac__center" v-if="selectedExam">
        <div class="ac__center-hd"><h3>答题卡</h3><span class="ac__center-student">{{ selectedExam.studentName }}</span></div>
        <div class="ac__ai-card"><div class="ac__ai-hd"><Sparkles :size="16" />AI自动分析</div><p>AI已完成预评分，建议重点检查第3、7题的解答过程。</p><AiGeneratedNotice/></div>
        <button class="ac__btn-primary" style="margin-top:12px"><TrendingUp :size="14" />生成考试报告</button>
      </div>
      <div class="ac__right">
        <div class="ac__aw-card"><div class="ac__aw-hd"><Sparkles :size="16" color="#4F7BFF" />AI考试分析</div><p class="ac__aw-text">本次考试重积分部分得分率偏低，建议对2101班增加专项训练。</p><AiGeneratedNotice/></div>
        <div class="ac__aw-card"><div class="ac__aw-hd"><TrendingUp :size="16" color="#24C26A" />知识点分析</div><div v-for="w in examStats.weakPoints" :key="w" class="ac__deduct">⚠ {{ w }}</div></div>
        <button class="ac__btn-primary" style="width:100%"><TrendingUp :size="14" />生成考试报告</button>
      </div>
    </div>

    <!-- === TAB: 任务布置 === -->
    <div v-if="activeTab==='tasks'" class="ac__body">
      <div class="ac__wizard" style="width:100%">
        <div class="ac__wiz-steps">
          <div v-for="s in 4" :key="s" class="ac__wiz-step" :class="{'ac__wiz-step--active':wizardStep===s,'ac__wiz-step--done':wizardStep>s}">
            <span class="ac__wiz-num">{{ wizardStep>s?'✓':s }}</span>
            <span class="ac__wiz-label">{{ ['基本信息','AI推荐','预览','发布'][s-1] }}</span>
          </div>
        </div>
        <div class="ac__wiz-body">
          <div v-if="wizardStep===1" class="ac__wiz-form">
            <div class="ac__wiz-field"><label>任务标题</label><input placeholder="如：第三章课后作业" class="ac__wiz-input" /></div>
            <div class="ac__wiz-field"><label>课程</label><select class="ac__wiz-input"><option>高等数学A</option><option>数据结构</option></select></div>
            <div class="ac__wiz-field"><label>截止时间</label><input type="date" class="ac__wiz-input" /></div>
          </div>
          <div v-if="wizardStep===2" class="ac__wiz-split">
            <div class="ac__wiz-left"><h4>题库</h4><div v-for="i in 5" :key="i" class="ac__wiz-q">📝 题目{{ i }}：计算重积分...</div></div>
            <div class="ac__wiz-right"><h4>已选题 (0)</h4><p class="ac__wiz-empty">点击左侧题目添加</p><div class="ac__ai-card" style="margin-top:12px"><Sparkles :size="14" /> AI根据知识点推荐题目</div></div>
          </div>
          <div v-if="wizardStep===3"><h4>预览</h4><p class="ac__wiz-empty">任务预览将在此显示</p></div>
          <div v-if="wizardStep===4" style="text-align:center;padding:40px"><CheckCircle :size="48" color="#24C26A" /><h3 style="margin-top:12px">任务已发布</h3></div>
        </div>
        <div class="ac__wiz-actions">
          <button v-if="wizardStep>1" class="ac__btn-outline" @click="wizardStep--">上一步</button>
          <button v-if="wizardStep<4" class="ac__btn-primary" @click="wizardStep++">下一步</button>
          <button v-if="wizardStep===4" class="ac__btn-primary" @click="wizardStep=1">完成</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.ac{display:flex;flex-direction:column;gap:20px;max-width:1440px;margin:0 auto;width:100%;padding-bottom:60px;}
.ac__hero{position:relative;height:230px;border-radius:28px;overflow:hidden;background:linear-gradient(135deg,#EEF5FF,#F5F3FF);padding:24px 36px;display:flex;align-items:center;gap:24px;}
.ac__hero-bg{position:absolute;inset:0;pointer-events:none;}
.ac__orb{position:absolute;border-radius:50%;filter:blur(60px);}
.ac__orb--1{width:240px;height:240px;background:rgba(79,123,255,.06);top:-50px;right:-30px;}
.ac__orb--2{width:180px;height:180px;background:rgba(109,94,249,.05);bottom:-30px;right:160px;}
.ac__hero-left{flex:1;position:relative;z-index:1;}
.ac__hero-title{font-size:28px;font-weight:700;color:#1d2129;margin-bottom:6px;}
.ac__hero-sub{font-size:14px;color:#64748B;margin-bottom:12px;}
.ac__timeline{display:flex;align-items:center;gap:8px;margin-bottom:10px;}
.ac__tl-card{width:200px;height:100px;background:#FFFFFF;border-radius:14px;border:1px solid #EEF2F7;padding:14px;display:flex;flex-direction:column;gap:3px;transition:all 250ms ease;animation:fadeUp 400ms ease-out both;}
@keyframes fadeUp{from{opacity:0;transform:translateY(8px)}to{opacity:1;transform:translateY(0)}}
.ac__tl-card:hover{transform:translateY(-4px);box-shadow:0 12px 32px rgba(15,23,42,.1);}
.ac__tl-num{width:22px;height:22px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;}
.ac__tl-title{font-size:13px;font-weight:600;color:#1d2129;}
.ac__tl-sub{font-size:11px;color:#64748B;}
.ac__tl-time{font-size:10px;color:#94A3B8;}
.ac__tl-arrow{color:#CBD5E1;flex-shrink:0;}
.ac__hero-ai{font-size:13px;color:#4F7BFF;font-weight:500;}
.ac__hero-right{position:relative;z-index:1;display:flex;flex-direction:column;align-items:center;gap:12px;}
.ac__robot{display:flex;flex-direction:column;align-items:center;gap:4px;animation:float 5s ease-in-out infinite;}
.ac__robot-head{width:44px;height:44px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);display:flex;align-items:center;justify-content:center;}
.ac__robot-body{width:50px;height:34px;border-radius:14px 14px 18px 18px;background:rgba(79,123,255,.12);border:1px solid rgba(255,255,255,.6);}
@keyframes float{0%,100%{transform:translateY(0)}50%{transform:translateY(-8px)}}
.ac__hero-btn{display:inline-flex;align-items:center;gap:8px;padding:12px 24px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:14px;font-weight:600;cursor:pointer;transition:all 250ms ease;}
.ac__hero-btn:hover{transform:scale(1.03);box-shadow:0 8px 24px rgba(79,123,255,.3);}

.ac__tabs{display:flex;position:relative;gap:0;background:#F1F5F9;border-radius:14px;padding:4px;width:fit-content;}
.ac__tab{position:relative;z-index:1;padding:10px 22px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 300ms ease;}
.ac__tab--active{color:#1d2129;font-weight:600;}
.ac__tab-slider{position:absolute;top:4px;left:0;height:calc(100% - 8px);background:#FFFFFF;border-radius:11px;box-shadow:0 1px 3px rgba(0,0,0,.08);transition:transform 300ms cubic-bezier(.23,1,.32,1);}

.ac__body{display:flex;gap:20px;flex:1;min-height:500px;}
.ac__left{width:30%;display:flex;flex-direction:column;overflow:hidden;}
.ac__center{width:45%;background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:24px;overflow-y:auto;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.ac__right{width:25%;display:flex;flex-direction:column;gap:12px;overflow-y:auto;}

.ac__search{display:flex;align-items:center;gap:8px;padding:10px 14px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;margin-bottom:12px;flex-shrink:0;}
.ac__input{flex:1;border:none;background:none;font-size:13px;color:#1d2129;outline:none;}
.ac__input::placeholder{color:#94A3B8;}

.ac__qlist{flex:1;overflow-y:auto;display:flex;flex-direction:column;gap:8px;}
.ac__qcard{display:flex;align-items:flex-start;gap:10px;padding:14px;background:#FFFFFF;border-radius:14px;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;position:relative;overflow:hidden;}
.ac__qcard:hover{border-color:#4F7BFF;box-shadow:0 4px 16px rgba(0,0,0,.06);}
.ac__qcard--active{border-color:#4F7BFF;box-shadow:0 4px 16px rgba(79,123,255,.1);}
.ac__qbar{position:absolute;left:0;top:0;bottom:0;width:3px;}
.ac__qcard--high .ac__qbar{background:#FF5C6C;}
.ac__qavatar{width:40px;height:40px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:15px;font-weight:700;flex-shrink:0;}
.ac__qbody{flex:1;min-width:0;}
.ac__qtitle{font-size:14px;font-weight:600;color:#1d2129;margin-bottom:4px;}
.ac__qmeta{font-size:11px;color:#94A3B8;margin-bottom:6px;}
.ac__qtags{display:flex;gap:4px;flex-wrap:wrap;}
.ac__qtag{font-size:10px;padding:2px 8px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.ac__qchip{font-size:10px;font-weight:600;padding:3px 8px;border-radius:20px;flex-shrink:0;}
.ac__qchip--pending{background:#FFF8ED;color:#F6A623;}
.ac__qchip--done{background:#EAFBF1;color:#24C26A;}

.ac__center-hd{margin-bottom:16px;}
.ac__center-hd h3{font-size:18px;font-weight:700;color:#1d2129;margin-bottom:6px;}
.ac__center-meta{font-size:13px;color:#64748B;display:flex;align-items:center;gap:6px;}
.ac__avatar-sm{width:24px;height:24px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:11px;font-weight:700;}
.ac__bubble{display:flex;gap:12px;padding:16px;background:#F8FAFC;border-radius:14px;margin-bottom:14px;color:#475569;font-size:14px;line-height:1.6;}
.ac__ai-card{background:linear-gradient(135deg,#EEF2FF,#F5F3FF);border-radius:14px;padding:14px;margin-bottom:14px;}
.ac__ai-hd{display:flex;align-items:center;gap:6px;font-size:13px;font-weight:700;color:#4F7BFF;margin-bottom:8px;}
.ac__ai-card p{font-size:12px;color:#475569;line-height:1.5;margin-bottom:3px;}
.ac__center-actions{display:flex;gap:10px;padding-top:14px;border-top:1px solid #EEF2F7;margin-top:auto;}

.ac__btn-outline,.ac__btn-primary{display:inline-flex;align-items:center;gap:6px;padding:10px 16px;border-radius:12px;font-size:13px;font-weight:500;cursor:pointer;transition:all 200ms ease;}
.ac__btn-outline{background:#FFFFFF;border:1px solid #EEF2F7;color:#4F7BFF;}
.ac__btn-outline:hover{background:#EEF2FF;}
.ac__btn-primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;}
.ac__btn-primary:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}

.ac__aw-card{background:#FFFFFF;border-radius:14px;border:1px solid #EEF2F7;padding:14px;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.ac__aw-hd{display:flex;align-items:center;gap:6px;font-size:13px;font-weight:700;color:#1d2129;margin-bottom:8px;}
.ac__aw-text{font-size:12px;color:#475569;line-height:1.5;}
.ac__aw-res{display:flex;gap:8px;margin-bottom:8px;}
.ac__aw-res-icon{width:28px;height:28px;border-radius:8px;background:#F8FAFC;display:flex;align-items:center;justify-content:center;color:#6D5EF9;flex-shrink:0;}
.ac__aw-res-t{font-size:12px;font-weight:600;color:#1d2129;}.ac__aw-res-d{font-size:10px;color:#94A3B8;}

.ac__hcard{display:flex;align-items:center;gap:10px;padding:12px 14px;background:#FFFFFF;border-radius:14px;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.ac__hcard:hover{border-color:#4F7BFF;}
.ac__hcard--active{border-color:#4F7BFF;box-shadow:0 4px 12px rgba(79,123,255,.1);}
.ac__havatar{width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:700;flex-shrink:0;}
.ac__hbody{flex:1;}.ac__hname{font-size:13px;font-weight:600;color:#1d2129;}.ac__hmeta{font-size:11px;color:#94A3B8;}
.ac__hscore{font-size:12px;font-weight:600;color:#F6A623;flex-shrink:0;}
.ac__hscore--done{color:#24C26A;}

.ac__hw-section{margin-bottom:12px;font-size:13px;color:#475569;}
.ac__hw-section strong{color:#1d2129;}
.ac__hw-answer{background:#FFF8ED;padding:12px;border-radius:10px;margin-top:6px;font-family:monospace;font-size:13px;}
.ac__hw-correct{background:#EAFBF1;padding:12px;border-radius:10px;margin-top:6px;font-family:monospace;font-size:13px;}
.ac__grade-num{font-size:36px;font-weight:700;color:#24C26A;}
.ac__grade-num span{font-size:14px;color:#94A3B8;}
.ac__deduct{font-size:12px;color:#475569;padding:4px 0;border-bottom:1px solid #F8FAFC;}
.ac__right-actions{display:flex;gap:8px;}

.ac__exam-stats{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;margin-bottom:12px;}
.ac__exam-stat{background:#FFFFFF;border-radius:12px;padding:12px;text-align:center;border:1px solid #EEF2F7;display:flex;flex-direction:column;gap:2px;}
.ac__exam-stat-num{font-size:24px;font-weight:700;color:#1d2129;}
.ac__exam-stat span:last-child{font-size:11px;color:#94A3B8;}
.ac__exam-weak{font-size:12px;color:#475569;margin-bottom:8px;display:flex;flex-wrap:wrap;align-items:center;gap:6px;}
.ac__exam-tag{font-size:10px;padding:2px 8px;border-radius:20px;background:#FFF0F2;color:#FF5C6C;}

.ac__wiz-steps{display:flex;gap:0;margin-bottom:20px;}
.ac__wiz-step{flex:1;display:flex;align-items:center;gap:8px;padding:8px;opacity:.4;transition:opacity 200ms ease;}
.ac__wiz-step--active,.ac__wiz-step--done{opacity:1;}
.ac__wiz-num{width:28px;height:28px;border-radius:50%;background:#EEF2F7;display:flex;align-items:center;justify-content:center;font-size:12px;font-weight:700;}
.ac__wiz-step--active .ac__wiz-num{background:#4F7BFF;color:#fff;}
.ac__wiz-step--done .ac__wiz-num{background:#24C26A;color:#fff;}
.ac__wiz-label{font-size:13px;font-weight:600;color:#1d2129;}
.ac__wiz-body{background:#FFFFFF;border-radius:16px;padding:20px;border:1px solid #EEF2F7;min-height:300px;}
.ac__wiz-field{margin-bottom:14px;}
.ac__wiz-field label{display:block;font-size:12px;font-weight:600;color:#64748B;margin-bottom:4px;}
.ac__wiz-input{width:100%;padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;}
.ac__wiz-input:focus{border-color:#4F7BFF;}
.ac__wiz-split{display:flex;gap:16px;}
.ac__wiz-left,.ac__wiz-right{flex:1;}.ac__wiz-left h4,.ac__wiz-right h4{font-size:14px;font-weight:600;margin-bottom:8px;}
.ac__wiz-q{padding:8px 12px;background:#F8FAFC;border-radius:8px;margin-bottom:4px;font-size:12px;cursor:pointer;}
.ac__wiz-q:hover{background:#EEF2FF;}
.ac__wiz-empty{color:#94A3B8;font-size:13px;text-align:center;padding:20px;}
.ac__wiz-actions{display:flex;gap:10px;justify-content:flex-end;margin-top:16px;}
@media(max-width:1200px){.ac__stats{grid-template-columns:repeat(3,1fr)}.ac__body{flex-direction:column}.ac__left,.ac__center,.ac__right{width:100%}}
</style>
