export const teacherInfo = {
  name: '王教授',
  title: '数学系教授',
  avatar: '',
  greeting: '上午好',
  semester: '2025年春季学期',
  week: 8,
  dayOfWeek: '星期一',
}

export const menuItems = [
  { id: 'home', label: '首页', icon: 'Home', route: '/teacher/home' },
  { id: 'workbench', label: 'AI智教', icon: 'LayoutDashboard', route: '/teacher/workbench' },
  { id: 'course', label: '课程管理', icon: 'BookOpen', route: '/teacher/course' },
  { id: 'student', label: '备课面板', icon: 'Users', route: '/teacher/question-bank' },
  { id: 'settings', label: '系统设置', icon: 'Settings', route: '/teacher/settings' },
]

export const quickActions = [
  { id: 'gen-courseware', label: '生成课件', icon: 'FilePlus', gradient: 'linear-gradient(135deg, #4F7BFF, #6D5EF9)', route: '/teacher/question-bank?tab=courseware' },
  { id: 'ai-quiz', label: 'AI出题', icon: 'Brain', gradient: 'linear-gradient(135deg, #6D5EF9, #A855F7)', route: '/teacher/homework' },
  { id: 'assign-hw', label: '布置作业', icon: 'ClipboardList', gradient: 'linear-gradient(135deg, #24C26A, #06B6D4)', route: '/teacher/homework' },
  { id: 'report', label: '学情报告', icon: 'BarChart3', gradient: 'linear-gradient(135deg, #F6A623, #FF5C6C)', route: '/teacher/analytics' },
]

export const stats = [
  { id: 'pending-review', label: '待批改作业', value: 18, suffix: '份', trend: 12, icon: 'FileSearch', color: '#4F7BFF', route: '/teacher/homework' },
  { id: 'pending-reply', label: '待回复学生', value: 7, suffix: '位', trend: -8, icon: 'MessageSquare', color: '#6D5EF9', route: '/teacher/analytics' },
  { id: 'class-warning', label: '班级预警', value: 3, suffix: '个', trend: 0, icon: 'AlertTriangle', color: '#F6A623', route: '/teacher/analytics' },
  { id: 'avg-mastery', label: '平均掌握率', value: 78, suffix: '%', trend: 5, icon: 'Target', color: '#24C26A', route: '/teacher/analytics' },
  { id: 'submit-rate', label: '作业提交率', value: 86, suffix: '%', trend: -3, icon: 'CheckCircle2', color: '#06B6D4', route: '/teacher/homework' },
]

export const tasks = [
  {
    id: 't1', title: '批改：重积分作业', subtitle: '高等数学A · 计科2101班',
    deadline: '截止 18:00', deadlineLabel: '截止 18:00', status: 'urgent',
    count: 12, countLabel: '份', countColor: '#ff3333',
    tagLabel: '紧急', tagColor: '#ff3333',
    iconBg: '#fff2e6', iconColor: '#ff523b', route: '/teacher/homework',
  },
  {
    id: 't2', title: '回复学生提问', subtitle: '二叉树遍历 · 3人提问',
    deadline: '', deadlineLabel: '待回复', status: 'pending',
    count: 5, countLabel: '条', countColor: '#ff3333',
    tagLabel: '待回复', tagColor: '#ff7d00',
    iconBg: '#fff2e6', iconColor: '#ff523b', route: '/teacher/analytics',
  },
  {
    id: 't3', title: '批改：二叉树编程作业', subtitle: '数据结构 · 软工2102班',
    deadline: '截止明天', deadlineLabel: '截止明天', status: 'pending',
    count: 6, countLabel: '份', countColor: '#ff7d00',
    tagLabel: '待处理', tagColor: '#ff7d00',
    iconBg: '#e8f1ff', iconColor: '#3b7fff', route: '/teacher/homework',
  },
  {
    id: 't4', title: '发布新作业', subtitle: '线性代数作业 · 计科2103班',
    deadline: '', deadlineLabel: '草稿已保存', status: 'in-progress',
    count: undefined, countLabel: '', countColor: '',
    tagLabel: '进行中', tagColor: '#3b7fff',
    iconBg: '#e8f1ff', iconColor: '#3b7fff', route: '/teacher/homework',
  },
]

export const classes = [
  {
    id: 'c1', courseName: '高等数学A', className: '计科2101班',
    studentCount: 42, masteryRate: 72, submitRate: 88,
    riskLevel: 'medium', weakTag: '重积分薄弱', weakTagColor: '#ff7d00',
    iconBg: '#e8f1ff', iconColor: '#3b7fff', route: '/teacher/analytics',
  },
  {
    id: 'c2', courseName: '数据结构', className: '软工2102班',
    studentCount: 38, masteryRate: 68, submitRate: 82,
    riskLevel: 'high', weakTag: '二叉树薄弱', weakTagColor: '#ff7d00',
    iconBg: '#e6f9ef', iconColor: '#00b46e', route: '/teacher/analytics',
  },
  {
    id: 'c3', courseName: '高等数学A', className: '计科2103班',
    studentCount: 40, masteryRate: 75, submitRate: 90,
    riskLevel: 'low', weakTag: '良好', weakTagColor: '#00b46e',
    iconBg: '#e6f9ef', iconColor: '#00b46e', route: '/teacher/analytics',
  },
]

export const advice = [
  {
    id: 'a1', title: '建议重点讲解：重积分变量替换',
    analysis: '计科2101班连续3次正确率低于40%，建议增加专题练习',
    dataSource: '',
    action: '查看分析',
    category: 'suggestion',
  },
  {
    id: 'a2', title: '学情预警：软工2102班提交率下降',
    analysis: '近2周作业提交率从90%降至82%，建议关注学生动态并发送提醒',
    dataSource: '',
    action: '查看详情',
    category: 'warning',
  },
  {
    id: 'a3', title: '优秀案例推荐',
    analysis: '计科2103班导数模块全班掌握度达92%，可将该班教学方法推广至其他班级',
    dataSource: '',
    action: '查看案例',
    category: 'recommend',
  },
]

export const trendData = [
  { date: '周一', value: 82, label: '周一' },
  { date: '周二', value: 85, label: '周二' },
  { date: '周三', value: 78, label: '周三' },
  { date: '周四', value: 88, label: '周四' },
  { date: '周五', value: 86, label: '周五' },
  { date: '周六', value: 90, label: '周六' },
  { date: '周日', value: 85, label: '周日' },
]

export const workbenchData = {
  teacher: teacherInfo,
  stats, tasks, classes, advice,
  trend: trendData,
  quickActions,
}
