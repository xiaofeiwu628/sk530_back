package com.sdkjdx.sk530_backend.config;

import com.sdkjdx.sk530_backend.interceptor.AuthorizationInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthorizationInterceptor authorizationInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authorizationInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/**",                    // 认证接口
                        "/api/announcements",              // 获取公告列表
                        "/api/announcements/*",            // 获取公告详情
                        "/api/announcements/attachments/*/download" // 文件下载
                );
    }
}
