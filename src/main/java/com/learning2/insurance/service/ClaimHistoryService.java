package com.learning2.insurance.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.ClaimHistoryRepository;
import com.learning2.insurance.entity.ClaimHistory;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class ClaimHistoryService {

    private ClaimHistoryRepository chr;

    public ClaimHistoryService(ClaimHistoryRepository chr) {
        this.chr = chr;
    }

    public void addClaimHistory(ClaimHistory claimHistory) {
        chr.save(claimHistory);
    }

    public ClaimHistory getClaimHistoryById(Integer id) {
        Optional<ClaimHistory> claimHistory = chr.findById(id);
        return claimHistory.orElseThrow(() -> new NotFoundException("not exist"));
    }

    public List<ClaimHistory> getAllClaimHistories() {
        return chr.findAll();
    }

    public List<ClaimHistory> getClaimHistoriesByClaimId(Integer claimId) {
        return chr.getClaimHistoriesByClaimId(claimId);
    }

    public ClaimHistory getLastestHistoryByClaimId(Integer claimId) {
        return chr.getLastestHistoryByClaimId(claimId);
    }

    public void deleteClaimHistoryById(Integer id) {
        chr.deleteById(id);
    }

}
