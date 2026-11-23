export const qaStats = {
  totalPending: 5,
  highPriority: 2,
  avgResponseTime: 8,
  todayResolved: 3,
}

export const questions = [
  {
    id: 'q1', studentName: '张明', className: '计科2101班',
    title: '重积分变量替换中dxdy的转换关系',
    content: '王老师您好，我在做重积分变量替换的题目时，一直不太理解dxdy变成rdrdθ的过程。书上说是雅可比行列式，但是我对行列式的几何意义不太清楚。能不能请您讲解一下这个r的几何来源？另外在球坐标变换中也有类似的情况，我想知道有没有统一的思路。',
    tags: ['重积分', '变量替换', '极坐标'],
    priority: 'high', status: 'pending', time: '10分钟前',
  },
  {
    id: 'q2', studentName: '李华', className: '计科2101班',
    title: '二重积分交换积分次序的上下限确定',
    content: '老师好，二重积分交换积分次序这道题我做了好几遍都不对。主要是不知道交换以后积分上下限怎么确定。能否给我讲一下画图确定积分区域的方法？',
    tags: ['重积分', '积分次序'],
    priority: 'medium', status: 'pending', time: '25分钟前',
  },
  {
    id: 'q3', studentName: '王芳', className: '计科2102班',
    title: '球坐标变换中φ和θ的范围问题',
    content: '王老师，三重积分用球坐标变换的时候，我老是搞混φ和θ的范围。φ是从0到π还是从0到2π？不同的题目好像范围不一样，有没有什么规律可以快速确定？',
    tags: ['重积分', '球坐标'],
    priority: 'medium', status: 'pending', time: '1小时前',
  },
  {
    id: 'q4', studentName: '陈伟', className: '计科2102班',
    title: '定积分几何意义的理解',
    content: '已经理解了，谢谢老师上次的详细解答。',
    tags: ['积分基础'],
    priority: 'low', status: 'answered', time: '3小时前',
  },
  {
    id: 'q5', studentName: '刘洋', className: '计科2101班',
    title: '重积分应用题建模思路',
    content: '老师，重积分的计算我会做，但是碰到应用题就不知道从哪下手。比如求曲面面积、求转动惯量这类题，怎样才能快速建立积分模型？',
    tags: ['重积分', '应用'],
    priority: 'high', status: 'pending', time: '2小时前',
  },
]
