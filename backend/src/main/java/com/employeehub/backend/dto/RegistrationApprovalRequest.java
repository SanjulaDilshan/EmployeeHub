
package com.employeehub.backend.dto;

import com.employeehub.backend.enums.Role;
import jakarta.validation.constraints.NotNull;

public class RegistrationApprovalRequest {

    @NotNull(message = "Role is required")
    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
