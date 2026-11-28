package com.learning2.insurance.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.service.AuthService;
import com.learning2.insurance.service.BranchService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;



@RestController 
@RequestMapping ("/branch")
public class BranchController {
    private BranchService bs;
    private AuthService as;
    
    public BranchController(BranchService bs, AuthService as) {
        this.bs = bs;
        this.as = as;
    }

    @PostMapping
    public void addBranch(@RequestBody Branch branch) {
        EmployeeRole role = as.getCurrentEmployeeRole();
        bs.addBranch(branch, role);
    }

    @GetMapping
    public List<Branch> getAllBranches() {
        return bs.getAllBranches();
    }
    
    @GetMapping("/{id}")
    public Branch getBranchById(@PathVariable Integer id) {
        return bs.getBranchById(id);
    }

    @PutMapping("/{id}")
    public void modifyBranchById(@PathVariable Integer id, @RequestBody Branch branch) {
        EmployeeRole role = as.getCurrentEmployeeRole();
        bs.modifyBranchById(id, branch, role);
    }

    @DeleteMapping("/{id}")
    public void deleteBranchById(@PathVariable Integer id) {
        EmployeeRole role = as.getCurrentEmployeeRole();
        bs.deleteBranchById(id, role);
    }
    

}
