package com.learning2.insurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learning2.insurance.Repository.LocalAccountRepository;
import com.learning2.insurance.dto.AccountModifyRequest;
import com.learning2.insurance.dto.LocalAccountCustomerRequest;
import com.learning2.insurance.dto.PasswordChangeRequest;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.enums.CustomerStatus;
import com.learning2.insurance.exception.ConflictException;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class LocalAccountService {
    private LocalAccountRepository lar;
    private CustomerService cus;
    private AccountService as;
    private PasswordEncoder pe;

    public LocalAccountService(LocalAccountRepository lar, CustomerService cus, AccountService as, PasswordEncoder pe) {
        this.lar = lar;
        this.cus = cus;
        this.as = as;
        this.pe = pe;
    }

    public LocalAccount getLocalAccountById(Integer id) {
        Optional<LocalAccount> localAccount = lar.findById(id);
        return localAccount.orElseThrow(() -> new NotFoundException("not exist"));
    }
    
    public List<LocalAccount> getAllLocalAccount() {
        return lar.findAll();
    }

    @Transactional 
    public LocalAccount addLocalAccount(LocalAccountCustomerRequest request) {
        if (lar.existsByAccountName(request.getAccountName())) 
            throw new ConflictException("already exist accountName");
        Customer customer = cus.addNormalCustomer(request.getCustomerType());

        LocalAccount loa = request.getLocalAccountType();
        String password = pe.encode(request.getPassword());
        loa.setPassword(password);
        loa.setCustomer(customer);

        return lar.save(loa);
    }

    public void modifyLocalAccountById(Integer id, int tokenAccountId,AccountModifyRequest accountModifyRequest) {
        if (id == tokenAccountId) {
            LocalAccount before = getLocalAccountById(id);
            as.applyCommonFields(before, accountModifyRequest);
            lar.save(before);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    public void deleteLocalAccountById(Integer id, int tokenAccountId) {
        if (id == tokenAccountId) {
            lar.deleteById(id);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    public LocalAccount getLocalAccountByAccountName(String accountName) {
        return lar.findByAccountName(accountName)
            .orElseThrow(() -> new NotFoundException("not exist"));
    }

    public void modifyLocalAccountPasswordById(Integer tokenId, PasswordChangeRequest passwordChangeRequest) {
        LocalAccount localAccount = lar.findById(tokenId).orElseThrow(() -> new NotFoundException("not exist"));
        localAccount.setPassword(pe.encode(passwordChangeRequest.getPassword()));
        lar.save(localAccount);
        return;
    }
}
