package com.gym.common.subscription;

import com.gym.common.exception.SubscriptionExpiredException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** CC3 / BR2 - blocks the call when the member's subscription is expired or inactive. */
@Aspect
@Component
@Order(50)
public class SubscriptionExpiryAspect {

    private final SubscriptionCheckClient client;

    public SubscriptionExpiryAspect(SubscriptionCheckClient client) {
        this.client = client;
    }

    @Before("@annotation(com.gym.common.subscription.RequiresActiveSubscription)")
    public void checkSubscription(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        Long memberId = null;
        for (int i = 0; i < names.length; i++) {
            if ("memberId".equals(names[i]) && args[i] instanceof Long id) {
                memberId = id;
            }
        }
        if (memberId == null) {
            throw new IllegalStateException("@RequiresActiveSubscription needs a Long parameter named memberId");
        }
        if (!client.isActive(memberId)) {
            throw new SubscriptionExpiredException("Your subscription is expired or inactive. Please subscribe or renew.");
        }
    }
}