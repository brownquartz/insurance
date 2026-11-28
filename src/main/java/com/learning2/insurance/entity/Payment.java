package com.learning2.insurance.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity 
public class Payment {

    @GeneratedValue 
    @Id 
    private int id;

    // 납입 예정 날짜
    private LocalDate paymentDate;
    
    // 실제 납입 날짜
    private LocalDate actuallyPaidDate;

    // 납입 예정 금액
    private Integer toPayAmount;
    
    // 실제 납입 금액
    private Integer paidAmount;

    // 보험
    @ManyToOne 
    private Insurance insurance;

    public Insurance getInsurance() {
        return insurance;
    }

    public void setInsurance(Insurance insurance) {
        this.insurance = insurance;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public LocalDate getActuallyPaidDate() {
        return actuallyPaidDate;
    }

    public void setActuallyPaidDate(LocalDate actuallyPaieDate) {
        this.actuallyPaidDate = actuallyPaieDate;
    }

    public Integer getToPayAmount() {
        return toPayAmount;
    }

    public void setToPayAmount(Integer toPayAmount) {
        this.toPayAmount = toPayAmount;
    }

    public Integer getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(Integer paiedAmount) {
        this.paidAmount = paiedAmount;
    }

    

}
