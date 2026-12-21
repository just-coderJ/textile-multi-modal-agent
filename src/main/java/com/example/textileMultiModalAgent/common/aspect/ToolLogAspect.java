package com.example.textileMultiModalAgent.common.aspect;

import com.example.textileMultiModalAgent.common.utils.SecurityUtils;
import dev.langchain4j.agent.tool.Tool;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Arrays;



@Slf4j
@Aspect
@Component
public class ToolLogAspect {

    @Around("@annotation(tool)")
    public Object logTools (ProceedingJoinPoint joinPoint, Tool tool) throws Throwable {

        String name = Arrays.toString(tool.value());
        String args = Arrays.toString(joinPoint.getArgs());
        Long start = System.currentTimeMillis();
        log.info("[工具调用] name={}, args={}, user={}", name, args, SecurityUtils.getUserId());

        try {
            Object result = joinPoint.proceed();
            log.info("[工具返回] name={}, cost={}ms, result={}", name, System.currentTimeMillis() - start, abbreviate(String.valueOf(result)));
            return result;
        } catch (Throwable e) {
            log.warn("[工具异常] name={}, cost={}ms", name,
                    System.currentTimeMillis() - start, e);
            throw e;
        }

    }

    private String abbreviate(String s) {
        return s == null ? "null" : s.substring(0, Math.min(200, s.length()));
    }
}
