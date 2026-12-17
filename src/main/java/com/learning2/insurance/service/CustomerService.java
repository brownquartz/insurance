package com.learning2.insurance.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.CustomerRepository;
import com.learning2.insurance.dto.CustomerEmailRequest;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.enums.CustomerStatus;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.BadRequestException;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class CustomerService {
    private CustomerRepository cr;
    private BranchService bs;
    private EmailService ems;

    public CustomerService(CustomerRepository cr, BranchService bs, EmailService ems) {
        this.cr = cr;
        this.bs = bs;
        this.ems = ems;
    }

    public Customer addNormalCustomer(Customer customer) {
        customer.setStatus(CustomerStatus.GUEST);
        return cr.save(customer);
    }    

    public List<Customer> getAllCustomers(EmployeeRole role, Integer branchId) {
        if (role.canWatchTarget(EmployeeRole.HEADQUARTERS_MANAGER)) {
            return cr.findAll();
        } 
        List<Integer> branchIds = bs.getMyScopeBranchIds(branchId);
        return cr.findByInsuranceBranchIdIn(branchIds);
    }

    public Customer getCustomerById(Integer id) {
        Optional<Customer> customer = cr.findById(id);
        return customer.orElseThrow(() -> new NotFoundException("customer err"));
    }

    public void modifyCustomer(int id, int tokenCustomerId, Customer customer) {
        if (id == tokenCustomerId) {
            Customer before = getCustomerById(id);
            if (customer.getName() != null)
                before.setName(customer.getName());
            if (customer.getIsPersonal() != null)
                before.setIsPersonal(customer.getIsPersonal());
            if (customer.getBirthDate() != null)
                before.setBirthDate(customer.getBirthDate());
            cr.save(before);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    public void deleteCustomer(int id, int tokenCustomerId) {
        if (id == tokenCustomerId) {
            cr.deleteById(id);
            return;
        }
        throw new ForbiddenException("not yours");
    }

    public String getCustomerEmail(int customerId) {
        Customer customer = getCustomerById(customerId);
        return customer.getEmail();
    }

    public void sendEmail(int customerId, String toEmail) {
        Customer customer = getCustomerById(customerId);
        String mailContent = ems.sendVerifyEmail(toEmail);
        customer.setCodeExpiresAt(LocalDateTime.now().plusMinutes(3));
        customer.setPendingEmailCode(mailContent);
        customer.setPendingEmail(toEmail);
        cr.save(customer);
    }
    
    public void verifyEmailCode(int customerId, String toEmail, String inputEmailCode) {
        Customer customer = getCustomerById(customerId);
        String emailCode = customer.getPendingEmailCode();
        if (customer.getCodeExpiresAt().isBefore(LocalDateTime.now()))
            throw new BadRequestException("expire time");
        if (!emailCode.equals(inputEmailCode)) 
            throw new BadRequestException("it is different");
        if (!customer.getPendingEmail().equals(toEmail))
            throw new ForbiddenException("you input invalid email");
        customer.setEmail(toEmail);
        cr.save(customer);
    }

    public void setCustomerEmail(int customerId, String customerEmail) {
        Customer customer = getCustomerById(customerId);
        if (!customer.getPendingEmail().equals(customerEmail))
            throw new ForbiddenException("you input invalid email");
        customer.setEmail(customerEmail);
        customer.setPendingEmail("");
        cr.save(customer);
    }

}
