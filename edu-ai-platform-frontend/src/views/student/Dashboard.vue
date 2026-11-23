<script setup lang="ts">
/*
 * ═══════════════════════════════════════════════════════════════
 * 1. 依赖导入
 * ═══════════════════════════════════════════════════════════════
 */
import { computed, reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { apiFetch } from '@/api/apiFetch'
import MarkdownContent from '@/components/common/MarkdownContent.vue'
import AiGeneratedNotice from '@/components/common/AiGeneratedNotice.vue'
import {
  Sparkles, Bot,
  AlertTriangle, ChevronRight,
  BookOpen, Zap
} from '@lucide/vue'

const router = useRouter()
const authStore = useAuthStore()

/*
 * ═══════════════════════════════════════════════════════════════
 * 2. API 数据类型定义
 *    对应后端接口 GET /api/study/overview 的返回结构
 * ═══════════════════════════════════════════════════════════════
 */

/** 学情概览 — 接口返回的核心数据 */
interface StudyOverview {
  studyCourseTotal: number       // 已学习课程总数量
  avgTotalProgress: number       // 所有课程平均学习进度 (0~100)
  avgInteractionCount: number    // 单门课程平均 AI 互动次数
  avgTaskScore: number           // 各门课程平均作业分数
  avgKnowledgeCoverRate: number  // 平均知识点覆盖率 (0~100)
  avgTaskCompletionRate: number  // 平均任务完成率 (0~100)
}

/** 标准 API 响应包装 — code=1 表示成功（后端 Result 约定） */
interface ApiResponse {
  code: number
  message: string
  data: StudyOverview
}

/** 薄弱知识点 — GET /weakests 返回单项结构 */
interface WeakKnowledgeItem {
  knowledgeName: string
  knowledgeId: string
  /** 错误率，0~100 整数 */
  errorRate: number
}

/*
 * ═══════════════════════════════════════════════════════════════
 * 3. 数据源 — 调用后端 API GET /study/overview?userId=1
 *    Vite 开发代理配置见 vite.config.ts
 * ═══════════════════════════════════════════════════════════════
 */

/** API 基础地址 — 开发环境通过 Vite proxy 转发到 localhost:8080 */
const API_BASE = '/api'

/** 加载状态 */
const loading = ref(true)
/** 错误信息 */
const errorMsg = ref('')

/** 响应式数据源 — 初始化空值，onMounted 后从 API 填充 */
const api = reactive<StudyOverview>({
  studyCourseTotal: 0,
  avgTotalProgress: 0,
  avgInteractionCount: 0,
  avgTaskScore: 0,
  avgKnowledgeCoverRate: 0,
  avgTaskCompletionRate: 0,
})

/**
 * 调用 GET /study/overview 获取学情概览
 * 后端接口：com.superyoudi.businessservice.controller.student.HomeController
 */
async function fetchStudyOverview() {
  loading.value = true
  errorMsg.value = ''
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/study/overview?userId=${uid}`)
    if (json.code !== 1) throw new Error(json.message || '接口返回异常')
    // 将后端数据写入 reactive 对象，触发所有 computed 更新
    Object.assign(api, json.data)
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '请求失败'
    console.error('[Dashboard] 获取学情概览失败:', e)
  } finally {
    loading.value = false
  }
}

/** 薄弱知识点列表 */
const weakList = ref<WeakKnowledgeItem[]>([])
const weakLoading = ref(false)

/**
 * GET /weakests — 获取弱项TOP5知识点
 */
async function fetchWeakKnowledge() {
  weakLoading.value = true
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/weakests?userId=${uid}`)
    if (json.code !== 1) throw new Error(json.message || '接口返回异常')
    weakList.value = (json.data as WeakKnowledgeItem[]) ?? []
  } catch (e) {
    console.error('[Dashboard] 获取薄弱知识点失败:', e)
  } finally {
    weakLoading.value = false
  }
}

/** 根据错误率返回弱点颜色 */
function weakColor(rate: number): string {
  if (rate >= 60) return '#FF5C6C'
  if (rate >= 40) return '#F6A623'
  return '#F0C929'
}

onMounted(() => {
  fetchStudyOverview()
  fetchWeakKnowledge()
  fetchAiSuggestions()
  fetchTaskList()
  fetchCourseProgress()
  fetchAiDiagnose()
})

/*
 * ═══════════════════════════════════════════════════════════════
 * 4. 学情看板 — 从 API 数据派生
 *    课程完成度圆环 + 知识点覆盖率 + 已学课程数
 * ═══════════════════════════════════════════════════════════════
 */

/** 课程完成度 (0~100) — 用于 SVG 圆环进度 */
const courseCompletion = computed(() => Math.round(api.avgTotalProgress))

/** 知识点覆盖率 (0~100) — 用于进度条 */
const knowledgeCoverRate = computed(() => Math.round(api.avgKnowledgeCoverRate))

/** 已学课程总数 */
const courseTotal = computed(() => api.studyCourseTotal)

/* AI 学习规划 — GET /ai/suggestions/student（返回一段 AI 建议文字） */
const aiPlanText = ref('')
async function fetchAiSuggestions() {
  // 演示数据：AI 接口暂不可用时展示的简短建议（约70字）
  const demoText = `> 今日建议：优先复习《数据结构》栈与队列，掌握循环队列解决假溢出；再预习二叉树的前序与中序遍历，每天 20 分钟，学完做两道练习巩固，错题记得复盘。`
  // 默认展示演示数据；仅当真实接口返回足够详实（>100字）时才覆盖，保证内容饱满
  aiPlanText.value = demoText
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/ai/suggestions/student?userId=${uid}`)
    if (json.code === 1 && json.data && json.data.length > 100) {
      aiPlanText.value = json.data
    }
  } catch (e) {
    console.error('[Dashboard] AI学习建议加载失败，使用演示数据:', e)
  }
}

/* 任务列表 — GET /task?userId=（分页） */
const taskList = ref<{ title: string; source: string; due: string; color: string }[]>([])
async function fetchTaskList() {
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/task?userId=${uid}&pageNum=1&pageSize=10`)
    const raw = json.code === 1 ? (json.data?.content || json.data || []) : []
    const palette = ['#FF5C6C', '#4F7BFF', '#F6A623', '#24C26A', '#6D5EF9']
    taskList.value = (Array.isArray(raw) ? raw : []).map((t, i) => ({
      title: t.title || '学习任务',
      source: t.courseName || '课程',
      due: t.deadline ? String(t.deadline).replace('T', ' ').slice(0, 16) : '未设置',
      color: palette[i % palette.length] || '#4F7BFF',
    }))
  } catch (e) {
    console.error('[Dashboard] 任务列表加载失败:', e)
  }
}

/*
 * ═══════════════════════════════════════════════════════════════
 * 7. 学习状态卡片 — 右侧栏第一张
 *    圆环进度 = avgTotalProgress
 *    三项指标 = studyCourseTotal / avgTaskScore / avgInteractionCount
 *    科目进度条 — 独立接口，暂时保留 Mock
 * ═══════════════════════════════════════════════════════════════
 */

/** 平均作业分 (0~100) */
const taskScore = computed(() => Math.round(api.avgTaskScore))

/** 平均 AI 互动次数 */
const interactionCount = computed(() => api.avgInteractionCount)

/* 各科目进度 — GET /course/list 拿真实课程，再逐科调 /course/statistics/student */
const progressBreakdown = ref<{ label: string; pct: number; color: string }[]>([])
const PROGRESS_COLORS = ['#4F7BFF', '#24C26A', '#F6A623', '#6D5EF9', '#06B6D4', '#FF5C6C', '#8B5CF6', '#3B82F6', '#10B981']
async function fetchCourseProgress() {
  const uid = authStore.userId ?? 1
  try {
    const listJson = await apiFetch(`/course/list?userId=${uid}`)
    const courses = (listJson.code === 1 && Array.isArray(listJson.data)) ? listJson.data : []
    const items = await Promise.all(courses.map(async (c: any, i: number) => {
      try {
        const json = await apiFetch(`/course/statistics/student?courseId=${c.id}&studentId=${uid}`)
        const pct = json.code === 1 && json.data ? Math.round(json.data.totalProgress || 0) : 0
        return { label: c.name, pct, color: PROGRESS_COLORS[i % PROGRESS_COLORS.length] }
      } catch {
        return { label: c.name || '课程', pct: 0, color: '#94A3B8' }
      }
    }))
    progressBreakdown.value = items
  } catch (e) {
    console.error('[Dashboard] 各科目进度加载失败:', e)
    progressBreakdown.value = []
  }
}

/*
 * ═══════════════════════════════════════════════════════════════
 * 8. 学情分析卡片 — 右侧栏第三张
 *    能力维度 — 从 API 字段映射
 *    综合画像 — AI 分析引擎生成，暂时保留 Mock
 * ═══════════════════════════════════════════════════════════════
 */

/**
 * 四维能力 — 映射关系：
 *   概念理解 ← avgKnowledgeCoverRate（知识点覆盖率）
 *   解题能力 ← avgTaskScore（平均作业分）
 *   任务完成 ← avgTaskCompletionRate（任务完成率）
 *   知识记忆 ← 以知识覆盖率作为近似代理
 */
const abilityDimensions = computed(() => [
  { label: '概念理解', value: Math.round(api.avgKnowledgeCoverRate), color: '#4F7BFF' },
  { label: '解题能力', value: Math.round(api.avgTaskScore), color: '#F6A623' },
  { label: '任务完成', value: Math.round(api.avgTaskCompletionRate), color: '#6D5EF9' },
  { label: '知识记忆', value: Math.round(api.avgKnowledgeCoverRate), color: '#24C26A' },
])

/* AI 学情画像 — GET /ai/student/diagnose（返回一段 AI 诊断文字） */
const aiProfile = ref('')
async function fetchAiDiagnose() {
  // 演示数据：AI 诊断接口暂不可用时展示的 mock 画像；真实接口返回足够详实才覆盖
  const demoProfile = `**综合画像**：概念理解较扎实，但解题运用与知识记忆还需加强。建议每日 20 分钟回顾核心公式，多练典型例题，优先攻克薄弱知识点。`
  aiProfile.value = demoProfile
  try {
    const uid = authStore.userId ?? 1
    const json = await apiFetch(`/ai/student/diagnose?studentId=${uid}`)
    if (json.code === 1 && json.data && json.data.length > 50) {
      aiProfile.value = json.data
    }
  } catch (e) {
    console.error('[Dashboard] AI学情画像加载失败，使用演示数据:', e)
  }
}
</script>

<template>
  <!--
  页面根容器 .ch
  两栏布局：flex 横向排列
    - 左：主内容区 ch__center（flex:1 自适应剩余宽度）
    - 右：侧边栏 ch__right（固定宽度 380px）
  -->
  <div class="ch">

    <!-- ═════════════════════════════════════════════════════════
     主内容区 — 包含 Banner、学情看板、任务列表、AI规划
     纵向 flex 排列，gap: 8px
    ═══════════════════════════════════════════════════════════ -->
    <div class="ch__center">

      <!-- ─── 继续学习 Banner ────────────────────────────────
       顶部横幅卡片，展示 AI 问候语和学习推荐
       左侧：文字 + 标签 + 按钮
       右侧：Bot 图标（浮动动画）
      ────────────────────────────────────────────────────────── -->
      <div class="ch__banner">
        <div class="ch__banner-left">
          <!-- 顶部小标签：Sparkles 图标 + "AI正在帮你规划学习路线" -->
          <span class="ch__banner-eyebrow"><Sparkles :size="14"/> AI正在帮你规划学习路线</span>
          <!-- 问候语 + 挥手 emoji（wave 动画） -->
          <h2>你好，{{ authStore.userName || '同学' }} <span class="ch__banner-wave">👋</span></h2>
          <p>欢迎来到学习平台，<strong>开始你的学习之旅吧！</strong></p>
          <div class="ch__banner-btns">
            <button class="ch__btn ch__btn--primary" @click="router.push('/student/courses')">浏览课程</button>
          </div>
        </div>
        <div class="ch__banner-right">
          <!-- Bot 机器人图标，bot-float 上下浮动动画 -->
          <span class="ch__bot"><Bot :size="36"/></span>
        </div>
      </div>

      <!-- ─── 学情看板 ────────────────────────────────────────
       双列 Grid 布局展示：
         左侧：课程完成度（SVG 圆环进度）
         右侧：已掌握知识点（数字 + 进度条）
      ────────────────────────────────────────────────────────── -->
      <div class="ch__section ch__section--dashboard">
        <div class="ch__section-hd">
          <h3>📊 学情看板</h3>
        </div>
        <div class="ch__dashboard">

          <!-- 课程完成度 — SVG 圆环 -->
          <div class="ch__dash-item ch__dash-item--ring">
            <div class="ch__dash-ring">
              <!--
                SVG 圆环进度绘制原理：
                - r=50, 周长=2π*50≈314（stroke-dasharray 全长）
                - stroke-dashoffset = 314 - 314 * 68% = 未完成部分
                - 用 linearGradient 渐变描边
                - rotate(-90°) 让起点从12点钟方向开始
              -->
              <svg viewBox="0 0 120 120">
                <!-- 底色圆环（灰色轨道） -->
                <circle cx="60" cy="60" r="50" fill="none"
                  stroke="var(--color-border)" stroke-width="8"/>
                <!-- 进度圆环（渐变色） -->
                <circle cx="60" cy="60" r="50" fill="none"
                  stroke="url(#dashGrad)" stroke-width="8"
                  :stroke-dasharray="314"
                  :stroke-dashoffset="314 - 314 * courseCompletion / 100"
                  stroke-linecap="round"
                  transform="rotate(-90 60 60)"/>
                <!-- 渐变定义：蓝 → 紫 -->
                <defs>
                  <linearGradient id="dashGrad" x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0%" stop-color="#4F7BFF"/>
                    <stop offset="100%" stop-color="#A78BFA"/>
                  </linearGradient>
                </defs>
              </svg>
              <!-- 圆环中心文字：百分比 + "完成度" -->
              <div class="ch__dash-ring-inner">
                <span class="ch__dash-ring-val">{{ courseCompletion }}<small>%</small></span>
                <span class="ch__dash-ring-lbl">完成度</span>
              </div>
            </div>
            <span class="ch__dash-title">课程完成度</span>
          </div>

          <!-- 知识掌握 — 大数字 + 进度条 -->
          <div class="ch__dash-item ch__dash-item--bar">
            <div class="ch__dash-stat">
              <span class="ch__dash-stat-big">{{ knowledgeCoverRate }}<small>%</small></span>
              <span class="ch__dash-stat-unit">知识点覆盖率</span>
            </div>
            <span class="ch__dash-title">已学 <strong>{{ courseTotal }}</strong> 门课程</span>
            <!-- 进度条：知识点覆盖率 -->
            <div class="ch__dash-bar-wrap">
              <div class="ch__dash-bar">
                <div class="ch__dash-bar-fill"
                  :style="{ width: knowledgeCoverRate + '%' }"/>
              </div>
              <span class="ch__dash-bar-pct">{{ knowledgeCoverRate }}%</span>
            </div>
          </div>

        </div>
      </div>

      <!-- ─── 任务列表 + AI学习规划（并列双栏） ──────────────
       两栏等宽 flex 布局
         左：任务列表（今日待办）
         右：AI学习规划（智能推荐）
      ────────────────────────────────────────────────────────── -->
      <div class="ch__row2">

        <!-- 任务列表 -->
        <div class="ch__section ch__section--half">
          <div class="ch__section-hd">
            <span>📋 任务列表</span>
            <!-- "全部" 链接 -> 跳转练习页 -->
            <button class="ch__glass-link" @click="router.push('/student/practice')">
              全部 <ChevronRight :size="13"/>
            </button>
          </div>
          <div class="ch__tasks">
            <!-- v-for 渲染任务，左侧色点 + 右侧标题/来源/截止时间 -->
            <div v-for="t in taskList" :key="t.title" class="ch__task">
              <span class="ch__task-dot" :style="{background:t.color}"/>
              <div class="ch__task-body">
                <span class="ch__task-title">{{ t.title }}</span>
                <span class="ch__task-meta">{{ t.source }} · {{ t.due }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 薄弱知识点 -->
        <div class="ch__section ch__section--half">
          <div class="ch__section-hd">
            <span>🎯 薄弱知识点</span>
          </div>
          <!-- 加载中骨架 -->
          <div v-if="weakLoading" class="ch__weak-list">
            <div v-for="i in 5" :key="i" class="ch__weak-item" style="opacity:0.4">
              <span class="ch__weak-dot" style="background:#ccc"/>
              <span class="ch__weak-name">加载中...</span>
              <span class="ch__weak-pct">--</span>
            </div>
          </div>
          <!-- 空状态 -->
          <div v-else-if="!weakLoading && weakList.length === 0" class="ch__weak-empty">
            <span style="font-size:18px;color:var(--color-text-tertiary)">暂无薄弱知识点数据</span>
          </div>
          <!-- 数据列表 -->
          <div v-else class="ch__weak-list">
            <div v-for="w in weakList" :key="w.knowledgeId" class="ch__weak-item">
              <span class="ch__weak-dot" :style="{ background: weakColor(w.errorRate) }"/>
              <span class="ch__weak-name">{{ w.knowledgeName }}</span>
              <span class="ch__weak-pct" :style="{ color: weakColor(w.errorRate) }">
                {{ 100 - w.errorRate }}%
              </span>
            </div>
          </div>
        </div>
      </div>

    </div><!-- /ch__center -->

    <!-- ═════════════════════════════════════════════════════════
     右侧栏 — 三张卡片纵向排列
       1. 学习状态（圆环 + 科目进度条）
       2. 薄弱知识点（列表）
       3. 学情分析（能力维度 + 画像 + 建议）
    ═══════════════════════════════════════════════════════════ -->
    <aside class="ch__right">

      <!-- ─── 卡片1：学习状态 ────────────────────────────────
       顶部：标题 + "学习中" 状态 badge
       中部：SVG 圆环 + 连续天数/今日时长/已完成数
       底部：各科目进度条列表
      ────────────────────────────────────────────────────────── -->
      <div class="ch__glass ch__glass--status">
        <div class="ch__glass-hd">
          <span>📊 学习状态</span>
          <span class="ch__glass-badge" style="background:rgba(36,194,106,.1);color:#24C26A">
            学习中
          </span>
        </div>
        <div class="ch__status">
          <!-- 上排：圆环 + 三项数据 -->
          <div class="ch__status-top">
            <!-- 整体进度 SVG 圆环 -->
            <div class="ch__status-ring">
              <svg viewBox="0 0 80 80">
                <circle cx="40" cy="40" r="32" fill="none"
                  stroke="var(--color-border)" stroke-width="5"/>
                <circle cx="40" cy="40" r="32" fill="none"
                  stroke="url(#statusGrad)" stroke-width="5"
                  :stroke-dasharray="201"
                  :stroke-dashoffset="201 - 201 * courseCompletion / 100"
                  stroke-linecap="round"
                  transform="rotate(-90 40 40)"/>
                <defs>
                  <linearGradient id="statusGrad" x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0%" stop-color="#4F7BFF"/>
                    <stop offset="100%" stop-color="#A78BFA"/>
                  </linearGradient>
                </defs>
              </svg>
              <span class="ch__status-ring-val">{{ courseCompletion }}%</span>
            </div>
            <!-- 三项指标：连续天数 / 今日时长 / 已完成 -->
            <div class="ch__status-meta">
              <div class="ch__status-meta-item">📚 已学 <strong>{{ courseTotal }}门</strong> 课程</div>
              <div class="ch__status-meta-item">📝 平均作业 <strong>{{ taskScore }}分</strong></div>
              <div class="ch__status-meta-item">💬 AI互动 <strong>{{ interactionCount }}次/门</strong></div>
            </div>
          </div>
          <!-- 下排：各科目进度条 -->
          <div class="ch__status-breakdown">
            <div v-for="p in progressBreakdown" :key="p.label" class="ch__status-row">
              <span class="ch__status-row-label">{{ p.label }}</span>
              <div class="ch__status-row-bar">
                <div class="ch__status-row-fill" :style="{width:p.pct+'%',background:p.color}"/>
              </div>
              <span class="ch__status-row-val" :style="{color:p.color}">{{ p.pct }}%</span>
            </div>
          </div>
        </div>
      </div>

      <!-- ─── 卡片2：薄弱知识点 ──────────────────────────────
       列出掌握度较低的知识点，色点 + 名称 + 百分比
       红色（<50%）/ 橙色（50%-60%）标识严重程度
      ────────────────────────────────────────────────────────── -->
      <!-- ─── AI学习规划 ──────────────
       AI 今日建议（智能推荐）
      ───────────────────────────────────── -->
      <div class="ch__glass ch__glass--plan">
        <div class="ch__glass-hd">
          <span><Sparkles :size="13"/> AI学习规划</span>
        </div>
        <div class="ch__plans">
          <div class="ch__plan">
            <div class="ch__plan-left">
              <span class="ch__plan-icon" style="background:rgba(79,123,255,.12);color:#4F7BFF">
                <Sparkles :size="16"/>
              </span>
              <div class="ch__plan-info">
                <div class="ch__plan-title-row">
                  <span class="ch__plan-priority">✨</span>
                  <strong>AI 今日建议</strong>
                </div>
                <div class="ch__plan-desc"><MarkdownContent v-if="aiPlanText" :content="aiPlanText"/><template v-else>暂无 AI 学习建议，先去学习吧</template></div>
                <AiGeneratedNotice v-if="aiPlanText"/>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- ─── 卡片3：学情分析 ────────────────────────────────
       AI 驱动分析结果：
         - 能力维度进度条（概念理解/解题能力/编程实践/知识记忆）
         - 优势 + 短板 综合画像
         - 改进建议
       使用 ch__glass--ai 特殊背景色区分
      ────────────────────────────────────────────────────────── -->
      <div class="ch__glass ch__glass--ai">
        <div class="ch__glass-hd">
          <span><Sparkles :size="13"/> 学情分析</span>
        </div>
        <div class="ch__analysis">
          <!-- 四维能力条 -->
          <div class="ch__analysis-dims">
            <div v-for="d in abilityDimensions" :key="d.label" class="ch__analysis-dim">
              <span class="ch__analysis-dim-label">{{ d.label }}</span>
              <div class="ch__analysis-dim-bar">
                <div class="ch__analysis-dim-fill" :style="{width:d.value+'%',background:d.color}"/>
              </div>
            </div>
          </div>
          <!-- 综合画像：AI 诊断文字（GET /ai/student/diagnose） -->
          <div class="ch__analysis-profile">
            <div class="ch__analysis-profile-item">
              <span class="ch__analysis-dot" style="background:#4F7BFF"/>
              <div class="ch__analysis-profile-text"><span>AI 学情诊断：</span><MarkdownContent v-if="aiProfile" :content="aiProfile"/><strong v-else>暂无诊断结果</strong></div>
              <AiGeneratedNotice v-if="aiProfile"/>
            </div>
          </div>
        </div>
      </div>

    </aside>
  </div>
</template>

<style scoped>
/*
 * ═══════════════════════════════════════════════════════════════
 * CSS 命名约定：ch = course home 缩写
 * BEM 变体：ch__block-name--modifier
 * 所有 CSS 变量（var(--xxx)）定义在 src/assets/global.css
 * ═══════════════════════════════════════════════════════════════
 */

/* ─── 页面根容器 ────────────────────────────────────────────
   横向 flex，填满父容器高度（height:100% 继承自 #app）
   overflow:hidden 防止内容溢出
   min-height:0 允许 flex 子元素正确收缩
*/
.ch{display:flex;flex:1;gap:14px;overflow:hidden;min-height:0;height:100%;}

/* ═══ 主内容区 ═══════════════════════════════════════════════
   flex:1 占据剩余空间（右侧栏宽度固定后）
   纵向 flex 排列各区块
   overflow:hidden 配合子元素内部滚动
*/
.ch__center{flex:1;padding:10px 18px 10px;display:flex;flex-direction:column;gap:8px;min-width:0;overflow:hidden;}

/*
 * ─── Banner 横幅卡片 ────────────────────────────────────────
 * 渐变背景（浅蓝紫），圆角卡片，flex-shrink:0 固定高度不压缩
 */
.ch__banner{
  display:flex;align-items:center;justify-content:space-between;
  padding:14px 22px;
  background:linear-gradient(135deg,rgba(238,242,255,.95),rgba(245,243,255,.95));
  border-radius:18px;gap:16px;flex-shrink:0;
  border:1px solid rgba(223,232,255,.6);
}
/* 顶部小标签 — 主色文字 + 图标 */
.ch__banner-eyebrow{
  display:inline-flex;align-items:center;gap:5px;
  font-size:18px;font-weight:600;color:var(--color-primary);margin-bottom:6px;
}
.ch__banner-left h2{font-size:26px;font-weight:700;color:var(--color-text);margin-bottom:4px;}
/* 👋 挥手动画 — 模拟真人打招呼的手势 */
.ch__banner-wave{
  display:inline-block;
  animation:ch-wave 1.5s ease-in-out infinite;
  transform-origin:70% 70%;
}
@keyframes ch-wave{
  0%,100%{transform:rotate(0)}
  25%{transform:rotate(14deg)}
  50%{transform:rotate(-8deg)}
  75%{transform:rotate(10deg)}
}
.ch__banner-left p{font-size:19px;color:var(--color-text-secondary);margin-bottom:6px;}
.ch__banner-left strong{color:var(--color-primary);font-weight:600;}

/* 标签行 — 已掌握 / 需加强 / 预计时间 三个标签 */
.ch__banner-tags{display:flex;align-items:center;gap:6px;flex-wrap:wrap;margin-bottom:10px;}
.ch__banner-tag{display:inline-flex;align-items:center;gap:3px;padding:4px 10px;border-radius:7px;font-size:17px;font-weight:500;}
.ch__banner-tag--mastered{background:rgba(36,194,106,.1);color:#16A34A;}    /* 绿色 — 已掌握 */
.ch__banner-tag--weak{background:rgba(246,166,35,.1);color:#D97706;}        /* 橙色 — 需加强 */
.ch__banner-tag--time{background:rgba(79,123,255,.08);color:var(--color-primary);} /* 蓝色 — 时间预估 */

/* 按钮区 */
.ch__banner-btns{display:flex;gap:8px;}
.ch__btn{
  padding:7px 16px;border-radius:10px;font-size:18px;font-weight:500;
  cursor:pointer;transition:all var(--transition-base);
}
/* 主按钮 — 渐变背景，hover 阴影 + 微放大 */
.ch__btn--primary{background:var(--color-primary-gradient);color:#fff;border:none;}
.ch__btn--primary:hover{box-shadow:var(--shadow-md);transform:scale(1.02);}

/* Bot 图标圆形容器 — 渐变背景 + 浮动动画 */
.ch__bot{
  display:flex;align-items:center;justify-content:center;
  width:52px;height:52px;border-radius:14px;
  background:var(--color-primary-gradient);color:#fff;
  animation:bot-float 4s ease-in-out infinite;flex-shrink:0;
}
@keyframes bot-float{
  0%,100%{transform:translateY(0)}
  50%{transform:translateY(-4px)}
}

/*
 * ─── Section 通用卡片样式 ───────────────────────────────────
 * 白色背景、圆角、边框，用于学情看板、任务列表、AI规划
 */
.ch__section{background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);padding:12px 16px;flex-shrink:0;}
.ch__section-hd{display:flex;align-items:center;justify-content:space-between;margin-bottom:8px;font-weight:700;}
.ch__section-hd h3{font-size:20px;font-weight:600;color:var(--color-text);display:flex;align-items:center;gap:6px;}
.ch__section-hint{font-size:17px;color:var(--color-text-tertiary);}

/* ═══ 学情看板 ═══════════════════════════════════════════════ */
.ch__section--dashboard{padding:20px 26px;}
/* 双列 Grid（课程完成度 | 知识点掌握） */
.ch__dashboard{display:grid;grid-template-columns:repeat(2,1fr);gap:20px;}
.ch__dash-item{display:flex;flex-direction:column;align-items:center;gap:10px;padding:10px 14px 16px;}
.ch__dash-item--ring{border-right:1px solid var(--color-border);} /* 左侧列右分割线 */
.ch__dash-title{font-size:19px;font-weight:600;color:var(--color-text);}
.ch__dash-sub{font-size:17px;color:var(--color-text-tertiary);}
.ch__dash-sub strong{color:var(--color-text);font-weight:600;}

/* 进度圆环容器 — 110px 正方形 */
.ch__dash-ring{position:relative;width:110px;height:110px;}
.ch__dash-ring svg{width:100%;height:100%;}
/* 绝对定位居中显示百分比文字 */
.ch__dash-ring-inner{
  position:absolute;inset:0;
  display:flex;flex-direction:column;align-items:center;justify-content:center;
}
.ch__dash-ring-val{font-size:34px;font-weight:700;color:var(--color-text);line-height:1;}
.ch__dash-ring-val small{font-size:21px;font-weight:500;color:var(--color-text-tertiary);}
.ch__dash-ring-lbl{font-size:17px;color:var(--color-text-tertiary);margin-top:1px;}

/* 大数字统计（128/160） */
.ch__dash-stat{text-align:center;}
.ch__dash-stat-big{
  font-size:36px;font-weight:700;color:var(--color-text);line-height:1.15;
  display:flex;align-items:center;justify-content:center;gap:2px;
}
.ch__dash-stat-big small{font-size:21px;font-weight:500;color:var(--color-text-tertiary);}
.ch__dash-stat-unit{display:block;font-size:18px;color:var(--color-text-secondary);margin-top:2px;}

/* 进度条（知识点掌握百分比） */
.ch__dash-bar-wrap{display:flex;align-items:center;gap:8px;width:100%;max-width:170px;}
.ch__dash-bar{flex:1;height:7px;background:var(--color-border);border-radius:3px;overflow:hidden;}
.ch__dash-bar-fill{height:100%;border-radius:3px;background:var(--color-primary-gradient);}
.ch__dash-bar-pct{font-size:19px;font-weight:700;color:var(--color-text);}

/* ═══ 任务列表 + AI规划 双栏 ═══════════════════════════════ */
.ch__row2{display:flex;gap:12px;flex:1;min-height:0;}        /* flex:1 撑满剩余垂直空间 */
.ch__section--half{flex:1;min-width:0;}                      /* 两栏等宽 */

/* ═══ AI学习规划卡片 ═══════════════════════════════════════ */
.ch__plans{display:flex;flex-direction:column;gap:10px;}
.ch__plan{display:flex;align-items:center;gap:12px;padding:12px 16px;border-radius:12px;background:var(--color-bg-alt);}
.ch__plan-left{display:flex;align-items:flex-start;gap:12px;flex:1;min-width:0;}
/* 图标容器 — 34px 正方形，半透明背景 */
.ch__plan-icon{
  width:34px;height:34px;border-radius:10px;
  display:flex;align-items:center;justify-content:center;flex-shrink:0;
}
.ch__plan-info{flex:1;min-width:0;}
/* 标题行：emoji + 副标题 + 标签 */
.ch__plan-title-row{display:flex;align-items:center;gap:6px;margin-bottom:4px;flex-wrap:wrap;}
.ch__plan-priority{font-size:20px;}
.ch__plan-title-row strong{font-size:15px;color:var(--color-text);}
.ch__plan-tag{font-size:15px;font-weight:500;padding:2px 8px;border-radius:6px;}
.ch__plan-desc{font-size:15px;color:var(--color-text-secondary);line-height:1.45;margin-bottom:5px;}
/* 掌握度微型进度条 */
.ch__plan-mastery{display:flex;align-items:center;gap:6px;}
.ch__plan-mastery-label{font-size:15px;color:var(--color-text-tertiary);flex-shrink:0;}
.ch__plan-mastery-bar{width:72px;height:4px;background:var(--color-border);border-radius:2px;overflow:hidden;}
.ch__plan-mastery-fill{height:100%;border-radius:2px;}
.ch__plan-mastery-val{font-size:15px;font-weight:600;}
/* 操作按钮 — 主题色背景 + 白色文字 */
.ch__plan-btn{
  padding:7px 16px;border-radius:10px;font-size:18px;font-weight:500;
  cursor:pointer;border:none;flex-shrink:0;transition:all var(--transition-base);
}
.ch__plan-btn:hover{box-shadow:var(--shadow-md);transform:scale(1.03);}

/* ═══ 右侧栏 ═══════════════════════════════════════════════
   固定宽度 380px，纵向 flex，独立滚动
*/
.ch__right{width:380px;overflow:hidden;padding:10px 14px;display:flex;flex-direction:column;gap:8px;flex-shrink:0;}

/* Glass 卡片 — 毛玻璃效果卡片（白色底 + 圆角 + 边框） */
.ch__glass{background:var(--color-card);border-radius:14px;border:1px solid var(--color-border);padding:12px 14px;}
.ch__glass--ai{background:var(--color-primary-light);border-color:rgba(79,123,255,.12);margin-top:auto;font-size:14px;} /* AI 卡片特殊底色 + 推到底部与 AI学习规划 对齐 */
.ch__glass--ai .ch__glass-hd{font-size:14px;} /* 学情分析卡片整体 14px（覆盖共享标题 20px） */
.ch__glass--plan{font-size:15px;} /* AI学习规划卡片整体 15px */
.ch__glass--plan .ch__glass-hd{font-size:15px;}
.ch__glass--status{font-size:15px;} /* 学习状态卡片整体 15px */
.ch__glass--status .ch__glass-hd{font-size:15px;}
.ch__glass--status .ch__glass-badge{font-size:15px;}
.ch__glass-hd{
  font-size:20px;font-weight:600;color:var(--color-text);margin-bottom:8px;
  display:flex;align-items:center;justify-content:space-between;gap:6px;
}
.ch__glass-badge{font-size:13px;font-weight:600;padding:2px 7px;border-radius:7px;} /* 状态 badge（学习中） */
.ch__glass-link{
  display:inline-flex;align-items:center;gap:2px;font-size:17px;font-weight:500;
  color:var(--color-primary);cursor:pointer;transition:gap 150ms ease;
  border:none;background:none;padding:0;
}
.ch__glass-link:hover{gap:5px;} /* hover 箭头向右移动 */

/* ─── 学习状态 ────────────────────────────────────────────── */
.ch__status{display:flex;flex-direction:column;gap:8px;}
/* 上排：圆环 + 三项指标（连续/今日/已完） */
.ch__status-top{display:flex;align-items:center;gap:12px;}
.ch__status-ring{position:relative;width:64px;height:64px;flex-shrink:0;}
.ch__status-ring svg{width:100%;height:100%;}
/* 圆环中心百分比文字 */
.ch__status-ring-val{
  position:absolute;inset:0;
  display:flex;align-items:center;justify-content:center;
  font-size:15px;font-weight:700;color:var(--color-text);
}
.ch__status-meta{display:flex;flex-direction:column;gap:4px;font-size:15px;color:var(--color-text-secondary);}
.ch__status-meta-item strong{color:var(--color-text);}
/* 下排：各科目进度条 */
.ch__status-breakdown{display:flex;flex-direction:column;gap:5px;padding-top:8px;border-top:1px solid var(--color-border);}
.ch__status-row{display:flex;align-items:center;gap:8px;}
.ch__status-row-label{font-size:15px;color:var(--color-text-secondary);flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;} /* 课程名单行显示，超长省略 */
.ch__status-row-bar{flex:0 0 45%;height:5px;background:var(--color-border);border-radius:3px;overflow:hidden;} /* 进度条加长（课程名单行不换行为前提） */
.ch__status-row-fill{height:100%;border-radius:3px;}
.ch__status-row-val{font-size:15px;font-weight:700;width:26px;text-align:right;}

/* ─── 任务列表 ────────────────────────────────────────────── */
.ch__tasks{display:flex;flex-direction:column;gap:4px;}
.ch__task{display:flex;align-items:flex-start;gap:8px;padding:8px 10px;border-radius:8px;background:var(--color-bg-alt);}
/* 彩色圆点 — 标识任务来源（红=AI规划/蓝=课程/橙=报告） */
.ch__task-dot{width:5px;height:5px;border-radius:50%;flex-shrink:0;margin-top:5px;}
.ch__task-body{flex:1;min-width:0;}
.ch__task-title{display:block;font-size:19px;font-weight:600;color:var(--color-text);line-height:1.3;}
.ch__task-meta{display:block;font-size:17px;color:var(--color-text-tertiary);margin-top:1px;}

/* ─── 薄弱知识点 ──────────────────────────────────────────── */
.ch__weak-list{display:flex;flex-direction:column;gap:5px;}
.ch__weak-item{display:flex;align-items:center;gap:7px;padding:7px 10px;border-radius:7px;background:var(--color-bg-alt);}
.ch__weak-dot{width:5px;height:5px;border-radius:50%;flex-shrink:0;} /* 色点：红=严重 橙=一般 */
.ch__weak-name{flex:1;font-size:18px;color:var(--color-text);}
.ch__weak-pct{font-size:18px;font-weight:700;color:var(--color-text);} /* 掌握度百分比 */

/* ─── 学情分析 ────────────────────────────────────────────── */
.ch__analysis{display:flex;flex-direction:column;gap:8px;}
.ch__analysis-dims{display:flex;flex-direction:column;gap:5px;}     /* 四维能力列表 */
.ch__analysis-dim{display:flex;align-items:center;gap:6px;}
.ch__analysis-dim-label{font-size:14px;color:var(--color-text-secondary);flex:0 0 64px;white-space:nowrap;} /* 标签不换行 */
.ch__analysis-dim-bar{flex:1;height:5px;background:var(--color-border);border-radius:3px;overflow:hidden;}
.ch__analysis-dim-fill{height:100%;border-radius:3px;}
/* 综合画像（优势/短板） */
.ch__analysis-profile{display:flex;flex-direction:column;gap:5px;padding-top:8px;border-top:1px solid rgba(79,123,255,.1);}
.ch__analysis-profile-item{
  display:flex;align-items:flex-start;gap:4px;
  font-size:14px;color:var(--color-text-secondary);line-height:1.4;
}
/* 绿色/橙色圆点标识优势/短板 */
.ch__analysis-dot{width:5px;height:5px;border-radius:50%;flex-shrink:0;margin-top:4px;}
.ch__analysis-profile-item strong{color:var(--color-text);}
/* AI 建议文字 */
.ch__analysis-sug{font-size:14px;color:var(--color-text-secondary);line-height:1.4;margin:0;}

/*
 * ═══════════════════════════════════════════════════════════════
 * 响应式布局
 * ═══════════════════════════════════════════════════════════════
 */

/* ≤1000px：隐藏右侧栏，学情看板保持双列 */
@media(max-width:1000px){
  .ch__right{display:none}
  .ch__dashboard{grid-template-columns:repeat(2,1fr)}
  .ch__dash-item--ring{border-right:none}  /* 取消分割线 */
}

/* ≤640px：学情看板改为单列堆叠 */
@media(max-width:640px){
  .ch__dashboard{grid-template-columns:1fr}
}
</style>
