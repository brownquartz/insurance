package com.learning2.insurance.dto;

import java.time.LocalDate;

// Insurance를 처음 만들 때 필요한 정보만 담은 요청 객체.
// User/Product 전체를 받는 게 아니라, id로만 "어떤 것을 참조할지" 전달함.
public class InsuranceCreateRequest {

    private Integer productId;
    private Integer subscriberId;
    private LocalDate startDate;

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getSubscriberId() {
        return subscriberId;
    }

    public void setSubscriberId(Integer subscriberId) {
        this.subscriberId = subscriberId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
}
