package com.learning2.insurance.dto;

import java.time.LocalDateTime;

public class EmailVerifyCodeResponse {
    private String verifyCode;
    
    private LocalDateTime codeExpiresAt;

    
    public EmailVerifyCodeResponse() {
    
    }

    public EmailVerifyCodeResponse(String verifyCode, LocalDateTime codeExpiresAt) {
        this.verifyCode = verifyCode;
        this.codeExpiresAt = codeExpiresAt;
    }

    public String getVerifyCode() {
        return verifyCode;
    }

    public void setVerifyCode(String verifyCode) {
        this.verifyCode = verifyCode;
    }

    public LocalDateTime getCodeExpiresAt() {
        return codeExpiresAt;
    }

    public void setCodeExpiresAt(LocalDateTime codeExpiresAt) {
        this.codeExpiresAt = codeExpiresAt;
    }

    
}
