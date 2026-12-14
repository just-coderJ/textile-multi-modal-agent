package com.example.textileMultiModalAgent.ai.prompt;


import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PromptLoader {

    private static final String BASE = "prompt/";

    /* 模板key集合*/
    private static final String QUOTATION_EMAIL = "quotation/email-v2";
    private static final String COMPLIANCE_GENERATOR = "compliance/generator-v1";
    private static final String COMPLIANCE_REFLECTION  = "compliance/reflection-v1";
    private static final String FABRIC_GATE = "fabric/gate-v1";
    private static final String FABRIC_DETECT  = "fabric/detect-v1";
    private static final String RESEARCH_ONLINE = "research/online-v1";

    public static final String[] ALL = {
            QUOTATION_EMAIL, COMPLIANCE_GENERATOR,
            COMPLIANCE_REFLECTION, FABRIC_GATE,
            FABRIC_DETECT, RESEARCH_ONLINE
    };

    private static final Map<String, String> templates = new ConcurrentHashMap<>();

    /* 启动时预加载并校验： 模板缺失立刻失败 */
    @PostConstruct
    public void init() throws IOException {
        for (String key: ALL) {
            ClassPathResource res = new ClassPathResource(BASE + key + ".txt");
            try (var in = res.getInputStream()) {
                templates.put(key, new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
         }
    }


    /* 渲染模板： 占位符用%s */
    public String render(String key, Object... args) {
        String tpl = templates.get(key);
        if(tpl == null) {
            throw new IllegalArgumentException("未加载的 prompt 模板" + key);
        }
        return args.length == 0 ? tpl : tpl.formatted(args);
    }
}
