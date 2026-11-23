<script setup>
import { ref, computed, onMounted } from 'vue'
import { get, post } from '@/api/request'
import { useAuthStore } from '@/stores/auth'
import { MessageSquare, FileSearch, FileText, ClipboardList, Sparkles, X, Plus } from '@lucide/vue'

const authStore = useAuthStore()


const questions = [
  { id:'q1', studentName:'张明', className:'计科2101班', title:'重积分变量替换中dxdy的转换关系', summary:'在极坐标变换中，为什么dxdy要变成rdrdθ？雅可比行列式的几何意义不太清楚。', tags:['重积分','变量替换'], priority:'high', status:'pending', time:'10分钟前' },
  { id:'q2', studentName:'李华', className:'计科2101班', title:'二重积分交换积分次序的上下限确定', summary:'交换积分次序时，如何确定新的积分上下限？画图方法不太理解。', tags:['重积分','积分次序'], priority:'medium', status:'pending', time:'25分钟前' },
  { id:'q3', studentName:'王芳', className:'计科2102班', title:'球坐标变换中参数范围问题', summary:'三重积分球坐标变换时老是搞混φ和θ的范围，不同题目范围不一样。', tags:['重积分','球坐标'], priority:'medium', status:'pending', time:'1小时前' },
  { id:'q4', studentName:'陈伟', className:'计科2102班', title:'定积分与不定积分的几何区别', summary:'已解决，感谢老师上次的详细解答，现在对定积分理解更深了。', tags:['积分基础'], priority:'low', status:'answered', time:'3小时前' },
  { id:'q5', studentName:'刘洋', className:'计科2101班', title:'重积分应用题中如何建立积分模型', summary:'碰到应用题不知道怎么设积分变量和积分区域，计算会做但建模困难。', tags:['重积分','应用'], priority:'high', status:'pending', time:'2小时前' },
]

const activeTab = ref('questions')
const searchText = ref('')
const activeFilter = ref('all')

// ═══ 布置任务（POST /task）═══
const showTaskModal = ref(false)
const courses = ref([])
const savingTask = ref(false)
const taskMsg = ref('')
const newTask = ref({ title: '', type: 'homework', totalScore: 100, deadline: '', status: 'published', courseId: null, description: '' })
const TYPE_TEXT = { homework: '作业', exam: '考试', qna: '问答' }

async function loadCourses() {
  try {
    const list = await get('/course/list', { userId: authStore.userId ?? 1 })
    courses.value = Array.isArray(list) ? list : []
    if (courses.value.length) newTask.value.courseId = courses.value[0].id
  } catch (e) { console.error('[TaskCenter] 课程加载失败:', e) }
}

async function createTask() {
  if (!newTask.value.title.trim()) { taskMsg.value = '请填写任务标题'; return }
  if (!newTask.value.courseId) { taskMsg.value = '请选择课程'; return }
  savingTask.value = true
  taskMsg.value = ''
  try {
    await post('/task', {
      courseId: newTask.value.courseId,
      assignerId: authStore.userId ?? 1,
      title: newTask.value.title.trim(),
      description: newTask.value.description.trim(),
      type: newTask.value.type,
      totalScore: Number(newTask.value.totalScore) || 0,
      deadline: newTask.value.deadline ? new Date(newTask.value.deadline).toISOString() : null,
      status: newTask.value.status,
      afterSubmitStrategy: 'auto_all',
      questionRelInfos: [],
    })
    showTaskModal.value = false
    newTask.value = { title: '', type: 'homework', totalScore: 100, deadline: '', status: 'published', courseId: courses.value[0]?.id ?? null, description: '' }
    taskMsg.value = '✅ 任务已创建'
  } catch (e) {
    taskMsg.value = '❌ ' + (e.message || '创建失败')
  } finally {
    savingTask.value = false
  }
}

onMounted(loadCourses)

const filtered = computed(() => {
  let qs = questions
  if (activeFilter.value==='pending') qs = qs.filter(q=>q.status==='pending')
  if (activeFilter.value==='answered') qs = qs.filter(q=>q.status==='answered')
  if (activeFilter.value==='high') qs = qs.filter(q=>q.priority==='high')
  if (searchText.value) qs = qs.filter(q=>q.title.includes(searchText.value)||q.studentName.includes(searchText.value))
  return qs
})

const tabs = [
  { key:'questions', label:'💬 学生提问' },
  { key:'homework', label:'📝 作业批改' },
  { key:'exam', label:'📄 考试阅卷' },
  { key:'tasks', label:'📢 任务布置' },
]

const filters = ['全部','待回答','已回答','重积分','定积分']
</script>

<template>
  <div class="tc">
    <!-- Hero -->
    <div class="tc__hero">
      <div class="tc__hero-bg"><div class="tc__orb tc__orb--1"/><div class="tc__orb tc__orb--2"/></div>
      <div class="tc__hero-left">
        <h1 class="tc__hero-title">📚 高等数学A · 教学任务中心</h1>
        <p class="tc__hero-sub">本课程当前共有18项教学任务需要处理。AI已根据优先级完成排序。</p>
        <div class="tc__hero-chips">
          <span class="tc__chip"><MessageSquare :size="14"/> 学生提问 <strong>5条待回复</strong></span>
          <span class="tc__chip"><FileSearch :size="14"/> 作业待批改 <strong>12份</strong></span>
          <span class="tc__chip"><FileText :size="14"/> 考试待阅卷 <strong>3份</strong></span>
          <span class="tc__chip"><ClipboardList :size="14"/> 已发布任务 <strong>11项</strong></span>
        </div>
        <p class="tc__hero-ai"><Sparkles :size="13"/> 建议优先处理重积分相关问题，其次完成2101班作业批改。</p>
      </div>
      <div class="tc__hero-right">
        <button class="tc__hero-btn">开始处理任务</button>
      </div>
    </div>

    <!-- Tabs -->
    <div class="tc__tabs">
      <button v-for="t in tabs" :key="t.key" class="tc__tab" :class="{'tc__tab--active':activeTab===t.key}" @click="activeTab=t.key">{{ t.label }}</button>
      <div class="tc__tab-slider" :style="{transform:`translateX(${tabs.findIndex(t=>t.key===activeTab)*100}%)`,width:`${100/tabs.length}%`}"/>
    </div>

    <!-- Content Card -->
    <div class="tc__card">
      <div class="tc__card-hd">
        <h2>学生提问</h2>
        <div style="display:flex;gap:8px;">
          <button class="tc__export-btn" @click="showTaskModal = true"><Plus :size="14"/> 布置任务</button>
          <button class="tc__export-btn">导出</button>
        </div>
      </div>

      <div class="tc__bar">
        <div class="tc__search"><input v-model="searchText" placeholder="搜索问题、学生姓名、知识点..." class="tc__search-input"/></div>
        <div class="tc__filters">
          <button v-for="f in filters" :key="f" class="tc__filter" :class="{'tc__filter--active':activeFilter===f}" @click="activeFilter=f">{{ f }}</button>
        </div>
      </div>

      <div class="tc__list">
        <button v-for="q in filtered" :key="q.id" class="tc__qcard" :class="{'tc__qcard--high':q.priority==='high'}" @click="$router.push('/teacher/assignments')">
          <div class="tc__qbar"/>
          <span class="tc__qavatar">{{ q.studentName.charAt(0) }}</span>
          <div class="tc__qbody">
            <div class="tc__qtitle">{{ q.title }}</div>
            <p class="tc__qsummary">{{ q.summary }}</p>
            <div class="tc__qmeta">
              <span v-for="t in q.tags" :key="t" class="tc__qtag">{{ t }}</span>
              <span class="tc__qinfo">{{ q.studentName }} · {{ q.className }} · {{ q.time }}</span>
            </div>
          </div>
          <div class="tc__qright">
            <span class="tc__qstatus" :class="{'tc__qstatus--pending':q.status==='pending','tc__qstatus--answered':q.status==='answered','tc__qstatus--high':q.priority==='high'}">{{ q.status==='pending'?(q.priority==='high'?'紧急':'待回答'):'已回答' }}</span>
          </div>
        </button>
      </div>
    </div>

    <!-- 布置任务弹窗（POST /task） -->
    <Transition name="tc-modal">
      <div v-if="showTaskModal" class="tc__overlay" @click.self="showTaskModal = false">
        <div class="tc__modal">
          <div class="tc__modal-hd">
            <h2><ClipboardList :size="18"/> 布置任务</h2>
            <button @click="showTaskModal = false"><X :size="18"/></button>
          </div>
          <div class="tc__modal-body">
            <div class="tc__field"><label>任务标题</label>
              <input v-model="newTask.title" class="tc__input" placeholder="如：二叉树遍历专项练习"/>
            </div>
            <div class="tc__field"><label>课程</label>
              <select v-model="newTask.courseId" class="tc__input">
                <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
            </div>
            <div class="tc__row">
              <div class="tc__field" style="flex:1"><label>类型</label>
                <select v-model="newTask.type" class="tc__input">
                  <option v-for="(t,k) in TYPE_TEXT" :key="k" :value="k">{{ t }}</option>
                </select>
              </div>
              <div class="tc__field" style="flex:1"><label>总分</label>
                <input v-model.number="newTask.totalScore" type="number" class="tc__input"/>
              </div>
            </div>
            <div class="tc__row">
              <div class="tc__field" style="flex:1"><label>状态</label>
                <select v-model="newTask.status" class="tc__input">
                  <option value="published">发布</option>
                  <option value="draft">草稿</option>
                </select>
              </div>
              <div class="tc__field" style="flex:1"><label>截止时间</label>
                <input v-model="newTask.deadline" type="datetime-local" class="tc__input"/>
              </div>
            </div>
            <div class="tc__field"><label>说明</label>
              <textarea v-model="newTask.description" rows="2" class="tc__input" placeholder="任务说明"/>
            </div>
            <p v-if="taskMsg" class="tc__msg">{{ taskMsg }}</p>
          </div>
          <div class="tc__modal-ft">
            <button class="tc__ft-btn tc__ft-btn--cancel" @click="showTaskModal = false">取消</button>
            <button class="tc__ft-btn tc__ft-btn--ok" @click="createTask" :disabled="savingTask">{{ savingTask ? '创建中…' : '创建任务' }}</button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.tc{display:flex;flex-direction:column;gap:20px;max-width:1440px;margin:0 auto;width:100%;padding-bottom:60px;}

/* Hero */
.tc__hero{position:relative;height:160px;border-radius:28px;overflow:hidden;background:linear-gradient(135deg,#EEF5FF,#F5F3FF);padding:20px 32px;display:flex;align-items:center;gap:24px;}
.tc__hero-bg{position:absolute;inset:0;pointer-events:none;}
.tc__orb{position:absolute;border-radius:50%;filter:blur(60px);}
.tc__orb--1{width:200px;height:200px;background:rgba(79,123,255,.06);top:-40px;right:-20px;}
.tc__orb--2{width:140px;height:140px;background:rgba(109,94,249,.04);bottom:-20px;right:140px;}
.tc__hero-left{flex:1;position:relative;z-index:1;}
.tc__hero-title{font-size:24px;font-weight:700;color:#1d2129;}
.tc__hero-sub{font-size:13px;color:#64748B;margin:6px 0 10px;}
.tc__hero-chips{display:flex;gap:10px;margin-bottom:8px;}
.tc__chip{display:inline-flex;align-items:center;gap:5px;font-size:12px;color:#64748B;padding:6px 12px;border-radius:10px;background:#FFFFFF;border:1px solid #EEF2F7;}
.tc__chip strong{color:#1d2129;}
.tc__hero-ai{font-size:12px;color:#4F7BFF;display:flex;align-items:center;gap:4px;}
.tc__hero-right{position:relative;z-index:1;}
.tc__hero-btn{padding:12px 28px;border-radius:14px;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;font-size:14px;font-weight:600;cursor:pointer;transition:all 200ms ease;white-space:nowrap;}
.tc__hero-btn:hover{box-shadow:0 8px 24px rgba(79,123,255,.3);transform:scale(1.02);}

/* Tabs */
.tc__tabs{display:flex;position:relative;gap:0;background:#F1F5F9;border-radius:14px;padding:4px;width:fit-content;}
.tc__tab{position:relative;z-index:1;padding:10px 22px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 300ms ease;}
.tc__tab--active{color:#1d2129;font-weight:600;}
.tc__tab-slider{position:absolute;top:4px;left:0;height:calc(100% - 8px);background:#FFFFFF;border-radius:11px;box-shadow:0 1px 3px rgba(0,0,0,.08);transition:transform 300ms cubic-bezier(.23,1,.32,1);}

/* Card */
.tc__card{background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 32px rgba(15,23,42,.05);padding:24px 28px;}
.tc__card-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:16px;}
.tc__card-hd h2{font-size:20px;font-weight:700;color:#1d2129;}
.tc__export-btn{font-size:13px;color:#4F7BFF;font-weight:500;cursor:pointer;padding:6px 16px;border-radius:8px;border:1px solid #DFE8FF;background:#FFFFFF;transition:all 200ms ease;}
.tc__export-btn:hover{background:#EEF2FF;}

/* Bar */
.tc__bar{display:flex;align-items:center;gap:12px;margin-bottom:20px;}
.tc__search{flex:1;}
.tc__search-input{width:100%;padding:10px 16px;border-radius:12px;border:1px solid #EEF2F7;font-size:13px;outline:none;background:#F8FAFC;}
.tc__search-input:focus{border-color:#4F7BFF;background:#FFFFFF;}
.tc__search-input::placeholder{color:#CBD5E1;}
.tc__filters{display:flex;gap:6px;}
.tc__filter{font-size:12px;padding:6px 14px;border-radius:20px;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.tc__filter:hover{background:#EEF2FF;color:#4F7BFF;}
.tc__filter--active{background:#4F7BFF;color:#FFFFFF;border-color:#4F7BFF;}

/* List */
.tc__list{display:flex;flex-direction:column;gap:12px;}
.tc__qcard{display:flex;align-items:flex-start;gap:14px;padding:18px 20px;min-height:110px;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;cursor:pointer;transition:all 250ms ease;text-align:left;position:relative;overflow:hidden;}
.tc__qcard:hover{transform:translateY(-3px);border-color:#4F7BFF;box-shadow:0 8px 24px rgba(0,0,0,.06);}
.tc__qbar{position:absolute;left:0;top:0;bottom:0;width:3px;}
.tc__qcard--high .tc__qbar{background:#FF5C6C;}
.tc__qavatar{width:44px;height:44px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:16px;font-weight:700;flex-shrink:0;margin-top:2px;}
.tc__qbody{flex:1;min-width:0;}
.tc__qtitle{font-size:16px;font-weight:600;color:#1d2129;margin-bottom:6px;}
.tc__qsummary{font-size:13px;color:#64748B;line-height:1.5;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;margin-bottom:10px;}
.tc__qmeta{display:flex;align-items:center;gap:6px;flex-wrap:wrap;}
.tc__qtag{font-size:10px;padding:2px 8px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.tc__qinfo{font-size:11px;color:#94A3B8;}
.tc__qright{display:flex;flex-direction:column;align-items:flex-end;flex-shrink:0;}
.tc__qstatus{font-size:11px;font-weight:600;padding:4px 12px;border-radius:20px;}
.tc__qstatus--pending{background:#FFF8ED;color:#F6A623;}
.tc__qstatus--answered{background:#EAFBF1;color:#24C26A;}
.tc__qstatus--high{background:#FFF0F2;color:#FF5C6C;}

/* 布置任务弹窗 */
.tc__overlay{position:fixed;inset:0;background:rgba(15,23,42,.3);backdrop-filter:blur(8px);z-index:500;display:flex;align-items:center;justify-content:center;}
.tc__modal{width:480px;max-width:92vw;background:#fff;border-radius:20px;padding:24px 28px;box-shadow:0 24px 80px rgba(15,23,42,.15);}
.tc__modal-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:18px;}
.tc__modal-hd h2{font-size:18px;font-weight:700;color:#1d2129;display:flex;align-items:center;gap:8px;}
.tc__modal-hd button{color:#94a3b8;cursor:pointer;padding:4px;border-radius:8px;}
.tc__modal-body{display:flex;flex-direction:column;gap:12px;margin-bottom:20px;}
.tc__row{display:flex;gap:12px;}
.tc__field label{display:block;font-size:12px;font-weight:600;color:#64748b;margin-bottom:5px;}
.tc__input{width:100%;padding:9px 12px;border-radius:9px;border:1px solid #eef2f7;font-size:13px;outline:none;box-sizing:border-box;}
.tc__input:focus{border-color:#4F7BFF;}
.tc__msg{font-size:12px;color:#FF5C6C;margin:0;}
.tc__modal-ft{display:flex;gap:10px;justify-content:flex-end;}
.tc__ft-btn{padding:9px 22px;border-radius:10px;font-size:13px;font-weight:600;cursor:pointer;border:none;}
.tc__ft-btn--cancel{background:#f1f5f9;color:#64748b;}
.tc__ft-btn--ok{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;}
.tc__ft-btn--ok:disabled{opacity:.5;cursor:not-allowed;}
.tc-modal-enter-active{transition:all .2s ease-out;}.tc-modal-leave-active{transition:all .15s ease-in;}
.tc-modal-enter-from,.tc-modal-leave-to{opacity:0;}.tc-modal-enter-from .tc__modal,.tc-modal-leave-to .tc__modal{transform:scale(.96);}

@media(max-width:900px){.tc__hero-right{display:none}.tc__bar{flex-direction:column;align-items:stretch}}
</style>
