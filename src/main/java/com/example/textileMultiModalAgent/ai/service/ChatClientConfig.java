package com.example.textileMultiModalAgent.ai.service;

import com.example.textileMultiModalAgent.ai.model.QwenChatModelConfig;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.service.AiServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;

@Tag(name = "ChatClientConfig", description = "langChain4j 底层 LLM API")
@Configuration
public class ChatClientConfig {

    @Resource
    private StreamingChatModel streamingChatModel;

    @Bean
    public ChatClient chatClient() {
        return AiServices.builder(ChatClient.class)
                .streamingChatModel(streamingChatModel)
                .chatMemoryProvider(id -> MessageWindowChatMemory.withMaxMessages(10))
                .build();
    }
}
