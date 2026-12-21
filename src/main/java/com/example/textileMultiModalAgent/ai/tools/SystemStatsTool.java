package com.example.textileMultiModalAgent.ai.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.textileMultiModalAgent.common.core.AiJson;
import com.example.textileMultiModalAgent.domain.SysUser;
import com.example.textileMultiModalAgent.mapper.SysUserMapper;
import com.example.textileMultiModalAgent.service.ai.AiChatMessageService;
import com.example.textileMultiModalAgent.service.ai.AiChatSessionService;
import dev.langchain4j.agent.tool.Tool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import com.example.textileMultiModalAgent.domain.AiChatMessage;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
public class SystemStatsTool {

    @Resource
    private AiChatMessageService messageService;
    @Resource
    private AiChatSessionService sessionService;
    @Resource
    private SysUserMapper userMapper;


    @Tool("查询系统运营概况：累计提问数、会话数、注册用户数。当出现’系统有多少人/多少提问‘等字眼时可以调用。只查询。")
    public String systemOverview() {
        try {
            Map<String, Object> stats = new LinkedHashMap<>();
            stats.put("questionCount", messageService.lambdaQuery()
                    .eq(AiChatMessage::getRole, "user").count());
            stats.put("sessionCount", sessionService.count());
            stats.put("userCount", userMapper.selectCount(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getDel_flag, "0")));
            return AiJson.mapper().writeValueAsString(stats);
        } catch (Exception e) {
            log.warn("系统统计工具失败", e);
            return "{}";
        }
    }
}
