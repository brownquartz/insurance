package com.learning2.insurance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.enums.EmployeeRole;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @Query("SELECT E FROM Employee E WHERE E.branch.id = :branchId")
    List<Employee> getAllEmployeeByBranchId(Integer branchId);

    @Query("SELECT E.branch FROM Employee E WHERE E.id = :employeeId")
    Branch getBranchByEmployeeId(Integer employeeId);

    List<Employee> findByRoleIn(List<EmployeeRole> roles);

    List<Employee> findByRoleInAndBranch_IdIn(List<EmployeeRole> allowedRoles, List<Integer> scopeBranchIds);
}
