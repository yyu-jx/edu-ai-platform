<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight, BookOpen, Code2, BarChart3, Grid3X3, Binary, FunctionSquare, Sparkles, AlertTriangle, FileText, MessageSquare, Calendar, CheckCircle2, X, TrendingUp, Target, Users, Lightbulb } from '@lucide/vue'

const props = defineProps({
  course: { type: Object, default: () => ({}) },
  delay: { type: Number, default: 0 }
})
const router = useRouter()
const showAIModal = ref(false)
const showKGModal = ref(false)

const logoIcons = { BookOpen, Code2, BarChart3, Grid3X3, Binary, FunctionSquare }
const tagIcons = { AlertTriangle, FileText, MessageSquare, Calendar, CheckCircle2 }

const statusMap = {
  active: { label: '授课中', color: '#24C26A', bg: '#EAFBF1' },
  upcoming: { label: '待开课', color: '#F6A623', bg: '#FFF8ED' },
  ended: { label: '已结课', color: '#94A3B8', bg: '#F1F5F9' },
}
</script>

<template>
  <div class="card" :style="{ transitionDelay: (delay||0)+'ms' }">
    <!-- Header -->
    <div class="card__hd">
      <div class="card__hd-left">
        <span class="card__logo" :style="{background:course.logoColor+'18',color:course.logoColor}">
          <component :is="logoIcons[course.logoIcon]||BookOpen" :size="22" />
        </span>
        <div>
          <h3 class="card__name">{{ course.name }}</h3>
          <div class="card__meta">{{ course.code }} · {{ course.credits }}学分 · {{ course.classCount }}个班级 · {{ course.studentCount }}人</div>
        </div>
      </div>
      <span class="card__status" :style="{background:statusMap[course.status].bg,color:statusMap[course.status].color}">
        {{ statusMap[course.status].label }}
      </span>
    </div>

    <!-- Metrics -->
    <div class="card__metrics" v-if="course.status !== 'upcoming'">
      <div class="card__metric"><span class="card__metric-val">{{ course.masteryRate }}%</span><span class="card__metric-label">掌握率</span></div>
      <div class="card__metric"><span class="card__metric-val">{{ course.submitRate }}%</span><span class="card__metric-label">提交率</span></div>
    </div>

    <!-- Progress -->
    <div class="card__progress" v-if="course.status !== 'upcoming'">
      <div class="card__progress-label">教学进度 第{{ course.weekCurrent }}周 / {{ course.weekTotal }}周</div>
      <div class="card__progress-bar">
        <div class="card__progress-fill" :style="{width:(course.weekCurrent/course.weekTotal*100)+'%'}" />
      </div>
      <span class="card__progress-pct">{{ Math.round(course.weekCurrent/course.weekTotal*100) }}%</span>
    </div>

    <!-- Tags -->
    <div class="card__tags">
      <span v-for="(t,i) in course.tags" :key="i" class="card__tag" :style="{background:t.color+'14',color:t.color}">
        <component :is="tagIcons[t.icon]||FileText" :size="12" />{{ t.label }}
      </span>
    </div>

    <!-- AI Suggestion -->
    <div class="card__ai" v-if="course.aiSuggestion">
      <div class="card__ai-top">
        <span class="card__ai-icon"><Sparkles :size="14" /></span>
        <span class="card__ai-title">AI教学建议</span>
      </div>
      <p class="card__ai-text">{{ course.aiSuggestion }}</p>
      <div class="card__ai-bottom">
        <span v-if="course.aiExpectedGain" class="card__ai-gain">预计掌握率提升{{ course.aiExpectedGain }}%</span>
        <button class="card__ai-btn" @click="router.push(course.route)">查看分析 <ArrowRight :size="12" /></button>
      </div>
    </div>

    <!-- Buttons -->
    <div class="card__btns">
      <button class="card__btn card__btn--primary" @click="router.push(course.route)">进入课程</button>
      <button class="card__btn card__btn--secondary" @click="showAIModal = true">AI分析</button>
      <button class="card__btn card__btn--secondary" @click="showKGModal = true">知识图谱</button>
    </div>

  </div>

  <!-- AI Analysis Modal - Teleported to body -->
  <Teleport to="body">
    <Transition name="card-modal">
      <div v-if="showAIModal" class="card__overlay" @click.self="showAIModal = false">
        <div class="card__modal">
          <div class="card__modal-hd">
            <div>
              <h2><Sparkles :size="18" color="#4F7BFF"/> AI分析 · {{ course.name }}</h2>
              <p>基于{{ course.studentCount }}名学生的实时学习数据</p>
            </div>
            <button @click="showAIModal = false"><X :size="18"/></button>
          </div>
          <div class="card__modal-body">
            <div class="card__modal-stats">
              <div class="card__modal-stat"><TrendingUp :size="16" color="#4F7BFF"/><div><strong>{{ course.masteryRate }}%</strong><span>掌握率</span></div></div>
              <div class="card__modal-stat"><Users :size="16" color="#6D5EF9"/><div><strong>{{ course.studentCount }}人</strong><span>学生数</span></div></div>
              <div class="card__modal-stat"><Target :size="16" color="#F6A623"/><div><strong>{{ course.weekCurrent }}/{{ course.weekTotal }}</strong><span>教学周</span></div></div>
            </div>
            <div class="card__modal-section">
              <h3><Lightbulb :size="15" color="#6D5EF9"/> AI教学洞察</h3>
              <p>{{ course.aiSuggestion || '暂无AI分析数据' }}</p>
              <div class="card__modal-insights">
                <div class="card__modal-insight"><span class="card__modal-dot" style="background:#FF5C6C"/><div><strong>需关注</strong><span>建议增加专项练习和可视化教学</span></div></div>
                <div class="card__modal-insight"><span class="card__modal-dot" style="background:#F6A623"/><div><strong>教学建议</strong><span>结合AI出题生成分层练习巩固薄弱点</span></div></div>
                <div class="card__modal-insight"><span class="card__modal-dot" style="background:#24C26A"/><div><strong>积极信号</strong><span>课程参与度良好，可适当增加挑战内容</span></div></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>

  <!-- Knowledge Graph Modal -->
  <Teleport to="body">
    <Transition name="card-modal">
      <div v-if="showKGModal" class="card__overlay" @click.self="showKGModal = false">
        <div class="card__modal" style="width:480px">
          <div class="card__modal-hd">
            <div>
              <h2>🧠 知识图谱 · {{ course.name }}</h2>
              <p>课程知识点关联结构</p>
            </div>
            <button @click="showKGModal = false"><X :size="18"/></button>
          </div>
          <div class="card__modal-body">
            <div class="kg">
              <svg viewBox="0 0 400 280" style="width:100%;height:auto">
                <!-- Connections -->
                <line x1="200" y1="40" x2="80" y2="110" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="200" y1="40" x2="200" y2="110" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="200" y1="40" x2="320" y2="110" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="80" y1="110" x2="40" y2="190" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="80" y1="110" x2="120" y2="190" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="200" y1="110" x2="160" y2="190" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="200" y1="110" x2="240" y2="190" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="320" y1="110" x2="280" y2="190" stroke="#DFE8FF" stroke-width="1.5"/>
                <line x1="320" y1="110" x2="360" y2="190" stroke="#DFE8FF" stroke-width="1.5"/>
                <!-- Root -->
                <circle cx="200" cy="40" r="24" fill="#4F7BFF" opacity=".9"/>
                <text x="200" y="46" text-anchor="middle" fill="#fff" font-size="11" font-weight="600">{{ course.name }}</text>
                <!-- Level 1 -->
                <circle cx="80" cy="110" r="18" fill="#6D5EF9" opacity=".85"/>
                <text x="80" y="114" text-anchor="middle" fill="#fff" font-size="9" font-weight="500">基础理论</text>
                <circle cx="200" cy="110" r="18" fill="#4F7BFF" opacity=".85"/>
                <text x="200" y="114" text-anchor="middle" fill="#fff" font-size="9" font-weight="500">核心方法</text>
                <circle cx="320" cy="110" r="18" fill="#24C26A" opacity=".85"/>
                <text x="320" y="114" text-anchor="middle" fill="#fff" font-size="9" font-weight="500">应用实践</text>
                <!-- Level 2 -->
                <circle cx="40" cy="190" r="14" fill="#EEF2FF" stroke="#6D5EF9" stroke-width="1.5"/>
                <text x="40" y="194" text-anchor="middle" fill="#6D5EF9" font-size="8">基本概念</text>
                <circle cx="120" cy="190" r="14" fill="#EEF2FF" stroke="#6D5EF9" stroke-width="1.5"/>
                <text x="120" y="194" text-anchor="middle" fill="#6D5EF9" font-size="8">定理推导</text>
                <circle cx="160" cy="190" r="14" fill="#EEF2FF" stroke="#4F7BFF" stroke-width="1.5"/>
                <text x="160" y="194" text-anchor="middle" fill="#4F7BFF" font-size="8">算法设计</text>
                <circle cx="240" cy="190" r="14" fill="#EEF2FF" stroke="#4F7BFF" stroke-width="1.5"/>
                <text x="240" y="194" text-anchor="middle" fill="#4F7BFF" font-size="8">问题求解</text>
                <circle cx="280" cy="190" r="14" fill="#EEF2FF" stroke="#24C26A" stroke-width="1.5"/>
                <text x="280" y="194" text-anchor="middle" fill="#24C26A" font-size="8">案例分析</text>
                <circle cx="360" cy="190" r="14" fill="#EEF2FF" stroke="#24C26A" stroke-width="1.5"/>
                <text x="360" y="194" text-anchor="middle" fill="#24C26A" font-size="8">综合训练</text>
              </svg>
              <div class="kg__legend">
                <span><span class="kg__dot" style="background:#4F7BFF"/> 核心节点</span>
                <span><span class="kg__dot" style="background:#6D5EF9"/> 理论基础</span>
                <span><span class="kg__dot" style="background:#24C26A"/> 实践应用</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.card{width:100%;background:#FFFFFF;border-radius:24px;border:1px solid #EEF2F7;box-shadow:0 8px 32px rgba(15,23,42,.05);padding:24px;display:flex;flex-direction:column;gap:16px;transition:all 300ms ease;opacity:1;transform:translateY(0);}
.card:hover{transform:translateY(-8px) scale(1.02);box-shadow:0 20px 48px rgba(15,23,42,.1);}

.card__hd{display:flex;align-items:flex-start;justify-content:space-between;gap:12px;}
.card__hd-left{display:flex;align-items:flex-start;gap:12px;min-width:0;}
.card__logo{width:48px;height:48px;border-radius:14px;display:flex;align-items:center;justify-content:center;flex-shrink:0;}
.card__name{font-size:20px;font-weight:700;color:#1d2129;line-height:1.2;}
.card__meta{font-size:12px;color:#94A3B8;margin-top:2px;}
.card__status{font-size:11px;font-weight:600;padding:4px 12px;border-radius:20px;flex-shrink:0;}

.card__metrics{display:grid;grid-template-columns:1fr 1fr;gap:12px;}
.card__metric{display:flex;flex-direction:column;align-items:center;justify-content:center;padding:14px;border-radius:16px;background:#F8FAFC;}
.card__metric-val{font-size:30px;font-weight:700;color:#1d2129;}
.card__metric-label{font-size:12px;color:#94A3B8;margin-top:2px;}

.card__progress{display:flex;align-items:center;gap:10px;}
.card__progress-label{font-size:12px;color:#64748B;flex-shrink:0;}
.card__progress-bar{flex:1;height:8px;background:#EEF2F7;border-radius:4px;overflow:hidden;}
.card__progress-fill{height:100%;border-radius:4px;background:linear-gradient(90deg,#4F7BFF,#6D5EF9);transition:width 1s cubic-bezier(0.23,1,0.32,1);}
.card__progress-pct{font-size:12px;font-weight:600;color:#1d2129;}

.card__tags{display:flex;flex-wrap:wrap;gap:8px;}
.card__tag{display:inline-flex;align-items:center;gap:4px;font-size:11px;font-weight:500;padding:4px 10px;border-radius:20px;}

.card__ai{background:linear-gradient(135deg,#EEF2FF,#F0EEFF);border-radius:16px;padding:16px;transition:box-shadow 200ms ease;}
.card__ai:hover{box-shadow:0 4px 20px rgba(79,123,255,0.15);}
.card__ai-top{display:flex;align-items:center;gap:6px;margin-bottom:8px;}
.card__ai-icon{width:24px;height:24px;border-radius:50%;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;display:flex;align-items:center;justify-content:center;}
.card__ai-title{font-size:13px;font-weight:600;color:#4F7BFF;}
.card__ai-text{font-size:13px;color:#475569;line-height:1.5;margin-bottom:10px;}
.card__ai-bottom{display:flex;align-items:center;justify-content:space-between;}
.card__ai-gain{font-size:12px;font-weight:600;color:#24C26A;background:#EAFBF1;padding:3px 8px;border-radius:8px;}
.card__ai-btn{display:inline-flex;align-items:center;gap:4px;font-size:12px;font-weight:500;color:#4F7BFF;cursor:pointer;transition:gap 200ms ease;}
.card__ai-btn:hover{gap:8px;}

.card__btns{display:grid;grid-template-columns:1fr 1fr 1fr;gap:10px;}
.card__btn{padding:12px;border-radius:14px;font-size:14px;font-weight:600;cursor:pointer;transition:all 200ms ease;border:none;}
.card__btn--primary{background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;}
.card__btn--primary:hover{box-shadow:0 4px 16px rgba(79,123,255,0.3);transform:translateY(-1px);}
.card__btn--secondary{background:#FFFFFF;color:#4F7BFF;border:1px solid #EEF2F7;}
.card__btn--secondary:hover{background:#EEF2FF;border-color:#4F7BFF;}

/* AI Modal */
.card__overlay{position:fixed;inset:0;background:rgba(15,23,42,.35);backdrop-filter:blur(8px);z-index:999;display:flex;align-items:center;justify-content:center;}
.card__modal{width:540px;max-height:80vh;background:#FFFFFF;border-radius:24px;display:flex;flex-direction:column;box-shadow:0 24px 80px rgba(15,23,42,.15);overflow:hidden;}
.card__modal-hd{display:flex;align-items:flex-start;justify-content:space-between;padding:20px 24px 16px;flex-shrink:0;}
.card__modal-hd h2{font-size:17px;font-weight:700;color:#1d2129;display:flex;align-items:center;gap:8px;}
.card__modal-hd p{font-size:12px;color:#94A3B8;margin-top:3px;}
.card__modal-hd button{color:#94A3B8;cursor:pointer;padding:4px;border-radius:8px;}.card__modal-hd button:hover{background:#F1F5F9;}
.card__modal-body{flex:1;overflow-y:auto;padding:0 24px 20px;display:flex;flex-direction:column;gap:14px;}

.card__modal-stats{display:grid;grid-template-columns:repeat(3,1fr);gap:10px;}
.card__modal-stat{display:flex;align-items:center;gap:10px;padding:14px;border-radius:14px;background:#F8FAFC;border:1px solid #EEF2F7;}
.card__modal-stat strong{display:block;font-size:18px;color:#1d2129;line-height:1.2;}
.card__modal-stat span{font-size:11px;color:#94A3B8;}

.card__modal-section{background:#F8FAFC;border-radius:16px;padding:16px;border:1px solid #EEF2F7;}
.card__modal-section h3{font-size:14px;font-weight:700;color:#1d2129;margin-bottom:8px;display:flex;align-items:center;gap:6px;}
.card__modal-section p{font-size:13px;color:#64748B;line-height:1.5;margin-bottom:8px;}

.card__modal-insights{display:flex;flex-direction:column;gap:8px;}
.card__modal-insight{display:flex;gap:10px;}
.card__modal-dot{width:6px;height:6px;border-radius:50%;flex-shrink:0;margin-top:5px;}
.card__modal-insight strong{display:block;font-size:12px;color:#1d2129;}
.card__modal-insight span{font-size:11px;color:#94A3B8;}

.card__modal-btn{display:inline-flex;align-items:center;justify-content:center;gap:6px;padding:11px;border-radius:12px;font-size:14px;font-weight:600;background:linear-gradient(135deg,#4F7BFF,#6D5EF9);color:#fff;border:none;cursor:pointer;transition:all 200ms ease;}
.card__modal-btn:hover{box-shadow:0 4px 16px rgba(79,123,255,.3);}

.card-modal-enter-active{transition:all .25s cubic-bezier(.23,1,.32,1);}
.card-modal-leave-active{transition:all .2s ease-in;}
.card-modal-enter-from,.card-modal-leave-to{opacity:0;}.card-modal-enter-from .card__modal,.card-modal-leave-to .card__modal{transform:scale(.95);}

.kg{display:flex;flex-direction:column;align-items:center;gap:12px;}
.kg__legend{display:flex;gap:16px;font-size:11px;color:#94A3B8;}
.kg__dot{display:inline-block;width:8px;height:8px;border-radius:50%;margin-right:4px;}
</style>
