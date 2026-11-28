package com.learning2.insurance.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning2.insurance.entity.EmployeeAccount;

public interface EmployeeAccountRepository extends JpaRepository<EmployeeAccount, Integer> {

    Optional<EmployeeAccount> findByAccountName(String accountName);
}
