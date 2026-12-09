package com.learning2.insurance.Controller;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.config.JwtUtil;
import com.learning2.insurance.dto.PasswordChangeRequest;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.BadRequestException;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.EmployeeAccountService;
import com.learning2.insurance.service.MakeManagerService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;



@RestController 
@RequestMapping ("/employeeAccount")
public class EmployeeAuthController {
    private JwtUtil ju;
    private EmployeeAccountService eas;
    private PasswordEncoder pe;
    private AuthService as;
    private MakeManagerService mms;

    public EmployeeAuthController(JwtUtil ju, PasswordEncoder pe, EmployeeAccountService eas, AuthService as, MakeManagerService mms) {
        this.ju = ju;
        this.pe = pe;
        this.eas = eas;
        this.as = as;
        this.mms = mms;
    }
    
    public String GenerateToken(String accountName, boolean isMustChangePassword) {
        return ju.GenerateEmployeeToken(accountName, isMustChangePassword);
    }   

    @PostMapping("/login")
    public String employeeLogin(@RequestBody EmployeeAccount account) {
        List<EmployeeAccount> employeeAccountList = eas.getAllEmployeeAccounts();
        for (EmployeeAccount ea : employeeAccountList) {
            if (ea.getAccountName().equals(account.getAccountName())) {
                if (pe.matches((account.getPassword()),ea.getPassword())) {
                    boolean isMustChangePassword = ea.isMustChangePassword();
                    return GenerateToken(ea.getAccountName(), isMustChangePassword);
                } else {
                    throw new BadRequestException("wrong password");    
                }
            } 
        }
        throw new BadRequestException("not exist Id");
    }

    @PostMapping
    public void addEmployee(@RequestBody EmployeeAccount employeeAccount) {
        mms.createManager(employeeAccount, as.getCurrentEmployeeRole());
    }
    
    @GetMapping("/{id}")
    public EmployeeAccount getEmployeeAccountById(@PathVariable Integer id) {
        return eas.getEmployeeAccountById(id);
    }

    @GetMapping
    public List<EmployeeAccount> getAllEmployeeAccounts() {
        return eas.getAllEmployeeAccounts();
    }

    @PutMapping("/{id}")
    public void modifyEmployeeAccount(@PathVariable Integer id, @RequestBody EmployeeAccount employeeAccount) {
        eas.modifyEmployeeAccount(id, as.getCurrentEmployee().getId(), employeeAccount);
    }

    @PostMapping("/password")
    public String modifyEmployeeAccountPassword(@RequestBody PasswordChangeRequest request) {
        int employeeAccountId = as.getCurrentEmployeeAccountId();
        eas.modifyEmployeeAccountPasswordById(employeeAccountId, request);
        EmployeeAccount acc = eas.getEmployeeAccountById(employeeAccountId);
        return GenerateToken(acc.getAccountName(), false);
    }
    
    @DeleteMapping ("/{id}")
    public void deleteEmployeeAccountById(@PathVariable Integer id) {
        eas.deleteEmployeeAccount(id, as.getCurrentEmployee().getId());
    }

    @PutMapping ("/{id}/role")
    public void modifyEmployeeRole(@PathVariable Integer id, @RequestBody EmployeeRole role) {
        eas.modifyEmployeeRole(id, as.getCurrentEmployeeAccountId(), role);
    }
    
}
