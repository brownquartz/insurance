package com.learning2.insurance.dto;

import java.time.LocalDate;

public class AddClaimRequest {

    private Integer requestedAmount;

    private LocalDate submittedDate;

    public AddClaimRequest(Integer requestedAmount, LocalDate submittedDate) {
        this.requestedAmount = requestedAmount;
        this.submittedDate = submittedDate;
    }

    public Integer getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(Integer requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public LocalDate getSubmittedDate() {
        return submittedDate;
    }

    public void setSubmittedDate(LocalDate submittedDate) {
        this.submittedDate = submittedDate;
    }

    
}
