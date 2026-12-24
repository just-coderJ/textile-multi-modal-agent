-- ============================================================================
-- pgvector 向量表初始化脚本（可重复执行）
-- 适用：PostgreSQL 14+ 且已安装 vector 扩展（推荐 pgvector/pgvector:pg16 镜像）
-- 对应：LangChain4j 1.1.0-beta7 PgVectorEmbeddingStore
-- 注意：vector(1024) 必须与 application.yml 的 pgvector.dimension 一致
-- ============================================================================

-- 1. 启用向量扩展（每个数据库一次，重复执行安全）
CREATE EXTENSION IF NOT EXISTS vector;

-- 2. 向量切片表（列结构对齐 LangChain4j PgVectorEmbeddingStore）
--    embedding_id : addAll() 返回的 UUID，对应 MySQL rag_document.chunk_ids
--    embedding    : 向量列，维度与 embedding 模型输出一致
--    text         : 切片原文，RAG 检索后拼进 Prompt
--    metadata     : 切片元数据（file_name / doc_id / kb_type），支撑引用溯源与权限过滤
CREATE TABLE IF NOT EXISTS textile_embeddings (
    embedding_id UUID PRIMARY KEY,
    embedding    vector(1024) NOT NULL,
    text         TEXT,
    metadata     JSON
);

-- 3. 便于按 doc_id 排查与清理孤儿切片（metadata 为 JSON，用 ->> 取文本）
CREATE INDEX IF NOT EXISTS idx_textile_embeddings_doc_id
    ON textile_embeddings ((metadata ->> 'doc_id'));

-- 4. 向量索引：数据量上万且已导入数据后再执行，小数据量精确扫描更快更准
-- CREATE INDEX IF NOT EXISTS idx_textile_embeddings_cosine
--     ON textile_embeddings USING ivfflat (embedding vector_cosine_ops)
--     WITH (lists = 100);