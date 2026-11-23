export const workflowStats = [
  { id: 's1', label: '待回答提问', value: 8, suffix: '条', trend: 2, icon: 'MessageSquare', color: '#4F7BFF' },
  { id: 's2', label: '待批改作业', value: 23, suffix: '份', trend: -3, icon: 'FileSearch', color: '#F6A623' },
  { id: 's3', label: '平均掌握率', value: 72, suffix: '%', trend: 5, icon: 'Target', color: '#24C26A' },
  { id: 's4', label: '高风险学生', value: 6, suffix: '人', trend: -1, icon: 'AlertTriangle', color: '#FF5C6C' },
]

export const aiTasks = [
  { id: 'ai1', text: '回复张明关于重积分的问题', estimatedTime: 2, priority: 'high' },
  { id: 'ai2', text: '批改2101班作业', estimatedTime: 15, priority: 'high' },
  { id: 'ai3', text: '发布重积分专项练习', estimatedTime: 8, priority: 'medium' },
]

export const questions = [
  {
    id: 'q1', studentName: '张明', studentAvatar: '', className: '计科2101班',
    title: '重积分变量替换中dxdy的转换关系',
    summary: '在极坐标变换中，为什么dxdy要变成rdrdθ？这个r是从哪里来的？',
    fullContent: '王老师您好，我在做重积分变量替换的题目时，一直不太理解dxdy变成rdrdθ的过程。书上说是雅可比行列式，但是我对行列式的几何意义不太清楚。能不能请您讲解一下这个r的几何来源？另外，在球坐标变换中也有类似的情况，我想知道有没有统一的思路来理解这种变换。',
    tags: ['重积分', '变量替换', '极坐标'],
    priority: 'high', status: 'pending', time: '10分钟前',
    knowledgePoint: '雅可比行列式',
  },
  {
    id: 'q2', studentName: '李华', studentAvatar: '', className: '计科2101班',
    title: '二重积分交换积分次序的方法',
    summary: '交换积分次序时，如何确定新的积分上下限？',
    fullContent: '老师好，二重积分交换积分次序这道题我做了好几遍都不对。主要是不知道交换以后积分上下限怎么确定。能否给我讲一下画图确定积分区域的方法？',
    tags: ['重积分', '积分次序'],
    priority: 'medium', status: 'pending', time: '25分钟前',
    knowledgePoint: '积分次序交换',
  },
  {
    id: 'q3', studentName: '王芳', studentAvatar: '', className: '计科2102班',
    title: '三重积分的球坐标变换',
    summary: '球坐标变换中φ和θ的范围如何确定？',
    fullContent: '王老师，三重积分用球坐标变换的时候，我老是搞混φ和θ的范围。φ是从0到π还是从0到2π？不同的题目好像范围不一样，有没有什么规律？',
    tags: ['重积分', '球坐标'],
    priority: 'medium', status: 'pending', time: '1小时前',
    knowledgePoint: '球坐标变换',
  },
  {
    id: 'q4', studentName: '陈伟', studentAvatar: '', className: '计科2102班',
    title: '已解决：定积分与不定积分的区别',
    summary: '之前关于定积分几何意义的疑问已解决',
    fullContent: '已经理解了，谢谢老师上次的解答。',
    tags: ['积分基础'],
    priority: 'low', status: 'answered', time: '3小时前',
    knowledgePoint: '定积分',
  },
  {
    id: 'q5', studentName: '刘洋', studentAvatar: '', className: '计科2101班',
    title: '重积分应用题中如何建立积分模型',
    summary: '看到应用题不知道怎么设积分变量和积分区域',
    fullContent: '老师，重积分的计算我会做，但是碰到应用题就不知道从哪下手。比如求曲面面积、求转动惯量这类题，怎样才能快速建立积分模型？',
    tags: ['重积分', '应用'],
    priority: 'high', status: 'pending', time: '2小时前',
    knowledgePoint: '重积分应用',
  },
]

export const aiKnowledge = {
  title: '学生真正困惑',
  content: '变量替换过程中dxdy转换关系，核心在于雅可比行列式的几何意义——它描述了坐标变换前后面积微元的缩放比例。',
}

export const aiResources = [
  { title: '雅可比行列式可视化', description: '3Blue1Brown 视频讲解', type: '视频' },
  { title: '重积分变量替换习题集', description: '含详细解答 20题', type: '习题' },
]

export const aiReplyDraft = {
  content: '张明同学你好！dxdy变成rdrdθ中的r，来自于雅可比行列式的计算结果。简单来说，当你从直角坐标变换到极坐标时，面积微元会发生缩放，而这个缩放比例正好是r。建议你先理解"坐标变换=面积缩放"这个概念，然后雅可比行列式的计算就自然了。需要我进一步解释吗？',
}
