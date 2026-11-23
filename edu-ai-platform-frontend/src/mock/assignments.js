export const assignments = [
  { id:'a1', type:'homework', title:'第三章 重积分课后作业', courseName:'高等数学A', publishDate:'2025-04-10', deadline:'2025-04-20', submitCount:40, totalCount:42, avgScore:78, aiGradingRate:92, status:'grading', icon:'BookOpen', color:'#4F7BFF' },
  { id:'a2', type:'exam', title:'期中考试 - 重积分与级数', courseName:'高等数学A', publishDate:'2025-04-15', deadline:'2025-04-18', submitCount:80, totalCount:82, avgScore:72, aiGradingRate:88, status:'done', icon:'FileText', color:'#6D5EF9' },
  { id:'a3', type:'practice', title:'课堂练习 - 极坐标变换', courseName:'高等数学A', publishDate:'2025-04-12', deadline:'2025-04-14', submitCount:38, totalCount:42, avgScore:85, aiGradingRate:95, status:'done', icon:'Pen', color:'#24C26A' },
  { id:'a4', type:'homework', title:'第四章 曲线积分作业', courseName:'高等数学A', publishDate:'2025-04-18', deadline:'2025-04-28', submitCount:15, totalCount:42, avgScore:0, aiGradingRate:0, status:'pending', icon:'BookOpen', color:'#4F7BFF' },
  { id:'a5', type:'exam', title:'单元测验 - 积分学基础', courseName:'高等数学A', publishDate:'2025-03-20', deadline:'2025-03-25', submitCount:82, totalCount:82, avgScore:76, aiGradingRate:90, status:'done', icon:'FileText', color:'#F6A623' },
  { id:'a6', type:'homework', title:'重积分应用专题练习', courseName:'高等数学A', publishDate:'2025-04-05', deadline:'2025-04-15', submitCount:42, totalCount:42, avgScore:70, aiGradingRate:85, status:'done', icon:'BookOpen', color:'#FF5C6C' },
]

export const gradingStudents = [
  { id:'gs1', name:'张明', submitTime:'04-15 14:30', status:'pending', score:null, question:'计算二重积分∬(x²+y²)dxdy，D:x²+y²≤4', answer:'∫₀²π∫₀² r²·r dr dθ = 2π·4 = 8π', correctAnswer:'∫₀²π∫₀² r³ dr dθ = 8π' },
  { id:'gs2', name:'李华', submitTime:'04-15 15:10', status:'graded', score:85, question:'计算二重积分∬(x²+y²)dxdy，D:x²+y²≤4', answer:'∫₀²π∫₀² r³ dr dθ = 8π', correctAnswer:'8π' },
  { id:'gs3', name:'王芳', submitTime:'04-15 16:00', status:'graded', score:92, question:'计算二重积分∬(x²+y²)dxdy，D:x²+y²≤4', answer:'8π', correctAnswer:'8π' },
]

export const aiGrading = {
  score: 88, deductions: ['缺少r³推导步骤 (-8分)', '积分区域标注不清晰 (-4分)'],
  comment: '整体思路正确，计算准确。建议补充雅可比行列式的推导过程，并明确标注积分变换后的区域范围。',
}
