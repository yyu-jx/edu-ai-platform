package com.superyoudi.businessservice.service;

import com.superyoudi.businessservice.pojo.dto.TaskDTO;
import com.superyoudi.businessservice.pojo.dto.TaskQuestion;
import com.superyoudi.businessservice.pojo.entity.Task;
import com.superyoudi.businessservice.pojo.entity.TaskList;
import com.superyoudi.businessservice.pojo.entity.StudentAnswer;
import com.superyoudi.businessservice.pojo.entity.StudentSubmission;
import com.superyoudi.businessservice.pojo.entity.PathNodeTaskRel;
import com.superyoudi.businessservice.pojo.vo.StudentTaskOverviewVO;
import com.superyoudi.businessservice.pojo.vo.TeacherTaskListVO;
import com.superyoudi.common.dto.ErrorQuestionVO;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface TaskService {

    /**
     * 获取某课程下的任务
     */
    List<Task> getCourseRelatedTasks(Long courseId);

    /**
     * 根据ID获取任务
     */
    Task getTaskById(Long taskId);

    Long saveTaskData(TaskDTO taskDTO);

    /**
     * 根据知识点组合生成任务
     */
    Long composeTask(long assignerId, long courseId, List<String> knowledgePoints,
                     String title, String description, String type,
                     Map<String, Integer> questionConfig, int totalScore);

    Long addOrUpdateStudentSubmission(StudentSubmission submission);

    /**
     * 获取学生作业概览
     */
    StudentTaskOverviewVO getOverview(Long userId);

    /**
     * 获取用户错题
     */
    List<ErrorQuestionVO> listUserErrorQuestion(Long userId, Long courseId);

    /**
     * 生成AI诊断报告
     */
    String diagnose(Long studentId);

    /**
     * 获取任务列表
     */
    Page<TaskList> getTaskPage(Long userId, Long courseId, Integer pageNum, Integer pageSize, String status);

    /**
     * 教师任务列表（含提交/批改统计）
     */
    List<TeacherTaskListVO> getTeacherTaskStats(Long teacherId);

    /**
     * 获取任务题目列表
     */
    List<TaskQuestion> getTaskQuestionList(Long taskId);

    /**
     * 获取学生单题答题记录（批改）
     */
    List<StudentAnswer> getStudentAnswers(Long studentId, Long submissionId);

    /**
     * 新增或修改学生单题答题记录（批改打分）
     */
    Long addOrUpdateStudentAnswer(StudentAnswer answer);

    /**
     * 获取所有学生的提交表（批改）
     */
    List<StudentSubmission> getSubmissions(Long taskId);

    /**
     * 批改用提交列表：已提交学生 + 未提交学生占位（status=unsubmitted）
     */
    List<StudentSubmission> getGradingSubmissions(Long taskId);

    void executeSubmissionCorrection(StudentSubmission submission, boolean isIgnoreSubmitStrategy);

    /**
     * AI一键批改：忽略任务的批改策略，对任务下所有"待批改(submitted)"的提交执行 AI 自动批改
     *
     * @param taskId 任务ID
     * @return 已批改的提交数
     */
    int gradeAllSubmissionsByAi(Long taskId);

    void addPathNodeTaskRel(Long taskId, Long pathNodeId, Long studentId);

    PathNodeTaskRel getPathNodeTaskRel(Long pathNodeId);

    void removePathNodeTaskRel(Long taskId, Long pathNodeId);

    StudentSubmission tryGetTaskSubmissionByPathNodeId(Long pathNodeId, Long studentId);

    Task getTaskById(long taskId);
}
