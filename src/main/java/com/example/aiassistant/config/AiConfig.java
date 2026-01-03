package com.example.aiassistant.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import com.example.aiassistant.service.MySimpleVectorStore;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author:86134
 * @Date:2026/1/2
 * @Description:
 **/
@Configuration
public class AiConfig {

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;

    @Value("${spring.ai.dashscope.embedding.api-key}")
    private String embeddingApiKey;

    @Value("${spring.ai.dashscope.chat.options.model}")
    private String chatModel;

    @Bean
    public DashScopeChatModel dashScopeChatModel() {
        DashScopeChatOptions options = DashScopeChatOptions.builder()
                .withModel(chatModel)
                .build();
        return new DashScopeChatModel(new DashScopeApi(apiKey), options);
    }

    @Bean
    public ChatClient chatClient(DashScopeChatModel dashScopeChatModel) {
        return ChatClient.builder(dashScopeChatModel).build();
    }

    @Bean
    public EmbeddingModel embeddingModel() {
        return new DashScopeEmbeddingModel(new DashScopeApi(embeddingApiKey));
    }

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel){
        return new MySimpleVectorStore(embeddingModel);
    }
}
