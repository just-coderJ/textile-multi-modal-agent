package com.example.textileMultiModalAgent.ai.client;

import com.example.textileMultiModalAgent.ai.guardrail.ProfanityGuardrail;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * langChain4j 底层 LLM API
 */
@Configuration
public class ChatClientConfig {

    @Resource
    private StreamingChatModel streamingChatModel;

    @Resource
    private ContentRetriever contentRetriever;

    @Bean
    public ChatClient chatClient() {
        return AiServices.builder(ChatClient.class)
                .streamingChatModel(streamingChatModel)
                .chatMemoryProvider(id -> MessageWindowChatMemory.withMaxMessages(10))
                .inputGuardrails(new ProfanityGuardrail())   // 护栏
                .contentRetriever(contentRetriever) // rag
                .build();
    }
}
