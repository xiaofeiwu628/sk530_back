package com.sdkjdx.sk530_backend.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sdkjdx.sk530_backend.annotation.RequireRole;
import com.sdkjdx.sk530_backend.exception.ErrorDetails;
import com.sdkjdx.sk530_backend.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Date;

@Component
@RequiredArgsConstructor
public class AuthorizationInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod method = (HandlerMethod) handler;
            RequireRole requireRole = method.getMethodAnnotation(RequireRole.class);

            if (requireRole != null) {
                String authHeader = request.getHeader("Authorization");

                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                            "缺少或无效的认证头", request.getRequestURI());
                    return false;
                }

                String token = authHeader.substring(7);

                try {
                    String userRole = jwtUtil.getRoleFromToken(token);

                    if (!requireRole.value().equals(userRole)) {
                        writeErrorResponse(response, HttpServletResponse.SC_FORBIDDEN,
                                "权限不足", request.getRequestURI());
                        return false;
                    }
                } catch (Exception e) {
                    writeErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                            "无效的令牌", request.getRequestURI());
                    return false;
                }
            }
        }
        return true;
    }

    private void writeErrorResponse(HttpServletResponse response, int status, String message, String path) throws Exception {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        ErrorDetails errorDetails = new ErrorDetails(new Date(), message, path);
        response.getWriter().write(objectMapper.writeValueAsString(errorDetails));
    }
}
