export const sidebarMenu = [
  { id: 'questions', label: '学生提问', icon: 'MessageSquare', active: true },
  { id: 'homework', label: '作业批改', icon: 'FileSearch' },
  { id: 'tasks', label: '教学任务', icon: 'ClipboardList' },
  { id: 'ai', label: 'AI教学建议', icon: 'Sparkles' },
  { id: 'analysis', label: '学情分析', icon: 'TrendingUp' },
  { id: 'resources', label: '资源中心', icon: 'FolderOpen' },
  { id: 'settings', label: '设置', icon: 'Settings' },
]

export const heroData = {
  title: 'AI 今日教学计划',
  greeting: '王教授，早上好，根据课堂数据分析，AI 为你规划了今天工作流。',
  totalTime: 25,
}

export const timelineSteps = [
  { id: 't1', step: 1, title: '回复学生提问', subtitle: '5条待处理', time: '预计9分钟', color: '#4F7BFF' },
  { id: 't2', step: 2, title: '批改作业', subtitle: '12份待批改', time: '预计12分钟', color: '#F6A623' },
  { id: 't3', step: 3, title: '发布课堂任务', subtitle: '1个待发布', time: '预计3分钟', color: '#24C26A' },
  { id: 't4', step: 4, title: 'AI生成专项训练', subtitle: '重积分专题', time: '预计1分钟', color: '#6D5EF9' },
]

export const workflowStats = [
  { id: 's1', label: '待回答提问', value: 5, suffix: '', trend: 2, trendLabel: '↑2', icon: 'MessageSquare', color: '#FF5C6C' },
  { id: 's2', label: '待批改', value: 12, suffix: '份', trendLabel: '今日截止5份', icon: 'FileSearch', color: '#F6A623' },
  { id: 's3', label: '平均掌握率', value: 72, suffix: '%', icon: 'Target', color: '#24C26A' },
  { id: 's4', label: '高风险学生', value: 8, suffix: '', trend: 2, trendLabel: '↑2人', icon: 'AlertTriangle', color: '#FF5C6C' },
  { id: 's5', label: 'AI课程提醒', value: 0, suffix: '', icon: 'Sparkles', color: '#4F7BFF', isAI: true, aiTitle: '2101班重积分问题增长28%', aiContent: '建议优先生成专项讲义', aiBtnLabel: 'AI生成讲义' },
]

export const questions = [
  { id: 'q1', studentName: '张明', className: '计科2101班', title: '重积分变量替换中dxdy的转换关系', summary: '在极坐标变换中，为什么dxdy要变成rdrdθ？这个r是从哪里来的？', fullContent: '王老师您好，我在做重积分变量替换的题目时，一直不太理解dxdy变成rdrdθ的过程。书上说是雅可比行列式，但是我对行列式的几何意义不太清楚。能不能请您讲解一下这个r的几何来源？', tags: ['重积分', '变量替换'], priority: 'high', status: 'pending', time: '10分钟前', knowledgePoint: '雅可比行列式' },
  { id: 'q2', studentName: '李华', className: '计科2101班', title: '二重积分交换积分次序的方法', summary: '交换积分次序时，如何确定新的积分上下限？画图方法不太理解。', fullContent: '老师好，二重积分交换积分次序这道题我做了好几遍都不对。主要是不知道交换以后积分上下限怎么确定。', tags: ['重积分', '积分次序'], priority: 'medium', status: 'pending', time: '25分钟前', knowledgePoint: '积分次序交换' },
  { id: 'q3', studentName: '王芳', className: '计科2102班', title: '三重积分的球坐标变换参数确定', summary: '球坐标变换中φ和θ的范围如何确定？不同题目范围不一样。', fullContent: '王老师，三重积分用球坐标变换的时候，我老是搞混φ和θ的范围。φ是从0到π还是从0到2π？', tags: ['重积分', '球坐标'], priority: 'medium', status: 'pending', time: '1小时前', knowledgePoint: '球坐标变换' },
  { id: 'q4', studentName: '陈伟', className: '计科2102班', title: '定积分与不定积分的几何区别', summary: '已解决，感谢老师上次的详细解答。', fullContent: '已经理解了，谢谢老师上次的解答。', tags: ['积分基础'], priority: 'low', status: 'answered', time: '3小时前', knowledgePoint: '定积分' },
  { id: 'q5', studentName: '刘洋', className: '计科2101班', title: '重积分应用题中如何建立积分模型', summary: '碰到应用题不知道怎么设积分变量和积分区域。', fullContent: '老师，重积分的计算我会做，但是碰到应用题就不知道从哪下手。', tags: ['重积分', '应用'], priority: 'high', status: 'pending', time: '2小时前', knowledgePoint: '重积分应用' },
]

export const aiSummary = {
  confusion: '变量替换过程中dxdy转换关系，核心在于雅可比行列式的几何意义',
  recommendKnowledge: '雅可比行列式',
  estimatedTime: 3,
  recommendResource: '3Blue1Brown 可视化视频',
}

export const aiResources = [
  { title: '雅可比行列式可视化', description: '3Blue1Brown 视频讲解', type: '视频' },
  { title: '重积分变量替换习题集', description: '含详细解答 20题', type: '习题' },
]

export const aiReplyDraft = {
  content: '张明同学你好！dxdy变成rdrdθ中的r，来自于雅可比行列式的计算结果。简单来说，当你从直角坐标变换到极坐标时，面积微元会发生缩放，而这个缩放比例正好是r。建议你先理解"坐标变换=面积缩放"这个概念，然后雅可比行列式的计算就自然了。',
}
