package com.learning2.insurance.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

// Product = 상품(템플릿/카탈로그). 여러 유저가 공유하는 "상품 정의" 정보만 가짐.
@Entity
public class Product {

    // 상품 고유 식별자
    @Id
    @GeneratedValue
    private int id;

    // 상품명
    private String name;

    // 기본 보험료 — 이 상품에 가입하면 기본적으로 내는 금액
    private int basePremiumAmount;

    // 기본 지급액 — 보험사가 지급하는 기본 금액
    private int baseBenefitAmount;

    // 가입 가능한 최소 나이
    private Integer eligibleMinAge;

    // 판매 종료일 — 이 날짜가 지나면 신규 가입을 막아야 함("상품의 수명")
    private LocalDate saleEndDate;

    // 납입 주기(개월 기준)
    private Integer paymentCycleByMonths;

    public Integer getPaymentCycleByMonths() {
        return paymentCycleByMonths;
    }

    public void setPaymentCycleByMonths(Integer paymentCycleByMonths) {
        this.paymentCycleByMonths = paymentCycleByMonths;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getBasePremiumAmount() {
        return basePremiumAmount;
    }

    public void setBasePremiumAmount(int basePremiumAmount) {
        this.basePremiumAmount = basePremiumAmount;
    }

    public int getBaseBenefitAmount() {
        return baseBenefitAmount;
    }

    public void setBaseBenefitAmount(int baseBenefitAmount) {
        this.baseBenefitAmount = baseBenefitAmount;
    }

    public Integer getEligibleMinAge() {
        return eligibleMinAge;
    }

    public void setEligibleMinAge(Integer eligibleMinAge) {
        this.eligibleMinAge = eligibleMinAge;
    }

    public LocalDate getSaleEndDate() {
        return saleEndDate;
    }

    public void setSaleEndDate(LocalDate saleEndDate) {
        this.saleEndDate = saleEndDate;
    }

}
