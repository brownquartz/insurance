package com.learning2.insurance.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.InsuranceRepository;
import com.learning2.insurance.dto.InsuranceCreateRequest;
import com.learning2.insurance.entity.Insurance;
import com.learning2.insurance.entity.Payment;
import com.learning2.insurance.entity.Product;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.enums.InsuranceStatus;
import com.learning2.insurance.exception.*;

@Service
public class InsuranceService {
    private InsuranceRepository ir;
    private ProductService pds;
    private CustomerService cs;
    private PaymentService pms;
    private BranchService bs;
    private EmailService ems;

    public InsuranceService(InsuranceRepository ir, ProductService ps, CustomerService cs, PaymentService pms, BranchService bs, EmailService ems) {
        this.ir = ir;
        this.pds = ps;
        this.cs = cs;
        this.pms = pms;
        this.bs = bs;
        this.ems = ems;
    }

    // 지금은 productId/subscriberId 둘 다 필수로 받음(단순화).
    // "둘 중 하나만 없어도 저장 가능"하게 만드는 건 나중에 별도 단계에서 다시 다룸.
    public void addInsurance(Integer productId, Integer subscriberId, LocalDate startDate, Integer branchId) {
        validateConflictInsurance(subscriberId, productId);

        Product product = pds.getProductById(productId);
        Customer customer = cs.getCustomerById(subscriberId);

        validateBadRequestException(product, customer);

        Insurance insurance = new Insurance();
        insurance.setBasedOnProduct(product);
        insurance.setSubscriber(customer);
        insurance.setStartDate(startDate);
        insurance.setBranch(bs.getBranchById(branchId));
        insurance.setStatus(InsuranceStatus.APPROVED);
        ir.save(insurance);
        ems.sendEmailWhenInsuranceStatusIsChanged(customer.getEmail(), InsuranceStatus.APPROVED);
        return;
    }

    public void addInsuranceByCustomer(int customerId, InsuranceCreateRequest request) {
        validateConflictInsurance(customerId, request.getProductId());

        Customer customer = cs.getCustomerById(customerId);
        Product product = pds.getProductById(request.getProductId());
        
        validateBadRequestException(product, customer);

        Insurance insurance = new Insurance();
        insurance.setStatus(InsuranceStatus.PENDING);
        insurance.setBasedOnProduct(product);
        if (bs.getOnlineBranch() == null) 
            throw new NotFoundException("branch no exist");
        insurance.setBranch(bs.getOnlineBranch());
        insurance.setStartDate(request.getStartDate());
        insurance.setSubscriber(customer);
        ir.save(insurance);
        ems.sendEmailWhenInsuranceStatusIsChanged(customer.getEmail(), InsuranceStatus.PENDING);
    }

    private void validateConflictInsurance(int customerId, int productId) {
        List<Insurance> insurances = ir.findBySubscriberId(customerId);
        for (Insurance ins : insurances) {
            if (ins.getBasedOnProduct().getId() == productId 
            && (ins.getStatus() == InsuranceStatus.APPROVED || ins.getStatus() == InsuranceStatus.PENDING)){
                throw new ConflictException("user already has this product");
            }
        }
    }

    private void validateBadRequestException(Product product, Customer customer) {
        if (product.getEligibleMinAge() <= customer.getAge() && LocalDate.now().isAfter(customer.getBirthDate()) ){
            return;
        }
        throw new BadRequestException("user is so young");
    }

    public List<Insurance> getInsurances(EmployeeRole role, Integer myBranchId) {
        return bs.getScoped(role, myBranchId, () -> ir.findAll(), branchIds -> ir.findByBranch_IdIn(branchIds));
    }

    public Insurance getInsuranceByIdForCustomer(Integer id, Integer tokenCustomerId) {
        Insurance insurance = getInsuranceById(id);
        if (insurance.getSubscriber().getId() == tokenCustomerId) {
            return insurance;
        }
        throw new ForbiddenException("not yours");
    }

    public Insurance getInsuranceByIdForEmployee(Integer id, EmployeeRole role, Integer branchId) {
        Insurance insurance = getInsuranceById(id);
        if (role.canWatchTarget(EmployeeRole.HEADQUARTERS_MANAGER))
            return insurance;
        List<Integer> branchIds = bs.getMyScopeBranchIds(branchId);
        if (branchIds.contains(insurance.getBranch().getId()))
            return insurance;
        throw new ForbiddenException("not in scope");
    }

    private Insurance getInsuranceById(Integer id) {
        Optional<Insurance> insurance = ir.findById(id);
        return insurance.orElseThrow(() -> new NotFoundException("insurance not found"));
    }

    public void deleteInsuranceByCustomer(Integer id, int subscriberId) {
        if (getInsuranceById(id).getSubscriber().getId() == subscriberId) {
            ir.deleteById(id);
            return;
        }
        throw new ForbiddenException("not the owner");
    }

    public void deleteInsuranceByEmployee(Integer id, Integer employeesBranchId) {
        if (employeesBranchId == null) {
            throw new ForbiddenException("you can't delete insurance");
        }
        List<Integer> scopeBranchIds = bs.getMyScopeBranchIds(employeesBranchId);
        int curInsBranch = getInsuranceById(id).getBranch().getId();
        if (scopeBranchIds.contains(curInsBranch)) {
            ir.deleteById(id);
            return;
        }
        throw new ForbiddenException("not in your scope");
    }

    public void modifyInsurance(int insuranceId, int subscriberId, InsuranceCreateRequest request) {
        Insurance insurance = getInsuranceById(insuranceId);
        if (insurance.getSubscriber().getId() == subscriberId) {
            if (request.getProductId() != null) {
                Product product = pds.getProductById(request.getProductId());
                insurance.setBasedOnProduct(product);
            }
            if (request.getSubscriberId() != null) {
                Customer user = cs.getCustomerById(request.getSubscriberId());
                insurance.setSubscriber(user);
            }
            if (request.getStartDate() != null)
                insurance.setStartDate(request.getStartDate());
            ir.save(insurance);
            return;
        }
        throw new ForbiddenException("not the owner");
    }

    public List<Insurance> getInsurancesBySubscriberId(Integer subscriberId, int tokenUserId) {
        if (subscriberId == tokenUserId)
            return ir.findBySubscriberId(subscriberId);
        throw new ForbiddenException("not yours");
    }

    public void setInactiveById(Integer insuranceId, Integer subscriberId) {
        Insurance insurance = getInsuranceById(insuranceId);
        if (insurance.getSubscriber().getId() == subscriberId) {
            insurance.setStatus(InsuranceStatus.CANCELLED);
            ir.save(insurance);
            ems.sendEmailWhenInsuranceActiveIsChanged(insurance.getSubscriber().getEmail(), false);
            return;
        } 
        throw new ForbiddenException("not the owner");
    }

    public List<Customer> getCustomersByProductId (Integer productId) {
        return ir.findByBasedOnProductId(productId);
    }

    public Integer countByBasedOnProductId(Integer productId) {
        return ir.countByBasedOnProductId(productId);
    }

    public LocalDate getNextPaymentDate(Integer id) {
        Insurance insurance = getInsuranceById(id);
        Product product = insurance.getBasedOnProduct();
        if (!product.getSaleEndDate().isAfter(LocalDate.now())) {
            return null;
        }
        LocalDate startDate = insurance.getStartDate();
        LocalDate curDate = startDate;
        int cycle = product.getPaymentCycleByMonths();
        int count = 1;
        while (curDate.isBefore(product.getSaleEndDate())) {
            curDate = startDate.plusMonths(count * cycle);
            count++;
            if (curDate.isAfter(LocalDate.now())) {
                return curDate;
            }
        }
        return null;
    }

    public List<Payment> getAllPaymentsByInsuranceId(Integer insuranceId, Integer tokenUserId) {
        if (getInsuranceById(insuranceId).getSubscriber().getId() == tokenUserId)
            return pms.getAllPaymentsByInsuranceId(insuranceId);
        throw new ForbiddenException("not yours");
    }

    public List<Insurance> getInsurancesStatusPending(EmployeeRole role, Integer myBranchId) {
        List<Insurance> insurances = getInsurances(role, myBranchId);
        List<Insurance> pendingList = new ArrayList<>();
        for (Insurance ins : insurances) {
            if (ins.getStatus() == InsuranceStatus.PENDING)
                pendingList.add(ins);
        }
        return pendingList;
    }

    public void approveInsurance(Integer id, EmployeeRole role, Integer branchId) {
        setInsuranceStatus(id, role, branchId, InsuranceStatus.APPROVED);
    }

    public void rejectInsurance(Integer id, EmployeeRole role, Integer branchId) {
        setInsuranceStatus(id, role, branchId, InsuranceStatus.REJECTED);
    }

    private void setInsuranceStatus(Integer id, EmployeeRole role, Integer branchId, InsuranceStatus status) {
        Insurance ins = getInsuranceByIdForEmployee(id, role, branchId);
        String customerEmail = ins.getSubscriber().getEmail();
        ins.setStatus(status);
        ems.sendEmailWhenInsuranceStatusIsChanged(customerEmail, status);
        ir.save(ins);
    }

}
