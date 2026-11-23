<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Search, Download, MessageSquare, FileSearch, FileText, ClipboardList } from '@lucide/vue'

const router = useRouter()
const activeTab = ref('questions')
const searchText = ref('')
const activeFilter = ref('all')
const show = ref(false)


const questions = [
  { id:'q1', studentName:'张明', className:'计科2101班', title:'重积分变量替换中dxdy的转换关系', summary:'在极坐标变换中，为什么dxdy要变成rdrdθ？雅可比行列式的几何意义不太清楚，希望能详细讲解。', tags:['重积分','变量替换'], priority:'high', status:'pending', time:'10分钟前' },
  { id:'q2', studentName:'李华', className:'计科2101班', title:'二重积分交换积分次序的上下限确定', summary:'交换积分次序时，如何确定新的积分上下限？画图确定积分区域的方法不太理解。', tags:['重积分','积分次序'], priority:'medium', status:'pending', time:'25分钟前' },
  { id:'q3', studentName:'王芳', className:'计科2102班', title:'球坐标变换中参数范围问题', summary:'三重积分球坐标变换时老是搞混φ和θ的范围，不同题目范围不一样，有没有规律？', tags:['重积分','球坐标'], priority:'medium', status:'pending', time:'1小时前' },
  { id:'q4', studentName:'陈伟', className:'计科2102班', title:'定积分与不定积分的几何区别', summary:'已解决，感谢老师上次的详细解答，现在对定积分的理解更加深入了。', tags:['积分基础'], priority:'low', status:'answered', time:'3小时前' },
  { id:'q5', studentName:'刘洋', className:'计科2101班', title:'重积分应用题中如何建立积分模型', summary:'碰到应用题不知道怎么设积分变量和积分区域，计算会做但建模困难，求指导思路。', tags:['重积分','应用'], priority:'high', status:'pending', time:'2小时前' },
]

const tabs = [
  { key:'questions', label:'💬 学生提问' },
  { key:'homework', label:'📝 作业/考试批改' },
  { key:'tasks', label:'📢 布置任务' },
]

const filters = ['全部','待回答','已回答','重积分','定积分']

onMounted(() => { requestAnimationFrame(() => show.value = true) })
</script>

<template>
  <div class="al" :class="{'al--in':show}">
    <!-- Hero Stats -->
    <div class="al__stats">
      <div class="al__stat" style="animation-delay:80ms">
        <div class="al__stat-icon" style="background:#4F7BFF14;color:#4F7BFF"><MessageSquare :size="20"/></div>
        <div class="al__stat-body"><div class="al__stat-val">5<span class="al__stat-suf">条</span></div><div class="al__stat-label">学生提问</div><div class="al__stat-sub">2条高优先级</div></div>
      </div>
      <div class="al__stat" style="animation-delay:160ms">
        <div class="al__stat-icon" style="background:#F6A62314;color:#F6A623"><FileSearch :size="20"/></div>
        <div class="al__stat-body"><div class="al__stat-val">12<span class="al__stat-suf">份</span></div><div class="al__stat-label">待批改作业</div><div class="al__stat-sub">今日截止5份</div></div>
      </div>
      <div class="al__stat" style="animation-delay:240ms">
        <div class="al__stat-icon" style="background:#24C26A14;color:#24C26A"><FileText :size="20"/></div>
        <div class="al__stat-body"><div class="al__stat-val">3<span class="al__stat-suf">份</span></div><div class="al__stat-label">待阅卷考试</div><div class="al__stat-sub">AI已预评分</div></div>
      </div>
      <div class="al__stat" style="animation-delay:320ms">
        <div class="al__stat-icon" style="background:#6D5EF914;color:#6D5EF9"><ClipboardList :size="20"/></div>
        <div class="al__stat-body"><div class="al__stat-val">11<span class="al__stat-suf">项</span></div><div class="al__stat-label">已发布任务</div><div class="al__stat-sub">本周新增3个</div></div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="al__tabs">
      <button v-for="t in tabs" :key="t.key" class="al__tab" :class="{'al__tab--active':activeTab===t.key}" @click="activeTab=t.key">{{ t.label }}</button>
      <div class="al__tab-slider" :style="{transform:`translateX(${tabs.findIndex(t=>t.key===activeTab)*100}%)`,width:`${100/tabs.length}%`}"/>
    </div>

    <!-- Main Card -->
    <div class="al__card">
      <div class="al__card-hd">
        <h2>学生提问</h2>
        <button class="al__export"><Download :size="15"/> 导出</button>
      </div>

      <div class="al__bar">
        <div class="al__search"><Search :size="15" color="#94A3B8"/><input v-model="searchText" placeholder="搜索问题、学生姓名、知识点……" class="al__search-input"/></div>
        <div class="al__filters">
          <button v-for="f in filters" :key="f" class="al__filter" :class="{'al__filter--active':activeFilter===f}" @click="activeFilter=f">{{ f }}</button>
        </div>
      </div>

      <div class="al__list">
        <button v-for="q in questions" :key="q.id" class="al__qcard" :class="{'al__qcard--high':q.priority==='high'}" @click="router.push('/teacher/student-qa')">
          <span class="al__qavatar">{{ q.studentName.charAt(0) }}</span>
          <div class="al__qbody">
            <div class="al__qtitle">{{ q.title }}</div>
            <p class="al__qsummary">{{ q.summary }}</p>
            <div class="al__qmeta">
              <span v-for="t in q.tags" :key="t" class="al__qtag">{{ t }}</span>
              <span class="al__qinfo">{{ q.studentName }} · {{ q.className }} · {{ q.time }}</span>
            </div>
          </div>
          <span class="al__qstatus" :class="{'al__qstatus--pending':q.status==='pending','al__qstatus--answered':q.status==='answered','al__qstatus--high':q.priority==='high'}">{{ q.status==='pending'?(q.priority==='high'?'🔴 紧急':'🟡 待回答'):'🟢 已回答' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.al{display:flex;flex-direction:column;gap:20px;max-width:1440px;margin:0 auto;width:100%;padding-bottom:60px;opacity:0;transform:translateY(12px);transition:all 400ms ease-out;}
.al--in{opacity:1;transform:translateY(0);}

/* Stats */
.al__stats{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;}
.al__stat{display:flex;align-items:flex-start;gap:14px;padding:18px 20px;height:120px;background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 10px 30px rgba(15,23,42,.05);transition:all 250ms ease;animation:fadeUp 400ms ease-out both;}
@keyframes fadeUp{from{opacity:0;transform:translateY(12px)}to{opacity:1;transform:translateY(0)}}
.al__stat:hover{transform:translateY(-4px);box-shadow:0 16px 40px rgba(15,23,42,.1);}
.al__stat-icon{width:44px;height:44px;border-radius:14px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.al__stat-val{font-size:32px;font-weight:700;color:#1d2129;line-height:1;}
.al__stat-suf{font-size:15px;font-weight:500;color:#94A3B8;}
.al__stat-label{font-size:15px;color:#64748B;margin:2px 0;}
.al__stat-sub{font-size:12px;color:#94A3B8;}

/* Tabs */
.al__tabs{display:flex;position:relative;gap:0;background:#F1F5F9;border-radius:14px;padding:4px;width:fit-content;}
.al__tab{position:relative;z-index:1;padding:10px 22px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 300ms ease;white-space:nowrap;}
.al__tab:hover{color:#475569;}
.al__tab--active{color:#1d2129;font-weight:600;}
.al__tab-slider{position:absolute;top:4px;left:0;height:calc(100% - 8px);background:#FFFFFF;border-radius:11px;box-shadow:0 1px 3px rgba(0,0,0,.08);transition:transform 300ms cubic-bezier(.23,1,.32,1);}

/* Card */
.al__card{background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 32px rgba(15,23,42,.05);padding:24px 28px;}
.al__card-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:20px;}
.al__card-hd h2{font-size:22px;font-weight:700;color:#1d2129;}
.al__export{display:inline-flex;align-items:center;gap:6px;font-size:13px;font-weight:500;color:#64748B;padding:7px 14px;border-radius:10px;border:1px solid #EEF2F7;background:#FFFFFF;cursor:pointer;transition:all 200ms ease;}
.al__export:hover{background:#F8FAFC;color:#4F7BFF;border-color:#4F7BFF;}

/* Bar */
.al__bar{display:flex;align-items:center;gap:12px;margin-bottom:20px;}
.al__search{display:flex;align-items:center;gap:8px;height:48px;padding:0 16px;border-radius:16px;background:#F5F7FB;border:1px solid transparent;flex:1;transition:all 200ms ease;}
.al__search:focus-within{border-color:#4F7BFF;background:#FFFFFF;box-shadow:0 0 0 3px rgba(79,124,255,.08);}
.al__search-input{flex:1;border:none;background:none;font-size:14px;color:#1d2129;outline:none;}
.al__search-input::placeholder{color:#CBD5E1;}
.al__filters{display:flex;gap:6px;}
.al__filter{height:38px;padding:0 16px;border-radius:999px;font-size:13px;font-weight:500;color:#64748B;background:#FFFFFF;border:1px solid #EEF2F7;cursor:pointer;transition:all 200ms ease;}
.al__filter:hover{background:#EEF2FF;color:#4F7BFF;border-color:#4F7BFF;}
.al__filter--active{background:#4F7BFF;color:#FFFFFF;border-color:#4F7BFF;}

/* List */
.al__list{display:flex;flex-direction:column;gap:12px;}
.al__qcard{display:flex;align-items:flex-start;gap:16px;padding:20px 24px;min-height:120px;background:#FFFFFF;border-radius:16px;border:1px solid #EEF2F7;cursor:pointer;transition:all 250ms ease;text-align:left;}
.al__qcard:hover{transform:translateY(-3px);border-color:#4F7BFF;box-shadow:0 8px 24px rgba(15,23,42,.08);}
.al__qavatar{width:44px;height:44px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;font-size:16px;font-weight:700;flex-shrink:0;margin-top:2px;}
.al__qbody{flex:1;min-width:0;}
.al__qtitle{font-size:18px;font-weight:600;color:#1d2129;margin-bottom:6px;}
.al__qsummary{font-size:14px;color:#64748B;line-height:1.55;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;margin-bottom:10px;}
.al__qmeta{display:flex;align-items:center;gap:6px;flex-wrap:wrap;}
.al__qtag{font-size:11px;padding:3px 10px;border-radius:20px;background:#F1F5F9;color:#64748B;}
.al__qinfo{font-size:12px;color:#94A3B8;}
.al__qstatus{font-size:12px;font-weight:600;padding:5px 14px;border-radius:20px;flex-shrink:0;}
.al__qstatus--pending{background:#FFF8ED;color:#F59E0B;}
.al__qstatus--answered{background:#EAFBF1;color:#22C55E;}
.al__qstatus--high{background:#FFF0F2;color:#FF6B6B;}

@media(max-width:1200px){.al__stats{grid-template-columns:repeat(2,1fr)}}
@media(max-width:768px){.al__stats{grid-template-columns:1fr}.al__bar{flex-direction:column;align-items:stretch}}
</style>
