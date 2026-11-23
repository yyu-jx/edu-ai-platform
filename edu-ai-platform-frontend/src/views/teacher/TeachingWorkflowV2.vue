<script setup>
import { ref } from 'vue'
import { heroData, timelineSteps, workflowStats, questions, aiSummary, aiResources, aiReplyDraft } from '../../mock/teachingWorkflowV2'
import SidebarV2 from '../../components/teacher/teachingWorkflowV2/SidebarV2.vue'
import HeaderBar from '../../components/teacher/teachingWorkflowV2/HeaderBar.vue'
import TeachingHero from '../../components/teacher/teachingWorkflowV2/TeachingHero.vue'
import StatisticsRow from '../../components/teacher/teachingWorkflowV2/StatisticsRow.vue'
import TaskTabs from '../../components/teacher/teachingWorkflowV2/TaskTabs.vue'
import QuestionList from '../../components/teacher/teachingWorkflowV2/QuestionList.vue'
import ConversationPanel from '../../components/teacher/teachingWorkflowV2/ConversationPanel.vue'
import AIWorkspacePanel from '../../components/teacher/teachingWorkflowV2/AIWorkspacePanel.vue'

const activeId = ref('q1')
const activeTab = ref('questions')
const selectedQuestion = ref(questions[0])

const tabs = [
  { key: 'questions' , label: '学生提问' },
  { key: 'homework' , label: '作业批改' },
  { key: 'tasks' , label: '教学任务' },
  { key: 'ai-suggestions' , label: 'AI教学建议' },
]

function selectQuestion(id) {
  activeId.value = id
  selectedQuestion.value = questions.find(q => q.id === id) ?? null
}
</script>

<template>
  <div class="page">
    <SidebarV2 />
    <div class="page__main">
      <HeaderBar />
      <div class="page__content">
        <TeachingHero :hero="heroData" :steps="timelineSteps" />
        <div class="page__stats">
          <StatisticsRow v-for="(s,i) in workflowStats" :key="s.id" :stat="s" :delay="i*80" />
        </div>
        <TaskTabs :tabs="tabs" :active="activeTab" @change="activeTab=$event" />
        <div class="page__body">
          <div class="page__left"><QuestionList :questions="questions" :active-id="activeId" @select="selectQuestion" /></div>
          <div class="page__center"><ConversationPanel :question="selectedQuestion" :summary="aiSummary" :resources="aiResources" /></div>
          <div class="page__right"><AIWorkspacePanel :resources="aiResources" :reply-draft="aiReplyDraft" /></div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page{display:flex;height:100vh;overflow:hidden;background:#F7F9FC;}
.page__main{flex:1;margin-left:220px;display:flex;flex-direction:column;overflow:hidden;min-width:0;}
.page__content{flex:1;overflow-y:auto;padding:20px 24px;display:flex;flex-direction:column;gap:20px;}
.page__stats{display:grid;grid-template-columns:repeat(5,1fr);gap:16px;flex-shrink:0;}
.page__body{display:flex;gap:20px;flex:1;min-height:0;overflow:hidden;}
.page__left{width:30%;overflow:hidden;}
.page__center{width:45%;background:#FFFFFF;border-radius:20px;border:1px solid #EEF2F7;overflow:hidden;box-shadow:0 8px 30px rgba(15,23,42,.05);}
.page__right{width:25%;overflow:hidden;}
@media(max-width:1200px){.page__stats{grid-template-columns:repeat(3,1fr)}}
@media(max-width:900px){.page__body{flex-direction:column;}.page__left,.page__center,.page__right{width:100%;flex:1;}}
</style>
