package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.AdminDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.Permission;
import com.wingbank.smeportal.model.Role;
import com.wingbank.smeportal.repository.PermissionRepository;
import com.wingbank.smeportal.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminRoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public AdminDtos.RoleManagementResponse getRoleManagement() {
        return new AdminDtos.RoleManagementResponse(
                roleRepository.findAll().stream()
                        .sorted(Comparator.comparing(Role::getRoleName))
                        .map(this::toRoleResponse)
                        .toList(),
                permissionRepository.findAll().stream()
                        .sorted(Comparator.comparing(Permission::getPermissionName))
                        .map(permission -> new AdminDtos.PermissionResponse(permission.getId(), permission.getPermissionName()))
                        .toList()
        );
    }

    @Transactional
    public AdminDtos.RolePermissionResponse updateRolePermissions(Long roleId, AdminDtos.UpdateRolePermissionsRequest request) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        Set<Permission> permissions = request.permissions().stream()
                .map(permissionName -> permissionRepository.findByPermissionName(permissionName)
                        .orElseThrow(() -> new ResourceNotFoundException("Permission not found: " + permissionName)))
                .collect(Collectors.toSet());

        role.setPermissions(permissions);
        Role savedRole = roleRepository.save(role);

        notificationService.notifySupportTeam(
                "ROLE_PERMISSIONS_UPDATED",
                "Role permissions updated",
                "Permissions for " + savedRole.getRoleName() + " were updated by an administrator.",
                "/admin"
        );
        return toRoleResponse(savedRole);
    }

    private AdminDtos.RolePermissionResponse toRoleResponse(Role role) {
        return new AdminDtos.RolePermissionResponse(
                role.getId(),
                role.getRoleName(),
                role.getPermissions().stream()
                        .map(Permission::getPermissionName)
                        .collect(Collectors.toSet())
        );
    }
}
