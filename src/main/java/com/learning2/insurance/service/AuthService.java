package com.learning2.insurance.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.entity.OAuthAccount;
import com.learning2.insurance.enums.EmployeeRole;

@Service 
public class AuthService {

    private LocalAccountService las;
    private OAuthAccountService oaas;
    private EmployeeAccountService eas;

    public AuthService(LocalAccountService las, OAuthAccountService oaas, EmployeeAccountService eas) {
        this.las = las;
        this.oaas = oaas;
        this.eas = eas;
    }

    public int getCurrentUserId() {
        return getCurrentCustomer().getId();
    }

    public int getCurrentLocalAccountId() {
        String accountName = SecurityContextHolder.getContext().getAuthentication().getName();
        LocalAccount account = las.getLocalAccountByAccountName(accountName);
        return account.getId();
    }

    public int getCurrentOAuthAccountId() {
        String accountName = SecurityContextHolder.getContext().getAuthentication().getName();
        OAuthAccount account = oaas.getOAuthAccountByAccountName(accountName);
        return account.getId();
    }

    ////////////////////////////////////
    public Customer getCurrentCustomer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication(); 
        String accountName = auth.getName();
        boolean isLocal = auth.getAuthorities().stream().anyMatch(
            a -> a.getAuthority().equals("LOCAL")
        );

        if (isLocal) {
            return las.getLocalAccountByAccountName(accountName).getCustomer();
        } else {
            return oaas.getOAuthAccountByAccountName(accountName).getCustomer();
        }
    }

    public Integer getCurrentCustomerId() {
        return getCurrentCustomer().getId();
    }

    public EmployeeAccount getCurrentEmployeeAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication(); 
        String accountName = auth.getName();
        return eas.getEmployeeAccountByAccountName(accountName);
        
    }
    
    public Employee getCurrentEmployee() {
        return getCurrentEmployeeAccount().getEmployee();
    }
    
    public EmployeeRole getCurrentEmployeeRole() {
        return getCurrentEmployee().getRole();
    }

    public int getCurrentEmployeeAccountId() {
        return getCurrentEmployeeAccount().getId();
    }

    public boolean isEmployeeLogin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("EMPLOYEE"));
    }

    public Integer getCurrentEmployeeBranchId() {
        Branch branch = getCurrentEmployee().getBranch();
        return branch != null ? branch.getId() : null; 
    }

}
