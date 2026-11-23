package com.superyoudi.businessservice.controller.student;

import com.superyoudi.aiservice.pojo.dto.UserChatMessage;
import com.superyoudi.aiservice.service.AiTutorService;
import com.superyoudi.common.dto.ChatHistoryDTO;
import com.superyoudi.common.entity.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * @author Sijayyx
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/ai/student")
public class AiTutorController {

    private final AiTutorService aiTutorService;

    @GetMapping("/history/{studentId}")
    public Result<ChatHistoryDTO> getChatHistory(@PathVariable Long studentId,
                                                 @RequestParam Long courseId) {
        return Result.success(aiTutorService.getChatHistory(studentId, courseId));
    }

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody UserChatMessage<Long> message) {
        return aiTutorService.call(message);
    }

    /**
     * 确定性掌握度评判：依据最近聊天记录评判当前节点是否已掌握，已掌握则标记完成并推进到下一节点。
     * 返回 advanced（是否推进）和 message（评判结论说明），供前端面板按钮直接调用，不依赖LLM自行决定是否调工具。
     */
    @PostMapping("/evaluate-node")
    public Result<Map<String, Object>> evaluateNode(@RequestParam Long studentId, @RequestParam Long courseId) {
        String message = aiTutorService.evaluateCurrentNodeMastery(studentId, courseId);
        boolean advanced = message.contains("已推进") || message.contains("学习路径已全部完成");
        return Result.success(Map.of("advanced", advanced, "message", message));
    }
}
