package com.superyoudi.aiservice.ai.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.superyoudi.aiservice.utils.AiMessageUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Sijayyx
 */
@Slf4j
@Component
public class QuestionGenerateModel {
    private final ChatClient chatClient;

    public QuestionGenerateModel(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @NotNull
    private static String getQuestionTypeJson(String questionType) {
        return switch (questionType) {
            case "choice" -> """
                    {
                        "correct": ["A", "C"], // 若为单选，则此行为 "select":"A"
                        "options": [
                            {"key": "A", "text": "内容1"},
                            {"key": "B", "text": "内容2"}
                        ]
                    }
                    """;
            case "fill" -> """
                    {
                        "blanks": [
                            {"index": "1", "answer": "答案"},
                            {"index": "2", "answer": "答案"}
                        ]
                    }
                    """;
            case "subjective" -> """
                    {
                        "answer": "先求一阶导找驻点，二阶导判别极值",
                        "score_key": ["求驻点得3分", "二阶导数判断得2分"]
                    }
                    """;
            case "true_false" -> """
                    {
                        "result": "true"
                    }
                    """;
            default -> throw new IllegalArgumentException("非法的题目类型: " + questionType);
        };
    }

    public QuestionGenerateResult call(List<String> knowledge, String questionType, int count) {
        return call(knowledge, questionType, count, null);
    }

    public QuestionGenerateResult call(List<String> knowledge, String questionType, int count, String difficulty) {
        String questionTypeJson = getQuestionTypeJson(questionType);
        String diffClause = (difficulty == null || difficulty.isBlank()) ? "" : "，题目难度为：" + difficulty;

        String prompt = String.format("""
                请根据以下知识库和题目类型，生成%d道题目%s，题目类型为%s，题目需要关联如下知识点：%s

                请返回以下格式的JSON数据，不要输出其它内容:
                 {
                   "questionData": [
                     {
                       "content": "题干内容",
                       "answer": %s
                     }
                   ]
                 }
                注意：题干 content 中禁止使用双引号（"），导数记号请用撇号（'）如 f'(x)，避免破坏JSON格式。
                """, count, diffClause, questionType, String.join(", ", knowledge), questionTypeJson);

        QuestionGenerateResult result = parseWithRetry(prompt);
        if (result == null) {
            throw new RuntimeException("AI出题多次尝试后仍无法解析模型输出");
        }
        return result;
    }

    /** 解析模型输出；失败则修复未转义双引号再解析，最多重试 4 次 */
    private QuestionGenerateResult parseWithRetry(String prompt) {
        for (int attempt = 0; attempt < 4; attempt++) {
            String content = chatClient.prompt(prompt).call().content();
            String json = AiMessageUtils.extractJson(content);

            QuestionGenerateResult result = tryParse(json);
            if (result != null) return result;

            // 模型可能在题干中输出了未转义的双引号（如 f"(x)），把字符串中间的双引号替换为撇号
            if (json != null) {
                String fixed = json.replaceAll("(?<=[^\\s\"{},:\\[\\]])\"(?=[^\\s\"{},:\\[\\]])", "′");
                if (!fixed.equals(json)) {
                    result = tryParse(fixed);
                    if (result != null) return result;
                }
            }
            log.warn("AI出题JSON解析失败，第{}次尝试，准备重试", attempt + 1);
        }
        return null;
    }

    private QuestionGenerateResult tryParse(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            return AiMessageUtils.convertJsonValue(json, QuestionGenerateResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class QuestionGenerateResult {
        List<QuestionData> questionData;

        @Data
        @AllArgsConstructor
        @NoArgsConstructor
        public static class QuestionData {
            private String content;
            private JsonNode answer; // JSON
        }
    }
}
