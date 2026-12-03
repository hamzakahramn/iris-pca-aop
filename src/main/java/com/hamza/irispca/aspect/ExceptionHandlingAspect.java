package com.hamza.irispca.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Order(1)
public class ExceptionHandlingAspect {

    private static final Logger logger = LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    @AfterThrowing(pointcut = "execution(* com.hamza.irispca.service.*.*(..))", throwing = "ex")
    public void handleServiceException(JoinPoint joinPoint, Throwable ex) {
        String methodName = joinPoint.getSignature().toShortString();
        String args = Arrays.toString(joinPoint.getArgs());

        logger.error("[HATA YÖNETİMİ] Metot: {} | Hata Tipi: {} | Mesaj: {} | Parametreler: {}",
                methodName, ex.getClass().getSimpleName(), ex.getMessage(), args);
    }
}