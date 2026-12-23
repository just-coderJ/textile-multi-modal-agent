package com.example.textileMultiModalAgent.common.config;

import com.example.textileMultiModalAgent.common.core.MyWordAllow;
import com.example.textileMultiModalAgent.common.core.MyWordDeny;
import com.github.houbb.sensitive.word.bs.SensitiveWordBs;
import com.github.houbb.sensitive.word.support.allow.WordAllows;
import com.github.houbb.sensitive.word.support.deny.WordDenys;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringSensitiveWordConfig {

    @Resource
    public MyWordAllow myWordAllow;

    @Resource
    public MyWordDeny myWordDeny;

    @Bean
    public SensitiveWordBs sensitiveWordBs() {
        SensitiveWordBs sensitiveWordBs = SensitiveWordBs.newInstance();
        sensitiveWordBs.wordAllow(WordAllows.chains(WordAllows.defaults(), myWordAllow))
                .wordDeny(WordDenys.chains(WordDenys.defaults(), myWordDeny))
                .init(); // 初始化 wordFormat 和词库 DFA
        return sensitiveWordBs;
    }
}
