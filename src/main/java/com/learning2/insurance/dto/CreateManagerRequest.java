package com.learning2.insurance.dto;

import java.time.LocalDate;

public class CreateManagerRequest {

    private String account_accountName;

    private String account_nickname;

    private Integer user_age;

    private String user_name;

    private Boolean user_isPersonal;

    private LocalDate user_birthDate;

    public String getAccount_accountName() {
        return account_accountName;
    }

    public void setAccount_accountName(String account_accountName) {
        this.account_accountName = account_accountName;
    }

    public String getAccount_nickname() {
        return account_nickname;
    }

    public void setAccount_nickname(String account_nickname) {
        this.account_nickname = account_nickname;
    }

    public Integer getUser_age() {
        return user_age;
    }

    public void setUser_age(Integer user_age) {
        this.user_age = user_age;
    }

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public Boolean getUser_isPersonal() {
        return user_isPersonal;
    }

    public void setUser_isPersonal(Boolean user_isPersonal) {
        this.user_isPersonal = user_isPersonal;
    }

    public LocalDate getUser_birthDate() {
        return user_birthDate;
    }

    public void setUser_birthDate(LocalDate user_birthDate) {
        this.user_birthDate = user_birthDate;
    }
}
