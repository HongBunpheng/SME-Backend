package com.wingbank.smeportal.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Set;

public class AdminDtos {

    public record PermissionResponse(
            Long id,
            String permissionName
    ) {
    }

    public record RolePermissionResponse(
            Long id,
            String roleName,
            Set<String> permissions
    ) {
    }

    public record UpdateRolePermissionsRequest(
            @NotNull Set<String> permissions
    ) {
    }

    public record RoleManagementResponse(
            List<RolePermissionResponse> roles,
            List<PermissionResponse> permissions
    ) {
    }
}
