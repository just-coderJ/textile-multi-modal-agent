package com.example.textileMultiModalAgent.ai.tools;

import com.example.textileMultiModalAgent.common.core.AiJson;
import com.example.textileMultiModalAgent.service.repository.ai.KnowledgeBaseService;
import dev.langchain4j.agent.tool.Tool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import com.example.textileMultiModalAgent.domain.RagDocument;

import java.util.List;

@Slf4j
@Component
public class KnowledgeQueryTool {

    @Resource
    private KnowledgeBaseService knowledgeBaseService;

    @Tool("查询知识库里已启动、已向量化的文档名称列表。当出现‘有哪些资料可以参考/知识库有什么’等字眼的时候调用。只查询，不修改。")
    public String listKnowledgeDocs() {
        try {
            List<String> names = knowledgeBaseService.list().stream()
                    .filter(d -> Integer.valueOf(1).equals(d.getEnabled()))
                    .filter(d -> Integer.valueOf(1).equals(d.getStatus()))
                    .map(RagDocument::getDoc_name)
                    .limit(30)
                    .toList();
            return AiJson.mapper().writeValueAsString(names);
        } catch (Exception e) {
            log.warn("知识库查询工具失败", e);
            return "[]";
        }
    }
}
