package com.superyoudi.businessservice.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 班级学情总览
 */
@Data
public class ClassOverviewVO {

    private Long classId;
    private String className;
    private Integer studentCount;
    private BigDecimal avgProgress;
    private BigDecimal avgScore;
    private BigDecimal submitRate;
    private List<String> weakPoints;
}
