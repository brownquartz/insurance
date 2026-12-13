package com.learning2.insurance.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learning2.insurance.Repository.ClaimRepository;
import com.learning2.insurance.entity.Claim;
import com.learning2.insurance.entity.ClaimHistory;
import com.learning2.insurance.enums.ClaimStatus;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.BadRequestException;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class ClaimService {
    private ClaimRepository cr;
    private ClaimHistoryService chs;
    private BranchService bs;

    public ClaimService(ClaimRepository cr, ClaimHistoryService chs, BranchService bs) {
        this.cr = cr;
        this.chs = chs;
        this.bs = bs;
    }

    public void addClaim(Claim claim) {
        cr.save(claim);
    }

    public Claim getClaimById(Integer id, EmployeeRole role, Integer branchId) {
        Claim claim = cr.findById(id).orElseThrow(() -> new NotFoundException("no claim"));
        if (bs.shouldBypassScope(role))
            return claim;
        List<Integer> myScopeBranchIds = bs.getMyScopeBranchIds(branchId);
        if (myScopeBranchIds.contains(claim.getInsurance().getBranch().getId()))
            return claim;
        throw new NotFoundException("not exist");
    }

    private Claim getClaimById(Integer id) {
        return cr.findById(id).orElseThrow(() -> new NotFoundException("no claim"));
    }

    public List<Claim> getAllClaims(EmployeeRole role, Integer branchId) {
        return bs.getScoped(role, branchId, () -> cr.findAll(), branchIds -> cr.findAllByInsuranceBranchIdIn(branchIds));
    }

    public void modifyClaimById(int id, Claim claim) {
        Claim before = getClaimById(id);
        
        if (claim.getRequestedAmount() != null && claim.getRequestedAmount() > 0) 
            before.setRequestedAmount(claim.getRequestedAmount());
        else if (claim.getRequestedAmount() != null && claim.getRequestedAmount() <= 0) 
            throw new BadRequestException("신청 금액이 부적절 합니다. 현재 신청 금액:" + claim.getRequestedAmount());

        if (claim.getInsurance() != null) 
            before.setInsurance(claim.getInsurance());
        
        cr.save(before);
    }

    public void deleteClaimById(int id) {
        cr.deleteById(id);
    }

    public List<Claim> getClaimsByInsuranceId(Integer insuranceId) {
        return cr.getClaimsByInsuranceId(insuranceId);
    }

    public List<ClaimHistory> getClaimHistoriesByid(Integer id) {
        return chs.getClaimHistoriesByClaimId(id);
    }

    public ClaimHistory getLatestClaimHistoryById(Integer id) {
        return chs.getLastestHistoryByClaimId(id);
    }

    @Transactional 
    public void setStatusById(Integer id, ClaimStatus status, EmployeeRole role) {
        if (role.getLevel() == null || role.getLevel() >= EmployeeRole.MANAGER.getLevel()) {
            Claim claim = getClaimById(id);
            claim.setStatus(status);
            ClaimHistory claimHistory = new ClaimHistory();
            claimHistory.setChangedDate(LocalDate.now());
            claimHistory.setClaim(claim);
            claimHistory.setStatus(status);
            chs.addClaimHistory(claimHistory);
            return;
        }
        throw new ForbiddenException("not valid role");
    }

    public List<Claim> getClaimsNeedingReview(EmployeeRole role, Integer branchId) {
        List<Claim> allClaims = getAllClaims(role, branchId);
        return allClaims.stream().filter(c -> c.getStatus() == ClaimStatus.SUBMITTED).toList();
    }

    public List<Claim> getClaimsApproved(EmployeeRole role, Integer branchId) {
        List<Claim> allClaims = getAllClaims(role, branchId);
        return allClaims.stream().filter(c -> c.getStatus() == ClaimStatus.APPROVED).toList();
    }

    public List<Claim> getClaimsPaid(EmployeeRole role, Integer branchId) {
        List<Claim> allClaims = getAllClaims(role, branchId);
        return allClaims.stream().filter(c -> c.getStatus() == ClaimStatus.PAID).toList();
    }

}
