package com.example.textileMultiModalAgent.ai.guardrail;

import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class ProfanityGuardrail implements InputGuardrail {

    @Resource
    private SensitiveWordBs sensitiveWordBs;

    public static final String POLITE_TIP = "请文明沟通哦，有问题我继续帮你解决。";


    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        try {

            String text = userMessage.singleText();
            if(text == null || text.trim().isEmpty()) {
                return this.success();
            }

//            todo: 敏感词校验会误伤正常词语
//            // SensitiveWordHelper 敏感词检验，避免调LLM，service层直接返回POLITE_TIP
//            if(sensitiveWordBs.contains(text)) {
//                String hit = sensitiveWordBs.findFirst(text);
//                return this.failure("检测到不文明用语: " + hit);
//            }

            return this.success();
        } catch (Exception e) {
            // 如果 singleText() 抛出异常（比如内容不是单一文本）
            // 可以处理其他类型的内容，或者直接返回失败
            return this.failure("无法处理非文本内容或内容格式错误", e);
        }
    }


    public Optional<String> hit(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return Optional.empty();
        }

        return sensitiveWordBs.contains(rawText)
                ? Optional.ofNullable(sensitiveWordBs.findFirst(rawText))
                : Optional.empty();
    }
}

