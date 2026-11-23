export const courseHeroData = {
  title: '我的课程',
  totalCourses: 6,
  totalStudents: 237,
  avgMastery: 74,
  aiSuggestions: 5,
}

export const courseStats = [
  { id: 's1', label: '课程总数', value: 6, suffix: '门', subtitle: '本学期授课', icon: 'BookOpen', color: '#4F7BFF' },
  { id: 's2', label: '覆盖学生', value: 237, suffix: '名', subtitle: '3个学院', icon: 'Users', color: '#6D5EF9' },
  { id: 's3', label: '平均掌握率', value: 74, suffix: '%', subtitle: '较上月 ↑5%', icon: 'Target', color: '#24C26A' },
  { id: 's4', label: '作业提交率', value: 86, suffix: '%', subtitle: '较上周 ↑3%', icon: 'CheckCircle2', color: '#06B6D4' },
  { id: 's5', label: 'AI建议', value: 5, suffix: '条', subtitle: '待查看', icon: 'Sparkles', color: '#F6A623' },
]

export const courses = [
  {
    id: 'c1', name: '高等数学A', code: 'MATH101', credits: 4,
    classCount: 2, studentCount: 42, status: 'active',
    masteryRate: 72, submitRate: 88,
    weekCurrent: 8, weekTotal: 16,
    logoColor: '#4F7BFF', logoIcon: 'BookOpen',
    tags: [
      { label: '重积分', icon: 'AlertTriangle', color: '#FF7D00' },
      { label: '8份待批', icon: 'FileText', color: '#4F7BFF' },
      { label: '3条提问', icon: 'MessageSquare', color: '#6D5EF9' },
      { label: '截止4/20', icon: 'Calendar', color: '#94A3B8' },
    ],
    aiSuggestion: '建议增加一次重积分专题训练',
    aiExpectedGain: 8,
    route: '/teacher/course/c1',
  },
  {
    id: 'c2', name: '数据结构', code: 'CS201', credits: 3,
    classCount: 1, studentCount: 38, status: 'active',
    masteryRate: 68, submitRate: 82,
    weekCurrent: 6, weekTotal: 16,
    logoColor: '#6D5EF9', logoIcon: 'Code2',
    tags: [
      { label: '二叉树', icon: 'AlertTriangle', color: '#FF7D00' },
      { label: '5份待批', icon: 'FileText', color: '#4F7BFF' },
      { label: '2条提问', icon: 'MessageSquare', color: '#6D5EF9' },
    ],
    aiSuggestion: '二叉树遍历是薄弱点，建议增加编程练习',
    aiExpectedGain: 12,
    route: '/teacher/course/c2',
  },
  {
    id: 'c3', name: '概率论与数理统计', code: 'MATH201', credits: 3,
    classCount: 2, studentCount: 40, status: 'active',
    masteryRate: 88, submitRate: 94,
    weekCurrent: 10, weekTotal: 16,
    logoColor: '#24C26A', logoIcon: 'BarChart3',
    tags: [
      { label: '良好', icon: 'CheckCircle2', color: '#24C26A' },
      { label: '2份待批', icon: 'FileText', color: '#4F7BFF' },
    ],
    aiSuggestion: '当前进度良好，可提前引入统计应用案例',
    aiExpectedGain: 5,
    route: '/teacher/course/c3',
  },
  {
    id: 'c4', name: '线性代数B', code: 'MATH102', credits: 4,
    classCount: 1, studentCount: 45, status: 'upcoming',
    masteryRate: 0, submitRate: 0,
    weekCurrent: 0, weekTotal: 16,
    logoColor: '#F6A623', logoIcon: 'Grid3X3',
    tags: [
      { label: '下学期', icon: 'Calendar', color: '#94A3B8' },
    ],
    aiSuggestion: '基于历史数据，建议提前准备矩阵运算可视化素材',
    aiExpectedGain: 0,
    route: '/teacher/course/c4',
  },
  {
    id: 'c5', name: '离散数学', code: 'CS301', credits: 3,
    classCount: 1, studentCount: 35, status: 'ended',
    masteryRate: 81, submitRate: 90,
    weekCurrent: 16, weekTotal: 16,
    logoColor: '#FF5C6C', logoIcon: 'Binary',
    tags: [
      { label: '已结课', icon: 'CheckCircle2', color: '#24C26A' },
      { label: '均分81', icon: 'Target', color: '#4F7BFF' },
    ],
    aiSuggestion: '本课程掌握率81%，可导出教学总结用于下学期优化',
    aiExpectedGain: 0,
    route: '/teacher/course/c5',
  },
  {
    id: 'c6', name: '数学建模', code: 'MATH301', credits: 2,
    classCount: 1, studentCount: 37, status: 'active',
    masteryRate: 79, submitRate: 87,
    weekCurrent: 12, weekTotal: 16,
    logoColor: '#06B6D4', logoIcon: 'FunctionSquare',
    tags: [
      { label: '3份待批', icon: 'FileText', color: '#4F7BFF' },
      { label: '1条提问', icon: 'MessageSquare', color: '#6D5EF9' },
    ],
    aiSuggestion: '可引入实际工程案例提升学生建模兴趣',
    aiExpectedGain: 6,
    route: '/teacher/course/c6',
  },
]

export const filterOptions = ['全部', '进行中', '本学期', '历史课程']
export const sortOptions = ['掌握率', '最新', '课程名称']
