package com.learning2.insurance.dto;

import java.time.LocalDate;

import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.enums.CustomerStatus;

public class LocalAccountCustomerRequest {
    private String password;

    private String accountName;
    private String nickname;

    private String name;
    private Boolean isPersonal;
    private LocalDate birthDate;
    private CustomerStatus status;

    public LocalAccountCustomerRequest(String password, String accountName, String nickname,
            String name, Boolean isPersonal, LocalDate birthDate, CustomerStatus status) {
        this.password = password;
        this.accountName = accountName;
        this.nickname = nickname;
        this.name = name;
        this.isPersonal = isPersonal;
        this.birthDate = birthDate;
        this.status = status;
    }

    public LocalAccount getLocalAccountType() {
        LocalAccount la = new LocalAccount();
        la.setPassword(password);
        la.setAccountName(accountName);
        la.setNickname(nickname);
        return la;
    }

    public Customer getCustomerType() {
        Customer cu = new Customer();
        cu.setName(name);
        cu.setIsPersonal(isPersonal);
        cu.setBirthDate(birthDate);
        cu.setStatus(status);
        return cu;
    }

    public String getAccountName() {
        return accountName;
    }
    public String getNickname() {
        return nickname;
    }
    public String getPassword() {
        return password;
    }
    public String getName() {
        return name;
    }
    public Boolean getIsPersonal() {
        return isPersonal;
    }
    public LocalDate getBirthDate() {
        return birthDate;
    }
    public CustomerStatus getStatus() {
        return status;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIsPersonal(Boolean isPersonal) {
        this.isPersonal = isPersonal;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public void setStatus(CustomerStatus status) {
        this.status = status;
    }

    
}
