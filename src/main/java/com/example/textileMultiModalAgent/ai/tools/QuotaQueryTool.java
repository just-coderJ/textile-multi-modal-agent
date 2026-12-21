package com.example.textileMultiModalAgent.ai.tools;

import com.example.textileMultiModalAgent.common.core.AiJson;
import com.example.textileMultiModalAgent.common.security.ModelCallContext;
//import com.example.textileMultiModalAgent.common.utils.SecurityUtils;
import com.example.textileMultiModalAgent.service.repository.admin.QuotaService;
import dev.langchain4j.agent.tool.Tool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class QuotaQueryTool {

    @Resource
    private QuotaService quotaService;

//    @Resource
//    private SecurityUtils securityUtils;   // 或 ModelCallContext，按你项目实际取用户的方式


    @Tool("查询当前登录用户今天还剩多少大模型 token 额度。"
            + "用户问‘我今天还能问多少次/额度够不够’时调用。无需传入用户标识。")
    public String remainingQuota() {
        try {
            Long userId = ModelCallContext.userId();   // 从上下文取，绝不让模型传
            if (userId == null) {
                return "{\"anonymous\":true,\"message\":\"未登录用户不做额度统计\"}";
            }
            long budget = quotaService.dailyTokenBudget();
            long used = quotaService.usedTokensToday(userId);
            return AiJson.mapper().writeValueAsString(
                    java.util.Map.of("budget", budget, "used", used,
                            "remaining", Math.max(0, budget - used)));
        } catch (Exception e) {
            log.warn("额度查询工具失败", e);
            return "{\"error\":\"额度查询暂不可用\"}";
        }
    }
}
