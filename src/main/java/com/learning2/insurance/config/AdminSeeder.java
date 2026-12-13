package com.learning2.insurance.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.learning2.insurance.Repository.BranchRepository;
import com.learning2.insurance.Repository.ClaimRepository;
import com.learning2.insurance.Repository.CustomerRepository;
import com.learning2.insurance.Repository.EmployeeAccountRepository;
import com.learning2.insurance.Repository.EmployeeRepository;
import com.learning2.insurance.Repository.InsuranceRepository;
import com.learning2.insurance.Repository.LocalAccountRepository;
import com.learning2.insurance.Repository.PaymentRepository;
import com.learning2.insurance.Repository.ProductRepository;
import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.entity.Claim;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.entity.EmployeeAccount;
import com.learning2.insurance.entity.Insurance;
import com.learning2.insurance.entity.LocalAccount;
import com.learning2.insurance.entity.Payment;
import com.learning2.insurance.entity.Product;
import com.learning2.insurance.enums.BranchLevel;
import com.learning2.insurance.enums.ClaimStatus;
import com.learning2.insurance.enums.CustomerStatus;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.enums.InsuranceStatus;

@Component
public class AdminSeeder implements CommandLineRunner {
    private EmployeeRepository er;
    private EmployeeAccountRepository ear;
    private PasswordEncoder pe;
    private BranchRepository br;
    private ProductRepository pr;   
    private CustomerRepository cur;
    private LocalAccountRepository lar;
    private InsuranceRepository ir;
    private PaymentRepository payr;
    private ClaimRepository clr;

    public AdminSeeder(EmployeeRepository er, EmployeeAccountRepository ear, PasswordEncoder pe, BranchRepository br, ProductRepository pr, CustomerRepository cur, LocalAccountRepository lar, InsuranceRepository ir, PaymentRepository payr, ClaimRepository clr) {
        this.er = er;
        this.ear = ear;
        this.pe = pe;
        this.br = br;
        this.pr = pr;
        this.cur = cur;
        this.lar = lar;
        this.ir = ir;
        this.payr = payr;
        this.clr = clr;

    }

    @Override 
    public void run(String... args) {
        if (er.count() == 0) {
            Employee employee = new Employee();
            employee.setName("testEmp_Name");
            employee.setRole(EmployeeRole.ADMIN);
            
            EmployeeAccount employeeAccount = new EmployeeAccount();
            employeeAccount.setAccountName("emp");
            employeeAccount.setEmployee(employee);
            employeeAccount.setMustChangePassword(true);
            employeeAccount.setNickname("testEmpAcc_NickName");
            employeeAccount.setPassword(pe.encode("1"));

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
            
            for (int i = 0 ; i < 10 ; i ++) {
                Product prd = new Product();
                prd.setName("Product" + (i+1));
                prd.setPaymentCycleByMonths(i+1);
                prd.setEligibleMinAge((i+1) * 4);
                LocalDate endDate = LocalDate.now().plusDays(i);
                prd.setSaleEndDate(endDate);
                prd.setBaseBenefitAmount((i+1) * 100);
                prd.setBasePremiumAmount((i+1) * 1000);
                pr.save(prd);
            }
            
        }

        if (cur.count() == 0) {
            Customer cus = new Customer();
            cus.setIsPersonal(true);
            cus.setBirthDate(LocalDate.now().minusYears(30));
            cus.setStatus(CustomerStatus.GUEST);
            cus.setName("parkName");
            cur.save(cus);

            LocalAccount la = new LocalAccount();
            la.setAccountName("acc");
            la.setCustomer(cus);
            la.setNickname("parkNickName");
            la.setPassword(pe.encode("1"));
            lar.save(la);
        }

        if (ir.count() == 0) {
            Customer seededCustomer = lar.findByAccountName("acc").orElseThrow().getCustomer();
            Branch onlineBranch = br.findByName("onlineBranch");
            Product product = pr.findAll().get(0);

            Insurance insurance = new Insurance();
            insurance.setSubscriber(seededCustomer);
            insurance.setBasedOnProduct(product);
            insurance.setBranch(onlineBranch);
            insurance.setStartDate(LocalDate.now().minusMonths(2));
            insurance.setStatus(InsuranceStatus.APPROVED);
            ir.save(insurance);

            Payment paidOnTime = new Payment();
            paidOnTime.setInsurance(insurance);
            paidOnTime.setPaymentDate(LocalDate.now().minusMonths(2));
            paidOnTime.setToPayAmount(product.getBasePremiumAmount());
            paidOnTime.setActuallyPaidDate(LocalDate.now().minusMonths(2));
            paidOnTime.setPaidAmount(product.getBasePremiumAmount());
            payr.save(paidOnTime);

            Payment paidLate = new Payment();
            paidLate.setInsurance(insurance);
            paidLate.setPaymentDate(LocalDate.now().minusMonths(1));
            paidLate.setToPayAmount(product.getBasePremiumAmount());
            paidLate.setActuallyPaidDate(LocalDate.now().minusMonths(1).plusDays(2));
            paidLate.setPaidAmount(product.getBasePremiumAmount());
            payr.save(paidLate);

            Payment upcoming = new Payment();
            upcoming.setInsurance(insurance);
            upcoming.setPaymentDate(LocalDate.now());
            upcoming.setToPayAmount(product.getBasePremiumAmount());
            payr.save(upcoming);
        }

        if (clr.count() == 0) {
            Insurance seededInsurance = ir.findAll().get(0);

            Claim submittedClaim = new Claim();
            submittedClaim.setInsurance(seededInsurance);
            submittedClaim.setStatus(ClaimStatus.SUBMITTED);
            submittedClaim.setRequestedAmount(seededInsurance.getBasedOnProduct().getBaseBenefitAmount());
            submittedClaim.setSubmittedDate(LocalDate.now().minusDays(3));
            clr.save(submittedClaim);

            Claim approvedClaim = new Claim();
            approvedClaim.setInsurance(seededInsurance);
            approvedClaim.setStatus(ClaimStatus.APPROVED);
            approvedClaim.setRequestedAmount(seededInsurance.getBasedOnProduct().getBaseBenefitAmount());
            approvedClaim.setSubmittedDate(LocalDate.now().minusDays(10));
            clr.save(approvedClaim);

            Claim paidClaim = new Claim();
            paidClaim.setInsurance(seededInsurance);
            paidClaim.setStatus(ClaimStatus.PAID);
            paidClaim.setRequestedAmount(seededInsurance.getBasedOnProduct().getBaseBenefitAmount());
            paidClaim.setSubmittedDate(LocalDate.now().minusDays(20));
            clr.save(paidClaim);
        }
    }
}
