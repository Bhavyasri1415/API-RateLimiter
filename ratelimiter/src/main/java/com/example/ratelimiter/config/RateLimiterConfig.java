package com.example.ratelimiter.config;

import com.example.ratelimiter.interceptor.RateLimiterInterceptor;
import lombok.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class RateLimiterConfig implements WebMvcConfigurer {

    private final RateLimiterInterceptor rateLimiterInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Apply rate limiter to all endpoints except maybe health checks
        registry.addInterceptor(rateLimiterInterceptor)
                .addPathPatterns("/api/**"); // Only apply to paths under /api
    }
}
