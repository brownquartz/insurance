package com.learning2.insurance.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.learning2.insurance.Repository.EmployeeAccountRepository;
import com.learning2.insurance.Repository.EmployeeRepository;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.enums.EmployeeRole;

@Component
public class AdminSeeder implements CommandLineRunner {
    private EmployeeRepository er;
    private EmployeeAccountRepository ear;
    private PasswordEncoder pe;
    
    public AdminSeeder(EmployeeRepository er, EmployeeAccountRepository ear, PasswordEncoder pe) {
        this.er = er;
        this.ear = ear;
        this.pe = pe;
    }

    @Override 
    public void run(String... args) {
        if (er.count() == 0) {
            Employee employee = new Employee();
            employee.setName("testEmp_Name");
            employee.setRole(EmployeeRole.ADMIN);
            
            EmployeeAccount employeeAccount = new EmployeeAccount();
            employeeAccount.setAccountName("testEmpAcc_AccountName");
            employeeAccount.setEmployee(employee);
            employeeAccount.setMustChangePassword(false);
            employeeAccount.setNickname("testEmpAcc_NickName");
            employeeAccount.setPassword(pe.encode("123"));

            er.save(employee);
            ear.save(employeeAccount);


        }
    }
}
