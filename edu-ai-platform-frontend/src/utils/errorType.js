/**
 * 学生答题错误类型枚举（student_answers.error_type / AI批改输出）
 * 显示时统一转成中文，避免直接把英文原始值（如 concept）暴露给用户。
 */
export const ERROR_TYPE_TEXT = {
  concept: '概念理解错误',
  method: '解题方法错误',
  calc: '计算错误',
  misread: '审题错误',
  other: '其它',
}

/** 把错误类型枚举值转成中文文案；未知或空值原样返回 */
export function errorTypeText(code) {
  if (code == null || code === '') return ''
  return ERROR_TYPE_TEXT[code] || code
}
