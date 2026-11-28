package com.learning2.insurance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity 
public class LocalAccount extends Account {

    private String password;

    @ManyToOne 
    private Customer customer;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
}
