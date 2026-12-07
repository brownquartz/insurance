package com.learning2.insurance.Controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.dto.AddClaimRequest;
import com.learning2.insurance.entity.Claim;
import com.learning2.insurance.entity.ClaimHistory;
import com.learning2.insurance.enums.ClaimStatus;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.ClaimService;
import org.springframework.web.bind.annotation.RequestParam;



@RestController 
@RequestMapping ("/claim")
public class ClaimController {
    private ClaimService cs;
    private AuthService as;

    public ClaimController(ClaimService cs, AuthService as) {
        this.cs = cs;
        this.as = as;
    }

    // @PostMapping
    // public void addClaim(@RequestBody Claim claim) {
    //     cs.addClaim(claim);
    // }

    // @PostMapping("/{insuranceId}")
    // public void addClaim(@PathVariable int insuranceId, @RequestBody AddClaimRequest request) {
        
    // }
    

    @GetMapping("/{id}")
    public Claim getClaimById(@PathVariable int id) {
        return cs.getClaimById(id, as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
    }

    @GetMapping
    public List<Claim> getClaims() {
        return cs.getAllClaims(as.getCurrentEmployeeRole(),as.getCurrentEmployeeBranchId());
    }

    @PutMapping("/{id}")
    public void modifyClaimById(@PathVariable int id, @RequestBody Claim claim) {
        cs.modifyClaimById(id, claim);   
    }

    @DeleteMapping ("/{id}")
    public void deleteClaimById(@PathVariable int id) {
        cs.deleteClaimById(id);
    }

    @GetMapping("/{id}/claimHistories")
    public List<ClaimHistory> getClaimHistoriesById(@PathVariable Integer id) {
        return cs.getClaimHistoriesByid(id);
    }

    @GetMapping("/{id}/latestClaimHistory")
    public ClaimHistory getLatestClaimHistoryById(@PathVariable Integer id) {
        return cs.getLatestClaimHistoryById(id);
    }

    @PutMapping("/{id}/status")
    public void modifyStatusById(@PathVariable Integer id, @RequestBody ClaimStatus status) {
        cs.setStatusById(id, status, as.getCurrentEmployeeRole());
    }

    @GetMapping("/pending")
    public List<Claim> getClaimsNeedingReview() {
        return cs.getClaimsNeedingReview(as.getCurrentEmployeeRole(), as.getCurrentEmployeeBranchId());
    }
    
    
}
