package com.superyoudi.businessservice.controller.teacher;

import com.superyoudi.businessservice.service.HomeService;
import com.superyoudi.common.entity.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("teacherHome")
@RequestMapping
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final HomeService homeService;

    /**
     * 教师端获取ai建议
     *
     * @param teacherId
     * @return 建议
     * @author gaoyuxin
     */
    @GetMapping("/ai/suggestions/teacher")
    public Result<String> getTeacherSuggestions(Long teacherId) {
        try {
            return Result.success(homeService.generateSuggestions(teacherId));
        } catch (Exception e) {
            log.error("[AI建议] 教师端AI教学建议生成失败, teacherId={}: {}", teacherId, e.getMessage());
            return Result.success("> AI 教学建议暂时不可用：智能模型账号欠费或服务异常，请充值后重试");
        }
    }
}
