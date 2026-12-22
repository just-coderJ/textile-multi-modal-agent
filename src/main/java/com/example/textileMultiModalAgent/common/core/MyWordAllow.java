package com.example.textileMultiModalAgent.common.core;

import com.github.houbb.sensitive.word.api.IWordAllow;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyWordAllow implements IWordAllow {

    @Override
    public List<String> allow() {
        return List.of("五星红旗");
    }
}
