package com.learning2.insurance.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.EmployeeService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController 
@RequestMapping ("/employee")
public class EmployeeController {
    private AuthService as;
    private EmployeeService es;

    public EmployeeController(AuthService as, EmployeeService es) {
        this.as = as;
        this.es = es;
    }

    @PostMapping
    public void addEmployee(@RequestBody Employee employee) {
        EmployeeRole role = as.getCurrentEmployeeRole();
        Integer branchId = as.getCurrentEmployeeBranchId();
        es.addEmployee(employee, role, branchId);
    }

    @GetMapping
    public List<Employee> getEmployees() {
        EmployeeRole role = as.getCurrentEmployeeRole();
        Integer branchId = as.getCurrentEmployeeBranchId();
        return es.getAllEmployees(role, branchId);
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Integer id) {
        EmployeeRole role = as.getCurrentEmployeeRole();
        Integer branchId = as.getCurrentEmployeeBranchId();
        return es.getEmployeeById(id, role, branchId);
    }

    @GetMapping("/branches")
    public List<Branch> getBranchesByEmployeeRole() {
        Integer branchId = as.getCurrentEmployeeBranchId();
        return es.getAllChildByBranchId(branchId);
    }

    @PutMapping("/{id}")
    public void modifyEmployeeById(@PathVariable Integer id, @RequestBody Employee employee) {
        EmployeeRole employeeRole = as.getCurrentEmployeeRole();
        Integer callerEmployeeId = as.getCurrentEmployee().getId();
        Integer branchId = as.getCurrentEmployeeBranchId();
        es.modifyEmployeeById(id, employee, employeeRole, callerEmployeeId, branchId);
    }

    @DeleteMapping("/{id}")
    public void deleteEmployeeById(@PathVariable Integer id) {
        EmployeeRole employeeRole = as.getCurrentEmployeeRole();
        Integer branchId = as.getCurrentEmployeeBranchId();
        es.deleteEmployeeById(id, employeeRole, branchId);
    }

}
