package com.gym.common.security;

import com.gym.common.exception.AccessDeniedException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/** CC2 - authorization: runs before every method annotated with @RequiresRole. */
@Aspect
@Component
@Order(40)
public class SecurityAspect {

    @Before("@annotation(com.gym.common.security.RequiresRole)")
    public void checkAccess(JoinPoint joinPoint) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        RequiresRole required = method.getAnnotation(RequiresRole.class);
        if (required == null) {
            return;
        }
        Role current = UserContext.getRole();
        if (current == null || !Arrays.asList(required.value()).contains(current)) {
            throw new AccessDeniedException("Access denied: role " + current + " cannot call " + method.getName());
        }
    }
}