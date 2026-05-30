package com.mu.config;

import com.mu.annotation.Log;
import tools.jackson.databind.ObjectMapper;
import com.mu.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;

    @SneakyThrows
    @Around("@annotation(log)")
    public Object around(ProceedingJoinPoint joinPoint, Log log) {
        Object result = joinPoint.proceed();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        Map<String, Object> params = new LinkedHashMap<>();
        if (names != null) {
            for (int i = 0; i < names.length; i++) {
                if (args[i] instanceof jakarta.servlet.http.HttpServletRequest
                        || args[i] instanceof jakarta.servlet.http.HttpServletResponse) {
                    continue;
                }
                params.put(names[i], args[i]);
            }
        }
        String details = objectMapper.writeValueAsString(params);
        String desc = log.desc().isEmpty() ? details : log.desc();
        if (log.type().equals("security")) {
            operationLogService.logSecurity(log.operation(), log.target(), desc);
        } else {
            operationLogService.logOperation(log.operation(), log.target(), desc);
        }
        return result;
    }
}
