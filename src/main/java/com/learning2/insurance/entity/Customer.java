package com.learning2.insurance.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import com.learning2.insurance.enums.CustomerStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;

@Entity
public class Customer {
    // 유저 고유 식별자
    @Id
    @GeneratedValue
    private int id;

    // 이름
    private String name;

    // 개인(true)인지 법인(false)인지 구분
    private Boolean isPersonal;

    // 생년월일
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private CustomerStatus status;

    private String email;

    private String pendingEmail;

    private String pendingEmailCode;
    
    private LocalDateTime codeExpiresAt;

    public CustomerStatus getStatus() {
        return status;
    }

    public void setStatus(CustomerStatus role) {
        this.status = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    @Transient
    public int getAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getIsPersonal() {
        return isPersonal;
    }

    public void setIsPersonal(Boolean isPersonal) {
        this.isPersonal = isPersonal;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPendingEmailCode() {
        return pendingEmailCode;
    }

    public void setPendingEmailCode(String pendingEmailCode) {
        this.pendingEmailCode = pendingEmailCode;
    }

    public LocalDateTime getCodeExpiresAt() {
        return codeExpiresAt;
    }

    public void setCodeExpiresAt(LocalDateTime codeExpiresAt) {
        this.codeExpiresAt = codeExpiresAt;
    }

    public String getPendingEmail() {
        return pendingEmail;
    }

    public void setPendingEmail(String pendingEmail) {
        this.pendingEmail = pendingEmail;
    }

    
}
