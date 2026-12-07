package io.matrix.llm.example;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.skills.FileSystemSkill;
import dev.langchain4j.skills.FileSystemSkillLoader;
import dev.langchain4j.skills.Skills;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class MatrixGenerateAgent {
    private static final Logger LOG = LoggerFactory.getLogger(MatrixGenerateAgent.class);

    interface Assistant {
        @SystemMessage("你是Matrix(java)项目的生成助手。需要时激活 matrix-java-generate 并依据上下文仅输出方法体代码。遵循CQRS/DDD与非CRUD约束。")
        String chat(@UserMessage String userMessage);
    }

    public static void main(String[] args) {
        FileSystemSkill skill = FileSystemSkillLoader.loadSkill(Path.of("src/main/resources/skills/java-generate"));
        Skills skills = Skills.from(skill);

        // 1. 创建 AI Service（用于调试 matrix-java-generate 技能）
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(createModel())
                .toolProvider(skills.toolProvider())
                .tools(new MatrixGenerateTools())
                .build();

        // 2. 触发生成：让模型显式调用工具并输出方法体
        String response = assistant.chat("activate_skill(matrix-java-generate)\ngetGenerateCtx\n仅输出目标方法的“方法体代码”（不包含 import/类/文件/注释）");
        System.out.println(response);
    }

    static ChatModel createModel() {
        String apiKey = System.getenv("DOUBAO_API_KEY") != null ? System.getenv("DOUBAO_API_KEY") : "";
        String baseUrl = "https://ark.cn-beijing.volces.com/api/v3";
        String modelName = "doubao-seed-1-8-251228";
        LOG.info("ARK_BASE_URL {}", baseUrl);
        LOG.info("ARK_MODEL {}", modelName);

        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .logResponses(true)
                .logRequests(true)
                .logger(LOG)
                .modelName(modelName)
                .build();
    }
}