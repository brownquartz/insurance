package com.learning2.insurance.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity 
public class EmployeeAccount extends Account {

    private String password;

    private boolean mustChangePassword;

    @ManyToOne 
    private Employee employee;

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }
   
}
