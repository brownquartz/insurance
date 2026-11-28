package com.learning2.insurance.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learning2.insurance.entity.OAuthAccount;

public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Integer> {

    Optional<OAuthAccount> findByAccountName(String accountName);
}
