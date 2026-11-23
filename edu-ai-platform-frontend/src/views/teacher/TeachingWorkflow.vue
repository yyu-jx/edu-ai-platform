<script setup>
import { ref, onMounted } from 'vue'
import { workflowStats, aiTasks, questions, aiKnowledge, aiResources, aiReplyDraft } from '../../mock/teachingWorkflow'
import WorkflowStats from '../../components/teacher/teachingWorkflow/WorkflowStats.vue'
import AITodayPanel from '../../components/teacher/teachingWorkflow/AITodayPanel.vue'
import QuestionList from '../../components/teacher/teachingWorkflow/QuestionList.vue'
import ConversationWorkspace from '../../components/teacher/teachingWorkflow/ConversationWorkspace.vue'
import AIWorkspace from '../../components/teacher/teachingWorkflow/AIWorkspace.vue'
import { ArrowLeft } from '@lucide/vue'

const loading = ref(true)
const activeId = ref('q1')
const activeTab = ref('questions')
const selectedQuestion = ref(questions[0])

const tabs = [
  { key: 'questions', label: '学生提问' },
  { key: 'homework', label: '作业批改' },
  { key: 'tasks', label: '教学任务' },
  { key: 'ai-suggestions', label: 'AI教学建议' },
]

onMounted(() => { setTimeout(() => { loading.value = false }, 500) })

function selectQuestion(id) {
  activeId.value = id
  selectedQuestion.value = questions.find(q => q.id === id) ?? null
}
</script>

<template>
  <div class="tw">
    <header class="tw__header">
      <div class="tw__header-left">
        <a href="/teacher/course" class="tw__back"><ArrowLeft :size="18" /> 返回课程</a>
        <span class="tw__header-divider" />
        <span class="tw__header-course">高等数学A</span>
        <span class="tw__header-meta">2025春季学期 · 第8周</span>
      </div>
    </header>

    <div class="tw__top">
      <div class="tw__stats">
        <WorkflowStats v-for="(s,i) in workflowStats" :key="s.id" :stat="s" :delay="i*80" />
      </div>
      <AITodayPanel :tasks="aiTasks" />
    </div>

    <div class="tw__tabs">
      <button v-for="t in tabs" :key="t.key" class="tw__tab" :class="{'tw__tab--active':activeTab===t.key}" @click="activeTab=t.key">{{ t.label }}</button>
    </div>

    <div class="tw__body">
      <div class="tw__left">
        <QuestionList :questions="questions" :active-id="activeId" @select="selectQuestion" />
      </div>
      <div class="tw__center">
        <ConversationWorkspace :question="selectedQuestion" />
      </div>
      <div class="tw__right">
        <AIWorkspace :knowledge="aiKnowledge" :resources="aiResources" :reply-draft="aiReplyDraft" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.tw{display:flex;flex-direction:column;height:100vh;overflow:hidden;background:#F7F9FC;}

.tw__header{display:flex;align-items:center;justify-content:space-between;height:72px;padding:0 24px;background:rgba(255,255,255,0.72);backdrop-filter:blur(20px);border-bottom:1px solid #EEF2F7;flex-shrink:0;z-index:10;}
.tw__header-left{display:flex;align-items:center;gap:12px;}
.tw__back{display:flex;align-items:center;gap:6px;font-size:14px;font-weight:600;color:#4F7BFF;text-decoration:none;}
.tw__back:hover{opacity:.7;}
.tw__header-divider{width:1px;height:20px;background:#EEF2F7;}
.tw__header-course{font-size:16px;font-weight:700;color:#1d2129;}
.tw__header-meta{font-size:12px;color:#94A3B8;}

.tw__top{display:flex;gap:20px;padding:20px 24px 0;flex-shrink:0;}
.tw__stats{display:grid;grid-template-columns:repeat(4,1fr);gap:16px;flex:1;}

.tw__tabs{display:flex;gap:4px;margin:20px 24px 0;padding:4px;background:#F1F5F9;border-radius:14px;width:fit-content;flex-shrink:0;}
.tw__tab{padding:10px 20px;border-radius:11px;font-size:14px;font-weight:500;color:#64748B;cursor:pointer;transition:all 200ms ease;}
.tw__tab--active{background:#FFFFFF;color:#1d2129;font-weight:600;box-shadow:0 1px 3px rgba(0,0,0,0.08);}

.tw__body{display:flex;gap:20px;flex:1;padding:20px 24px;min-height:0;overflow:hidden;}
.tw__left{width:35%;overflow:hidden;display:flex;flex-direction:column;}
.tw__center{width:40%;background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;overflow:hidden;}
.tw__right{width:25%;overflow:hidden;display:flex;flex-direction:column;}
</style>
