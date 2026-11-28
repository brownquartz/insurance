package com.learning2.insurance.entity;

import com.learning2.insurance.enums.LoginWay;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity 
public class OAuthAccount extends Account{

    private String givenAccountId;

    private LoginWay loginWay;

    @ManyToOne 
    private Customer customer;

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getGivenAccountId() {
        return givenAccountId;
    }

    public void setGivenAccountId(String givenAccountId) {
        this.givenAccountId = givenAccountId;
    }

    public LoginWay getLoginWay() {
        return loginWay;
    }

    public void setLoginWay(LoginWay loginWay) {
        this.loginWay = loginWay;
    }

    
}
