package com.learning2.insurance.entity;

import java.time.LocalDate;

import com.learning2.insurance.enums.InsuranceStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

// Insurance = 특정 유저가 실제로 가입한 건(인스턴스). User 1개당 여러 개 가질 수 있음(1:N).
// Product(템플릿)를 참조해서 "어떤 상품 기반인지"를 알고, 가입일/활성화여부 등 이 가입건만의 상태를 가짐.
// 지금은 최소 형태만 — 납입 스케줄(nextPaymentDate/Amount)은 다음 단계에서 따로 추가할 예정.
@Entity
public class Insurance {

    // 가입건 고유 식별자
    @Id
    @GeneratedValue
    private int id;

    // 이 보험에 가입한 유저(1명)
    @ManyToOne
    private Customer subscriber;

    // 어떤 상품을 기반으로 가입했는지
    @ManyToOne
    private Product basedOnProduct;

    // 가입일(이 가입건이 시작된 날짜)
    private LocalDate startDate;

    private InsuranceStatus status;

    @ManyToOne 
    private Branch branch;
   
    public Branch getBranch() {
        return branch;
    }

    public void setBranch(Branch branch) {
        this.branch = branch;
    }

    public Insurance() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Customer getSubscriber() {
        return subscriber;
    }

    public void setSubscriber(Customer subscriber) {
        this.subscriber = subscriber;
    }

    public Product getBasedOnProduct() {
        return basedOnProduct;
    }

    public void setBasedOnProduct(Product basedOnProduct) {
        this.basedOnProduct = basedOnProduct;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public InsuranceStatus getStatus() {
        return status;
    }

    public void setStatus(InsuranceStatus status) {
        this.status = status;
    }

}
