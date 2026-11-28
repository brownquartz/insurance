package com.learning2.insurance.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.EmployeeAccountRepository;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.ForbiddenException;

@Service 
public class MakeManagerService {
    private EmployeeAccountRepository ear;
    private PasswordEncoder pe;

    private static final String INITIAL_PASSWORD = "PASSWORD01";
    
    public MakeManagerService(EmployeeAccountRepository ear, PasswordEncoder pe) {
        this.ear = ear;
        this.pe = pe;
    }

    public void createManager(EmployeeAccount employeeAccount, EmployeeRole roleOfToken) {
        if (roleOfToken.canManageTarget(employeeAccount.getEmployee().getRole())) {
            employeeAccount.setMustChangePassword(true);
            employeeAccount.setPassword(pe.encode(INITIAL_PASSWORD));
            ear.save(employeeAccount);
            return;
        }
        throw new ForbiddenException("not an admin");
    }
    
}
