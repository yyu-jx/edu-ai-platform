export const courseDetail = {
  id: 'c1', name: '高等数学A', code: 'MATH101', credits: 4,
  semester: '2025年春季学期', week: 8, className: '计科2101 · 计科2102',
  classCount: 2, studentCount: 82, logoColor: '#4F7BFF',
  tags: [
    { label: '必修课', icon: 'BookOpen', color: '#4F7BFF' },
    { label: '重积分薄弱', icon: 'AlertTriangle', color: '#FF7D00' },
    { label: '第8周', icon: 'Calendar', color: '#24C26A' },
    { label: '11份待批改', icon: 'FileText', color: '#6D5EF9' },
  ],
  pendingTasks: 11, avgMastery: 72, unanswered: 5,
}

export const aiInsight = {
  title: 'AI教学洞察',
  summary: '根据最近三周课堂情况，AI发现：重积分变量替换连续三周正确率低于45%。建议增加一次专题训练。',
  expectedGain: 9,
}

export const courseStats = [
  { id: 's1', label: '课程人数', value: 82, suffix: '人', subtitle: '2个班级', icon: 'Users', color: '#4F7BFF', route: '' },
  { id: 's2', label: '掌握率', value: 72, suffix: '%', subtitle: '较上月 ↑5%', icon: 'Target', color: '#24C26A', route: '' },
  { id: 's4', label: '高风险学生', value: 8, suffix: '人', subtitle: '需重点干预', icon: 'AlertTriangle', color: '#F6A623', route: '' },
]

export const knowledgeItems = [
  { name: '极限与连续', mastery: 85 },
  { name: '导数与微分', mastery: 78 },
  { name: '积分学基础', mastery: 72 },
  { name: '重积分', mastery: 45 },
  { name: '矩阵运算', mastery: 80 },
  { name: '微分方程', mastery: 68 },
]

export const suggestions = [
  { id: 'sg1', text: '建议增加：重积分专题训练' },
  { id: 'sg2', text: '推荐课堂互动：变量替换演示' },
  { id: 'sg3', text: '建议课后布置：专项练习15题' },
]

export const students = [
  { id: 'st1', name: '张明', avatar: '', mastery: 78, aiAdvice: '建议增加证明题训练', interaction: 4, status: 'normal', recentScores: [72,75,78,80,82] },
  { id: 'st2', name: '李华', avatar: '', mastery: 62, aiAdvice: '建议重点复习变量替换', interaction: 3, status: 'warning', recentScores: [65,60,58,62,64] },
  { id: 'st3', name: '赵强', avatar: '', mastery: 48, aiAdvice: '建议联系教师辅导', interaction: 1, status: 'risk', recentScores: [55,50,45,48,42] },
  { id: 'st4', name: '王芳', avatar: '', mastery: 88, aiAdvice: '可挑战拓展题目', interaction: 5, status: 'normal', recentScores: [85,88,90,87,92] },
  { id: 'st5', name: '陈伟', avatar: '', mastery: 71, aiAdvice: '建议加强积分计算练习', interaction: 3, status: 'normal', recentScores: [70,72,68,71,73] },
  { id: 'st6', name: '刘洋', avatar: '', mastery: 55, aiAdvice: '需重点关注重积分章节', interaction: 2, status: 'warning', recentScores: [60,58,55,52,50] },
]
