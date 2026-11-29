package com.learning2.insurance.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning2.insurance.entity.LocalAccount;
import java.util.Optional;

public interface LocalAccountRepository extends JpaRepository<LocalAccount, Integer> {
    Optional<LocalAccount> findByAccountName(String accountName);
    boolean existsByAccountName(String accountName);
}
