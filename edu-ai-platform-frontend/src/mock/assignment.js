export const heroData = {
  title: 'AI 作业管理中心',
  subtitle: '王教授，今天共有18项教学任务等待处理，AI已经为你规划了今日工作。',
  aiSummary: '今天建议优先处理重积分相关问题，再完成2101班作业批改。',
  totalTasks: 18,
}

export const timelineSteps = [
  { id: 't1', step: 1, title: '回复学生提问', subtitle: '5条待回复', time: '预计5分钟', color: '#4F7BFF' },
  { id: 't2', step: 2, title: '批改作业', subtitle: '12份待批改', time: '预计15分钟', color: '#F6A623' },
  { id: 't3', step: 3, title: '批改考试', subtitle: '3份待阅卷', time: '预计8分钟', color: '#24C26A' },
  { id: 't4', step: 4, title: '发布课堂任务', subtitle: '1项待发布', time: '预计2分钟', color: '#6D5EF9' },
]

export const stats = [
  { id: 's1', label: '学生提问', value: 5, suffix: '', subtitle: '2条高优先级', icon: 'MessageSquare', color: '#4F7BFF' },
  { id: 's2', label: '待批改作业', value: 12, suffix: '', subtitle: '今日截止5份', icon: 'FileSearch', color: '#F6A623' },
  { id: 's3', label: '待阅卷考试', value: 3, suffix: '', subtitle: 'AI已预评分', icon: 'FileText', color: '#24C26A' },
  { id: 's4', label: '已发布任务', value: 11, suffix: '', subtitle: '本周新增3个', icon: 'ClipboardList', color: '#6D5EF9' },
  { id: 's5', label: 'AI批改效率', value: 92, suffix: '%', subtitle: '平均节省45分钟', icon: 'Sparkles', color: '#FF5C6C' },
]

export const questions = [
  { id: 'q1', studentName: '张明', className: '计科2101', title: '重积分变量替换dxdy转换', summary: '极坐标变换中dxdy→rdrdθ的r从哪来？', fullContent: '王老师您好，我在做重积分变量替换的题目时，一直不太理解dxdy变成rdrdθ的过程。书上说是雅可比行列式，但是我对行列式的几何意义不太清楚。', tags: ['重积分','变量替换'], priority: 'high', status: 'pending', time: '10分钟前', knowledgePoint: '雅可比行列式' },
  { id: 'q2', studentName: '李华', className: '计科2101', title: '二重积分交换次序', summary: '交换积分次序时新上下限如何确定？', fullContent: '老师好，二重积分交换积分次序这道题我做了好几遍都不对。', tags: ['重积分','次序'], priority: 'medium', status: 'pending', time: '25分钟前', knowledgePoint: '积分次序' },
  { id: 'q3', studentName: '王芳', className: '计科2102', title: '球坐标变换参数范围', summary: 'φ和θ范围有什么规律？', fullContent: '三重积分球坐标变换时老是搞混φ和θ的范围。', tags: ['重积分','球坐标'], priority: 'medium', status: 'pending', time: '1小时前', knowledgePoint: '球坐标' },
]

export const aiSummary = {
  confusion: '雅可比行列式的几何意义——坐标变换前后面积微元的缩放比例',
  recommendKnowledge: '雅可比行列式', estimatedTime: 3,
  recommendResource: '3Blue1Brown可视化视频',
}

export const aiResources = [
  { title: '雅可比行列式可视化', description: '3Blue1Brown视频', type: '视频' },
  { title: '重积分习题集', description: '含详解20题', type: '习题' },
]

export const aiReplyDraft = {
  content: '张明同学你好！dxdy变成rdrdθ中的r来自于雅可比行列式。当从直角坐标变换到极坐标时，面积微元发生缩放，缩放比例正好是r。建议先理解"坐标变换=面积缩放"，再学行列式就自然了。',
}

export const homeworkList = [
  { id: 'h1', studentName: '张明', submitTime: '今天14:30', score: null, status: 'pending', question: '计算二重积分∬(x²+y²)dxdy，D:x²+y²≤4', studentAnswer: '∫₀²π∫₀² r²·r dr dθ = 2π·4 = 8π', correctAnswer: '∫₀²π∫₀² r³ dr dθ = 8π', aiDetection: '学生答案正确，但缺少r³的推导步骤' },
  { id: 'h2', studentName: '李华', submitTime: '今天15:00', score: 85, status: 'graded', question: '求重积分∬xy dxdy，D:0≤x≤1,0≤y≤x', studentAnswer: '∫₀¹∫₀ˣ xy dy dx = 1/8', correctAnswer: '1/8', aiDetection: '答案正确，步骤完整' },
]

export const aiGrading = {
  score: 92, deductions: ['缺少r³推导步骤(-5分)', '未标注积分区域(-3分)'],
  comment: '整体思路正确，计算准确。建议补充雅可比行列式的推导过程，并明确标注积分变换后的区域范围。',
  totalScore: 100,
}

export const examList = [
  { id: 'e1', studentName: '张明', score: null, status: 'pending', questionCount: 10, answeredCount: 10 },
  { id: 'e2', studentName: '李华', score: 82, status: 'graded', questionCount: 10, answeredCount: 9 },
]

export const examStats = {
  avgScore: 74, excellentRate: 28, passRate: 85,
  weakPoints: ['重积分变量替换', '积分次序交换', '球坐标变换'],
}
