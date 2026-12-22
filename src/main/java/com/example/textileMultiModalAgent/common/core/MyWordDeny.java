package com.example.textileMultiModalAgent.common.core;

import com.github.houbb.sensitive.word.api.IWordDeny;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyWordDeny implements IWordDeny {

    @Override
    public List<String> deny() {
        return List.of("我的自定义敏感词");
    }
}
