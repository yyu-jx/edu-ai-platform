package com.superyoudi.businessservice.service;

import com.superyoudi.businessservice.pojo.entity.Question;
import com.superyoudi.businessservice.pojo.entity.QuestionProperty;
import com.superyoudi.common.dto.QuestionDTO;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Sijayyx
 */
@Service
public interface QuestionBaseService {

    @Transactional(rollbackFor = Exception.class)
    List<Question> generateQuestions(Long assignerId, Long courseId, List<String> knowledge, String questionType, int count);

    /**
     * AI 智能出题：支持难度 + 多题型，按题型平均分配数量，生成后入库
     */
    @Transactional(rollbackFor = Exception.class)
    List<Question> aiGenerateQuestions(Long teacherId, Long courseId, String topic, String difficulty, int count, List<String> types);

    List<Question> getQuestions(Long teacherId, Long courseId, String questionType);

    List<Question> getQuestionsByKnowledge(String knowledge);

    void addQuestion(@Nullable QuestionDTO dto);

    void updateQuestion(Question question);

    void deleteQuestion(Long questionId);

    void addQuestionProperty(QuestionProperty questionProperty);

    void updateQuestionProperty(QuestionProperty questionProperty);

    void deleteQuestionProperty(Long questionPropertyId);

    QuestionProperty getQuestionPropertyByQuestionId(Long questionId);
}
