package com.superyoudi.businessservice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.superyoudi.aiservice.ai.model.AnswerCorrectionModel;
import com.superyoudi.aiservice.service.TaskAiService;
import com.superyoudi.aiservice.utils.AiMessageUtils;
import com.superyoudi.businessservice.mapper.*;
import com.superyoudi.businessservice.pojo.dto.TaskDTO;
import com.superyoudi.businessservice.pojo.dto.TaskQuestion;
import com.superyoudi.businessservice.pojo.entity.*;
import com.superyoudi.businessservice.pojo.vo.StudentTaskOverviewVO;
import com.superyoudi.businessservice.pojo.vo.TeacherTaskListVO;
import com.superyoudi.businessservice.service.QuestionBaseService;
import com.superyoudi.businessservice.service.TaskService;
import com.superyoudi.businessservice.utils.AnswerValidator;
import com.superyoudi.common.dto.ErrorQuestionVO;
import com.superyoudi.common.exception.BusinessException;
import com.superyoudi.common.exception.ErrorQuestionNotFoundException;
import com.superyoudi.common.exception.ParamInvalidException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.superyoudi.common.constants.RedisConstants.AI_DIAGNOSE_CACHE_HOUR;
import static com.superyoudi.common.constants.RedisConstants.AI_DIAGNOSE_CACHE_KEY;

@Slf4j
@Service
// 不要使用RequiredArgsConstructor!!!! CorrectionStrategy需要已经初始化的AnswerCorrectionModel
public class TaskServiceImpl implements TaskService {


    private final StudentSubmissionMapper studentSubmissionMapper;
    private final StudentAnswerMapper studentAnswerMapper;
    private final TaskMapper taskMapper;
    private final CourseMapper courseMapper;
    private final TaskStudentRelMapper taskStudentRelMapper;
    private final StudentCourseProgressMapper studentCourseProgressMapper;
    private final TaskAiService taskAiService;
    private final StringRedisTemplate stringRedisTemplate;
    private final UserMapper userMapper;
    private final QuestionMapper questionMapper;
    private final TaskQuestionRelMapper taskQuestionRelMapper;
    // 用宽松解析器：标准答案 JSON 里可能有 score_key / options 等额外字段，默认 ObjectMapper 会因 FAIL_ON_UNKNOWN_PROPERTIES=true 解析失败
    private final ObjectMapper objectMapper = AiMessageUtils.LENIENT_MAPPER;

    // 策略字段
    private final AnswerValidator.CorrectionStrategy objectiveStrategy;
    private final AnswerValidator.CorrectionStrategy subjectiveStrategy;
    private final PathNodeTaskRelMapper pathNodeTaskRelMapper;
    private final QuestionBaseService questionBaseService;

    // 构造函数
    public TaskServiceImpl(StudentSubmissionMapper studentSubmissionMapper,
                           StudentAnswerMapper studentAnswerMapper,
                           TaskMapper taskMapper,
                           CourseMapper courseMapper,
                           TaskStudentRelMapper taskStudentRelMapper,
                           StudentCourseProgressMapper studentCourseProgressMapper,
                           TaskAiService taskAiService,
                           StringRedisTemplate stringRedisTemplate,
                           UserMapper userMapper,
                           QuestionMapper questionMapper,
                           TaskQuestionRelMapper taskQuestionRelMapper,
                           AnswerCorrectionModel answerCorrectionModel, PathNodeTaskRelMapper pathNodeTaskRelMapper, QuestionBaseService questionBaseService, TaskAnalysisMapper taskAnalysisMapper) {
        this.studentSubmissionMapper = studentSubmissionMapper;
        this.studentAnswerMapper = studentAnswerMapper;
        this.taskMapper = taskMapper;
        this.courseMapper = courseMapper;
        this.taskStudentRelMapper = taskStudentRelMapper;
        this.studentCourseProgressMapper = studentCourseProgressMapper;
        this.taskAiService = taskAiService;
        this.stringRedisTemplate = stringRedisTemplate;
        this.userMapper = userMapper;
        this.questionMapper = questionMapper;
        this.taskQuestionRelMapper = taskQuestionRelMapper;
        this.pathNodeTaskRelMapper = pathNodeTaskRelMapper;

        // 初始化客观题策略
        this.objectiveStrategy = (question, correctAnswer, studentAnswer, questionScore) -> {
            // 选择题（JSON 标准答案）
            if (correctAnswer instanceof Question.ChoiceAnswer correct &&
                    studentAnswer instanceof StudentAnswer.ChoiceAnswer student) {

                int correctCount = AnswerValidator.validateChoiceAnswer(correct, student);
                int score = AnswerValidator.calcStudentAnswerScore(questionScore, correct, correctCount);
                return new AnswerCorrectionModel.CorrectionResult(score, null, null);

            }
            // 判断题（JSON 标准答案）
            if (correctAnswer instanceof Question.TrueFalseAnswer correct &&
                    studentAnswer instanceof StudentAnswer.TrueFalseAnswer student) {

                boolean isCorrect = AnswerValidator.validateTrueFalseAnswer(correct, student);
                int score = isCorrect ? questionScore : 0;
                return new AnswerCorrectionModel.CorrectionResult(score, null, null);

            }
            // 纯文本标准答案回退（种子数据：choice='B'、true_false='true'）
            if (correctAnswer == null && studentAnswer instanceof StudentAnswer.ChoiceAnswer stuChoice) {
                String raw = question.getAnswer() == null ? "" : String.valueOf(question.getAnswer()).trim();
                int score = raw.equalsIgnoreCase(stuChoice.getSelect()) ? questionScore : 0;
                return new AnswerCorrectionModel.CorrectionResult(score, null, null);
            }
            if (correctAnswer == null && studentAnswer instanceof StudentAnswer.TrueFalseAnswer stuTf) {
                boolean correct = Boolean.parseBoolean(
                        String.valueOf(question.getAnswer() == null ? "" : question.getAnswer()).trim());
                boolean isCorrect = correct == Boolean.TRUE.equals(stuTf.getChoose());
                return new AnswerCorrectionModel.CorrectionResult(isCorrect ? questionScore : 0, null, null);
            }
            throw new IllegalArgumentException("不支持的客观题类型");
        };

        // 初始化主观题策略
        this.subjectiveStrategy = (question, correctAnswer, studentAnswer, questionScore) -> {
            if (correctAnswer instanceof Question.FillAnswer correct &&
                    studentAnswer instanceof StudentAnswer.FillAnswer student) {

                return AnswerValidator.validateFillAnswer(answerCorrectionModel, question.getContent(),
                        questionScore, correct, student);

            } else if (correctAnswer instanceof Question.SubjectiveAnswer correct &&
                    studentAnswer instanceof StudentAnswer.SubjectiveAnswer student) {

                return AnswerValidator.validateSubjectiveAnswer(answerCorrectionModel, question.getContent(),
                        questionScore, correct.getAnswer(), student.getContent());
            }
            throw new IllegalArgumentException("不支持的主观题类型");
        };
        this.questionBaseService = questionBaseService;
    }

    /// 根据课程ID查询任务
    @Override
    public List<Task> getCourseRelatedTasks(Long courseId) {
        return taskMapper.selectByCourseId(courseId);
    }

    /**
     * 更新任务信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveTaskData(TaskDTO taskDTO) {
        Task task = new Task();
        BeanUtils.copyProperties(taskDTO, task);

        if (task.getId() == null)
            taskMapper.insert(task);
        else
            taskMapper.update(task);

        // 删除旧的关联
        taskQuestionRelMapper.deleteAllByTaskId(task.getId());

        // 构造新的关联数据
        List<TaskQuestionRel> list = taskDTO.getQuestionRelInfos().stream()
                .map(rel -> TaskQuestionRel.builder()
                        .id(null)
                        .taskId(task.getId())
                        .questionId(rel.getQuestionId())
                        .score(rel.getScore())
                        .questionSort(rel.getQuestionSort())
                        .build())
                .toList();

        // 插入新关联
        taskQuestionRelMapper.batchInsert(list);

        // 发布任务时，把任务分配给该课程所有已选课学生（否则学生端看不到）
        if (task.getId() != null && task.getStatus() != null && "published".equals(task.getStatus())) {
            List<Long> studentIds = courseMapper.selectStudentIdsByCourseId(task.getCourseId());
            if (studentIds != null && !studentIds.isEmpty()) {
                taskStudentRelMapper.batchInsert(task.getId(), studentIds);
            }
        }

        return task.getId();
    }

    /**
     * 组题步骤:
     * 1. 根据知识点查question set
     * 2. 根据题型分组成question lists
     * 3. 检查每个题型是否有足够的题目，如果没有，调用AI生成。
     * 4. 组装题目，生成任务
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    @NonNull
    public Long composeTask(long assignerId, long courseId, List<String> knowledgePoints,
                            String title, String description, String type,
                            Map<String, Integer> questionConfig, int totalScore) {
        Set<Question> candidateQs = new HashSet<>();
        for (String knowledgePoint : knowledgePoints) {
            candidateQs.addAll(questionBaseService.getQuestionsByKnowledge(knowledgePoint));
        }

        Map<String, List<Question>> grouped = candidateQs.stream().collect(Collectors.groupingBy(Question::getType));

        Map<String, List<Question>> questions = new HashMap<>();
        Random random = new Random();
        for (Map.Entry<String, List<Question>> typedQuestions : grouped.entrySet()) {
            int diff = questionConfig.get(typedQuestions.getKey()) - typedQuestions.getValue().size();
            // 如果题型数量不足，调用AI生成题目
            if (diff > 0) {
                List<Question> generated = questionBaseService.generateQuestions(1L, courseId, knowledgePoints,
                        typedQuestions.getKey(), diff);

                typedQuestions.getValue().addAll(generated);
            }

            // 每个题型随机选几个题目（该题型无可用题目则跳过）
            List<Question> typeQuestions = typedQuestions.getValue();
            if (typeQuestions.isEmpty()) {
                continue;
            }
            List<Question> randomSelection = random.ints(0, typeQuestions.size()) // 生成无限流
                    .distinct()
                    .limit(questionConfig.get(typedQuestions.getKey()))
                    .mapToObj(typeQuestions::get)
                    .toList();

            questions.put(typedQuestions.getKey(), randomSelection);
        }


        int totalQuestionCount = questions.values().stream().mapToInt(List::size).sum();
        if (totalQuestionCount == 0) {
            throw new IllegalArgumentException("题库中没有匹配该知识点的题目，无法组卷");
        }
        int scoreEach = totalScore / totalQuestionCount;

        // 题号计数
        AtomicInteger index = new AtomicInteger(0);

        List<TaskDTO.QuestionRelInfo> result = questions.values().stream()
                .flatMap(List::stream)
                .map(q -> {
                    Assert.notNull(q.getId(), "题目ID不能为空");
                    return new TaskDTO.QuestionRelInfo(null, q.getId(), index.getAndIncrement(), scoreEach);
                })
                .toList();

        // 存表，构造关联
        TaskDTO build = TaskDTO.builder()
                .courseId(courseId).assignerId(assignerId).title(title).description(description).type(type)
                .totalScore(totalScore).startTime(LocalDateTime.now()).deadline(LocalDateTime.MAX)
                .status("published").afterSubmitStrategy(Task.SUBMIT_STRATEGY_AUTO_ALL)
                .questionRelInfos(result).build();

        Long taskId = saveTaskData(build);
        Assert.notNull(taskId, "任务ID不能为空");
        return taskId;
    }

    /**
     * 提交任务并尝试自动评分
     */
    @Override
    public Long addOrUpdateStudentSubmission(StudentSubmission submission) {
        // 参数校验
        Assert.notNull(submission, "提交记录不能为空");

        if (submission.getId() != null) {
            studentSubmissionMapper.update(submission);
        } else {
            studentSubmissionMapper.insert(submission);
        }

        if (submission.getStatus().equals("submitted")) {
            executeSubmissionCorrection(submission, false);
        }

        return submission.getId();
    }

    /**
     * 获取任务概览
     *
     * @param userId 用户ID
     * @return 任务概览
     */
    @Override
    public StudentTaskOverviewVO getOverview(Long userId) {
        StudentTaskOverviewVO vo = new StudentTaskOverviewVO();

        //获取已完成任务数量
        Integer finishedCount = studentSubmissionMapper.countFinishedTask(userId);
        vo.setFinishedTaskCount(finishedCount);

        Integer draftCount = studentSubmissionMapper.countDraftTask(userId);
        Integer allJoinTaskCount = taskMapper.countStudentAllTask(userId);
        // 已完成数可能超过已分配任务数（重复提交/历史脏数据），待办数不能为负数
        int finished = finishedCount == null ? 0 : finishedCount;
        int drafts = draftCount == null ? 0 : draftCount;
        int allJoin = allJoinTaskCount == null ? 0 : allJoinTaskCount;
        vo.setTodoTaskCount(Math.max(0, allJoin - finished) + drafts);

        Double taskScore = studentCourseProgressMapper.getAvgTaskScore(userId);
        if (taskScore == null) {
            vo.setAverageAccuracy(0.0);
        } else {
            // 得分率钳制到 0~1（脏数据如 avg_task_score=400 会导致准确率 >100%）
            vo.setAverageAccuracy(Math.max(0.0, Math.min(1.0, taskScore / 100)));
        }

        return vo;
    }

    @Override
    public List<ErrorQuestionVO> listUserErrorQuestion(Long userId, Long courseId) {
        List<ErrorQuestionVO> errorQuestionVO = taskMapper.selectUserErrorQuestion(userId, courseId);

        if (CollectionUtils.isEmpty(errorQuestionVO)) {
            throw new ErrorQuestionNotFoundException("没有错题");
        }

        return errorQuestionVO;
    }

    @Override
    public String diagnose(Long studentId) {
        String cacheKey = AI_DIAGNOSE_CACHE_KEY + studentId;
        String cached = stringRedisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Long courseId = null;
        List<ErrorQuestionVO> allErrorQuestionVO = taskMapper.selectUserErrorQuestion(studentId, courseId);

        String result = taskAiService.diagnose(allErrorQuestionVO);

        stringRedisTemplate.opsForValue().set(cacheKey, result, AI_DIAGNOSE_CACHE_HOUR, TimeUnit.HOURS);
        return result;
    }

    @Override
    public Page<TaskList> getTaskPage(Long userId, Long courseId, Integer pageNum, Integer pageSize, String status) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }

        // 判断角色
        String role = userMapper.selectUserRoleById(userId);
        if (role == null || role.isBlank()) {
            throw new BusinessException("用户不存在");
        }

        int realPageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        int realPageSize = (pageSize == null || pageSize < 1) ? 10 : pageSize;
        Pageable pageable = PageRequest.of(realPageNum - 1, realPageSize);
        if ("teacher".equals(role)) {
            // 教师：查自己布置的全部任务
            Long total = taskMapper.countTeacherTask(userId, courseId, status);
            List<TaskList> content = taskMapper.selectTeacherTaskPage(pageable, userId, courseId, status);
            return new PageImpl<>(content == null ? List.of() : content, pageable, total == null ? 0 : total);
        } else {
            // 学生：只查已发布published分配给自己的任务
            Long total = taskMapper.countStudentTask(userId, courseId, status);
            List<TaskList> content = taskMapper.selectStudentTaskPage(pageable, userId, courseId, status);
            return new PageImpl<>(content == null ? List.of() : content, pageable, total == null ? 0 : total);
        }
    }

    @Override
    public Task getTaskById(Long taskId) {
        return taskMapper.selectById(taskId);
    }

    @Override
    public List<TeacherTaskListVO> getTeacherTaskStats(Long teacherId) {
        if (teacherId == null) {
            throw new BusinessException("教师ID不能为空");
        }
        return taskMapper.selectTeacherTaskStats(teacherId);
    }

    /**
     * 获取任务题目列表
     *
     * @param taskId 任务id
     * @return 任务问题列表
     */
    @Override
    public List<TaskQuestion> getTaskQuestionList(Long taskId) {
        //  校验参数
        if (taskId == null) {
            throw new BusinessException("任务ID不能为空");
        }

        //  查询任务基本信息
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        //  查询任务关联的所有题目（按题号排序）
        return questionMapper.selectByTaskId(taskId);
    }

    @Override
    public List<StudentAnswer> getStudentAnswers(Long studentId, Long submissionId) {
        return studentAnswerMapper.selectByStudentIdAndSubmissionId(studentId, submissionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addOrUpdateStudentAnswer(StudentAnswer answer) {
        Assert.notNull(answer, "答题记录ID不能为空");

        // id为null，新增
        if (answer.getId() == null) {
            Long rows = studentAnswerMapper.insert(answer);

            if (rows == null || rows == 0)
                throw new RuntimeException("StudentAnswer插入失败");
            return answer.getId();
        }
        studentAnswerMapper.update(answer);
        // 老师手动改分/评语后，重算该提交的总分并标记已批改，否则批改列表一直显示"待批改"
        refreshSubmissionTotalScore(answer.getId());
        return answer.getId();
    }

    /**
     * 老师手动批改后，重算提交总分（单题得分之和），并把未批改(submitted)的提交置为已批改(passed)
     */
    private void refreshSubmissionTotalScore(Long answerId) {
        StudentAnswer saved = studentAnswerMapper.selectById(answerId);
        if (saved == null || saved.getSubmissionId() == null) {
            return;
        }
        StudentSubmission submission = studentSubmissionMapper.selectById(saved.getSubmissionId());
        if (submission == null) {
            return;
        }
        Integer total = studentAnswerMapper.sumScoreBySubmissionId(submission.getId());
        submission.setTotalScore(total);
        if ("submitted".equals(submission.getStatus())) {
            submission.setStatus("passed");
            submission.setGradedTime(LocalDateTime.now());
        }
        studentSubmissionMapper.update(submission);
    }

    @Override
    public List<StudentSubmission> getSubmissions(Long taskId) {
        return studentSubmissionMapper.selectByTaskId(taskId);
    }

    @Override
    public List<StudentSubmission> getGradingSubmissions(Long taskId) {
        List<StudentSubmission> submissions = studentSubmissionMapper.selectByTaskId(taskId);
        List<StudentSubmission> assigned = studentSubmissionMapper.selectAssignedStudents(taskId);
        if (assigned == null || assigned.isEmpty()) {
            return submissions == null ? List.of() : submissions;
        }

        Set<Long> submittedIds = submissions == null ? Set.of() : submissions.stream()
                .filter(s -> s.getStudentId() != null)
                .map(StudentSubmission::getStudentId)
                .collect(Collectors.toSet());

        List<StudentSubmission> result = new ArrayList<>();
        if (submissions != null) result.addAll(submissions);

        for (StudentSubmission stu : assigned) {
            if (stu.getStudentId() != null && !submittedIds.contains(stu.getStudentId())) {
                StudentSubmission placeholder = new StudentSubmission();
                placeholder.setTaskId(taskId);
                placeholder.setStudentId(stu.getStudentId());
                placeholder.setStudentName(stu.getStudentName());
                placeholder.setStatus("unsubmitted");
                result.add(placeholder);
            }
        }
        return result;
    }

    /**
     * 执行任务批改
     */
    @Override
    public void executeSubmissionCorrection(StudentSubmission submission, boolean isIgnoreSubmitStrategy) {
        Assert.notNull(submission, "提交记录不能为空");
        Assert.notNull(submission.getId(), "提交记录ID不能为空");
        Assert.notNull(submission.getTaskId(), "任务ID不能为空");

        // 获取任务信息
        Task task = taskMapper.selectById(submission.getTaskId());
        if (task == null)
            throw new BusinessException("任务不存在");


        if (task.getAfterSubmitStrategy().equals(Task.SUBMIT_STRATEGY_MANUAL) && !isIgnoreSubmitStrategy)
            return;

        String afterSubmitStrategy = isIgnoreSubmitStrategy ?
                Task.SUBMIT_STRATEGY_AUTO_ALL : task.getAfterSubmitStrategy();

        List<StudentAnswer> studentAnswers = getStudentAnswers(submission.getStudentId(), submission.getId());

        Map<StudentAnswer, Question> studentAnswerQuestionMap = new HashMap<>();
        for (StudentAnswer studentAnswer : studentAnswers) {
            Question answerQuestion = questionMapper.findById(studentAnswer.getQuestionId());
            if (answerQuestion == null)
                throw new BusinessException("题目不存在");

            studentAnswerQuestionMap.put(studentAnswer, answerQuestion);
        }

        switch (afterSubmitStrategy) {
            case Task.SUBMIT_STRATEGY_AUTO_OBJECTIVE ->
                    correctObjectiveQuestions(task.getId(), studentAnswerQuestionMap);  // 自动批改客观题
            case Task.SUBMIT_STRATEGY_AUTO_ALL -> {
                // 批改全部题目
                correctObjectiveQuestions(task.getId(), studentAnswerQuestionMap);
                correctSubjectiveQuestions(task.getId(), studentAnswerQuestionMap);
            }
        }

        // 计算总分
        Integer totalSubmissionScore = studentAnswerMapper.sumScoreBySubmissionId(submission.getId());
        submission.setStatus("passed");
        submission.setTotalScore(totalSubmissionScore);
        submission.setSubmittedTime(LocalDateTime.now());
        studentSubmissionMapper.update(submission);
    }

    /**
     * AI一键批改：忽略任务的批改策略，对任务下所有"待批改(submitted)"的提交执行 AI 自动批改
     */
    @Override
    public int gradeAllSubmissionsByAi(Long taskId) {
        Assert.notNull(taskId, "任务ID不能为空");
        List<StudentSubmission> submissions = studentSubmissionMapper.selectByTaskId(taskId);
        if (submissions == null || submissions.isEmpty()) {
            return 0;
        }
        int graded = 0;
        for (StudentSubmission submission : submissions) {
            if (submission.getId() == null) {
                continue; // 未提交学生占位
            }
            if (!"submitted".equals(submission.getStatus())) {
                continue; // 只批改待批改的
            }
            executeSubmissionCorrection(submission, true);
            graded++;
        }
        return graded;
    }

    @Override
    public void addPathNodeTaskRel(Long taskId, Long pathNodeId, Long studentId) {
        if (taskId == null || pathNodeId == null)
            throw new ParamInvalidException("参数不能为空");

        PathNodeTaskRel taskQuestionRel = new PathNodeTaskRel(null, studentId, taskId, pathNodeId, null);
        pathNodeTaskRelMapper.insert(taskQuestionRel);
    }

    @Override
    public PathNodeTaskRel getPathNodeTaskRel(Long pathNodeId) {
        if (pathNodeId == null)
            throw new ParamInvalidException("参数不能为空");

        return pathNodeTaskRelMapper.findByPathNodeId(pathNodeId);
    }

    @Override
    public void removePathNodeTaskRel(Long taskId, Long pathNodeId) {
        if (taskId == null || pathNodeId == null)
            throw new ParamInvalidException("参数不能为空");

        pathNodeTaskRelMapper.deleteByPathNodeAndTask(pathNodeId, taskId);
    }

    @Override
    public StudentSubmission tryGetTaskSubmissionByPathNodeId(Long pathNodeId, Long studentId) {
        PathNodeTaskRel taskQuestionRel = pathNodeTaskRelMapper.findByPathNodeId(pathNodeId);
        if (taskQuestionRel == null)
            return null;

        Long taskId = taskQuestionRel.getTaskId();
        return studentSubmissionMapper.selectByTaskAndStudentId(taskId, studentId);

    }

    @Override
    public Task getTaskById(long taskId) {
        return taskMapper.selectById(taskId);
    }

    /**
     * 批改客观题
     *
     * @param taskId            任务ID
     * @param answerQuestionMap 学生答案与题目
     */
    private void correctObjectiveQuestions(Long taskId, Map<StudentAnswer, Question> answerQuestionMap) {
        correctQuestions(taskId, answerQuestionMap,
                q -> q.getType().equals("choice") || q.getType().equals("true_false"),
                objectiveStrategy);
    }

    /**
     * 批改主观题
     *
     * @param taskId            任务ID
     * @param answerQuestionMap 学生答案与题目
     */
    private void correctSubjectiveQuestions(Long taskId, Map<StudentAnswer, Question> answerQuestionMap) {
        correctQuestions(taskId, answerQuestionMap,
                q -> q.getType().equals("fill") || q.getType().equals("subjective"),
                subjectiveStrategy);
    }

    /**
     * 批改题目，执行过滤并应用评分策略，评分完毕后，更新studentAnswer
     *
     * @param taskId            任务ID
     * @param answerQuestionMap 未过滤的学生答案与题目
     * @param filter            过滤器
     * @param strategy          评分策略
     */
    private void correctQuestions(Long taskId, Map<StudentAnswer, Question> answerQuestionMap,
                                  Predicate<Question> filter, AnswerValidator.CorrectionStrategy strategy) {
        Map<StudentAnswer, Question> filteredMap = answerQuestionMap.entrySet().stream()
                .filter(entry -> filter.test(entry.getValue()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Map.Entry<StudentAnswer, Question> entry : filteredMap.entrySet()) {
            StudentAnswer answer = entry.getKey();
            Question question = entry.getValue();

            Object correctAnswer = convertQuestionAnswerJson(question.getType(), question.getAnswer());
            Object studentAnswer = convertStudentAnswerJson(question.getType(), answer.getAnswer());

            int questionScore = taskQuestionRelMapper.findByTaskIdAndQuestionId(taskId, question.getId()).getScore();

            AnswerCorrectionModel.CorrectionResult result = strategy.getCorrectionResult(question, correctAnswer, studentAnswer, questionScore);
            if (result == null) {
                // AI 批改异常时兜底：给 0 分 + 提示人工复核，不能让整份提交 500
                result = new AnswerCorrectionModel.CorrectionResult(0, "other", "批改异常，请人工复核");
            }
            answer.setComment(result.getComment());
            answer.setErrorType(result.getErrorType());
            answer.setScore(result.getScore());
            studentAnswerMapper.update(answer);
        }
    }

    private Object convertQuestionAnswerJson(String type, String json) {

        try {
            return switch (type) {
                case "choice" -> objectMapper.readValue(json, Question.ChoiceAnswer.class);
                case "fill" -> parseFillAnswerJson(json);
                case "subjective" -> objectMapper.readValue(json, Question.SubjectiveAnswer.class);
                case "true_false" -> objectMapper.readValue(json, Question.TrueFalseAnswer.class);
                default -> null;
            };

        } catch (Exception e) {
            log.error("JSON转换失败", e);
            return null;
        }

    }

    /** 填空题标准答案解析：优先解析 JSON {blanks:[...]}；纯文本（种子数据如 "链式"、"1"）回退为单空答案 */
    private Object parseFillAnswerJson(String json) {
        try {
            return objectMapper.readValue(json, Question.FillAnswer.class);
        } catch (Exception e) {
            if (json != null && !json.isBlank()) {
                Question.FillAnswer.Blank blank = Question.FillAnswer.Blank.builder()
                        .index("1")
                        .answer(json.trim())
                        .build();
                return Question.FillAnswer.builder().blanks(List.of(blank)).build();
            }
            return null;
        }
    }

    private Object convertStudentAnswerJson(String type, String json) {
        try {
            return switch (type) {
                case "choice" -> objectMapper.readValue(json, StudentAnswer.ChoiceAnswer.class);
                case "fill" -> objectMapper.readValue(json, StudentAnswer.FillAnswer.class);
                case "subjective" -> objectMapper.readValue(json, StudentAnswer.SubjectiveAnswer.class);
                case "true_false" -> objectMapper.readValue(json, StudentAnswer.TrueFalseAnswer.class);
                default -> null;
            };
        } catch (Exception e) {
            log.error("JSON转换失败", e);
            return null;
        }
    }
}
