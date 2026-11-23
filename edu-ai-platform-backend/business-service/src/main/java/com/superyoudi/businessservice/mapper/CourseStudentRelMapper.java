package com.superyoudi.businessservice.mapper;


import com.superyoudi.businessservice.pojo.entity.StudentCourseKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CourseStudentRelMapper {

    @Select("""
            SELECT cs.student_id AS studentId, cs.course_id AS courseId
            FROM course_student_rel cs
            JOIN courses c ON c.id = cs.course_id
            WHERE c.status = 'opening'
            """)
    List<StudentCourseKey> selectActiveStudentCourses();

    @Select("SELECT COUNT(*) FROM course_student_rel WHERE course_id = #{courseId}")
    Long countStudentsByCourseId(@Param("courseId") Long courseId);

    /**
     * 课程学生列表（含姓名 / 学习进度 / 均分）
     */
    @Select("""
            SELECT u.id AS student_id, u.realname AS student_name,
                   scp.total_progress AS total_progress, scp.avg_task_score AS avg_task_score
            FROM course_student_rel csr
            JOIN users u ON u.id = csr.student_id
            LEFT JOIN student_course_progresses scp ON scp.student_id = csr.student_id AND scp.course_id = csr.course_id
            WHERE csr.course_id = #{courseId}
            ORDER BY scp.total_progress DESC
            """)
    List<com.superyoudi.businessservice.pojo.vo.CourseStudentVO> selectCourseStudents(@Param("courseId") Long courseId);
}