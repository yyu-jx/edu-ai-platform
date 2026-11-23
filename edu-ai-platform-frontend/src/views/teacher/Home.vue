<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { get } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import { useTeacherName } from '@/composables/useTeacherName'
import { Sparkles, Target, ChevronRight, Users, AlertTriangle } from '@lucide/vue'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'

const router = useRouter()
const authStore = useAuthStore()
const { teacherName } = useTeacherName()

// --- 重点关注学生（GET /course/overview，无 mock）---
const focusStudents = ref([])

async function load() {
  try {
    const uid = authStore.userId ?? 1
    const [over, advice, tasks, classes] = await Promise.allSettled([
      get('/course/overview', { teacherId: uid }),
      get('/ai/suggestions/teacher', { teacherId: uid }),
      get('/task/teacher', { teacherId: uid }),
      get('/course/class-overview', { teacherId: uid }),
    ])
    const overData = over.status === 'fulfilled' ? over.value : []
    focusStudents.value = (Array.isArray(overData) ? overData : []).map(c => ({
      name: c.courseName || '课程',
      mastery: Math.round(c.avgProgress || 0),
      avatarColor: (c.avgProgress == null || c.avgProgress < 50) ? '#FF5C6C' : (c.avgProgress < 70 ? '#F6A623' : '#4F7BFF'),
      issue: c.weakestKnowledge ? `薄弱知识点：${c.weakestKnowledge}` : '暂无薄弱知识点',
      reason: `均分 ${Math.min(100, Math.round(c.avgScoreRate || 0))} · 提交率 ${Math.min(100, Math.round(c.avgSubmitRate || 0))}%`,
    }))
    const adviceText = advice.status === 'fulfilled' ? advice.value : ''
    aiTeachAdvice.value = adviceText ? [{ title: 'AI 教学建议', reason: adviceText, plan: '', tag: 'AI', color: '#4F7BFF' }] : []

    // 任务列表
    if (tasks.status === 'fulfilled') {
      taskList.value = (Array.isArray(tasks.value) ? tasks.value : []).map(t => ({
        id: t.taskId,
        title: t.title,
        course: t.courseName,
        submitted: t.submittedCount ?? 0,
        total: t.totalStudents ?? 0,
        pending: t.pendingCount ?? 0,
        graded: t.gradedCount ?? 0,
        due: t.deadline ? String(t.deadline).replace('T', ' ').slice(0, 10) : '',
      }))
    }

    // 班级学情总览
    if (classes.status === 'fulfilled') {
      classOverview.value = (Array.isArray(classes.value) ? classes.value : []).map(c => ({
        name: c.className,
        students: c.studentCount ?? 0,
        avgProgress: Math.round(Number(c.avgProgress) || 0),
        avgScore: Math.round(Number(c.avgScore) || 0),
        submitRate: Math.round(Number(c.submitRate) || 0),
        weakPoints: Array.isArray(c.weakPoints) ? c.weakPoints : [],
      }))
    }
  } catch (e) {
    console.error('[Home] 课程学情加载失败:', e)
  }
}

onMounted(load)

// --- 任务列表（GET /task/teacher）---
const taskList = ref([])

// --- 班级学情总览（GET /course/class-overview）---
const classOverview = ref([])

// --- AI教学建议（GET /ai/suggestions/teacher）---
const aiTeachAdvice = ref([])
</script>

<template>
  <div class="th">
    <!-- ═══ 1. AI教学助手 Hero ═══ -->
    <div class="th__hero">
      <div class="th__hero-glow"/>
      <div class="th__hero-left">
        <div class="th__hero-eyebrow"><Sparkles :size="16"/> AI Teaching Assistant</div>
        <h1>AI正在帮助您优化教学</h1>
        <p class="th__hero-greet">{{ teacherName }}，您好</p>
        <div class="th__hero-summary">
          <span class="th__hero-summary-icon"><Sparkles :size="16"/></span>
          <div v-if="aiTeachAdvice.length" class="th__hero-summary-body">
            <MarkdownContent :content="aiTeachAdvice[0].reason" />
            <AiGeneratedNotice/>
          </div>
          <span v-else class="th__hero-summary-body">暂无 AI 教学建议，请先完善课程与学情数据</span>
        </div>
      </div>
      <div class="th__hero-right">
        <div class="th__ai-orb">
          <div class="th__ai-orb-glow"/>
          <Sparkles :size="32"/>
        </div>
        <div class="th__ai-rings">
          <div class="th__ai-ring" v-for="i in 3" :key="i" :style="{animationDelay:i*0.3+'s'}"/>
        </div>
        <span class="th__ai-label">AI 持续运行中</span>
      </div>
    </div>

    <!-- ═══ 核心区：班级学情总览 / 课程学情总览 / 任务列表 三卡片并列 ═══ -->
    <div class="th__grid">
      <!-- Module 1: 任务列表 -->
      <div class="th__card">
        <div class="th__card-hd">
          <span class="th__card-hd-icon" style="background:rgba(79,123,255,.08);color:#4F7BFF"><Target :size="18"/></span>
          <h3>任务列表</h3>
        </div>
        <div class="th__tasks">
          <div v-for="t in taskList" :key="t.id" class="th__task-item">
            <div class="th__task-top">
              <strong>{{ t.title }}</strong>
              <span class="th__task-due">{{ t.due }}</span>
            </div>
            <div class="th__task-meta">
              <span>{{ t.course }}</span>
            </div>
            <div class="th__task-stats">
              <span class="th__task-stat"><strong>{{ t.submitted }}</strong>/{{ t.total }} 已提交</span>
              <span class="th__task-stat th__task-stat--pending">{{ t.pending }} 待批改</span>
              <span class="th__task-stat th__task-stat--done">{{ t.graded }} 已批改</span>
            </div>
            <div class="th__task-bar"><div class="th__task-bar-fill" :style="{width:(t.graded/t.total*100)+'%'}"/></div>
            <button class="th__task-btn" @click="router.push('/teacher/grading/' + t.id)">进入批改 <ChevronRight :size="12"/></button>
          </div>
        </div>
      </div>

      <!-- Module 2: 重点关注学生 -->
      <div class="th__card">
        <div class="th__card-hd">
          <span class="th__card-hd-icon" style="background:rgba(255,92,108,.08);color:#FF5C6C"><AlertTriangle :size="18"/></span>
          <h3>课程学情总览</h3>
        </div>
        <div class="th__focus">
          <div v-for="s in focusStudents" :key="s.name" class="th__focus-card">
            <div class="th__focus-top">
              <span class="th__focus-avatar" :style="{background:s.avatarColor}">{{ s.name.charAt(0) }}</span>
              <div class="th__focus-info">
                <strong>{{ s.name }}</strong>
                <span>课程进度 {{ s.mastery }}%</span>
              </div>
            </div>
            <div class="th__focus-body">
              <div class="th__focus-row"><span class="th__focus-label">问题</span><span>{{ s.issue }}</span></div>
              <div class="th__focus-row"><span class="th__focus-label">原因</span><span>{{ s.reason }}</span></div>
            </div>
          </div>
          <div v-if="!focusStudents.length" class="th__focus-empty">暂无课程学情数据</div>
        </div>
      </div>

      <!-- Module 3: 班级学情总览 -->
      <div class="th__card">
        <div class="th__card-hd">
          <span class="th__card-hd-icon" style="background:rgba(109,94,249,.08);color:#6D5EF9"><Users :size="18"/></span>
          <h3>班级学情总览</h3>
        </div>
        <div class="th__classes-overview">
          <div v-for="c in classOverview" :key="c.name" class="th__class-row">
            <div class="th__class-row-hd">
              <strong>{{ c.name }}</strong>
              <span>{{ c.students }}人</span>
            </div>
            <div class="th__class-row-stats">
              <span>均进 {{ c.avgProgress }}%</span>
              <span>均分 {{ c.avgScore }}</span>
              <span>提交 {{ c.submitRate }}%</span>
            </div>
            <div class="th__class-row-weak">
              <span class="th__class-row-weak-label">薄弱：</span>
              <span v-for="w in c.weakPoints" :key="w" class="th__class-row-weak-tag">{{ w }}</span>
            </div>
          </div>
        </div>
      </div>

    </div>

  </div>
</template>

<style scoped>
.th{display:flex;flex-direction:column;gap:12px;max-width:1440px;margin:0 auto;width:100%;height:100%;overflow:hidden;}

/* ═══ 1. Hero ═══ */
.th__hero{position:relative;display:flex;align-items:center;justify-content:space-between;padding:28px 36px;background:linear-gradient(135deg,rgba(238,242,255,.9),rgba(245,243,255,.9));border-radius:24px;border:1px solid rgba(223,232,255,.8);gap:32px;flex-shrink:0;backdrop-filter:blur(20px);overflow:hidden;}
.th__hero-glow{position:absolute;top:-80px;right:-40px;width:240px;height:240px;border-radius:50%;background:radial-gradient(circle,rgba(79,123,255,.12),transparent 70%);pointer-events:none;}
.th__hero-left{flex:1;min-width:0;position:relative;z-index:1;}
.th__hero-eyebrow{display:inline-flex;align-items:center;gap:6px;font-size:13px;font-weight:600;color:#4F7BFF;letter-spacing:.5px;margin-bottom:8px;}
.th__hero-left h1{font-size:32px;font-weight:700;color:#1d2129;line-height:1.15;margin-bottom:6px;letter-spacing:-.5px;}
.th__hero-greet{font-size:18px;color:#64748B;margin-bottom:16px;}
.th__hero-summary{display:flex;align-items:flex-start;gap:10px;padding:14px 18px;background:rgba(255,255,255,.75);border-radius:14px;font-size:15px;color:#475569;line-height:1.55;margin-bottom:16px;backdrop-filter:blur(10px);border:1px solid rgba(255,255,255,.8);}
.th__hero-summary-icon{flex-shrink:0;margin-top:1px;}
.th__hero-summary strong{color:#4F7BFF;font-weight:600;}
.th__hero-summary-body{flex:1;min-width:0;max-height:260px;overflow-y:auto;font-size:14px;}
.th__hero-summary-body :deep(p){margin:6px 0;}
.th__hero-summary-body :deep(h3){margin:12px 0 4px;font-size:15px;color:#1d2129;}
.th__hero-summary-body :deep(h4){margin:10px 0 3px;font-size:14px;color:#1d2129;}
.th__hero-summary-body :deep(ul),.th__hero-summary-body :deep(ol){margin:4px 0;padding-left:22px;}
.th__hero-summary-body :deep(li){margin:3px 0;}
.th__hero-summary-body :deep(blockquote){margin:8px 0;padding:6px 12px;background:#F5F8FF;border-left:3px solid #4F7BFF;border-radius:0 6px 6px 0;color:#64748B;}
.th__hero-summary-body :deep(code){background:#EEF2FF;color:#4F7BFF;padding:1px 5px;border-radius:4px;font-size:13px;}
.th__hero-right{position:relative;z-index:1;display:flex;flex-direction:column;align-items:center;gap:16px;flex-shrink:0;}
.th__ai-orb{position:relative;width:100px;height:100px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#A78BFA);color:#fff;display:flex;align-items:center;justify-content:center;box-shadow:0 0 60px rgba(79,123,255,.3);}
.th__ai-orb-glow{position:absolute;inset:-10px;border-radius:50%;background:radial-gradient(circle,rgba(79,123,255,.2),transparent 70%);animation:orb-glow 3s ease-in-out infinite;}
@keyframes orb-glow{0%,100%{transform:scale(1);opacity:.5}50%{transform:scale(1.15);opacity:.8}}
.th__ai-rings{position:absolute;inset:-30px;}
.th__ai-ring{position:absolute;inset:0;border-radius:50%;border:1px solid rgba(79,123,255,.1);animation:ring-expand 2.4s ease-out infinite;}
@keyframes ring-expand{0%{transform:scale(.8);opacity:.6}100%{transform:scale(1.3);opacity:0}}
.th__ai-label{font-size:12px;color:#94A3B8;font-weight:500;letter-spacing:.3px;}

/* ═══ Card Shared ═══ */
.th__card{background:rgba(255,255,255,.75);border-radius:20px;border:1px solid rgba(238,242,247,.8);padding:20px 22px;display:flex;flex-direction:column;overflow:hidden;min-height:0;min-width:0;backdrop-filter:blur(10px);}
.th__card--advice{background:rgba(252,250,255,.8);border-color:rgba(238,231,255,.8);}
.th__card-hd{display:flex;align-items:center;gap:10px;margin-bottom:14px;flex-shrink:0;}
.th__card-hd h3{font-size:17px;font-weight:700;color:#1d2129;flex:1;}
.th__card-hd-icon{width:34px;height:34px;border-radius:10px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}

/* ═══ 三卡片并列 Grid（班级学情总览 / 课程学情总览 / 任务列表）═══ */
.th__grid{display:grid;grid-template-columns:repeat(3,1fr);grid-template-rows:1fr;gap:10px;flex:1;min-height:0;}
/* 视觉顺序：班级学情总览 → 课程学情总览 → 任务列表（DOM 顺序为任务/课程/班级，用 order 调整） */
.th__grid>.th__card:nth-child(3){order:1}
.th__grid>.th__card:nth-child(2){order:2}
.th__grid>.th__card:nth-child(1){order:3}

/* --- Module 1: 任务列表 --- */
.th__tasks{display:flex;flex-direction:column;gap:10px;flex:1;overflow-y:auto;min-height:0;}
.th__task-item{padding:14px 16px;border-radius:14px;background:rgba(248,250,252,.8);border:1px solid rgba(238,242,247,.6);}
.th__task-top{display:flex;align-items:center;justify-content:space-between;margin-bottom:4px;}
.th__task-top strong{font-size:14px;color:#1d2129;}
.th__task-due{font-size:11px;color:var(--color-text-tertiary);}
.th__task-meta{font-size:11px;color:var(--color-text-tertiary);margin-bottom:8px;}
.th__task-stats{display:flex;gap:14px;font-size:12px;margin-bottom:8px;}
.th__task-stat{color:var(--color-text-secondary);}.th__task-stat strong{color:var(--color-text);}
.th__task-stat--pending{color:#F6A623;font-weight:600;}.th__task-stat--done{color:#24C26A;font-weight:600;}
.th__task-bar{height:6px;background:#EEF2F7;border-radius:3px;overflow:hidden;margin-bottom:10px;}
.th__task-bar-fill{height:100%;border-radius:3px;background:var(--color-primary-gradient);transition:width .6s ease;}
.th__task-btn{display:inline-flex;align-items:center;gap:4px;font-size:12px;font-weight:600;color:var(--color-primary);cursor:pointer;padding:4px 0;transition:gap 200ms ease;}
.th__task-btn:hover{gap:8px;}

/* --- Module 2: 重点关注学生 --- */
.th__focus{display:flex;flex-direction:column;gap:8px;flex:1;overflow-y:auto;min-height:0;}
.th__focus-card{padding:12px 14px;border-radius:12px;background:rgba(248,250,252,.8);border:1px solid rgba(238,242,247,.6);}
.th__focus-top{display:flex;align-items:center;gap:10px;margin-bottom:8px;}
.th__focus-avatar{width:32px;height:32px;border-radius:50%;color:#fff;display:flex;align-items:center;justify-content:center;font-size:13px;font-weight:700;flex-shrink:0;}
.th__focus-info strong{display:block;font-size:13px;color:#1d2129;line-height:1.3;}
.th__focus-info span{font-size:11px;color:#94A3B8;}
.th__focus-body{display:flex;flex-direction:column;gap:4px;}
.th__focus-row{display:flex;gap:6px;font-size:12px;color:#64748B;line-height:1.4;}
.th__focus-label{font-size:11px;font-weight:600;color:#94A3B8;flex-shrink:0;min-width:36px;}

/* --- Module 3: 班级学情总览 --- */
.th__classes-overview{display:flex;flex-direction:column;gap:10px;flex:1;overflow-y:auto;min-height:0;}
.th__class-row{padding:12px 14px;border-radius:12px;background:rgba(248,250,252,.8);border:1px solid rgba(238,242,247,.6);}
.th__class-row-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:6px;}
.th__class-row-hd strong{font-size:14px;color:#1d2129;}.th__class-row-hd span{font-size:11px;color:var(--color-text-tertiary);}
.th__class-row-stats{display:flex;gap:12px;font-size:12px;color:var(--color-text-secondary);margin-bottom:6px;}
.th__class-row-weak{display:flex;align-items:center;gap:6px;flex-wrap:wrap;}
.th__class-row-weak-label{font-size:11px;color:var(--color-text-tertiary);}
.th__class-row-weak-tag{font-size:10px;padding:2px 8px;border-radius:8px;background:#FFF8ED;color:#D97706;}

/* --- Module 4: Advice --- */
.th__advices{display:flex;flex-direction:column;gap:8px;flex:1;overflow-y:auto;min-height:0;}
.th__advice{padding:0 0 12px 0;border-bottom:1px solid rgba(238,242,247,.5);}
.th__advice:last-child{border-bottom:none;padding-bottom:0;}
.th__advice-top{display:flex;gap:10px;margin-bottom:6px;}
.th__advice-bar{width:4px;border-radius:2px;flex-shrink:0;}
.th__advice-hd{flex:1;display:flex;align-items:center;justify-content:space-between;gap:8px;}
.th__advice-hd strong{font-size:15px;color:#1d2129;}
.th__advice-tag{font-size:11px;font-weight:600;padding:3px 10px;border-radius:10px;flex-shrink:0;}
.th__advice-row{display:flex;gap:8px;font-size:13px;color:#64748B;line-height:1.5;margin-bottom:3px;padding-left:14px;}
.th__advice-lbl{font-size:12px;font-weight:600;color:#94A3B8;flex-shrink:0;min-width:28px;}
.th__advice-empty{color:#94A3B8;font-size:13px;text-align:center;padding:24px 0;}

@media(max-width:1280px){.th__grid{grid-template-columns:1fr}}
@media(max-width:768px){.th__hero{flex-direction:column;text-align:center}.th__hero-right{order:-1}}
</style>
