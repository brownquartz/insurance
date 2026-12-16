package com.learning2.insurance.Controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.dto.CustomerEmailRequest;
import com.learning2.insurance.dto.EmailVerifyCodeResponse;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.Insurance;
import com.learning2.insurance.enums.CustomerStatus;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.InsuranceService;
import com.learning2.insurance.service.CustomerService;
import com.learning2.insurance.service.EmailService;

import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping ("/customer")
public class CustomerController {
    private CustomerService cs;
    private InsuranceService is;
    private AuthService ats;

    public CustomerController(CustomerService cs, InsuranceService is, AuthService ats) {
        this.cs = cs;
        this.is = is;
        this.ats = ats;
    }

    @PostMapping
    public Customer addNormalCustomer(@RequestBody Customer customer) {
        customer.setStatus(CustomerStatus.GUEST);
        return cs.addNormalCustomer(customer);
    }

    @GetMapping
    public List<Customer> getCustomers() {
        if (!ats.isEmployeeLogin())
            throw new ForbiddenException("employee only");
        return cs.getAllCustomers(ats.getCurrentEmployeeRole(), ats.getCurrentEmployeeBranchId());
    }

    @GetMapping("/{id}")
    public Customer getCustomerById(@PathVariable int id) {
        return cs.getCustomerById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable int id) {
        int tokenCustomerId = ats.getCurrentCustomerId();
        cs.deleteCustomer(id, tokenCustomerId);
    }

    @PutMapping("/{id}")
    public void modifyCustomer(@PathVariable int id, @RequestBody Customer customer) {
        int tokenCustomerId = ats.getCurrentCustomerId();
        cs.modifyCustomer(id, tokenCustomerId, customer);
    }

    @GetMapping("/{id}/insurances")
    public List<Insurance> getInsurancesById(@PathVariable Integer id) {
        int tokenCustomerId = ats.getCurrentCustomerId();
        return is.getInsurancesBySubscriberId(id, tokenCustomerId);
    }
    
    @GetMapping("/me")
    public Customer getCurrenCustomer() {
        return ats.getCurrentCustomer();
    }

    @GetMapping("/email")
    public String getCustomerEmail() {
        return cs.getCustomerEmail(ats.getCurrentCustomerId());
    }

    @PostMapping("/sendEmail")
    public void sendEmail(@RequestBody String toEmail) {
        cs.sendEmail(ats.getCurrentCustomerId(), toEmail);
    }

    // @PostMapping("/verifyEmail")
    // public void verifyEmailCode(@RequestBody CustomerEmailRequest request) {
    //     cs.verifyEmailCode(ats.getCurrentCustomerId(), request.getEmail(), request.getInputEmailCode());        
    // }

    @PutMapping("/verifyCode")
    public void getVerifyCode(@RequestBody CustomerEmailRequest request) {
        cs.verifyEmailCode(ats.getCurrentCustomerId(), request.getEmail(), request.getInputEmailCode());
    }

    @PutMapping("/email")
    public void setCustomerEmail(@RequestBody String customerEmail) {
        cs.setCustomerEmail(ats.getCurrentCustomerId(), customerEmail);
    }
    
}
