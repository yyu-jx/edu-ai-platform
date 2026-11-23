package com.superyoudi.businessservice.pojo.dto;

import lombok.Data;

import java.util.List;

/**
 * AI 智能出题请求
 */
@Data
public class AiQuestionGenRequest {

    private Long courseId;
    private Long teacherId;
    /** 知识点 */
    private String topic;
    /** 难度：简单/中等/困难 */
    private String difficulty;
    /** 生成数量 */
    private Integer count;
    /** 题型列表：choice/fill/subjective/true_false */
    private List<String> types;
}
