package com.superyoudi.coursewareservice.config;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.superyoudi.aiservice.ai.tools.RagTools;
import com.superyoudi.coursewareservice.ai.dispatcher.HumanFeedbackDispatcher;
import com.superyoudi.coursewareservice.ai.hook.SupervisorMessageAgentHook;
import com.superyoudi.coursewareservice.ai.node.*;
import com.superyoudi.coursewareservice.ai.tool.HtmlPptTools;
import com.superyoudi.coursewareservice.ai.tool.HtmlWordTools;
import com.superyoudi.coursewareservice.pojo.dto.GenerationStatus;
import com.superyoudi.coursewareservice.service.CoursewareGenerationService;
import com.superyoudi.coursewareservice.service.CoursewareRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

import static com.superyoudi.common.constants.CoursewareGenConstants.*;


/**
 * 工作流图的配置类
 *
 * @author Sijayyx
 */
@Slf4j
@Configuration
public class GraphConfig {

    private final CoursewareGenerationService coursewareGenerationService;
    private final HtmlPptTools htmlPptTools;
    private final HtmlWordTools htmlWordTools;

    public GraphConfig(CoursewareGenerationService coursewareGenerationService, HtmlPptTools htmlPptTools, HtmlWordTools htmlWordTools) {
        this.coursewareGenerationService = coursewareGenerationService;
        this.htmlPptTools = htmlPptTools;
        this.htmlWordTools = htmlWordTools;
    }

    /// 注册并配置工作流图的Bean
    ///
    /// 这个图定义了AI的工作流程。
    ///
    /// 图内包含以下节点：
    /// - `supervisorNode`: 监督者节点，用于处理用户输入并生成AI的流式输出。
    /// - `pptGenerationNode`: PPT生成节点，用于生成PPT。异步执行。
    /// - `wordGenerationNode`: Word生成节点，用于生成Word。异步执行。
    /// - `subAgentsEntryNode`: 子Agents入口节点，提供子Agents异步执行的入口
    /// - `subAgentsExitNode`: 子Agents出口节点，用于汇总子Agents的输出。
    ///
    /// 流程介绍：
    /// 用户的输入会从START被发送给`supervisorNode`进行处理，并生成AI的流式输出。
    /// <p>
    /// 如果`supervisorNode`决定执行PPT与Word生成的请求，它会生成一个JSON`KEY_GENERATION_INFO`，并将`KEY_READY_TO_GENERATE`设置为TRUE，
    /// 图会根据状态将数据传递给`pptGenerationNode`和`wordGenerationNode`。它们会将各自的生成结果（成功/失败）传入`KEY_AGENTS_INFO`中。
    /// 当子节点执行完毕后，会将数据再次传递给`supervisorNode`，它会根据执行的结果，对用户做出响应。
    /// <p>
    /// 如果`supervisorNode`暂时不生成PPT或Word，则会将`KEY_READY_TO_GENERATE`设置为FALSE，随后执行到END节点。
    ///
    /// @param chatClient 聊天客户端，自动注入
    /// @return 工作流图的Bean
    /// @author Sijayyx
    @Bean("coursewareGraph")
    public CompiledGraph coursewareGraph(ChatClient.Builder chatClient, ChatModel chatModel, CoursewareRecordService coursewareRecordService, SupervisorMessageAgentHook supervisorMessageAgentHook, RagTools ragTools) throws GraphStateException {

        log.info("正在初始化 CoursewareGraph。");

        KeyStrategyFactory keyStrategyFactory = () -> Map.ofEntries(
                Map.entry(KEY_USER_ID, KeyStrategy.REPLACE),
                Map.entry(KEY_COURSEWARE_REC_ID, KeyStrategy.REPLACE),
                Map.entry(KEY_INPUT, KeyStrategy.REPLACE),
                Map.entry(KEY_IS_SKIP_SUPERVISOR, KeyStrategy.REPLACE),
                Map.entry(KEY_STREAMING_RESPONSE, KeyStrategy.APPEND),
                Map.entry(KEY_USER_ADDITIONAL_DATA, KeyStrategy.REPLACE),
                Map.entry(KEY_GENERATION_INFO, KeyStrategy.REPLACE),
                Map.entry(KEY_SHOULD_GENERATE, KeyStrategy.REPLACE),
                Map.entry(KEY_AGENTS_INFO, KeyStrategy.APPEND),
                Map.entry(KEY_PPT_OUTLINE, KeyStrategy.REPLACE),
                Map.entry(KEY_HITL_USER_FEEDBACK, KeyStrategy.REPLACE),
                Map.entry(KEY_HITL_APPROVE_STATUS, KeyStrategy.REPLACE)
        );


        // 创建节点
        var supervisorNode = AsyncNodeAction.node_async(new SupervisorNode(chatModel, chatClient, supervisorMessageAgentHook, ragTools));

        var pptOutlineGenNode = AsyncNodeAction.node_async(new PptOutlineGenNode(chatModel));
        var pptHitlNode = new HumanFeedbackNode();

        var pptGenerationNode = AsyncNodeAction.node_async(new HtmlPptGenNode(chatModel, htmlPptTools));
        var wordGenerationNode = AsyncNodeAction.node_async(new HtmlWordGenNode(chatModel, htmlWordTools));


        var subAgentsEntryNode = AsyncNodeAction.node_async(state -> {
            log.info("子Agents入口节点执行");

            // 清除AGENTS_INFO和用户输入
            state.updateState(Map.of(
                    KEY_AGENTS_INFO, List.of(),
                    KEY_INPUT, ""
            ));

            // 保证生成信息不为空
            String generationInfo = state.value(KEY_GENERATION_INFO, String.class).orElseThrow();
            return Map.of(KEY_GENERATION_INFO, generationInfo);
        });

        var subAgentsExitNode = AsyncNodeAction.node_async(
                state -> {
                    log.info("子Agents出口节点执行");

                    // 生成完成，将HTML发送到前端
                    Long coursewareId = state.value(KEY_COURSEWARE_REC_ID, Long.class).orElseThrow();

                    String pptHtml = coursewareGenerationService.getPptHtml(coursewareId);
                    String wordHtml = coursewareGenerationService.getWordHtml(coursewareId);
                    coursewareGenerationService
                            .notifyCoursewareGeneratingStatus(GenerationStatus.success(coursewareId, pptHtml, wordHtml));

                    // 存表
                    coursewareRecordService.saveHtmlColumns(coursewareId, pptHtml, wordHtml);

                    return Map.of(KEY_AGENTS_INFO, state.value(KEY_AGENTS_INFO, "成功"));
                }
        );

        // PPT生成子图
        // 说明：原设计在 outline 后插入 HITL 审批（pptHitlNode），但该 HITL 审批从未被前端/chat 流程接通，
        // 导致 HumanFeedbackDispatcher 读到默认 "ERROR" → 路由到 REJECT(END)，HtmlPptGenNode 从不执行，ppt_html 一直为 null。
        // 监督者已在对话中与用户确认要点，因此这里直接 大纲 → PPT生成，跳过 HITL。
        CompiledGraph pptGenSubgraph = new StateGraph("pptGenSubgraph", keyStrategyFactory)
                .addNode(NODE_PPT_GENERATION, pptGenerationNode)
                .addNode(NODE_OUTLINE_GENERATION, pptOutlineGenNode)
                .addEdge(StateGraph.START, NODE_OUTLINE_GENERATION)
                .addEdge(NODE_OUTLINE_GENERATION, NODE_PPT_GENERATION)
                .addEdge(NODE_PPT_GENERATION, StateGraph.END)
                .compile();

        StateGraph stateGraph = new StateGraph("workflowGraph", keyStrategyFactory)
                .addNode(NODE_SUPERVISOR, supervisorNode)
                .addNode(SUBGRAPH_PPT_GENERATION, pptGenSubgraph) // 使用子图代替单独节点执行
                .addNode(NODE_WORD_GENERATION, wordGenerationNode)
                .addNode(NODE_SUB_AGENTS_ENTRY, subAgentsEntryNode)
                .addNode(NODE_SUB_AGENTS_EXIT, subAgentsExitNode)
                // 开始执行
                // 是否跳过监督者节点？
                .addConditionalEdges(StateGraph.START, AsyncEdgeAction.edge_async(state ->
                                state.value(KEY_IS_SKIP_SUPERVISOR, "FALSE")),
                        Map.of(
                                "TRUE", NODE_SUB_AGENTS_ENTRY,
                                "FALSE", NODE_SUPERVISOR
                        ))
                // 监督者节点是否允许生成任务？
                .addConditionalEdges(NODE_SUPERVISOR,
                        AsyncEdgeAction.edge_async(
                                state -> state.value(KEY_SHOULD_GENERATE, "FALSE")
                        ), Map.of("TRUE", NODE_SUB_AGENTS_ENTRY,
                                "FALSE", StateGraph.END)
                )
                // 进入子图执行
                .addEdge(NODE_SUB_AGENTS_ENTRY, SUBGRAPH_PPT_GENERATION)
                .addEdge(NODE_SUB_AGENTS_ENTRY, NODE_WORD_GENERATION)
                .addEdge(NODE_WORD_GENERATION, NODE_SUB_AGENTS_EXIT)
                .addEdge(SUBGRAPH_PPT_GENERATION, NODE_SUB_AGENTS_EXIT)
                .addEdge(NODE_SUB_AGENTS_EXIT, StateGraph.END);

        CompiledGraph graph = stateGraph.compile();
        log.info("CoursewareGraph 初始化完成。");

        return graph;
    }
}
