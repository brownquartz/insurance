package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.learning2.insurance.entity.Customer;
import com.learning2.insurance.entity.Insurance;

public interface InsuranceRepository extends JpaRepository<Insurance, Integer> {
    public List<Insurance> findBySubscriberId(Integer subscriberId);

    @Query("SELECT DISTINCT I.subscriber FROM Insurance I WHERE I.basedOnProduct.id = :productId ")
    List<Customer> findByBasedOnProductId(@Param("productId") Integer productId);

    @Query("SELECT COUNT(DISTINCT I.subscriber) FROM Insurance I WHERE I.basedOnProduct.id = :productId ")
    Integer countByBasedOnProductId(@Param("productId") Integer productId);

    @Query("SELECT I FROM Insurance I WHERE I.active AND I.subscriber.id = :subscriberId")
    List<Insurance> findBySubscriberIdWhatIsActive(@Param("subscriberId") Integer subscriberId);
    
    List<Insurance> findByBranch_IdIn(List<Integer> branchIds);

}
