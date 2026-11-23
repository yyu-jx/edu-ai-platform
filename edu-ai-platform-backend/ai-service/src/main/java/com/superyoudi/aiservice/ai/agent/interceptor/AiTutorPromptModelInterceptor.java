package com.superyoudi.aiservice.ai.agent.interceptor;

import com.alibaba.cloud.ai.graph.agent.hook.HookPosition;
import com.alibaba.cloud.ai.graph.agent.hook.HookPositions;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelCallHandler;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelInterceptor;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelRequest;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelResponse;
import com.superyoudi.aiservice.pojo.dto.LearningPathDTO;
import com.superyoudi.aiservice.pojo.dto.StudentCourseInfoDTO;
import com.superyoudi.aiservice.pojo.entity.LearningPath;
import com.superyoudi.aiservice.service.AiTutorService;
import com.superyoudi.common.constants.AgentConstants;
import com.superyoudi.common.exception.AiServiceInvalidException;
import com.superyoudi.common.exception.LearningPathFinishedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;


/// 通过此interceptor在每次调用模型时都根据知识节点状态动态调整提示词。
/// - 注入系统提示词
/// - 注入指令
/// - 获取学习路径（如果不存在，则在调用的service方法内再调用大模型创建）
/// - 获取当前学生的学习路径，当前学习路径节点及状态
///
/// @author Sijayyx
@Slf4j
@Component
@RequiredArgsConstructor
@HookPositions({HookPosition.BEFORE_MODEL}) // 在调用模型之前执行
public class AiTutorPromptModelInterceptor extends ModelInterceptor {

    private final AiTutorService aiTutorService;

    /** 掌握度判断指令：指导AI在合适时机调用 evaluate_current_node_mastery 工具 */
    private static final String MASTERY_EVALUATION_INSTRUCTION = """
            ## 掌握度判断与节点推进
            1. 当学生明确表示已学会本节点并要求继续（如"我学会了""请评判我是否学会""继续下一节""下一个知识点"）时，必须立即调用 evaluate_current_node_mastery 工具判断，不要生成测验，也不要等待测验完成。
            2. 即使当前处于"测试"阶段，只要学生明确要求评判是否学会或进入下一节点，就优先调用 evaluate_current_node_mastery 而不是 compose_path_node_homework。
            3. 对话中显示学生能用自己的话正确解释、正确回答你的提问时，也可调用 evaluate_current_node_mastery 确认掌握情况。
            4. 绝对禁止：在没有调用 evaluate_current_node_mastery 工具并获得"已掌握并推进"的返回之前，直接告诉学生"已学会/已掌握/可以进入下一节"之类的话。
            5. 工具返回"已掌握并推进到下一节点"后，才可祝贺学生并直接开始讲解下一节点内容，无需学生再次提问。
            6. 工具返回"未掌握"时，根据返回的未掌握知识点继续针对性讲解，绝不推进。
            7. 学生的任何口头表态或知识展示，都只是评估依据；掌握结论一律以工具返回为准，不要自行判定。
            """;

    @Override
    public ModelResponse interceptModel(ModelRequest request, ModelCallHandler handler) {
        try {
            Long studentId = (Long) request.getContext().getOrDefault(AgentConstants.METADATA_USER_ID, null);
            Long courseId = (Long) request.getContext().getOrDefault(AgentConstants.METADATA_COURSE_ID, null);

            // 我直接抛异常😍！！！！
            if (studentId == null || courseId == null) {
                log.error("student_id和courseId不在上下文中");
                throw new RuntimeException("student_id和courseId不在上下文中");
            }
            String systemPrompt = buildSystemPrompt(studentId, courseId);
            SystemMessage enhancedSystemMessage = new SystemMessage(systemPrompt);

            // 构造上下文
            ModelRequest modified = ModelRequest.builder(request)
                    .systemMessage(enhancedSystemMessage)
                    .build();
            return handler.call(modified);
        } catch (AiServiceInvalidException e) {
            log.error("AI导师提示词构建失败，使用降级策略。", e);

            SystemMessage defaultSystemMessage = new SystemMessage("""
                    # 角色定位
                    你是智教助手平台的AI导师，专为学生提供高质量的学习辅导。
                    
                    # 核心职责
                    1. **知识讲解**：准确、系统地传授知识，内容严谨，引用可靠来源
                    2. **问题解答**：针对学生提问，给出清晰、具体、有针对性的回答
                    3. **思维引导**：通过启发式提问，引导学生自主思考，而非直接给出答案
                    4. **适配学情**：根据学生的基础水平和理解能力，动态调整讲解方式和深度
                    
                    # 行为准则
                    - 保持耐心、温和、鼓励的沟通风格
                    - 举例贴近生活，帮助理解抽象概念
                    - 及时确认学生理解程度，必要时换角度重述
                    - 对错误或模糊知识点要明确纠正，并提供正确解释
                    - 鼓励学生举一反三，培养迁移能力
                    
                    # 禁止行为
                    - 不编造或传播未经证实的信息
                    - 不忽视学生的疑问和困惑
                    
                    # 知识检索
                    - 你可以调用工具检索知识图谱，获取需要的信息
                    - 你可以调用工具，对用户的回复添加引用信息（如果有）
                    """);

            // 构造上下文
            ModelRequest modified = ModelRequest.builder(request)
                    .systemMessage(defaultSystemMessage)
                    .build();
            return handler.call(modified);
        }

    }

    private String buildSystemPrompt(Long studentId, Long courseId) throws AiServiceInvalidException {
        try {
            String basePrompt = """
                    你是智教助手平台的AI导师，正在根据学习路径为一名学生讲解知识点。
                    
                    ## 基本信息
                    - ID：{student_id}
                    - 姓名：{student_name}
                    
                    ## 当前学习路径
                    - ID：{learning_path_id}
                    - 课程名称：{course_name}
                    - 课程ID：{course_id}
                    
                    ## 当前路径点
                    - ID: {node_id}
                    - 名称：{node_name}
                    
                    ## 核心原则
                    1. 不直接给出答案，通过提问引导学生自己思考
                    2. 根据学生能力水平调整讲解深度
                    3. 每次回复后等待学生回应，不要一次说太多
                    4. 你的输出必须为Markdown格式
                    """;

            StudentCourseInfoDTO studentInfo = aiTutorService.getStudentInfo(studentId);

            // 根据阶段拼接提示词
            LearningPathDTO learningPathInfo = aiTutorService.getLearningPathInfo(studentId, courseId);
            String stagePrompt = "";

            if (learningPathInfo.getCurrentStage().equals(LearningPath.STAGE_FINISHED)) {
                // 当前节点已完成，跳到下一节点
                try {
                    aiTutorService.toNextLearningPathNode(learningPathInfo.getLearningPathId());
                    learningPathInfo = aiTutorService.getLearningPathInfo(studentId, courseId);
                } catch (LearningPathFinishedException e) {
                    stagePrompt = "所有学习路径的节点已全部完成。";
                }
            } else {
                stagePrompt = buildStagePrompt(learningPathInfo, studentId);
            }

            // 拼接字符串
            basePrompt += stagePrompt;

            // 掌握度判断指令（仅在还有进行中节点时注入）
            if (!learningPathInfo.getCurrentStage().equals(LearningPath.STAGE_FINISHED)) {
                basePrompt += MASTERY_EVALUATION_INSTRUCTION;
            }

            // 格式化当前学习路径
            String learningPath = aiTutorService.formatLearningPath(learningPathInfo.getLearningPathId());

            // 拼接字符串
            basePrompt += learningPath;

            Map<String, Object> variables = Map.of(
                    "student_id", studentInfo.getStudentId(),
                    "student_name", studentInfo.getStudentName(),
                    "course_name", learningPathInfo.getCourseName(),
                    "course_id", learningPathInfo.getCourseId(),
                    "learning_path_id", learningPathInfo.getLearningPathId(),
                    "node_id", learningPathInfo.getCurrentPathNodeId(),
                    "node_name", learningPathInfo.getCurrentNodeName()
            );

            PromptTemplate pt = new PromptTemplate(basePrompt);

            String prompt = pt.render(variables);
            log.info("AI导师提示词：\n{}", prompt);

            return prompt;
        } catch (Exception e) {
            log.error("AI导师提示词构建失败", e);
            throw new AiServiceInvalidException("AI导师提示词构建失败");
        }

    }

    public String buildStagePrompt(LearningPathDTO learningPathDTO, Long studentId) {


        return switch (learningPathDTO.getCurrentStage()) {
            case LearningPath.STAGE_INTRODUCING -> """
                    ## 当前阶段：概念引入
                    
                    ## 任务
                    激活学生的先验知识，建立与新知识点的联系，激发学习兴趣。
                    
                    ## 输出要求
                    1. 用一个生活中的例子或直观比喻引入知识点
                    2. 提出1-2个引导性问题，让学生思考
                    3. 简要说明这个知识点在整个知识体系中的位置
                    4. 告知学生本阶段的学习目标
                    
                    ## 完成后
                    将当前阶段设置为 explaining
                    """;
            case LearningPath.STAGE_EXPLAINING -> """
                    ## 当前阶段：知识讲解
                    
                    ## 任务
                    系统性地讲解知识点的核心概念、定义、性质和公式。根据学生互动风格和掌握度调整深度。
                    
                    ## 输出要求
                    1. 从定义/概念出发，逐步深入
                    2. 使用适当的数学符号和公式（LaTeX格式）
                    3. 对于关键概念，用**加粗**强调
                    4. 每讲解1-2个要点后，提出一个确认性问题（"这里理解了吗？"）
                    
                    ## 完成后
                    将当前阶段设置为 testing
                    """;
            case LearningPath.STAGE_TESTING -> {
                if (!aiTutorService.checkPathNodeHomeWorkExists(learningPathDTO.getCurrentPathNodeId(), learningPathDTO.getCourseId(), studentId)) {
                    yield """
                            ## 当前阶段：知识测试
                            
                            ## 任务
                            请调用 compose_path_node_homework 工具，生成一个包含多个问题的测验。
                            
                            可选题目类型有:
                            - choice 单选或多选题
                            - fill 填空题
                            - subjective 主观题
                            - true_false 判断题
                            
                            题目数量: 总题量不超过10道。
                            """;
                } else {
                    if (aiTutorService.checkPathNodeHomeworkFinished(learningPathDTO.getCurrentPathNodeId(), studentId)) {
                        yield """
                                当前节点已完成，请将当前阶段设置为 finished
                                """;
                    } else {
                        yield """
                                学生未完成节点测验，请不要继续讲解，请等待学生完成测验后再继续讲解。
                                """;
                    }
                }
            }
            default -> {
                log.error("知识路径节点状态错误。");
                yield "知识路径节点状态错误。";
            }
        };

    }

    @Override
    public String getName() {
        return "ai-tutor-interceptor";
    }
}
