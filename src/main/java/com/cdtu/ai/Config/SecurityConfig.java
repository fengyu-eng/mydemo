//package com.cdtu.ai.Config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // 关键：启用Security配置
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.CorsConfigurationSource;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//
//import java.util.List;
//
//@Configuration
//@EnableWebSecurity // 必须添加：启用Spring Security的Web安全支持，否则配置不生效
//public class SecurityConfig {
//
//    // 1. 配置跨域（解决前端跨域请求被拦截的问题）
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//        CorsConfiguration config = new CorsConfiguration();
//        // 允许前端域名（本地开发通常是 http://localhost:8080，生产环境替换为实际前端域名）
//        config.setAllowedOrigins(List.of("http://localhost:8080"));
//        // 允许携带Cookie（前后端分离场景需开启，否则前端无法保存认证信息）
//        config.setAllowCredentials(true);
//        // 允许所有请求头（如 Authorization、Content-Type 等）
//        config.setAllowedHeaders(List.of("*"));
//        // 允许所有HTTP方法（GET/POST/OPTIONS等，OPTIONS是跨域预检请求必须允许的）
//        config.setAllowedMethods(List.of("*"));
//        // 跨域请求有效期（减少预检请求次数，单位：秒）
//        config.setMaxAge(3600L);
//
//        // 对所有路径生效跨域配置
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", config);
//        return source;
//    }
//
//    // 2. 配置Security过滤器链（核心：接口权限+CSRF+登录方式）
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                // ① 配置跨域（关联上方的跨域配置）
////                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//                .cors(cors->cors.disable())
//                // ② 配置CSRF（对 /sse/** 和 /ollama/** 跳过CSRF校验，其他接口保留CSRF）
//                .csrf(csrf -> csrf
//                        .ignoringRequestMatchers("/sse/**", "/ollama/**")
//                )
//                // ③ 配置接口权限（核心：明确放行聊天相关接口）
//                .authorizeHttpRequests(auth -> auth
//                        // 放行 /sse/ 下所有接口（如 /sse/connect、/sse/heartbeat）
//                        .requestMatchers("/sse/**").permitAll()
//                        .requestMatchers("/api/**").permitAll()
//                        // 放行 /ollama/ 下所有接口（如 /ollama/ai/stream1）
//                        .requestMatchers("/ollama/**").permitAll()
//                        // （可选）放行前端静态资源（如果后端托管前端页面，如 /index.html、/logo.png）
//                        .requestMatchers("/", "/index.html", "/logo.png", "/admin.ico").permitAll()
//                        // 其他所有接口：需登录认证（根据你的需求调整，若不需要其他接口，可改为 .anyRequest().permitAll()）
//                        .anyRequest().authenticated()
//                )
//                // ④ 禁用默认表单登录（前后端分离场景不需要后端提供登录页面）
//                .formLogin(form -> form.disable())
//                // ⑤ 禁用HTTP Basic认证（避免弹出浏览器默认的登录弹窗，不符合前后端分离交互）
//                .httpBasic(basic -> basic.disable());
//
//        return http.build();
//    }
//}

package com.cdtu.ai.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 关键：禁用Security自带的CORS配置，使用我们定义的CorsFilter
                .cors(cors -> cors.disable())
                // 关闭CSRF（开发环境，生产环境按需开启）
                .csrf(csrf -> csrf.disable())
                // 配置接口权限
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/sse/**", "/api/**", "/ollama/**").permitAll()
                        .requestMatchers("/", "/index.html", "/logo.png", "/admin.ico").permitAll()
                        .anyRequest().authenticated()
                )
                // 禁用默认登录方式（前后端分离场景）
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}
