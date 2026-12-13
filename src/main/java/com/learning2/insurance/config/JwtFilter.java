package com.learning2.insurance.config;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {
    private static final List<String> PASSWORD_CHANGE_WHITELIST = List.of(
        "/auth/password",
        "/employeeAccount/password"
    );
    private JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtUtil.isTokenValid(token)) {
                String accountName = jwtUtil.extractAccountName(token);
                String loginType = jwtUtil.extractLoginType(token);
                String userType = jwtUtil.extractUserType(token);
                UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                        accountName, 
                        null, 
                        List.of(
                            new SimpleGrantedAuthority(loginType),
                            new SimpleGrantedAuthority(userType)
                        )
                    );
                SecurityContextHolder.getContext().setAuthentication(auth);
                Boolean isMustChangePassword = jwtUtil.extractIsMustChangePassword(token);
                if (Boolean.TRUE.equals(isMustChangePassword) 
                    && !PASSWORD_CHANGE_WHITELIST.contains(request.getRequestURI())
                    ) {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);  // 다음 단계로 그냥 넘김
    }
}
