package com.learning2.insurance.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.Product;
import java.util.List;
import java.time.LocalDate;


public interface ProductRepository extends JpaRepository<Product, Integer> {
    
    @Query("SELECT P FROM Product P WHERE P.saleEndDate >= :now")
    List<Product> findBySaleEndDateActive(LocalDate now);
}
