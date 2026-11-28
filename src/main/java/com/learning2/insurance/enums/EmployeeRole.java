package com.learning2.insurance.enums;

import java.util.Arrays;
import java.util.List;

public enum EmployeeRole {
    ADMIN(),
    HEADQUARTERS_MANAGER(4),
    REGIONAL_MANAGER(3),
    BRANCH_MANAGER(2),
    MANAGER(1);

    private final Integer level;

    EmployeeRole(Integer level) {
        this.level = level;
    }

    EmployeeRole() {
        this.level = null;
    }

    public Integer getLevel() {
        return level;
    }

    public boolean canManageTarget(EmployeeRole target) {
        return this.level == null || 
            (target.getLevel() != null && this.level == target.getLevel() + 1);
    }

    public boolean canManageProduct() {
        return this.getLevel() == null;
    }

    public boolean canWatchTarget(EmployeeRole target) {
        return this.level == null ||
            (rolesAtOrBelow(this).contains(target));
    }

    public static List<EmployeeRole> rolesAtOrBelow(EmployeeRole max) {
        if (max.getLevel() == null)
            return Arrays.stream(values()).toList();
        return Arrays.stream(values())
            .filter(r -> r.getLevel() != null && max.getLevel() != null && r.getLevel() <= max.getLevel())
            .toList();
    }

    public BranchLevel getExpectedBranchLevel() {
        if (this == HEADQUARTERS_MANAGER) return BranchLevel.NATIONAL;
        if (this == REGIONAL_MANAGER) return BranchLevel.REGION;
        if (this == BRANCH_MANAGER || this == MANAGER) return BranchLevel.BRANCH;
        return null;
    }

}
