package com.learning2.insurance.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component 
public class JwtUtil {
    private SecretKey key = Keys.hmacShaKeyFor("충분히길고랜덤한비밀문자열입네다.".getBytes());
    private final String LOGINTYPE_LOCAL = "LOCAL";
    private final String USERTYPE_CUSTOMER = "CUSTOMER";
    private final String USERTYPE_EMPLOYEE = "EMPLOYEE";

    // 1. 토큰 발행
    public String GenerateCustomerToken(String accountName, String loginType) {
        return Jwts.builder()
            .subject(accountName) // 유저 연결 정보
            .claim("loginType", loginType) // "LOCAL" 또는 "OAUTH"
            .claim("userType", USERTYPE_CUSTOMER) 
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1시간 후 만료
            .signWith(key) // 서명 (여기서 자동으로 처리됨)
            .compact();
    }

    public String GenerateEmployeeToken(String accountName, boolean isMustChangePassword) {
        return Jwts.builder()
            .subject(accountName) // 유저 연결 정보
            .claim("loginType", LOGINTYPE_LOCAL) // "LOCAL" 또는 "OAUTH"
            .claim("userType", USERTYPE_EMPLOYEE) // "LOCAL" 또는 "OAUTH"
            .claim("isMustChangePassword", isMustChangePassword)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1시간 후 만료
            .signWith(key) // 서명 (여기서 자동으로 처리됨)
            .compact();
    }

    // 2. 토큰에서 "누구 것인지" 꺼내기
    public String extractAccountName(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    // 3. 토큰이 유효한지(서명 맞고, 만료 안 됐는지) 확인
    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 토큰에서 로그인타입 꺼내기
    public String extractLoginType(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("loginType", String.class);
    }

    // 토큰에서 비밀번호를 바꿔야 하는지를 꺼내기
    public Boolean extractIsMustChangePassword(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("isMustChangePassword", Boolean.class);
    }

    // 토큰에서 유저타입 꺼내기 (CUSTOMER, EMPLOYEE)
    public String extractUserType(String token) {
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .get("userType", String.class);
    }

}
