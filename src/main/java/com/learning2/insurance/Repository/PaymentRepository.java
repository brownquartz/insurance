package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment,Integer> {

    @Query("SELECT P FROM Payment P WHERE P.insurance.id = :insuranceId")
    List<Payment> getAllPaymentsByInsuranceId(Integer insuranceId);
}
