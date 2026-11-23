package com.superyoudi.businessservice.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 课程学生（含学习进度）
 */
@Data
public class CourseStudentVO {

    private Long studentId;
    private String studentName;
    private BigDecimal totalProgress;
    private BigDecimal avgTaskScore;
}
