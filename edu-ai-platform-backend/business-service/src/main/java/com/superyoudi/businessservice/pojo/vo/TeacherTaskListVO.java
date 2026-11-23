package com.superyoudi.businessservice.pojo.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 教师任务列表（含提交/批改统计）
 */
@Data
public class TeacherTaskListVO {

    private Long taskId;
    private String title;
    private String courseName;
    private String type;
    private Integer totalScore;
    private LocalDateTime deadline;
    private Integer totalStudents;
    private Integer submittedCount;
    private Integer gradedCount;

    /** 待批改 = 已提交 - 已批改 */
    public Integer getPendingCount() {
        return (submittedCount == null ? 0 : submittedCount) - (gradedCount == null ? 0 : gradedCount);
    }
}
