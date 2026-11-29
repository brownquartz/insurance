package com.learning2.insurance.service;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.BranchRepository;
import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class BranchService {
    private BranchRepository br;

    public BranchService(BranchRepository br) {
        this.br = br;
    }

    public void addBranch(Branch branch, EmployeeRole role) {
        if (shouldBypassScope(role)) {
            br.save(branch);
            return;
        }
        throw new ForbiddenException("not valid role");
    }

    public Branch getBranchById(Integer id) {
        return br.findById(id).orElseThrow(() -> new NotFoundException("not exist"));
    }

    public List<Branch> getAllBranches() {
        return br.findAll();
    }

    public List<Branch> getAllChildByBranchId(Integer branchId) {
        List<Branch> result = new ArrayList<>();
        List<Branch> branchList = br.getChildByBranchId(branchId);
        for (Branch branch : branchList) {
            result.add(branch);
            result.addAll(getAllChildByBranchId(branch.getId()));
        }
        return result;
    }

    public void modifyBranchById(Integer id, Branch branch, EmployeeRole role) {
        if (shouldBypassScope(role)) {
            Branch before = getBranchById(id);
            if (branch.getName() != null)
                before.setName(branch.getName());
            if (branch.getParent() != null)
                before.setParent(branch.getParent());
            if (branch.getLevel() != null)
                before.setLevel(branch.getLevel());
            br.save(before);
            return;
        }
        throw new ForbiddenException("not valid role");
        
    }

    public void deleteBranchById(Integer id, EmployeeRole role) {
        if (shouldBypassScope(role)) {
            br.deleteById(id);
            return;
        }
        throw new ForbiddenException("not valid role");
    }

    public List<Integer> getMyScopeBranchIds(Integer myBranchId) {
        List<Branch> scopeBranches = getAllChildByBranchId(myBranchId);
        scopeBranches.add(getBranchById(myBranchId));
        return scopeBranches.stream().map(Branch::getId).toList();
    }

    public boolean shouldBypassScope(EmployeeRole role) {
        return role.canWatchTarget(EmployeeRole.HEADQUARTERS_MANAGER);
    }

    public <T> List<T> getScoped(EmployeeRole role, Integer myBranchId,
        Supplier<List<T>> getAll, Function<List<Integer>, List<T>> getScoped
    ) {
        if (shouldBypassScope(role)) return getAll.get();
        return getScoped.apply(getMyScopeBranchIds(myBranchId));
    }

    public Branch getBranchByName(String branchName) {
        return br.findByName(branchName);
    }

    public Branch getOnlineBranch() {
        return getBranchByName("onlineBranch");
    }

}
