package com.learning2.insurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.OAuthAccountRepository;
import com.learning2.insurance.dto.AccountModifyRequest;
import com.learning2.insurance.entity.OAuthAccount;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class OAuthAccountService {
    private OAuthAccountRepository oaar;
    private AccountService as;

    public OAuthAccountService(OAuthAccountRepository oaar, AccountService as) {
        this.oaar = oaar;
        this.as = as;
    }

    public OAuthAccount getOAuthAccountById(Integer id) {
        Optional<OAuthAccount> oAuthAccount = oaar.findById(id);
        return oAuthAccount.orElseThrow(() -> new NotFoundException("not exist"));
    }
    
    public List<OAuthAccount> getAllOAuthAccount() {
        return oaar.findAll();
    }

    public void addOAuthAccount(OAuthAccount oAuthAccount) {
        oaar.save(oAuthAccount);
    }

    public void modifyOAuthAccountById(Integer id, int tokenOAuthAccountId, AccountModifyRequest accountModifyRequest) {
        if (id == tokenOAuthAccountId) {
            OAuthAccount before = getOAuthAccountById(id);
            as.applyCommonFields(before, accountModifyRequest);
            oaar.save(before);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    public void deleteOAuthAccountById(Integer id, int tokenOAuthAccountId) {
        if (id == tokenOAuthAccountId) {
            oaar.deleteById(id);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    public OAuthAccount getOAuthAccountByAccountName(String accountName) {
        return oaar.findByAccountName(accountName)
            .orElseThrow(() -> new NotFoundException("not exist"));
    }

}
