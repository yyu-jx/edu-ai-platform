<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { apiFetch } from '@/api/apiFetch'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
import { Search, Clock, CheckCircle2, ChevronRight, Eye } from '@lucide/vue'

const authStore = useAuthStore()
const API_BASE = '/api'

const activeFilter = ref('all')
const searchText = ref('')

/* 任务列表 — GET /task（Page<TaskList>） */
const tasks = ref([])
const stats = ref({ todo: 0, done: 0 })

/** 后端状态 → 前端状态：passed→graded, submitted→submitted, taskStatus upcoming→upcoming, 其余→pending */
function mapTaskStatus(submit, task) {
  if (submit === 'passed') return 'graded'
  if (submit === 'submitted') return 'submitted'
  if (task === 'upcoming') return 'upcoming'
  return 'pending'
}

async function fetchTasks() {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/task?userId=${uid}&pageNum=1&pageSize=50`)
    const raw = json.code === 1 ? (json.data?.content || json.data || []) : []
    const list = (Array.isArray(raw) ? raw : []).map(t => ({
      id: t.taskId,
      title: t.title || '学习任务',
      course: t.courseName || '课程',
      count: 0,
      deadline: t.deadline ? String(t.deadline).replace('T', ' ').slice(0, 16) : '未设置',
      status: mapTaskStatus(t.submitStatus, t.taskStatus),
    }))
    tasks.value = list
    stats.value = {
      ...stats.value,
      todo: list.filter(x => x.status === 'pending' || x.status === 'upcoming').length,
      done: list.filter(x => x.status === 'graded' || x.status === 'submitted').length,
    }
  } catch (e) {
    console.error('[Homework] 任务列表加载失败:', e)
  }
}

onMounted(fetchTasks)

/** 跳转答题页（TaskDo） */
function goTask(t) {
  router.push('/student/task/' + t.id)
}

</script>

<template>
  <div class="sh">
    <!-- Stats -->
    <div class="sh__stats">
      <div class="sh__stat"><span class="sh__stat-icon" style="background:#F6A62314;color:#F6A623"><Clock :size="20"/></span><div class="sh__stat-val">{{ stats.todo }}<span class="sh__suf">项</span></div><div class="sh__stat-label">待完成任务</div><div class="sh__stat-sub">来自真实任务列表</div></div>
      <div class="sh__stat"><span class="sh__stat-icon" style="background:#24C26A14;color:#24C26A"><CheckCircle2 :size="20"/></span><div class="sh__stat-val">{{ stats.done }}<span class="sh__suf">项</span></div><div class="sh__stat-label">已完成任务</div><div class="sh__stat-sub">已批改+已提交</div></div>
    </div>

    <!-- 任务列表 -->
    <div class="sh__card">
      <div class="sh__bar">
        <div class="sh__search"><Search :size="15" color="#94A3B8"/><input v-model="searchText" placeholder="搜索任务..." class="sh__search-input"/></div>
        <div class="sh__filters">
          <button v-for="f in ['全部','待完成','已提交','已批改','高等数学A','数据结构']" :key="f" class="sh__filter" :class="{'sh__filter--active':activeFilter===f}" @click="activeFilter=f">{{ f }}</button>
        </div>
      </div>
      <div class="sh__task-list">
        <div v-if="!tasks.length" class="sh__empty">📭 暂无任务，等待老师布置吧</div>
        <div v-for="t in tasks" :key="t.id" class="sh__task">
          <span class="sh__task-dot" :class="{'sh__task-dot--pending':t.status==='pending','sh__task-dot--graded':t.status==='graded'||t.status==='submitted','sh__task-dot--upcoming':t.status==='upcoming'}"/>
          <div class="sh__task-body">
            <div class="sh__task-title">{{ t.title }}</div>
            <div class="sh__task-meta">{{ t.course }} · {{ t.count>0?t.count+'题 · ':'' }}{{ t.deadline }}</div>
          </div>
          <span class="sh__task-tag" :class="`sh__task-tag--${t.status}`">{{ t.status==='pending'?'🟡待提交':t.status==='upcoming'?'🔵待参加':t.status==='graded'?'🟢已批改':'📤已提交' }}</span>
          <button v-if="t.status==='pending'" class="sh__task-btn" @click="goTask(t)">去完成 <ChevronRight :size="12"/></button>
          <button v-if="t.status==='upcoming'" class="sh__task-btn sh__task-btn--outline" @click="goTask(t)">查看详情</button>
          <button v-if="t.status==='graded'||t.status==='submitted'" class="sh__task-btn sh__task-btn--outline" @click="goTask(t)"><Eye :size="12"/> 查看</button>
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped>
.sh{display:flex;flex-direction:column;gap:20px;max-width:1200px;margin:0 auto;width:100%;padding-bottom:60px;}

.sh__stats{display:grid;grid-template-columns:repeat(2,1fr);gap:16px;}
.sh__stat{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:18px 20px;box-shadow:0 8px 30px rgba(15,23,42,.05);display:flex;align-items:flex-start;gap:12px;transition:all 250ms ease;}
.sh__stat:hover{transform:translateY(-4px);box-shadow:0 16px 40px rgba(15,23,42,.1);}
.sh__stat-icon{width:40px;height:40px;border-radius:12px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.sh__stat-val{font-size:26px;font-weight:700;color:#1d2129;white-space:nowrap;}.sh__suf{font-size:14px;color:#94A3B8;white-space:nowrap;}
.sh__stat-label{font-size:13px;color:#64748B;}.sh__stat-sub{font-size:11px;color:#94A3B8;}

.sh__tabs{display:flex;position:relative;gap:0;background:#F1F5F9;border-radius:14px;padding:4px;width:fit-content;}
.sh__tab{position:relative;z-index:1;padding:10px 22px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 300ms ease;}
.sh__tab--active{color:#1d2129;font-weight:600;}
.sh__tab-slider{position:absolute;top:4px;left:0;height:calc(100% - 8px);background:#FFFFFF;border-radius:11px;box-shadow:0 1px 3px rgba(0,0,0,.08);transition:transform 300ms cubic-bezier(.23,1,.32,1);}

.sh__card{background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;padding:24px;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.sh__bar{display:flex;align-items:center;gap:12px;margin-bottom:16px;flex-wrap:wrap;}
.sh__search{display:flex;align-items:center;gap:8px;padding:8px 14px;border-radius:12px;background:#F8FAFC;border:1px solid #EEF2F7;width:260px;}
.sh__search-input{flex:1;border:none;background:none;font-size:13px;outline:none;}.sh__search-input::placeholder{color:#CBD5E1;}
.sh__filters{display:flex;gap:6px;flex-wrap:wrap;}
.sh__filter{padding:6px 14px;border-radius:20px;font-size:12px;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.sh__filter:hover{background:#EEF2FF;color:#4F7BFF;}.sh__filter--active{background:#4F7BFF;color:#FFFFFF;border-color:#4F7BFF;}

.sh__task-list{display:flex;flex-direction:column;gap:4px;}
.sh__empty{padding:40px 0;text-align:center;font-size:13px;color:#94A3B8;}
.sh__task{display:flex;align-items:center;gap:10px;padding:14px 0;border-bottom:1px solid #F1F5F9;}
.sh__task-dot{width:6px;height:6px;border-radius:50%;flex-shrink:0;}
.sh__task-dot--pending{background:#F6A623;}.sh__task-dot--graded,.sh__task-dot--submitted{background:#24C26A;}.sh__task-dot--upcoming{background:#4F7BFF;}
.sh__task-body{flex:1;min-width:0;}
.sh__task-title{font-size:14px;font-weight:600;color:#1d2129;}.sh__task-meta{font-size:12px;color:#94A3B8;}
.sh__task-tag{font-size:11px;font-weight:500;flex-shrink:0;}
.sh__task-btn{display:inline-flex;align-items:center;gap:3px;padding:5px 12px;border-radius:8px;font-size:12px;font-weight:500;background:#EEF2FF;color:#4F7BFF;cursor:pointer;transition:all 200ms ease;}
.sh__task-btn:hover{background:#4F7BFF;color:#fff;}
.sh__task-btn--outline{background:#FFFFFF;border:1px solid #EEF2F7;color:#64748B;}
.sh__task-btn--outline:hover{background:#F8FAFC;color:#4F7BFF;}

/* Ask */
.sh__ask{display:flex;gap:20px;align-items:flex-start;}
.sh__right-cards{width:300px;display:flex;flex-direction:column;gap:16px;flex-shrink:0;}
.sh__form{display:flex;flex-direction:column;gap:12px;}
.sh__form-row{display:flex;gap:12px;}
.sh__select{flex:1;padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;background:#FFFFFF;}
.sh__select:focus{border-color:#4F7BFF;}
.sh__input{padding:10px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;}
.sh__input:focus{border-color:#4F7BFF;}
.sh__textarea{padding:12px 14px;border-radius:10px;border:1px solid #EEF2F7;font-size:13px;outline:none;resize:vertical;}
.sh__textarea:focus{border-color:#4F7BFF;}
.sh__form-actions{display:flex;align-items:center;justify-content:space-between;}
.sh__form-actions > div{display:flex;gap:8px;}
.sh__upload-btn{display:inline-flex;align-items:center;gap:5px;padding:8px 14px;border-radius:8px;font-size:12px;color:#64748B;border:1px dashed #CBD5E1;cursor:pointer;transition:all 200ms ease;}
.sh__upload-btn:hover{border-color:#4F7BFF;color:#4F7BFF;}
.sh__ai-btn{display:inline-flex;align-items:center;gap:5px;padding:8px 14px;border-radius:8px;font-size:12px;color:#4F7BFF;background:#EEF2FF;cursor:pointer;transition:all 200ms ease;}
.sh__ai-btn:hover{background:#4F7BFF;color:#fff;}
.sh__submit-btn{display:inline-flex;align-items:center;gap:5px;padding:8px 18px;border-radius:8px;font-size:12px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;cursor:pointer;transition:all 200ms ease;}
.sh__submit-btn:hover{box-shadow:0 4px 12px rgba(79,123,255,.3);}
.sh__tips{font-size:13px;color:#64748B;line-height:1.8;padding-left:16px;}
.sh__card h3{font-size:15px;font-weight:700;color:#1d2129;margin-bottom:12px;display:flex;align-items:center;gap:6px;}
.sh__template{padding:8px 12px;background:#F8FAFC;border-radius:8px;font-size:12px;color:#64748B;cursor:pointer;transition:all 200ms ease;margin-bottom:6px;}
.sh__template:hover{background:#EEF2FF;color:#4F7BFF;}

/* My Questions */
.sh__qlist{display:flex;flex-direction:column;gap:4px;}
.sh__qitem{display:flex;align-items:center;gap:12px;padding:14px 0;border-bottom:1px solid #F1F5F9;cursor:pointer;transition:all 200ms ease;}
.sh__qitem:hover{background:#F8FAFC;margin:0 -24px;padding:14px 24px;}
.sh__qdot{width:6px;height:6px;border-radius:50%;flex-shrink:0;}
.sh__qdot--pending{background:#F6A623;}.sh__qdot--answered{background:#4F7BFF;}.sh__qdot--solved{background:#24C26A;}
.sh__qbody{flex:1;min-width:0;}
.sh__qtitle{font-size:14px;font-weight:600;color:#1d2129;}.sh__qsummary{font-size:12px;color:#64748B;display:-webkit-box;-webkit-line-clamp:1;-webkit-box-orient:vertical;overflow:hidden;}.sh__qmeta{font-size:11px;color:#94A3B8;}
.sh__qtag{font-size:11px;font-weight:500;flex-shrink:0;}
@media(max-width:900px){.sh__ask{flex-direction:column}.sh__right-cards{width:100%}.sh__stats{grid-template-columns:repeat(2,1fr)}}
</style>
