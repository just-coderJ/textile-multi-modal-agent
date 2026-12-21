package com.example.textileMultiModalAgent.ai.tools;

import com.example.textileMultiModalAgent.common.core.AiJson;
import com.example.textileMultiModalAgent.common.security.ModelCallContext;
import com.example.textileMultiModalAgent.domain.vo.ChatMessageVo;
import com.example.textileMultiModalAgent.service.repository.ai.ChatHistoryService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class ChatHistoryTool {

    @Resource
    private ChatHistoryService chatHistoryService;


    @Tool("回看当前会话最近几轮问答。当出现’我刚才问的哪个问题/上面那句话‘等字眼的时候调用。无需传入会话id")
    public String recallHistory(@P("回看最近消息的数量，建议3-10；不限制就传5。") int limit){
        try {
            Long sessionId = ModelCallContext.sessionId();
            if (sessionId == null) {
                return "[]";
            }
            int n = Math.max(1, Math.min(limit, 10));
            List<ChatMessageVo> history = chatHistoryService.history(sessionId);
            List<ChatMessageVo> tail = history.stream()
                    .skip(Math.max(0, history.size() - n))
                    .map(m -> {
                        ChatMessageVo brief = new ChatMessageVo();
                        brief.setRole(m.getRole());
                        brief.setContent(m.getContent());
                        return brief;                    // 丢掉附件和预览链接，省 token
                    })
                    .toList();
            return AiJson.mapper().writeValueAsString(tail);
        } catch (Exception e) {
            log.warn("历史回看工具失败", e);
            return "[]";
        }
    }

}
