package com.superyoudi.businessservice.controller.teacher;

import com.superyoudi.aiservice.pojo.entity.ChatSession;
import com.superyoudi.aiservice.service.ChatPersistenceService;
import com.superyoudi.businessservice.pojo.dto.AiQuestionGenRequest;
import com.superyoudi.businessservice.pojo.entity.Question;
import com.superyoudi.businessservice.pojo.entity.UserFile;
import com.superyoudi.businessservice.service.FileService;
import com.superyoudi.businessservice.service.QuestionBaseService;
import com.superyoudi.common.dto.QuestionDTO;
import com.superyoudi.common.entity.Result;
import com.superyoudi.coursewareservice.pojo.entity.CoursewareRecord;
import com.superyoudi.coursewareservice.service.CoursewareRecordService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 备课模块
 *
 * @author Sijayyx
 */
@RestController
@RequestMapping("/course/preparing")
class CoursePreparingController {

    private final QuestionBaseService questionBaseService;
    private final FileService fileService;
    private final CoursewareRecordService coursewareRecordService;
    private final ChatPersistenceService chatPersistenceService;

    CoursePreparingController(QuestionBaseService questionBaseService, FileService fileService,
                              CoursewareRecordService coursewareRecordService,
                              ChatPersistenceService chatPersistenceService) {
        this.questionBaseService = questionBaseService;
        this.fileService = fileService;
        this.coursewareRecordService = coursewareRecordService;
        this.chatPersistenceService = chatPersistenceService;
    }

    /// 新建课件生成记录（每次生成一个新对话）：建会话 + 建记录(带chatId) + 建关联，返回新记录ID
    @PostMapping("/record")
    public Result<Long> createCoursewareRecord(@RequestBody Map<String, Long> body) {
        Long userId = body == null ? null : body.get("userId");
        if (userId == null) {
            return Result.error("userId不能为空");
        }
        ChatSession chatSession = chatPersistenceService.createNewChatSession(userId);
        Long newId = coursewareRecordService.insert(
                CoursewareRecord.builder().userId(userId).chatId(chatSession.getId()).build());
        chatPersistenceService.createChatCoursewareRecRel(chatSession.getId(), userId, newId);
        return Result.success(newId);
    }

    /// 获取用户文件列表
    @GetMapping("/files/{userId}")
    public Result<List<UserFile>> getUserFileList(@PathVariable Long userId) {
        return Result.success(fileService.getUserFileList(userId));
    }

    /// 删除用户文件
    @DeleteMapping("/files/{fileId}")
    public Result<Void> deleteUserFile(@PathVariable Long fileId) {
        fileService.deleteUserFile(fileId);
        return Result.success();
    }

    /// 获取题目列表
    @GetMapping("/questions")
    public Result<List<Question>> getQuestions(@RequestParam Long userId,
                                               @RequestParam Long courseId,
                                               @RequestParam(required = false) String type) {

        return Result.success(questionBaseService.getQuestions(userId, courseId, type));

    }

    /// TODO 添加题目，包含属性与知识点关联
    @PostMapping("/questions")
    public Result<Void> addQuestion(@RequestBody QuestionDTO question) {
        questionBaseService.addQuestion(question);
        return Result.success();
    }

    /// 修改题目
    @PutMapping("/questions")
    public Result<Void> updateQuestion(@RequestBody Question question) {
        questionBaseService.updateQuestion(question);
        return Result.success();
    }

    /// 根据ID删除题目
    @DeleteMapping("/questions")
    public Result<Void> deleteQuestion(@RequestBody Question question) {
        questionBaseService.deleteQuestion(question.getId());
        return Result.success();
    }

    /// AI 智能出题（生成并入库）
    @PostMapping("/questions/ai-generate")
    public Result<List<Question>> aiGenerateQuestions(@RequestBody AiQuestionGenRequest request) {
        List<Question> generated = questionBaseService.aiGenerateQuestions(
                request.getTeacherId(), request.getCourseId(), request.getTopic(),
                request.getDifficulty(), request.getCount() == null ? 5 : request.getCount(), request.getTypes());
        return Result.success(generated);
    }
}
