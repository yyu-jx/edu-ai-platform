/**
 * mock/auth.js — Mock 认证数据与验证逻辑
 * =====================================================
 * 职责：
 *   1. 提供预置测试账号（学生/教师各一套，含完整个人信息）
 *   2. 模拟后端登录验证逻辑（账号匹配 + 密码校验 + 角色索引）
 *   3. 生成 mock token（时间戳 + 随机串，非真实 JWT）
 *   4. 导出 DEMO_CREDENTIALS 供 LoginCard 开发时预填充表单
 *
 * 测试凭据：
 *   - 学生：student@edutwin.cn / 123456
 *   - 教师：teacher@edutwin.cn / 123456
 *
 * 后续接入真实后端时：
 *   只需将此文件的 mockLogin 替换为 fetch/axios 调用，
 *   stores/auth.js 中的 login() 方法无需任何修改。
 *
 * 当前数据结构比 stores 实际使用的更丰富（department, major, title 等），
 * 为后续学生/教师仪表盘模块预留。
 */

// =====================================================
// Mock 用户数据库 — 按角色索引（模拟后端 users 表）
// =====================================================
const MOCK_USERS = {
  student: {
    id: 'STU-20240001',
    name: '张同学',
    account: 'student@edutwin.cn',
    password: '123456',
    role: 'student',
    avatar: null,
    department: '计算机科学与技术学院',
    major: '人工智能',
    grade: '2024级',
  },
  teacher: {
    id: 'TCH-20240001',
    name: '李教授',
    account: 'teacher@edutwin.cn',
    password: '123456',
    role: 'teacher',
    avatar: null,
    department: '计算机科学与技术学院',
    title: '教授 / 博士生导师',
    courses: ['人工智能导论', '机器学习'],
  },
}

/**
 * mockLogin — 模拟登录验证
 * 按顺序校验：非空 → 角色有效性 → 账号密码匹配
 *
 * @param {string} account  — 用户输入的邮箱账号
 * @param {string} password — 用户输入的密码
 * @param {'student'|'teacher'} role — 选择的登录身份角色
 * @returns {{ success: boolean, user?: object, token?: string, message?: string }}
 */
export function mockLogin(account, password, role) {
  // 第 1 步：基础非空校验
  if (!account || !password) {
    return { success: false, message: '请输入账号和密码' }
  }

  if (!role) {
    return { success: false, message: '请选择身份' }
  }

  // 第 2 步：通过 role 索引查找 mock 用户
  const mockUser = MOCK_USERS[role]
  if (!mockUser) {
    return { success: false, message: '无效的身份类型' }
  }

  // 第 3 步：账号 + 密码匹配校验（生产环境由服务端完成）
  if (account !== mockUser.account || password !== mockUser.password) {
    return { success: false, message: '账号或密码错误' }
  }

  // 第 4 步：生成 mock token（格式：edutwin_mock_<role>_<timestamp>_<random>）
  const token = `edutwin_mock_${role}_${Date.now()}_${Math.random().toString(36).slice(2, 10)}`

  // 返回时剔除 password 字段，避免敏感数据泄漏到前端 state
  return {
    success: true,
    user: { ...mockUser, password: undefined },
    token,
  }
}

/**
 * DEMO_CREDENTIALS — 开发阶段演示凭据
 * LoginCard.vue 在 onMounted 时读取此常量预填充表单，
 * 方便开发调试时一键登录，无需手动输入。
 * 上线前应移除此预填充逻辑。
 */
export const DEMO_CREDENTIALS = {
  student: {
    account: 'student@edutwin.cn',
    password: '123456',
  },
  teacher: {
    account: 'teacher@edutwin.cn',
    password: '123456',
  },
}
