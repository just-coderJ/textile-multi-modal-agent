package com.example.textileMultiModalAgent.ai.client;

import com.example.textileMultiModalAgent.ai.guardrail.ProfanityGuardrail;
import com.example.textileMultiModalAgent.ai.tools.*;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.injector.ContentInjector;
import dev.langchain4j.rag.content.injector.DefaultContentInjector;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * langChain4j 底层 LLM API
 */
@Configuration
public class ChatClientConfig {

    @Resource
    private StreamingChatModel streamingChatModel;

    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private QuotaQueryTool quotaQueryTool;

    @Resource
    private FabricQueryTool fabricQueryTool;

    @Resource
    private SystemStatsTool systemStatsTool;

    @Resource
    private ChatHistoryTool chatHistoryTool;

    @Resource
    private KnowledgeQueryTool knowledgeQueryTool;

    @Resource
    private ProfanityGuardrail profanityGuardrail;

    // 新增：检索增强器，把 file_name 元数据注入给模型
    @Bean
    public RetrievalAugmentor retrievalAugmentor() {

        ContentInjector contentInjector = DefaultContentInjector.builder()
                .metadataKeysToInclude(List.of("file_name"))
                .build();


        return DefaultRetrievalAugmentor.builder()
                .contentRetriever(contentRetriever)
                .contentInjector(contentInjector)
                .build();
    }

    @Bean
    public ChatClient chatClient() {
        return AiServices.builder(ChatClient.class)
                .streamingChatModel(streamingChatModel)
                .chatMemoryProvider(id -> MessageWindowChatMemory.withMaxMessages(10))
                .inputGuardrails(profanityGuardrail)   // 护栏
                .retrievalAugmentor(retrievalAugmentor())  // rag 增强
                .tools(quotaQueryTool, fabricQueryTool, systemStatsTool, chatHistoryTool, knowledgeQueryTool)
                .build();
    }
}
