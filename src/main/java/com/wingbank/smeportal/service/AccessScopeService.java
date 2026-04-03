package com.wingbank.smeportal.service;

import com.wingbank.smeportal.exception.ResourceNotFoundException;
import com.wingbank.smeportal.model.User;
import com.wingbank.smeportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessScopeService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    public boolean hasFullBranchAccess(User user) {
        return user.getRoles().stream()
                .anyMatch(role -> "ADMIN".equals(role.getRoleName()) || "OWNER".equals(role.getRoleName()));
    }

    public Long resolveAccessibleBusinessId(Long requestedBusinessId) {
        User currentUser = getCurrentUser();
        if (hasFullBranchAccess(currentUser)) {
            return requestedBusinessId;
        }

        Long currentBusinessId = currentUser.getBusiness() != null ? currentUser.getBusiness().getId() : null;
        if (currentBusinessId == null) {
            throw new IllegalArgumentException("Current user is not assigned to a branch");
        }
        if (requestedBusinessId != null && !currentBusinessId.equals(requestedBusinessId)) {
            throw new IllegalArgumentException("You can only access data from your assigned branch");
        }
        return currentBusinessId;
    }

    public void assertCanAccessBusiness(Long businessId) {
        resolveAccessibleBusinessId(businessId);
    }
}
