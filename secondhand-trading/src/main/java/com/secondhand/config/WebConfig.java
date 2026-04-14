package com.secondhand.config;

import com.secondhand.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 允许跨域访问，支持小程序真机测试
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，让 /uploads/** 路径能访问到上传的文件
        String resourcePath = "file:" + uploadPath;
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(resourcePath);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", "/api/auth/test-login", "/api/auth/admin-login", "/api/auth/send-code", "/api/auth/sms-login", "/api/file/upload", "/api/order/pay")
                .excludePathPatterns("/api/product/list", "/api/product/mall/list", "/api/product/detail/**", "/api/product/search")
                .excludePathPatterns("/api/announcement/**", "/api/advertisement/**", "/api/service/**")
                .excludePathPatterns("/*.html", "/**/*.html")
                .excludePathPatterns("/static/**", "/css/**", "/js/**", "/images/**", "/uploads/**");
    }
}
