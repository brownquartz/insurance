package com.learning2.insurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.CustomerRepository;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.enums.CustomerStatus;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class CustomerService {
    private CustomerRepository cr;
    private BranchService bs;

    public CustomerService(CustomerRepository cr, BranchService bs) {
        this.cr = cr;
        this.bs = bs;
    }

    public void addNormalCustomer(Customer customer) {
        customer.setStatus(CustomerStatus.GUEST);
        cr.save(customer);
    }    

    public List<Customer> getAllCustomers(EmployeeRole role, Integer branchId) {
        if (role.canWatchTarget(EmployeeRole.HEADQUARTERS_MANAGER)) {
            return cr.findAll();
        } 
        List<Integer> branchIds = bs.getMyScopeBranchIds(branchId);
        return cr.findByInsuranceBranchIdIn(branchIds);
    }

    // public List<Customer> getCustomersByEmployeeRole(EmployeeRole role) {
    //     if (role.canManageTarget(EmployeeRole.))
    //     return ur.findAll();
    // }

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
            if (customer.getAge() != null)
                before.setAge(customer.getAge());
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
}
