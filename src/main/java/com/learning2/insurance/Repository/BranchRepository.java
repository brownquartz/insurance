package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.Branch;

public interface BranchRepository extends JpaRepository<Branch, Integer> {

    @Query("SELECT B FROM Branch B WHERE B.parent.id = :branchId")
    List<Branch> getChildByBranchId(Integer branchId);

    Branch findByName(String name);
}
