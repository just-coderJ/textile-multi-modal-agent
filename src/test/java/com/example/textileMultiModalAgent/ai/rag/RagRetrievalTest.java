package com.example.textileMultiModalAgent.ai.rag;

import com.example.textileMultiModalAgent.domain.RagDocument;
import com.example.textileMultiModalAgent.service.ai.RagDocumentService;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RAG 链路验证：证明“文档切片已入向量库 + 问题能检索命中”。
 *
 * <p>这是比 HTTP 问答更底层、更稳定的验证方式：直接走与问答完全相同的
 * {@link ContentRetriever}（问题 embedding → 向量检索 → minScore 过滤），
 * 绕过 Controller / 模型流式输出等无关环节。</p>
 *
 * <p>运行：mvn -s settings.xml test -Dtest=RagRetrievalTest</p>
 */
@SpringBootTest
class RagRetrievalTest {

    /** 文档里明确写到的私有知识：丝绸产品分 14 大类，通用模型很难答准 */
    private static final String TEST_QUESTION = "丝绸产品分为哪14大类？请列出名称";

    @Resource
    private EmbeddingStore<TextSegment> embeddingStore;

    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private EmbeddingModel embeddingModel;

    @Resource
    private RagDocumentService ragDocumentService;

    /**
     * 向量库应有已向量化的文档切片
     */
    @Test
    void step1() {
        List<RagDocument> docs = ragDocumentService.lambdaQuery()
                .eq(RagDocument::getDeleted, 0)
                .eq(RagDocument::getEnabled, 1)
                .list();
        assertFalse(docs.isEmpty(), "知识库里没有 enabled=1 的文档");

        int totalChunks = 0;
        for (RagDocument doc : docs) {
            System.out.printf("[写侧] doc=%s status=%s chunk_ids非空=%s%n",
                    doc.getDoc_name(), doc.getStatus(), doc.getChunk_ids() != null);
            assertEquals(1, doc.getStatus(), "文档向量化状态应为 1（成功）");
            assertNotNull(doc.getChunk_ids(), "chunk_ids 不应为空");
            totalChunks += doc.getChunk_ids().split(",").length;
        }
        System.out.printf("[写侧] 已声明切片总数=%d%n", totalChunks);
        assertTrue(totalChunks > 0, "没有任何切片写入向量库");
    }

    /**
     * 问题应能检索命中知识库内容
     */
    @Test
    void step2() {
        List<Content> contents = contentRetriever.retrieve(Query.from(TEST_QUESTION));
        System.out.printf("[读侧] 问题=%s%n", TEST_QUESTION);
        System.out.printf("[读侧] 命中数=%d%n", contents.size());
        for (int i = 0; i < contents.size(); i++) {
            String text = contents.get(i).textSegment().text().replaceAll("\\s+", " ");
            System.out.printf("[读侧] 命中%d: %s%n", i + 1,
                    text.length() > 160 ? text.substring(0, 160) + "..." : text);
        }
        assertFalse(contents.isEmpty(), "检索未命中任何内容，RAG 读侧未生效");
    }

    /**
     * 打印命中相似度分数
     */
    @Test
    void step3() {
        Embedding queryVector = embeddingModel.embed(TEST_QUESTION).content();
        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryVector)
                        .maxResults(5)
                        .minScore(0.5)
                        .build());
        System.out.println("[分数] 相似度检索结果：");
        for (EmbeddingMatch<TextSegment> match : result.matches()) {
            String file = match.embedded().metadata().getString("file_name");
            String text = match.embedded().text().replaceAll("\\s+", " ");
            System.out.printf("[分数] score=%.4f file=%s text=%s%n", match.score(), file,
                    text.length() > 80 ? text.substring(0, 80) + "..." : text);
        }
        assertFalse(result.matches().isEmpty(), "相似度检索未命中");
    }
}
