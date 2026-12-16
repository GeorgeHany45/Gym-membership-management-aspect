package com.gym.common.security;

import com.gym.common.exception.AccessDeniedException;

/** Holds the logged-in user of the current request (filled by JwtAuthFilter). */
public final class UserContext {

    private record Holder(Long userId, Role role, String token) {
    }

    private static final ThreadLocal<Holder> CONTEXT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Long userId, Role role, String token) {
        CONTEXT.set(new Holder(userId, role, token));
    }

    public static Long getUserId() {
        Holder h = CONTEXT.get();
        return h == null ? null : h.userId();
    }

    public static Role getRole() {
        Holder h = CONTEXT.get();
        return h == null ? null : h.role();
    }

    public static String getToken() {
        Holder h = CONTEXT.get();
        return h == null ? null : h.token();
    }

    public static Long requireUserId() {
        Long id = getUserId();
        if (id == null) {
            throw new AccessDeniedException("No logged-in user");
        }
        return id;
    }

    public static void clear() {
        CONTEXT.remove();
    }
}