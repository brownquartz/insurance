package com.learning2.insurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learning2.insurance.Repository.EmployeeAccountRepository;
import com.learning2.insurance.dto.PasswordChangeRequest;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class EmployeeAccountService {
    private EmployeeAccountRepository ear;
    private PasswordEncoder pe;

    public EmployeeAccountService(EmployeeAccountRepository ear, PasswordEncoder pe) {
        this.ear = ear;
        this.pe = pe;
    }

    public void addManagerEmployee(EmployeeAccount employeeAccount) {
        employeeAccount.setMustChangePassword(true);
        ear.save(employeeAccount);
    }
    
    public List<EmployeeAccount> getAllEmployeeAccounts() {
        return ear.findAll();
    }

    public EmployeeAccount getEmployeeAccountById(Integer id) {
        Optional<EmployeeAccount> employee = ear.findById(id);
        return employee.orElseThrow(() -> new NotFoundException("employee err"));
    }

    public EmployeeAccount modifyEmployeeAccount(int id, int tokenEmployeeId, EmployeeAccount employeeAccount) {
        if (id == tokenEmployeeId) {
            EmployeeAccount before = getEmployeeAccountById(id);
            if (employeeAccount.getAccountName() != null)
                before.setAccountName(employeeAccount.getAccountName());
            ear.save(before);
            return before;
        }
        throw new ForbiddenException("not yours");
    }

    public void modifyEmployeeAccountPasswordById(int tokenAccountId, PasswordChangeRequest request) {
        EmployeeAccount account = getEmployeeAccountById(tokenAccountId);
        String newPassword = pe.encode(request.getPassword());
        account.setMustChangePassword(false);
        account.setPassword(newPassword);
        ear.save(account);
    }

    public void deleteEmployeeAccount(int id, int tokenEmployeeId) {
        if (id == tokenEmployeeId) {
            ear.deleteById(id);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    @Transactional
    public void modifyEmployeeRole(int targetId, int modifierId, EmployeeRole role) {
        EmployeeAccount modifer = getEmployeeAccountById(modifierId);
        EmployeeAccount target = getEmployeeAccountById(targetId);
        
        if (modifer.getEmployee().getRole().canManageTarget(target.getEmployee().getRole())) {
            Integer modifierLevel = modifer.getEmployee().getRole().getLevel();

            if (modifierLevel == null 
                || (role.getLevel() != null && role.getLevel() < modifierLevel)) {
                    target.getEmployee().setRole(role);
                    return;    
                }
            throw new ForbiddenException("현재 권한으로 할 수 없습니다.");
        }
        throw new ForbiddenException("권한이 없습니다.");
    }

    public EmployeeAccount getEmployeeAccountByAccountName(String accountName) {
        return ear.findByAccountName(accountName).orElseThrow(() -> new NotFoundException("not exist"));
    }
}
