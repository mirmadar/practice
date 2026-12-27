package org.example.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class OrderAuditAspect {
    private static final Logger log = LoggerFactory.getLogger(OrderAuditAspect.class);

    @Around("execution(* org.example.service.OrderService.getOrderForUser(..))")
    public Object auditOrderRead(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String operation = joinPoint.getSignature().getName();
        Object orderId = joinPoint.getArgs()[0];
        String result = "OK";
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            result = e.getClass().getSimpleName();
            throw e;
        } finally {
            long duration = System.currentTimeMillis() - start;
            log.info("AUDIT operation={}, orderId={}, result={}, duration={}ms",
                    operation, orderId, result, duration);
        }
    }
}
