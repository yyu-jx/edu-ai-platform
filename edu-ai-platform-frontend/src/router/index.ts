/*
 * ═══════════════════════════════════════════════════════════════
 * Vue Router 路由配置
 * ═══════════════════════════════════════════════════════════════
 * 两大模块：
 *   学生端 (Student) — Dashboard、AI辅导、课程、练习等
 *   教师端 (Teacher) — 工作台、课程管理、学情分析、题库等
 *
 * 使用 HTML5 History 模式（无 # 号 URL）
 * 组件采用懒加载，Vite 自动做代码分割
 * afterEach 钩子设置页面标题
 * ═══════════════════════════════════════════════════════════════
 */
import { createRouter, createWebHistory } from 'vue-router'
import TeacherLayout from '@/components/teacher/layout/TeacherLayout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    /*
     * ═════════════════════════════════════════════════════════
     * 根路径 → 登录页（应用入口）
     * ═════════════════════════════════════════════════════════
     */
    {
      path: '/',
      redirect: '/login',
    },

    /*
     * ═════════════════════════════════════════════════════════
     * 登录页 — 玻璃拟态动画登录界面
     * ═════════════════════════════════════════════════════════
     */
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/LoginView.vue'),
    },

    /*
     * ═════════════════════════════════════════════════════════
     * 登录成功过渡页
     * ═════════════════════════════════════════════════════════
     */
    {
      path: '/login-success',
      name: 'LoginSuccess',
      component: () => import('@/views/LoginSuccess.vue'),
    },

    /*
     * ═════════════════════════════════════════════════════════
     * 学生 Dashboard（登录后跳转目标）
     * ═════════════════════════════════════════════════════════
     */
    {
      path: '/dashboard',
      name: 'dashboard',
      component: () => import('@/views/student/Dashboard.vue'),
    },

    /*
     * ═════════════════════════════════════════════════════════
     * 教师端路由 — 使用 TeacherLayout 布局包裹
     * ═════════════════════════════════════════════════════════
     */
    {
      path: '/teacher',
      component: TeacherLayout,  // 教师端布局（Header + Sidebar）
      children: [
        // 默认重定向到教师首页
        { path: '', redirect: { name: 'TeacherHome' } },

        /*
         * ─── 教师首页/工作台 ──────────────────────────────
         */
        { path: 'home', name: 'TeacherHome',
          component: () => import('@/views/teacher/Home.vue') },
        { path: 'workbench', name: 'Workbench',
          component: () => import('@/views/teacher/Workbench.vue') },

        /*
         * ─── 课程管理 ─────────────────────────────────────
         */
        { path: 'course', name: 'MyCourses',
          component: () => import('@/views/teacher/MyCourses.vue') },
        { path: 'course/:id', name: 'CourseDetail',
          component: () => import('@/views/teacher/CourseDetail.vue') },
        { path: 'courseware-preview/:id?', name: 'CoursewarePreview',
          component: () => import('@/views/teacher/CoursewarePreview.vue') },
        { path: 'courseware-viewer/:id', name: 'CoursewareViewer',
          component: () => import('@/views/teacher/CoursewareViewer.vue') },

        /*
         * ─── 教学流程 ─────────────────────────────────────
         */
        { path: 'teaching-workflow', name: 'TeachingWorkflow',
          component: () => import('@/views/teacher/TeachingWorkflow.vue') },
        { path: 'teaching-workflow-v2', name: 'TeachingWorkflowV2',
          component: () => import('@/views/teacher/TeachingWorkflowV2.vue') },

        /*
         * ─── 作业批改 ─────────────────────────────────────
         */
        { path: 'grading/:id', name: 'GradingWorkspace',
          component: () => import('@/views/teacher/GradingWorkspace.vue') },
        { path: 'assignments', name: 'AssignmentCenter',
          component: () => import('@/views/teacher/AssignmentCenter.vue') },
        { path: 'assignments/list', name: 'AssignmentList',
          component: () => import('@/views/teacher/AssignmentList.vue') },

        /*
         * ─── 任务中心 ─────────────────────────────────────
         */
        { path: 'tasks', name: 'TaskCenter',
          component: () => import('@/views/teacher/TaskCenter.vue') },
        { path: 'tasks/create', name: 'CreateTask',
          component: () => import('@/views/teacher/CreateTask.vue') },

        /*
         * ─── 学情分析与题库 ──────────────────────────────
         */
        { path: 'analytics', name: 'LearningAnalytics',
          component: () => import('@/views/teacher/LearningAnalytics.vue') },
        { path: 'practice', name: 'TeacherPractice',
          component: () => import('@/views/teacher/PracticeCenter.vue') },
        { path: 'question-bank', name: 'QuestionBank',
          component: () => import('@/views/teacher/QuestionBank.vue') },
        { path: 'student-qa', name: 'StudentQA',
          component: () => import('@/views/teacher/StudentQA.vue') },

        /*
         * ─── 知识图谱 ─────────────────────────────────────
         */
        { path: 'knowledge', name: 'KnowledgeGraph',
          component: () => import('@/views/shared/KnowledgeGraph.vue') },

        /*
         * ─── 系统设置 ─────────────────────────────────────
         */
        { path: 'settings', name: 'SystemSettings',
          component: () => import('@/views/teacher/SystemSettings.vue') },

        /*
         * ─── 教师端 404 兜底 ──────────────────────────────
         */
        { path: ':pathMatch(.*)*', name: 'ComingSoon',
          component: () => import('@/views/teacher/ComingSoon.vue') },
      ],
    },

    /*
     * ═════════════════════════════════════════════════════════
     * 学生端路由 — 使用 StudentLayout 布局包裹
     * ═════════════════════════════════════════════════════════
     */
    {
      path: '/student',
      component: () => import('@/components/student/StudentLayout.vue'),
      children: [
        // 默认重定向到学生首页
        { path: '', redirect: { name: 'StudentDashboard' } },

        /*
         * ─── 学生首页 ─────────────────────────────────────
         */
        { path: 'dashboard', name: 'StudentDashboard',
          component: () => import('@/views/student/Dashboard.vue') },

        /*
         * ─── AI 智能辅导 ──────────────────────────────────
         */
        { path: 'ai-tutor', name: 'AITutor',
          component: () => import('@/views/student/other/AITutor.vue') },

        /*
         * ─── 代码学者 ─────────────────────────────────────
         */
        { path: 'code-scholar', name: 'CodeScholar',
          component: () => import('@/views/student/other/CodeScholar.vue') },

        /*
         * ─── 课程 ─────────────────────────────────────────
         */
        { path: 'courses', name: 'StudentCourses',
          component: () => import('@/views/student/other/Courses.vue') },
        { path: 'courses/:id', name: 'StudentCourseDetail',
          component: () => import('@/views/student/other/CourseDetail.vue') },

        /*
         * ─── 练习与作业 ──────────────────────────────────
         */
        { path: 'practice', name: 'StudentPractice',
          component: () => import('@/views/student/other/Practice.vue') },
        { path: 'homework', name: 'StudentHomework',
          component: () => import('@/views/student/other/Homework.vue') },
        { path: 'task/:id', name: 'TaskDo',
          component: () => import('@/views/student/other/TaskDo.vue') },

        /*
         * ─── 学习进度 ─────────────────────────────────────
         */
        { path: 'progress', name: 'StudentProgress',
          component: () => import('@/views/student/other/Progress.vue') },

        /*
         * ─── 学生端 404 兜底 → 重定向回首页 ──────────────
         */
        { path: ':pathMatch(.*)*', redirect: { name: 'StudentDashboard' } },
      ],
    },

    /*
     * ═════════════════════════════════════════════════════════
     * 兼容旧路由 + 全局 404 兜底
     * ═════════════════════════════════════════════════════════
     */
    // 旧版路径兼容重定向
    { path: '/student/dashboard', redirect: '/' },

    // 全局未匹配路由 → 回首页
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

/*
 * 路由前置守卫：登录鉴权
 * 未登录访问业务页（学生/教师端）→ 跳转登录页
 */
const PUBLIC_ROUTES = ['Login', 'LoginSuccess']
router.beforeEach((to) => {
  // 公开路由放行
  if (PUBLIC_ROUTES.includes(to.name as string)) return true
  // 已登录（存在 token）放行
  const token = localStorage.getItem('edutwin_token')
  if (token) return true
  // 未登录 → 跳登录页
  return { name: 'Login' }
})

/*
 * 路由后置守卫：动态设置页面标题
 * 标题格式："{页面名称} · 智能教学系统"
 */
router.afterEach((to) => {
  const pageTitle = (to.name as string) || ''
  document.title = pageTitle ? `${pageTitle} · 智能教学系统` : '智能教学系统'
})

export default router
