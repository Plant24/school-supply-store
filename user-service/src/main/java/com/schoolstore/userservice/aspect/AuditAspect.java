package com.schoolstore.userservice.aspect;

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

    @AfterReturning("execution(* com.schoolstore.userservice.service.UserService.changeStatus(..)) || "
            + "execution(* com.schoolstore.userservice.service.UserService.deleteUser(..))")
    public void audit(JoinPoint joinPoint) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        log.info("AUDIT: user {} called {} on user {} at {}",
                auth.getPrincipal(), joinPoint.getSignature().getName(), joinPoint.getArgs()[0], LocalDateTime.now());
    }
}
