package com.example.textileMultiModalAgent.ai.agent;

import com.example.textileMultiModalAgent.ai.prompt.PromptLoader;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 合规校验 Agent：持有 generator/reflection 双轮 prompt 与模型 I/O。
 *
 * <p>Reflection 范式：generator 出初稿 → reflection 一轮对照原文纠偏
 * （passed 误判 / 漏检风险 / 意见脱离原文）。规则引擎基线、合并与 summary 重算在 ComplianceService。</p>
 */
@Slf4j
@Component
public class ComplianceAgent extends BizAgent {

    @Resource
    private PromptLoader promptLoader;

    /** 送入模型的条款文本上限（控制 token 成本） */
    private static final int MAX_PROMPT_CHARS = 12000;

    /**
     * 初稿审查：逐条审查 10 类必备条款与高风险表述。
     *
     * @return 解析后的 {items,risks} JSON；模型失败/解析失败返回 null
     */
    public JsonNode draft(String content) {
        try {
            return chatJson(generatorPrompt(content));
        } catch (Exception e) {
            log.warn("合规审查初稿调用失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * Reflection 纠偏轮：对照原文复核初稿并输出修订版。
     *
     * @return 修订后的 {items,risks} JSON；失败返回 null（Service 沿用初稿）
     */
    public JsonNode reflect(String content, String draftJson) {
        try {
            return chatJson(reflectionPrompt(content, draftJson));
        } catch (Exception e) {
            log.warn("合规审查 reflection 轮失败：{}", e.getMessage());
            return null;
        }
    }

    /* ---------------- Prompt ---------------- */

    private String generatorPrompt(String content) {
        return promptLoader.render(PromptLoader.COMPLIANCE_GENERATOR, abbreviate(content));
    }

    private String reflectionPrompt(String content, String draft) {
        return promptLoader.render(PromptLoader.COMPLIANCE_REFLECTION, draft, abbreviate(content));
    }

    private String abbreviate(String content) {
        return content.length() > MAX_PROMPT_CHARS ? content.substring(0, MAX_PROMPT_CHARS) + "\n...(条款过长已截断)" : content;
    }
}
