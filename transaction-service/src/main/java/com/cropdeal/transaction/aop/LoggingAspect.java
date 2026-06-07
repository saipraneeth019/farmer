package com.cropdeal.transaction.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("within(com.cropdeal.transaction.controller..*) || within(com.cropdeal.transaction.service..*)")
    public void applicationLayer() {}

    @Around("applicationLayer()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        logger.info("→ Entering: {} with args: {}", method, Arrays.toString(joinPoint.getArgs()));
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            logger.info("← Exiting: {} in {}ms", method, System.currentTimeMillis() - start);
            return result;
        } catch (IllegalArgumentException ex) {
            logger.warn("Validation error in {}: {}", method, ex.getMessage());
            throw ex;
        } catch (RuntimeException ex) {
            logger.error("Runtime error in {}: {}", method, ex.getMessage(), ex);
            throw ex;
        }
    }

    @AfterThrowing(pointcut = "applicationLayer()", throwing = "ex")
    public void logException(JoinPoint joinPoint, Throwable ex) {
        logger.error("Exception in {}: {}", joinPoint.getSignature().toShortString(), ex.getMessage(), ex);
    }
}
