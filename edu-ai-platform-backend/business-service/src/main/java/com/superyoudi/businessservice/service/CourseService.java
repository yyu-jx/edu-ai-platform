package com.superyoudi.businessservice.service;

import com.superyoudi.businessservice.pojo.dto.CourseDTO;
import com.superyoudi.businessservice.pojo.dto.StudentQuery;
import com.superyoudi.businessservice.pojo.entity.Course;
import com.superyoudi.businessservice.pojo.entity.CourseData;
import com.superyoudi.businessservice.pojo.entity.TeacherCourseAnalysis;
import com.superyoudi.businessservice.pojo.vo.*;
import com.superyoudi.common.dto.StudentKnowledgeMastery;
import com.superyoudi.common.entity.PageResp;
import com.superyoudi.common.exception.CourseNotExistException;
import org.springframework.lang.NonNull;

import java.util.List;

public interface CourseService {

    Long addNewCourse(@NonNull CourseDTO courseDTO);

    /**
     * 获取单门课程详情
     *
     * @param courseId 课程id
     * @return 课程信息
     */
    CourseVO getCourseInfo(Long courseId) throws CourseNotExistException;

    Course getCourseById(Long courseId);

    CourseStatisticsVO getCourseStatistics(Long teacherId);


    List<Course> getCoursesByTeacherId(Long teacherId);


    /**
     * 获取学生课程进度
     *
     * @param courseId  课程id
     * @param studentId 学生id
     * @return 学生课程进度
     */
    StudentCourseProgressVO getCourseProgress(Long courseId, Long studentId);

    List<CourseStudyOverviewVO> getCourseStudyOverviews(Long teacherId);

    /**
     * 班级学情总览
     *
     * @param teacherId 教师id
     * @return 班级学情列表
     */
    List<ClassOverviewVO> getClassOverviews(Long teacherId);

    /**
     * 单门课程的统计分析
     */
    TeacherCourseAnalysis getCourseAnalysis(Long courseId);

    /**
     * 课程学生列表（含进度）
     */
    List<CourseStudentVO> getCourseStudents(Long courseId);

    /**
     * 课程涉及的知识点
     */
    List<String> getCourseKnowledge(Long courseId);

    /**
     * 学生在某门课的各知识点掌握度
     *
     * @param courseId  课程id
     * @param studentId 学生id
     * @return 知识点掌握度列表
     */
    List<StudentKnowledgeMastery> getCourseMastery(Long courseId, Long studentId);

    /**
     * 加入课程
     *
     * @param studentId 学生id
     * @param courseId  课程id
     */
    void joinCourse(Long studentId, Long courseId);

    /**
     * 获取今日任务列表
     *
     * @param userId 用户id
     * @return 今日任务列表
     */
    List<TodayTaskVO> getTodayTaskList(Long userId);

    LearningPathVO getCourseLearningPath(Long studentId, Long courseId);

    List<CourseData> getCourseDataList();

    void generateCourseData(Long courseId);

    /**
     * 获取用户课程列表
     *
     * @param userId 用户id
     * @return 用户课程列表
     */
    List<CourseVO> getUserCourseList(Long userId);


    /**
     * 获取学生列表
     *
     * @param query 筛选条件
     * @return 学生列表
     */
    PageResp<StudentVO> queryStudentList(StudentQuery query);
}
