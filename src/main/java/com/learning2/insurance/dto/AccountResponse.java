package com.learning2.insurance.dto;

import com.learning2.insurance.entity.Account;

public class AccountResponse {
    private int id;

    private String accountName;

    private String nickname;

    public AccountResponse (Account account) {
        this.id = account.getId();
        this.accountName = account.getAccountName();
        this.nickname = account.getNickname();
    }

    public int getId() {
        return id;
    }

    public String getAccountName() {
        return accountName;
    }

    public String getNickname() {
        return nickname;
    }
    
}
