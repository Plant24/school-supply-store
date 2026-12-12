package com.schoolstore.purchaseservice.aspect;

import com.schoolstore.purchaseservice.dto.PurchaseResponse;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class AuditAspect {

    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);

    @AfterReturning(pointcut = "execution(* com.schoolstore.purchaseservice.service.PurchaseService.createPurchase(..)) || "
            + "execution(* com.schoolstore.purchaseservice.service.PurchaseService.cancelPurchase(..)) || "
            + "execution(* com.schoolstore.purchaseservice.service.PurchaseService.updateStatus(..))",
            returning = "result")
    public void audit(JoinPoint joinPoint, PurchaseResponse result) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("AUDIT: user {} called {} on purchase {}, status is now {} at {}",
                auth.getPrincipal(), joinPoint.getSignature().getName(), result.getId(), result.getStatus(), LocalDateTime.now());
    }
}
