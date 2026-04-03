package com.wingbank.smeportal.service;

import com.wingbank.smeportal.dto.AuthDtos;
import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.Permission;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.model.enums.UserStatus;
import com.wingbank.smeportal.repository.BusinessRepository;
import com.wingbank.smeportal.repository.PermissionRepository;
import com.wingbank.smeportal.repository.RoleRepository;
import com.wingbank.smeportal.repository.UserRepository;
import com.wingbank.smeportal.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BusinessRepository businessRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(existing -> {
            throw new IllegalArgumentException("Email already exists");
        });

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.setRoles(Set.of(roleRepository.findByRoleName(request.roleName())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"))));

        if (request.businessId() != null) {
            user.setBusiness(businessRepository.findById(request.businessId())
                    .orElseThrow(() -> new ResourceNotFoundException("Business not found")));
        }

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(toUserDetails(saved));
        return toAuthResponse(saved, token);
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(AuthDtos.LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String token = jwtService.generateToken(toUserDetails(user));

        return toAuthResponse(user, token);
    }

    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse me(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toAuthResponse(user, null);
    }

    private org.springframework.security.core.userdetails.User toUserDetails(User user) {
        Set<String> permissions = resolvePermissionNames(user);

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                java.util.stream.Stream.concat(
                                user.getRoles().stream()
                                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleName())),
                                permissions.stream().map(SimpleGrantedAuthority::new)
                        )
                        .toList()
        );
    }

    private AuthDtos.AuthResponse toAuthResponse(User user, String token) {
        Long businessId = user.getBusiness() != null ? user.getBusiness().getId() : null;
        String businessName = businessId != null
                ? businessRepository.findById(businessId).map(business -> business.getBusinessName()).orElse(null)
                : null;
        Set<String> permissions = resolvePermissionNames(user);

        return new AuthDtos.AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getName(),
                businessId,
                businessName,
                user.getRoles().stream().map(role -> role.getRoleName()).collect(Collectors.toSet()),
                permissions
        );
    }

    private Set<String> resolvePermissionNames(User user) {
        boolean hasFullAccess = user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getRoleName()) || "OWNER".equals(role.getRoleName()));

        if (hasFullAccess) {
            return permissionRepository.findAll().stream()
                    .map(Permission::getPermissionName)
                    .collect(Collectors.toSet());
        }

        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(permission -> permission.getPermissionName())
                .collect(Collectors.toSet());
    }
}
