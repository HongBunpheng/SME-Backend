package com.wingbank.smeportal.security;

import com.wingbank.smeportal.repository.PermissionRepository;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        var authorities = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream().map(permission -> permission.getPermissionName()))
                .distinct()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        user.getRoles().forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleName())));

        boolean hasFullAccess = user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getRoleName()) || "OWNER".equals(role.getRoleName()));

        if (hasFullAccess) {
            permissionRepository.findAll().stream()
                    .map(permission -> permission.getPermissionName())
                    .map(SimpleGrantedAuthority::new)
                    .forEach(authorities::add);
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(authorities)
                .disabled(user.getStatus() != com.wingbank.smeportal.model.enums.UserStatus.ACTIVE)
                .build();
    }
}
