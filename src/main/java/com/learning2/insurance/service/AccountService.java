package com.learning2.insurance.service;

import org.springframework.stereotype.Service;

import com.learning2.insurance.dto.AccountModifyRequest;
import com.learning2.insurance.entity.Account;

@Service 
public class AccountService {
    public void applyCommonFields(Account account, AccountModifyRequest accountModifyRequest) {
        if (accountModifyRequest.getAccountName() != null)
            account.setAccountName(accountModifyRequest.getAccountName());
        if (accountModifyRequest.getNickname() != null)
            account.setNickname(accountModifyRequest.getNickname());

    }
}
