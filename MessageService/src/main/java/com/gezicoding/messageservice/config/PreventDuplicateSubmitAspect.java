package com.gezicoding.messageservice.config;

import java.rmi.ServerException;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.gezicoding.messageservice.utils.PreventDuplicateSubmit;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@Aspect
public class PreventDuplicateSubmitAspect {
    private final Map<String, Long> requestCache = new ConcurrentHashMap<>();

    // @Around("@annotation(preventDuplicateSubmit)")
    public Object preventDuplicationSubmit(ProceedingJoinPoint joinPoint, PreventDuplicateSubmit annotation) throws ServerException {
        String key = joinPoint.getSignature().toShortString() + Arrays.toString(joinPoint.getArgs());

        long concurrentTime = System.currentTimeMillis();
        Long lastRequestTime = requestCache.get(key);

        if (lastRequestTime != null && (concurrentTime - lastRequestTime) < annotation.timeout()) {
            log.warn("Do not repeat submit: {}", key);
            throw new ServerException("Do not repeat submit");
        }

        requestCache.put(key, concurrentTime);

        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            throw new RuntimeException(e);
        }
    }

}
