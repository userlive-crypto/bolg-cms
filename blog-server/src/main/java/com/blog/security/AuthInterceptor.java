package com.blog.security;

import com.blog.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器：解析 JWT，写入 UserContext。
 * 放行规则：登录/注册（由 WebMvcConfig 排除）、以及前台只读的 GET 请求。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 非控制器方法（如静态资源）直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        String method = request.getMethod();
        // CORS 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(method)) {
            return true;
        }
        String path = request.getServletPath();
        // 前台只读接口放行
        if ("GET".equalsIgnoreCase(method) && isPublicGet(path)) {
            fillContextIfPresent(request);
            return true;
        }

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeUnauthorized(response);
            return false;
        }
        String token = header.substring(7);
        LoginUser user = jwtUtil.parseToken(token);
        if (user == null) {
            writeUnauthorized(response);
            return false;
        }
        UserContext.set(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isPublicGet(String path) {
        return path.startsWith("/articles")
                || path.startsWith("/categories")
                || path.startsWith("/tags")
                || path.startsWith("/comments");
    }

    /**
     * 前台只读接口若携带了合法 Token，也解析出用户，方便按登录态展示。
     */
    private void fillContextIfPresent(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            LoginUser user = jwtUtil.parseToken(header.substring(7));
            if (user != null) {
                UserContext.set(user);
            }
        }
    }

    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        Result<Void> body = Result.fail(401, "请先登录");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
