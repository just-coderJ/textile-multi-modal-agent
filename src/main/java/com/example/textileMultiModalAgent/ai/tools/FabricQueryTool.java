package com.example.textileMultiModalAgent.ai.tools;


import com.example.textileMultiModalAgent.common.core.AiJson;
import com.example.textileMultiModalAgent.domain.vo.FabricItemVo;
import com.example.textileMultiModalAgent.service.ai.AiFabricItemService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 面料查询工具： 把只读的 ERP 面料数据暴露给大模型
 */
@Slf4j
@Component
public class FabricQueryTool {

    /** 最大项目数, 防止一次把整张表塞进大模型 **/
    public static final int MAX_ITEMS = 20;

    @Resource
    private AiFabricItemService fabricItemService;

    @Tool("按布号或面料名称关键字查询在售面料的成本、克重、门幅、交期、MOQ;关键词为空时返回前20条。只用于查询,不能用于修改数据!")
    public String queryFabric(@P("布号或面料名称关键字,不限制就传空字符串") String keyword) {

        try {
            List<FabricItemVo> all = fabricItemService.listOnSale();
            String kw = keyword == null ? "" : keyword.trim();

            List<FabricItemVo> hit = kw.isEmpty() ? all : all.stream()
                    .filter(v -> contains(v.getCode(), kw)
                            || contains(v.getName(), kw)
                            || contains(v.getNameEn(), kw))
                    .toList();

            List<FabricItemVo> result = hit.stream().limit(MAX_ITEMS).toList();
            return AiJson.mapper().writeValueAsString(result);
        } catch (Exception e) {
            log.warn("面料查询工具失败, keyword={}", keyword, e);
            return "[]";   // 异常绝不把堆栈回给模型
        }
    }


    private boolean contains(String field, String kw) {
        return field != null && field.toLowerCase().contains(kw.toLowerCase());
    }
}
