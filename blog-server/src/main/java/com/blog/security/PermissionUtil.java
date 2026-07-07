package com.blog.security;

import com.blog.common.BusinessException;

public class PermissionUtil {

    private PermissionUtil() {
    }

    public static boolean isAdmin() {
        LoginUser user = UserContext.getCurrentUser();
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BusinessException(40300, "无权限访问");
        }
    }
}
