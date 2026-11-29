package com.learning2.insurance.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.learning2.insurance.Repository.BranchRepository;
import com.learning2.insurance.Repository.CustomerRepository;
import com.learning2.insurance.Repository.EmployeeAccountRepository;
import com.learning2.insurance.Repository.EmployeeRepository;
import com.learning2.insurance.Repository.InsuranceRepository;
import com.learning2.insurance.Repository.LocalAccountRepository;
import com.learning2.insurance.Repository.ProductRepository;
import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.entity.Insurance;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.entity.Product;
import com.learning2.insurance.enums.BranchLevel;
import com.learning2.insurance.enums.CustomerStatus;
import com.learning2.insurance.enums.EmployeeRole;

@Component
public class AdminSeeder implements CommandLineRunner {
    private EmployeeRepository er;
    private EmployeeAccountRepository ear;
    private PasswordEncoder pe;
    private BranchRepository br;
    private InsuranceRepository isr;
    private ProductRepository pr;   
    private CustomerRepository cur;
    private LocalAccountRepository lar;
    
    public AdminSeeder(EmployeeRepository er, EmployeeAccountRepository ear, PasswordEncoder pe, BranchRepository br, InsuranceRepository isr, ProductRepository pr, CustomerRepository cur, LocalAccountRepository lar) {
        this.er = er;
        this.ear = ear;
        this.pe = pe;
        this.br = br;
        this.isr = isr;
        this.pr = pr;
        this.cur = cur;
        this.lar = lar;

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
        if (br.count() == 0) {
            Branch onlineBranch = new Branch();
            onlineBranch.setName("onlineBranch");
            onlineBranch.setLevel(BranchLevel.BRANCH);
            br.save(onlineBranch);
        }

        if (pr.count() == 0) {
            
            for (int i = 0 ; i < 5 ; i ++) {
                Product prd = new Product();
                prd.setName("Product" + (i+1));
                prd.setPaymentCycleByMonths(i+1);
                prd.setEligibleMinAge((i+1) * 10);
                LocalDate endDate = LocalDate.now().minusDays(1).plusDays(i);
                prd.setSaleEndDate(endDate);
                prd.setBaseBenefitAmount((i+1) * 100);
                prd.setBasePremiumAmount((i+1) * 1000);
                pr.save(prd);
            }
            
        }

        if (cur.count() == 0) {
            Customer cus = new Customer();
            cus.setIsPersonal(true);
            cus.setBirthDate(LocalDate.now().minusYears(20));
            cus.setStatus(CustomerStatus.GUEST);
            cus.setName("parkName");
            cur.save(cus);

            LocalAccount la = new LocalAccount();
            la.setAccountName("parkAccountName");
            la.setCustomer(cus);
            la.setNickname("parkNickName");
            la.setPassword(pe.encode("1"));
            lar.save(la);
        }
    }
}
