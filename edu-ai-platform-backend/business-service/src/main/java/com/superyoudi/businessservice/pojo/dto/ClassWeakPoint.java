package com.superyoudi.businessservice.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 班级薄弱知识点（按班级内平均掌握度最低排序）
 */
@Data
public class ClassWeakPoint {

    private Long classId;
    private String knowledgeId;
    private BigDecimal avgMaster;
}
