package com.employeehub.backend.enums;

public enum LeaveType {
    ANNUAL(20),
    SICK(10),
    CASUAL(7),
    UNPAID(30);

    private final int defaultAllocation;

    LeaveType(int defaultAllocation) {
        this.defaultAllocation = defaultAllocation;
    }

    public int getDefaultAllocation() {
        return defaultAllocation;
    }
}
