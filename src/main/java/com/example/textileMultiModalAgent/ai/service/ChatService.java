package com.example.textileMultiModalAgent.ai.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.swagger.v3.oas.annotations.tags.Tag;
import reactor.core.publisher.Flux;

@Tag(name = "QaChatClient", description = "langChain AI Services")
public interface ChatService {

/**
 * 这是一个AI对话接口，用于与用户进行交互式对话
 * 使用了系统消息注解来初始化AI的上下文和行为准则
 *
 * @fromResource 指定了系统提示信息的资源文件路径，该文件包含AI的初始设定和行为指导
 *
 * @param userMessage 用户输入的消息内容
 * @return AI对用户消息的响应
 */


    // 流式输出
    @SystemMessage(fromResource = "prompt/qa/system-v1.txt")
    Flux<String> chatStream(@MemoryId int memoryId, @UserMessage String userMessage);
}
