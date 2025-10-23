//package com.cdtu.ai.Config;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.web.servlet.config.annotation.CorsRegistry;
//import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
//
//@Configuration
//public class CorsConfig implements WebMvcConfigurer {
//    @Override
//    public void addCorsMappings(CorsRegistry registry) {
//        // 允许SSE相关接口的跨域请求
//        registry.addMapping("/**")
//                // 关键：填入步骤1获取的Vue前端源（必须精确，不能用*）
//                .allowedOriginPatterns("http://localhost:8080") // 替换为实际值，如"http://localhost:8081"
//                .allowedMethods("GET","POST","PUT","DELETE","OPTIONS") // SSE用GET方法
//                .allowedHeaders("*")
//                .allowCredentials(true) // 暂时关闭凭证（简化配置）
//                .maxAge(3600); // 预检请求缓存时间（1小时）
//
//        // 同时允许聊天接口的跨域请求（发送消息用）
//        registry.addMapping("/sse/*")
//                .allowedOrigins("FRONTEND_ORIGIN") // 同上
//                .allowedMethods("POST") // 发送消息用POST方法
//                .allowedHeaders("Content-Type") // 允许JSON类型的请求体
//                .maxAge(3600);
//    }
//}

package com.cdtu.ai.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {
    // 使用CorsFilter而非WebMvcConfigurer，避免与Security冲突
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        // 核心配置：明确允许的源，支持凭证，不使用通配符
        config.addAllowedOriginPattern("http://localhost:8080"); // 关键：使用pattern而非origin
        config.setAllowCredentials(true); // 允许携带凭证
        config.addAllowedMethod("*"); // 允许所有HTTP方法
        config.addAllowedHeader("*"); // 允许所有请求头
        config.setMaxAge(3600L); // 预检请求缓存1小时

        // 对所有路径生效
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
