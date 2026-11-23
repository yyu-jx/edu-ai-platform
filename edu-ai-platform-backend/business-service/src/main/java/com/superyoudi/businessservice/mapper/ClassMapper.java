package com.superyoudi.businessservice.mapper;

import com.superyoudi.businessservice.pojo.dto.ClassWeakPoint;
import com.superyoudi.businessservice.pojo.vo.ClassOverviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ClassMapper {

    /**
     * 班级基础聚合：人数 / 平均进度 / 均分
     * 只统计「该教师课程下已选课学生」所在的班级
     */
    @Select("""
            SELECT cl.id AS class_id, cl.name AS class_name,
                   COUNT(DISTINCT csr.student_id) AS student_count,
                   AVG(scp.total_progress) AS avg_progress,
                   AVG(sub.total_score) AS avg_score
            FROM classes cl
            JOIN class_student_rel csr ON csr.class_id = cl.id
            LEFT JOIN student_course_progresses scp ON scp.student_id = csr.student_id
            LEFT JOIN student_submissions sub ON sub.student_id = csr.student_id
            WHERE cl.id IN (
                SELECT DISTINCT csr2.class_id
                FROM class_student_rel csr2
                JOIN course_student_rel cur ON cur.student_id = csr2.student_id
                JOIN courses c ON c.id = cur.course_id AND c.teacher_id = #{teacherId}
            )
            GROUP BY cl.id, cl.name
            ORDER BY cl.id
            """)
    List<ClassOverviewVO> selectClassBasics(@Param("teacherId") Long teacherId);

    /**
     * 班级提交率：已提交(学生,任务) / 已分配(学生,任务) × 100
     */
    @Select("""
            SELECT cl.id AS class_id,
                   COUNT(DISTINCT CASE WHEN sub.id IS NOT NULL THEN CONCAT(tsr.student_id,'_',tsr.task_id) END)
                     * 100.0 / NULLIF(COUNT(DISTINCT CONCAT(tsr.student_id,'_',tsr.task_id)), 0) AS submit_rate
            FROM classes cl
            JOIN class_student_rel csr ON csr.class_id = cl.id
            JOIN task_student_rel tsr ON tsr.student_id = csr.student_id
            LEFT JOIN student_submissions sub ON sub.task_id = tsr.task_id AND sub.student_id = tsr.student_id
            GROUP BY cl.id
            """)
    List<ClassOverviewVO> selectClassSubmitRate();

    /**
     * 班级内各知识点平均掌握度（升序，取前面即最薄弱）
     */
    @Select("""
            SELECT cl.id AS class_id, km.knowledge_id, AVG(km.master_rate) AS avg_master
            FROM classes cl
            JOIN class_student_rel csr ON csr.class_id = cl.id
            JOIN student_knowledge_masteries km ON km.student_id = csr.student_id
            GROUP BY cl.id, km.knowledge_id
            ORDER BY cl.id, avg_master ASC
            """)
    List<ClassWeakPoint> selectClassWeakPoints();
}
