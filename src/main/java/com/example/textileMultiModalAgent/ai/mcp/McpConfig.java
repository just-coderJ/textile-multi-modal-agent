package com.example.textileMultiModalAgent.ai.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.http.HttpMcpTransport;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
@Slf4j
public class McpConfig {

    @Value("${mcp.baiduZP.apiKey:}")
    private String apiKey;

    @Bean
    public McpToolProvider mcpToolProvider() {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("mcp.baiduZP.apiKey 未配置，跳过联网搜索 MCP；竞品调研将降级模型知识/演示数据");
            return null;
        }
        try {

            // MCP 传输， 这里有两种传输方式（SSE和Stdio， 前者就是http连接）
            McpTransport transport = new HttpMcpTransport.Builder()
                    .sseUrl("http://appbuilder.baidu.com/v2/ai_search/mcp/sse?api_key=" + apiKey)
                    .timeout(Duration.ofSeconds(60))
                    .logRequests(false)
                    .logResponses(false)
                    .build();

            // MCP 客户端
            McpClient mcpClient = new DefaultMcpClient.Builder()
                    .key(apiKey)
                    .transport(transport)
                    .toolExecutionTimeout(Duration.ofSeconds(60))
                    .initializationTimeout(Duration.ofSeconds(30))
                    .build();

            // MCP 工具提供者

            return McpToolProvider.builder()
                    .mcpClients(mcpClient)
                    .filterToolNames("ai_search")   // 只暴露搜索工具
                    .failIfOneServerFails(false)
                    .build();

        } catch (Exception e) {
            log.error("Failed to create MCP tool provider: {}", e.getMessage(), e);
            // 返回一个空的工具提供者或 null
            return null;
        }
    }




}
