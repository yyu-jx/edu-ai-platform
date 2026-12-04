# Edu AI Platform

 #### 面向教师与学生的 AI 教育平台，基于 Spring AI Alibaba Agent 框架构建对话式「AI 导师 / AI 教辅」，并实现知识图谱RAG与多Agent课件生成工作流。

- `edu-ai-platform-backend/`：Java 17、Spring Boot 和 Maven 后端。
- `edu-ai-platform-frontend/`：Vue 3 和 Vite 前端。安装及运行命令见[前端 README](edu-ai-platform-frontend/README.md)。

启动后端前，按需设置环境变量 `MYSQL_PASSWORD`、`NEO4J_PASSWORD` 和 `DASHSCOPE_API_KEY`。使用课件导出和上传功能前，请创建 `./data/exports`、`./data/uploads`，或通过 `APP_STORAGE_EXPORTS`、`APP_STORAGE_UPLOADS` 指定已有目录。请勿提交本地凭据或带有用户、学习记录和对话数据的数据库导出。



