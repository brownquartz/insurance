package com.learning2.insurance.Controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.dto.AccountForMyPage;
import com.learning2.insurance.dto.AccountModifyRequest;
import com.learning2.insurance.dto.AccountResponse;
import com.learning2.insurance.dto.LocalAccountCustomerRequest;
import com.learning2.insurance.dto.PasswordChangeRequest;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.LocalAccountService;


@RestController 
public class LocalAccountController {
    private LocalAccountService las;
    private AuthService as;

    public LocalAccountController(LocalAccountService las, AuthService as) {
        this.las = las;
        this.as = as;
    }

    @PostMapping("/localAccount")
    public AccountResponse addLocalAccount(@RequestBody LocalAccountCustomerRequest request) {
        return new AccountResponse(las.addLocalAccount(request));
    }

    @GetMapping("/localAccount/{id}")
    public AccountResponse getLocalAccountById(@PathVariable Integer id) {
        return new AccountResponse(las.getLocalAccountById(id));
    }

    @GetMapping("/localAccount/me")
    public AccountForMyPage getLocalAccountForMyPage() {
        AccountForMyPage acc = new AccountForMyPage();
        LocalAccount lac = las.getLocalAccountById(as.getCurrentLocalAccountId());
        Customer cus = lac.getCustomer();        
        
        acc.setAccountId(lac.getId());
        acc.setAccountName(lac.getAccountName());
        acc.setNickname(lac.getNickname());
        acc.setPassword(lac.getPassword());

        acc.setCustomerId(cus.getId());
        acc.setBirthDate(cus.getBirthDate());
        acc.setIsPersonal(cus.getIsPersonal());
        acc.setName(cus.getName());

        return acc;
    }    

    @GetMapping("/localAccount")
    public List<AccountResponse> getLocalAccounts() {
        List<LocalAccount> localAccountList = las.getAllLocalAccount();
        List<AccountResponse> accountResponseList = new ArrayList<>();

        for (LocalAccount la : localAccountList) {
            accountResponseList.add(new AccountResponse(la));
        }

        return accountResponseList;
    }

    @PutMapping("/localAccount/{id}")
    public void modifyLocalAccountById(@PathVariable Integer id, @RequestBody AccountModifyRequest accountModifyRequest) {
        int accountId = as.getCurrentLocalAccountId();
        las.modifyLocalAccountById(id, accountId, accountModifyRequest);
    }

    @DeleteMapping("/localAccount/{id}")
    public void deleteLocalAccountById(@PathVariable Integer id) {
        int accountId = as.getCurrentLocalAccountId();
        las.deleteLocalAccountById(id, accountId);
    }

    @PostMapping("/auth/password")
    public void modifyLocalAccountPasswordById(@RequestBody PasswordChangeRequest passwordChangeRequest) {
        las.modifyLocalAccountPasswordById(as.getCurrentLocalAccountId(), passwordChangeRequest);
    }
    
}
