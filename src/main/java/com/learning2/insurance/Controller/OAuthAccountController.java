package com.learning2.insurance.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.dto.AccountModifyRequest;
import com.learning2.insurance.dto.AccountResponse;
import com.learning2.insurance.entity.OAuthAccount;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.OAuthAccountService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@RestController 
public class OAuthAccountController {
    private OAuthAccountService oaas;
    private AuthService as;

    public OAuthAccountController(OAuthAccountService oaas, AuthService as) {
        this.oaas = oaas;
        this.as = as;
    }

    @PostMapping("/oAuthAccount")
    public void addOAuthAccount(@RequestBody OAuthAccount oAuthAccount) {
        oaas.addOAuthAccount(oAuthAccount);
    }

    @GetMapping("/oAuthAccount/{id}")
    public AccountResponse getOAuthAccountById(@PathVariable Integer id) {
        return new AccountResponse(oaas.getOAuthAccountById(id));
    }

    @GetMapping("/oAuthAccount")
    public List<AccountResponse> getOAuthAccounts() {

        List<OAuthAccount> OAuthAccountList = oaas.getAllOAuthAccount();
        List<AccountResponse> accountResponseList = new ArrayList<>();

        for (OAuthAccount oaa : OAuthAccountList) {
            accountResponseList.add(new AccountResponse(oaa));
        }

        return accountResponseList;
    }

    @PutMapping("/oAuthAccount/{id}")
    public void modifyOAuthAccountById(@PathVariable Integer id, @RequestBody AccountModifyRequest accountModifyRequest) {
        int oAuthAccountId = as.getCurrentOAuthAccountId();
        oaas.modifyOAuthAccountById(id, oAuthAccountId, accountModifyRequest);
    }

    @DeleteMapping("/oAuthAccount/{id}")
    public void deleteOAuthAccountById(@PathVariable Integer id) {
        int oAuthAccountId = as.getCurrentOAuthAccountId();
        oaas.deleteOAuthAccountById(id, oAuthAccountId);
    }

}
