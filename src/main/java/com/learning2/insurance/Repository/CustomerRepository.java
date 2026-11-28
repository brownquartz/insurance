package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Integer>{

    // CustomerRepository에 추가
    @Query("SELECT DISTINCT c FROM Customer c JOIN Insurance i ON i.subscriber = c WHERE i.branch.id IN :branchIds")
    List<Customer> findByInsuranceBranchIdIn(List<Integer> branchIds);
}
