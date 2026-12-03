package com.hamza.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(3)
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("execution(* com.hamza.irispca.service.*.*(..))")
    public void serviceLayerMethods() {}

    @Before("serviceLayerMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        logger.info("[LOG - BAŞLADI] {} çağrılıyor...", joinPoint.getSignature().toShortString());
    }

    @AfterReturning(pointcut = "serviceLayerMethods()", returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        String returnType = (result == null) ? "void" : result.getClass().getSimpleName();
        logger.info("[LOG - TAMAMLANDI] {} başarıyla bitti (Dönüş tipi: {})",
                joinPoint.getSignature().toShortString(), returnType);
    }
}
