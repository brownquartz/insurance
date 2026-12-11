package com.learning2.insurance.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learning2.insurance.Repository.EmployeeRepository;
import com.learning2.insurance.entity.Branch;
import com.learning2.insurance.entity.Employee;
import com.learning2.insurance.enums.BranchLevel;
import com.learning2.insurance.enums.EmployeeRole;
import com.learning2.insurance.exception.BadRequestException;
import com.learning2.insurance.exception.ForbiddenException;
import com.learning2.insurance.exception.NotFoundException;

@Service 
public class EmployeeService {
    private EmployeeRepository er;
    private BranchService bs;


    public EmployeeService(EmployeeRepository er, BranchService bs) {
        this.er = er;
        this.bs = bs;
    }

    public void addEmployee(Employee employee, EmployeeRole role, Integer myBranchId) {
        BranchLevel expected = employee.getRole().getExpectedBranchLevel();
        if (expected != null) {
            Branch actualBranch = bs.getBranchById(employee.getBranch().getId());
            if (actualBranch.getLevel() != expected) {
                String errorMessage = getErrorMessageByEmployeeRole(actualBranch.getLevel(), expected);
                throw new BadRequestException(errorMessage);
            }
        }
        if (!role.canWatchTarget(employee.getRole())) 
            throw new ForbiddenException("not valid role");
        boolean inScope = role.canWatchTarget(EmployeeRole.HEADQUARTERS_MANAGER)
            || bs.getMyScopeBranchIds(myBranchId).contains(employee.getBranch().getId());
        if (!inScope)
            throw new ForbiddenException("branch out of scope");
        er.save(employee);
        
    }

    private String getErrorMessageByEmployeeRole(BranchLevel actualLevel, BranchLevel expectedLevel) {
        String msg1 = "현재 선택중인 역할로는 " + expectedLevel + "의 지사를 선택해야 합니다.";

        String roleName = switch (actualLevel) {
            case NATIONAL -> EmployeeRole.HEADQUARTERS_MANAGER.toString();
            case REGION -> EmployeeRole.REGIONAL_MANAGER.toString();
            case BRANCH -> EmployeeRole.BRANCH_MANAGER.toString() + " 또는 " + EmployeeRole.MANAGER.toString();
        };
        if (roleName != "")
            return msg1 + "\n" + actualLevel + "추가를 위해서는 역할을 " + roleName + "를 선택해야 합니다.";

        return msg1;
    }

    public Employee getEmployeeById(Integer id, EmployeeRole role, Integer BranchId) {
        Employee employee = getEmployeeById(id);
        if (!role.canWatchTarget(employee.getRole()))
            throw new ForbiddenException("not valid role");
        if (role.canWatchTarget(EmployeeRole.HEADQUARTERS_MANAGER)) 
            return employee;
        if (bs.getMyScopeBranchIds(BranchId).contains(employee.getBranch().getId())) 
            return employee;
        throw new ForbiddenException("not in scope");
    }

    private Employee getEmployeeById(Integer id) {
        return er.findById(id).orElseThrow(() -> new NotFoundException("not exist"));
    }

    public List<Employee> getAllEmployees(EmployeeRole role, Integer myBranchId) {
        List<EmployeeRole> allowedRoles = EmployeeRole.rolesAtOrBelow(role);
        return bs.getScoped(role, myBranchId, () -> er.findByRoleIn(allowedRoles), branchIds -> er.findByRoleInAndBranch_IdIn(allowedRoles, branchIds));
    }

    public Branch getBranchById(Integer id) {
        return er.getBranchByEmployeeId(id);
    }

    public List<Branch> getAllChildByBranchId(Integer targetBranchId) {
        return bs.getAllChildByBranchId(targetBranchId);
    }

    public List<Employee> getAllEmployeesByBranchId(Integer branchId) {
        return er.getAllEmployeeByBranchId(branchId);    
    }

    public void modifyEmployeeById(Integer id, Employee employee, EmployeeRole tokenRole, Integer callerEmployeeId, Integer myBranchId) {
        Employee before = getEmployeeById(id);

        boolean inScope = bs.shouldBypassScope(tokenRole)
            || (before.getBranch() != null && bs.getMyScopeBranchIds(myBranchId).contains(before.getBranch().getId()));
        if (!inScope)
            throw new ForbiddenException("not in scope");

        if (employee.getBranch() != null) {
            BranchLevel expected = before.getRole().getExpectedBranchLevel();
            if (expected != null) {
                Branch actualBranch = bs.getBranchById(employee.getBranch().getId());
                if (actualBranch.getLevel() != expected)
                    throw new BadRequestException("role에 맞지 않는 branch 레벨입니다");
            }

            if (!bs.shouldBypassScope(tokenRole) && !bs.getMyScopeBranchIds(myBranchId).contains(employee.getBranch().getId()))
                throw new BadRequestException("수정할 수 없는 branch입니다.");
        }

        boolean isSelf = before.getId() == callerEmployeeId;
        if (tokenRole.canManageTarget(before.getRole()) || isSelf) {
            if (employee.getName() != null)
                before.setName(employee.getName());
            if (employee.getBranch() != null)
                before.setBranch(employee.getBranch());
            er.save(before);
            return;
        }
        throw new ForbiddenException("not valid");
    }

    public void deleteEmployeeById(Integer id, EmployeeRole tokenRole, Integer myBranchId) {
        Employee employee = getEmployeeById(id);

        boolean inScope = bs.shouldBypassScope(tokenRole)
            || (employee.getBranch() != null && bs.getMyScopeBranchIds(myBranchId).contains(employee.getBranch().getId()));
        if (!inScope)
            throw new ForbiddenException("not in scope");

        if (tokenRole.canManageTarget(employee.getRole())) {
            er.deleteById(id);
            return;
        }
        throw new ForbiddenException("not valid");
    }

}
