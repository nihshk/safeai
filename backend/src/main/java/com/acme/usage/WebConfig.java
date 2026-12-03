package com.acme.usage;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final RateLimitInterceptor limiter;
    public WebConfig(RateLimitInterceptor limiter) { this.limiter = limiter; }
    @Override public void addInterceptors(InterceptorRegistry registry) { registry.addInterceptor(limiter).addPathPatterns("/api/**"); }
    @Override public void addCorsMappings(CorsRegistry registry) { registry.addMapping("/api/**").allowedOrigins("http://localhost:4200").allowedMethods("GET"); }
}
