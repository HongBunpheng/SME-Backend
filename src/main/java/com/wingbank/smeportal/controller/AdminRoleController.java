package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.AdminDtos;
import com.wingbank.smeportal.service.AdminRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRoleController {

    private final AdminRoleService adminRoleService;

    @GetMapping
    public AdminDtos.RoleManagementResponse listRoleManagement() {
        return adminRoleService.getRoleManagement();
    }

    @PatchMapping("/{roleId}/permissions")
    public AdminDtos.RolePermissionResponse updateRolePermissions(@PathVariable Long roleId,
                                                                  @Valid @RequestBody AdminDtos.UpdateRolePermissionsRequest request) {
        return adminRoleService.updateRolePermissions(roleId, request);
    }
}
