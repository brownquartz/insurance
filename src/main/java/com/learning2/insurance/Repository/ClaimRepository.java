package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.Claim;

public interface ClaimRepository extends JpaRepository<Claim, Integer> {

    @Query("SELECT C FROM Claim C WHERE C.insurance.id = :insuranceId")
    List<Claim> getClaimsByInsuranceId(Integer insuranceId);

    @Query("SELECT C FROM Claim C WHERE C.insurance.branch.id IN :branchIds")
    List<Claim> findAllByInsuranceBranchIdIn(List<Integer> branchIds);
}
