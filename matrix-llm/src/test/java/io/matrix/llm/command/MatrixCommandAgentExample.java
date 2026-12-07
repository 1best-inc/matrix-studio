package io.matrix.llm.command;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MatrixCommandAgentExample {
    private static final Logger LOG = LoggerFactory.getLogger(MatrixCommandAgentExample.class);

    public static void main(String[] args) {
        // 1. 初始化技能和命令管理器
        String skillsDir = "src/main/resources/skills";
//        SkillManager.Companion.initialize(skillsDir);

        // 2. 创建 AI 模型
        ChatModel chatModel = createModel();

        // 3. 测试命令执行
//        testCommandExecution(chatModel);

        // 4. 测试技能激活
//        testSkillActivation(chatModel);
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
