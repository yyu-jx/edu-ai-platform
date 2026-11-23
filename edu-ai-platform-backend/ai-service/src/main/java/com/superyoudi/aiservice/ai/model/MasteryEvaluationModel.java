package com.superyoudi.aiservice.ai.model;

import com.superyoudi.aiservice.utils.AiMessageUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * AI 导师：根据学生与AI导师的对话记录，评判学生是否已掌握当前学习路径节点的知识点。
 * 若判定已掌握，由调用方（AiTutorServiceImpl）负责标记完成并推进到下一节点。
 */
@Slf4j
@Component
public class MasteryEvaluationModel {

    private final ChatClient chatClient;

    public MasteryEvaluationModel(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 评判学生是否掌握当前节点
     *
     * @param nodeName        当前节点名称
     * @param knowledgeTitles 本节点包含的知识点名称
     * @param transcript      学生与AI导师的最近对话记录（role: message 格式）
     * @return 评判结果
     */
    public MasteryResult evaluateMastery(String nodeName, List<String> knowledgeTitles, String transcript) {
        String knowledge = (knowledgeTitles == null || knowledgeTitles.isEmpty())
                ? nodeName
                : String.join("、", knowledgeTitles);

        String prompt = String.format("""
                你是一名学习评估专家。根据「当前知识节点」的知识点范围与学生和AI导师的最近对话记录，判断学生是否已经真正掌握了当前节点的全部知识点。

                【当前节点名称】
                %s

                【本节点知识点】
                %s

                【学生与AI导师的最近对话】
                %s

                判断规则：
                1. 只有当学生能用自己的话正确解释核心概念、正确回答AI的理解性问题、或在对话中正确运用该知识点时，才判定 learned=true。
                2. 学生只是口头说"我学会了/明白了/懂了/继续下一节"而没有任何实际理解展示时，必须判定 learned=false。
                3. 拿不准时一律判定未掌握（宁可保守，不可过早推进）。
                4. missingPoints 列出仍未真正掌握的知识点（使用知识点名称）；若全部掌握则为空数组。
                5. reasoning 简要说明判断依据，可引用学生原话。

                严格只返回如下JSON，不要输出任何其他内容：
                {
                  "learned": true或false,
                  "reasoning": "字符串",
                  "missingPoints": ["知识点1", "知识点2"]
                }
                """, nodeName, knowledge, transcript);

        return callWithRetry(prompt);
    }

    /**
     * 调用模型并解析JSON，最多重试 3 次；仍失败则保守判定未掌握，避免误推进
     */
    private MasteryResult callWithRetry(String prompt) {
        for (int attempt = 0; attempt < 3; attempt++) {
            String result = chatClient.prompt(prompt).call().content();
            String json = AiMessageUtils.extractJson(result);
            MasteryResult mr = AiMessageUtils.convertJsonValue(json, MasteryResult.class);
            if (mr != null) {
                return mr;
            }
            log.warn("AI掌握度评判JSON解析失败，第{}次尝试。模型输出: {}", attempt + 1, result);
        }
        log.error("AI掌握度评判多次尝试后仍无法解析，保守判定未掌握");
        return new MasteryResult(false, "掌握度评判失败，请继续讲解并确认学生的掌握情况", List.of());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MasteryResult {
        private boolean learned;             // 是否已掌握
        private String reasoning;            // 判断依据
        private List<String> missingPoints;  // 仍未掌握的知识点名称
    }
}
