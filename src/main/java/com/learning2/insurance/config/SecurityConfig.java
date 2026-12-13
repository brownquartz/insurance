package com.learning2.insurance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// 지금은 전부 열어둔 임시 설정입니다(CSRF 비활성화, 모든 요청 허용).
// taskmanager의 Stage 7처럼, 실제 로그인/인증은 나중에 별도 단계에서 제대로 만들 예정.
@Configuration
public class SecurityConfig {
    private JwtFilter jwtFilter;

    private static final String[] PUBLIC_URLS_HTTPPOST = {
        "/employeeAccount/login",
        "/employeeAccount/password",
        "/customer/login",
        "/customer",
        "/localAccount",
        "/oAuthAccount",
    };

    private static final String[] PUBLIC_URLS_HTTPGET = {
        "/product",
        "/product/{id}"
    };

    // /error는 PUT/DELETE 등에서 에러가 나도 그 메소드 그대로 포워드되므로, 메소드 제한 없이 공개해야 함.
    private static final String[] PUBLIC_URLS_ANY_METHOD = {
        "/error"
    };

    private static final String[] PUBLIC_URL_FORONLYADMIN = {
        "/create"
    };

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_URLS_ANY_METHOD).permitAll()
                .requestMatchers(HttpMethod.POST, PUBLIC_URLS_HTTPPOST).permitAll()
                .requestMatchers(HttpMethod.GET, PUBLIC_URLS_HTTPGET).permitAll()
                .requestMatchers("/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                // .requestMatchers(PUBLIC_URL_FORONLYADMIN).hasRole(null)
                .anyRequest().authenticated());
        return http.build();
    }

    @Bean 
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
