package com.superyoudi.businessservice.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TaskStudentRelMapper {

    /**
     * 把任务批量分配给多个学生
     */
    @Insert("""
            <script>
            INSERT INTO task_student_rel (task_id, student_id) VALUES
            <foreach collection="studentIds" item="sid" separator=",">
                (#{taskId}, #{sid})
            </foreach>
            </script>
            """)
    int batchInsert(@Param("taskId") Long taskId, @Param("studentIds") List<Long> studentIds);
}
