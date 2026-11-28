package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.ClaimHistory;

public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Integer>{

    @Query ("SELECT CH FROM ClaimHistory CH WHERE CH.claim.id = :claimId")
    List<ClaimHistory> getClaimHistoriesByClaimId(int claimId);

    @Query ("SELECT CH FROM ClaimHistory CH WHERE CH.claim.id = :claimId ORDER BY CH.id DESC LIMIT 1")
    ClaimHistory getLastestHistoryByClaimId(int claimId);
}
