-- =====================================================================
-- 演示数据（对现有开发库安全：全部 INSERT IGNORE / 只新增不删除）
-- 依赖当前库已有数据：users(id 1-9)、courses(id 1-10)、tasks(id 1/7/8/9/10)、
-- questions(id 1-8)、course_student_rel（学生 1/5/6/7/8 已选课）
-- 说明：
--   * learning_paths.current_stage 枚举为大写（INTRODUCING/EXPLAINING/...）
--   * learning_path_nodes.status 枚举为小写（untested/proceeding/completed）
-- =====================================================================
USE edu_ai;

-- 1) 任务-学生关联回填：每门课已发布的作业，分配给该课所有已选课学生（幂等）
INSERT IGNORE INTO task_student_rel (task_id, student_id)
SELECT t.id, cs.student_id
FROM tasks t
JOIN course_student_rel cs ON cs.course_id = t.course_id
WHERE t.status = 'published';

-- 2) 学习路径（student_id + course_id 唯一，幂等）
INSERT IGNORE INTO learning_paths (id, student_id, course_id, current_node_id, current_stage, additional_info) VALUES
(2, 5, 1, 6, 'EXPLAINING', '操作系统个性化学习路径'),
(3, 5, 2, 9, 'EXPLAINING', '数据结构个性化学习路径'),
(4, 6, 1, 12, 'INTRODUCING', '操作系统个性化学习路径'),
(5, 1, 2, 15, 'EXPLAINING', '数据结构个性化学习路径');

-- 3) 学习路径节点（每路径 3 个：completed/proceeding/untested）
INSERT IGNORE INTO learning_path_nodes (id, path_id, node_name, knowledge_ids, status, related_task_id) VALUES
(5,  2, '进程管理', '["进程管理"]', 'completed', 1),
(6,  2, '内存管理', '["内存管理"]', 'proceeding', 9),
(7,  2, '文件系统', '["文件系统"]', 'untested', NULL),
(8,  3, '线性表',   '["线性表"]',   'completed', 7),
(9,  3, '二叉树',   '["二叉树"]',   'proceeding', 7),
(10, 3, '排序算法', '["排序算法"]', 'untested', NULL),
(11, 4, '进程管理', '["进程管理"]', 'completed', 1),
(12, 4, '内存管理', '["内存管理"]', 'proceeding', 9),
(13, 4, '文件系统', '["文件系统"]', 'untested', NULL),
(14, 5, '线性表',   '["线性表"]',   'completed', 7),
(15, 5, '二叉树',   '["二叉树"]',   'proceeding', 7),
(16, 5, '图',       '["图"]',       'untested', NULL);

-- 4) 提交记录 + 答题（给 student 5/6 各加一条，让教师批改页有更多数据）
INSERT IGNORE INTO student_submissions (id, task_id, student_id, status, submitted_time, graded_time, total_score, comment) VALUES
(11, 1, 5, 'submitted', NOW() - INTERVAL 1 DAY, NULL, NULL, NULL),
(12, 7, 6, 'submitted', NOW() - INTERVAL 2 DAY, NULL, NULL, NULL);

-- 5) AI 建议（message 用 Markdown，供前端 AI 建议卡片渲染，验证 markdown 组件）
INSERT IGNORE INTO ai_suggestions (id, receiver_id, title, message, display_type, display_location) VALUES
(1, 1, '本周学习建议', '## 学习提醒\n\n- **进程管理**掌握较好，继续保持\n- 建议重点复习 `内存管理` 的缺页中断机制\n- 完成课后练习后及时提交\n\n> 数据来源：AI 学情分析', 'info', 'student_dashboard'),
(2, 5, '加强练习', '## 薄弱点提醒\n\n1. 二叉树遍历\n2. 排序算法稳定性\n\n请优先完成对应练习。', 'warning', 'student_dashboard');
