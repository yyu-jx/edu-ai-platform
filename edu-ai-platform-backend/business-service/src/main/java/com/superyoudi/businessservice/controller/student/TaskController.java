package com.superyoudi.businessservice.controller.student;

import com.superyoudi.businessservice.pojo.dto.TaskDTO;
import com.superyoudi.businessservice.pojo.entity.StudentAnswer;
import com.superyoudi.businessservice.pojo.entity.StudentSubmission;
import com.superyoudi.businessservice.pojo.entity.Task;
import com.superyoudi.businessservice.pojo.vo.StudentTaskOverviewVO;
import com.superyoudi.businessservice.service.TaskService;
import com.superyoudi.common.dto.ErrorQuestionVO;
import com.superyoudi.common.entity.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;


    /**
     * GET /task
     * 修改/布置任务
     */
    @PostMapping("/task")
    public Result<Void> saveTaskData(@RequestBody TaskDTO taskDTO) {
        taskService.saveTaskData(taskDTO);
        return Result.success();
    }

    /**
     * PUT /task/submissions 学生提交作业
     *
     * @return Result
     */
    @PutMapping("/task/submissions")
    public Result<Long> submitTask(@RequestBody StudentSubmission submission) {
        Long id = taskService.addOrUpdateStudentSubmission(submission);
        return Result.success(id);
    }

    /**
     * GET /task/overview 学生获取作业概览
     *
     * @param userId 学生id
     * @return Result<StudentTaskOverviewVO>
     */
    @GetMapping("/task/overview")
    public Result<StudentTaskOverviewVO> getOverview(Long userId) {
        StudentTaskOverviewVO vo = taskService.getOverview(userId);
        return Result.success(vo);
    }

    /**
     * GET /error/question 获取错题列表
     *
     * @param userId   学生id
     * @param courseId 课程id
     * @return Result<List<ErrorQuestionVO>>
     */
    @GetMapping("/error/question")
    public Result<List<ErrorQuestionVO>> getErrorQuestionList(Long userId, Long courseId) {
        List<ErrorQuestionVO> voList = taskService.listUserErrorQuestion(userId, courseId);
        return Result.success(voList);
    }


    /**
     * 生成ai诊断报告
     *
     * @param studentId 学生id
     * @return 诊断报告
     */
    @GetMapping("/ai/student/diagnose")
    public Result<String> diagnose(Long studentId) {
        try {
            return Result.success(taskService.diagnose(studentId));
        } catch (Exception e) {
            log.error("[AI诊断] 生成学情报告失败, studentId={}: {}", studentId, e.getMessage());
            return Result.error("AI 诊断服务暂时不可用（智能模型账号欠费或服务异常），请充值后重试");
        }
    }

    /**
     * GET /task/answers 获取学生单题答题记录（批改）
     *
     * @param studentId    学生ID（可选）
     * @param submissionId 提交表ID（可选）
     * @return 答题记录列表
     */
    @GetMapping("/task/answers")
    public Result<List<StudentAnswer>> getStudentAnswers(Long studentId, Long submissionId) {
        return Result.success(taskService.getStudentAnswers(studentId, submissionId));
    }

    /**
     * PUT /task/answers 修改或新增学生单题答题记录
     *
     * @param dto 答题记录
     * @return Result
     */
    @PutMapping("/task/answers")
    public Result<Long> updateStudentAnswer(@RequestBody StudentAnswer dto) {
        Long id = taskService.addOrUpdateStudentAnswer(dto);
        return Result.success(id);
    }

    /**
     * GET /task/submissions 获取所有学生的提交表（批改）
     *
     * @param taskId 任务ID
     * @return 提交记录列表
     */
    @GetMapping("/task/submissions")
    public Result<List<StudentSubmission>> getSubmissions(Long taskId) {
        return Result.success(taskService.getSubmissions(taskId));
    }

    /**
     * GET /task/grading/submissions 批改用提交列表（已提交 + 未提交学生占位）
     *
     * @param taskId 任务ID
     * @return 提交记录列表
     */
    @GetMapping("/task/grading/submissions")
    public Result<List<StudentSubmission>> getGradingSubmissions(Long taskId) {
        return Result.success(taskService.getGradingSubmissions(taskId));
    }

    /**
     * GET /task/detail 获取任务详情（标题等）
     *
     * @param taskId 任务ID
     * @return 任务
     */
    @GetMapping("/task/detail")
    public Result<Task> getTaskDetail(Long taskId) {
        return Result.success(taskService.getTaskById(taskId));
    }

    /**
     * POST /task/ai-grade AI一键批改：忽略任务策略，对任务下所有"待批改"提交执行 AI 自动批改
     *
     * @param taskId 任务ID
     * @return 已批改的提交数
     */
    @PostMapping("/task/ai-grade")
    public Result<Integer> aiGradeAll(Long taskId) {
        return Result.success(taskService.gradeAllSubmissionsByAi(taskId));
    }


}
