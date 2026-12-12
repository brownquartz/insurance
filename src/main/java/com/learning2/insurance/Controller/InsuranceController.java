package com.learning2.insurance.Controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.dto.AddClaimRequest;
import com.learning2.insurance.dto.InsuranceCreateRequest;
import com.learning2.insurance.entity.Claim;
import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.Insurance;
import com.learning2.insurance.entity.Payment;
import com.learning2.insurance.enums.ClaimStatus;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.ClaimService;
import com.learning2.insurance.service.InsuranceService;

import org.springframework.web.bind.annotation.PutMapping;

@RestController
public class InsuranceController {
    private InsuranceService is;
    private ClaimService cs;
    private AuthService as;

    public InsuranceController(InsuranceService is, ClaimService cs, AuthService as) {
        this.is = is;
        this.cs = cs;
        this.as = as;
    }

    @PostMapping("/insurance")
    public void addInsurance(@RequestBody InsuranceCreateRequest request) {
        Integer branchId = as.getCurrentEmployeeBranchId();
        is.addInsurance(request.getProductId(), request.getSubscriberId(), request.getStartDate(), branchId);
    }

    // 고객용 청구 신청
    @PostMapping("/insurance/{id}/customer/claim")
    public void addClaimByCustomer(@PathVariable int id, @RequestBody AddClaimRequest request) {
        Insurance insurance = is.getInsuranceByIdForCustomer(id, as.getCurrentCustomerId());
        Claim claim = new Claim();
        claim.setInsurance(insurance);
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setRequestedAmount(request.getRequestedAmount());
        claim.setSubmittedDate(request.getSubmittedDate());
        cs.addClaim(claim);
    }    

    // 직원용 청구 신청
    @PostMapping("/insurance/{id}/employee/claim")
    public void addClaimByEmployee(@PathVariable int id, @RequestBody AddClaimRequest request) {
        Insurance insurance = is.getInsuranceByIdForEmployee(id, as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
        Claim claim = new Claim();
        claim.setInsurance(insurance);
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setRequestedAmount(request.getRequestedAmount());
        claim.setSubmittedDate(request.getSubmittedDate());
        cs.addClaim(claim);
    }   

    @PostMapping("/insurance/customer")
    public void addInsuranceByCustomer(@RequestBody InsuranceCreateRequest request) {
        is.addInsuranceByCustomer(as.getCurrentCustomerId(), request);
    }

    @GetMapping("/insurance")
    public List<Insurance> getInsurances() {
        return is.getInsurances(as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
    }

    @GetMapping("/insurance/{id}")
    public Insurance getInsuranceById(@PathVariable int id) {
        if (as.isEmployeeLogin()) 
            return is.getInsuranceByIdForEmployee(id, as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
        return is.getInsuranceByIdForCustomer(id, as.getCurrentCustomerId());
    }

    @DeleteMapping("/insurance/{id}/customer")
    public void deleteInsuranceByCustomer(@PathVariable int id) {
        is.deleteInsuranceByCustomer(id, as.getCurrentUserId());
    }

    @DeleteMapping("/insurance/{id}/employee")
    public void deleteInsuranceByEmployee(@PathVariable int id) {
        is.deleteInsuranceByEmployee(id, as.getCurrentEmployeeBranchId());
    }

    @PutMapping("/insurance/{id}")
    public void modifyInsurance(@PathVariable int id, @RequestBody InsuranceCreateRequest request) {
        is.modifyInsurance(id, as.getCurrentUserId() ,request);
    }

    @PutMapping("/insurance/{id}/cancel")
    public void cancelInsurance(@PathVariable Integer id) {
        is.setInactiveById(id, as.getCurrentUserId());
    }

    @GetMapping("/product/{productId}/users")
    public List<Customer> getCustomersByProductId(@PathVariable Integer productId) {
        return is.getCustomersByProductId(productId);
    }

    @GetMapping("/product/{productId}/count")
    public Integer countByBasedOnProductId(@PathVariable Integer productId) {
        return is.countByBasedOnProductId(productId);
    }

    @GetMapping("/insurance/{id}/nextPaymentDate")
    public LocalDate getNextPaymentDate(@PathVariable Integer id) {
        return is.getNextPaymentDate(id);
    }

    @GetMapping("/insurance/{id}/payments")
    public List<Payment> getPaymentsById(@PathVariable Integer id) {
        return is.getAllPaymentsByInsuranceId(id, as.getCurrentUserId());
    }

    @GetMapping("/insurance/{id}/claims")
    public List<Claim> getClaimsById(@PathVariable int id) {
        if(as.isEmployeeLogin())
            is.getInsuranceByIdForEmployee(id, as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
        else
            is.getInsuranceByIdForCustomer(id, as.getCurrentCustomerId());
        return cs.getClaimsByInsuranceId(id);
    }

    @GetMapping("/insurance/pending")
    public List<Insurance> getInsurancesStatusPending() {
        return is.getInsurancesStatusPending(as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
    }

    @PutMapping("/insurance/{id}/approve")
    public void approveInsurance(@PathVariable int id) {
        is.approveInsurance(id, as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
    }

    @PutMapping("/insurance/{id}/reject")
    public void rejectInsurance(@PathVariable int id) {
        is.rejectInsurance(id, as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
    }
}
