package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.UserDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.model.enums.UserStatus;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.RoleRepository;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    @Transactional
    public UserDtos.UserResponse create(UserDtos.CreateUserRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            throw new IllegalArgumentException("Email already exists");
        });

        if (request.roles().contains("OWNER")) {
            throw new IllegalArgumentException("Owner accounts cannot be created from staff management");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.setBusiness(businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found")));
        user.setRoles(request.roles().stream()
                .map(role -> roleRepository.findByRoleName(role)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + role)))
                .collect(Collectors.toSet()));
        User savedUser = userRepository.save(user);

        notificationService.notifyUser(
                savedUser,
                "STAFF_CREATED",
                "Your portal access is ready",
                "Your " + savedUser.getRoles().stream().findFirst().map(role -> role.getRoleName().toLowerCase()).orElse("staff") + " account has been created.",
                "/staff"
        );
        notificationService.notifyBusinessUsers(
                savedUser.getBusiness(),
                "STAFF_CREATED",
                "New staff account created",
                savedUser.getName() + " was added to the business portal.",
                "/staff"
        );
        return toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public List<UserDtos.UserResponse> findByBusiness(Long businessId) {
        return userRepository.findByBusinessId(businessId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserDtos.UserResponse updateStatus(Long userId, UserDtos.UpdateUserStatusRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean isOwner = user.getRoles().stream().anyMatch(role -> "OWNER".equals(role.getRoleName()));
        if (isOwner && request.status() != UserStatus.ACTIVE) {
            Long businessId = user.getBusiness() != null ? user.getBusiness().getId() : null;
            if (businessId != null && userRepository.countByBusinessIdAndRolesRoleName(businessId, "OWNER") <= 1) {
                throw new IllegalArgumentException("Cannot deactivate the last owner of a business");
            }
        }

        user.setStatus(request.status());
        User savedUser = userRepository.save(user);
        notificationService.notifyBusinessUsers(
                savedUser.getBusiness(),
                "USER_STATUS_UPDATED",
                "User status updated",
                savedUser.getName() + " is now " + savedUser.getStatus().name().toLowerCase() + ".",
                "/staff"
        );
        return toResponse(savedUser);
    }

    @Transactional
    public UserDtos.UserResponse updateRoles(Long userId, UserDtos.UpdateUserRolesRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.roles().contains("OWNER")) {
            throw new IllegalArgumentException("Owner role cannot be assigned from this workflow");
        }

        Set<com.wingbank.smeportal.model.Role> roles = request.roles().stream()
                .map(role -> roleRepository.findByRoleName(role)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + role)))
                .collect(Collectors.toSet());

        user.setRoles(roles);
        User savedUser = userRepository.save(user);
        notificationService.notifyUser(
                savedUser,
                "USER_ROLE_UPDATED",
                "Your role was updated",
                "Your portal access level has been changed to " + savedUser.getRoles().stream().findFirst().map(role -> role.getRoleName().replace('_', ' ').toLowerCase()).orElse("staff") + ".",
                "/profile"
        );
        notificationService.notifyBusinessUsers(
                savedUser.getBusiness(),
                "USER_ROLE_UPDATED",
                "User role updated",
                savedUser.getName() + " now has updated portal access.",
                "/staff"
        );
        return toResponse(savedUser);
    }

    @Transactional
    public UserDtos.UserResponse update(Long userId, UserDtos.UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        userRepository.findByEmail(request.email()).ifPresent(existing -> {
            if (!existing.getId().equals(userId)) {
                throw new IllegalArgumentException("Email already exists");
            }
        });

        if (request.roles().contains("OWNER")) {
            throw new IllegalArgumentException("Owner role cannot be assigned from this workflow");
        }

        var business = businessRepository.findById(request.businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        boolean isCurrentOwner = user.getRoles().stream().anyMatch(role -> "OWNER".equals(role.getRoleName()));
        if (isCurrentOwner && !request.status().equals(UserStatus.ACTIVE)) {
            Long currentBusinessId = user.getBusiness() != null ? user.getBusiness().getId() : null;
            if (currentBusinessId != null && userRepository.countByBusinessIdAndRolesRoleName(currentBusinessId, "OWNER") <= 1) {
                throw new IllegalArgumentException("Cannot deactivate the last owner of a business");
            }
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setStatus(request.status());
        user.setBusiness(business);
        user.setRoles(request.roles().stream()
                .map(role -> roleRepository.findByRoleName(role)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + role)))
                .collect(Collectors.toSet()));

        User savedUser = userRepository.save(user);
        notificationService.notifyUser(
                savedUser,
                "USER_UPDATED",
                "Account updated",
                "Your account details were updated.",
                "/admin"
        );
        return toResponse(savedUser);
    }

    public User getEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserDtos.UserResponse toResponse(User user) {
        return new UserDtos.UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getStatus(),
                user.getBusiness() != null ? user.getBusiness().getId() : null,
                user.getRoles().stream().map(role -> role.getRoleName()).collect(Collectors.toSet())
        );
    }
}
