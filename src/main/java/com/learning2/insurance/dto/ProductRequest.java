package com.learning2.insurance.dto;

import java.time.LocalDate;

public class ProductRequest {

    // 상품명
    private String name;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
