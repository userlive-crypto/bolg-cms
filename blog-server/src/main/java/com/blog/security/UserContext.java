package com.blog.security;

/**
 * 基于 ThreadLocal 的当前登录用户上下文。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser getCurrentUser() {
        return HOLDER.get();
    }

    public static Long getCurrentUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUserId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
