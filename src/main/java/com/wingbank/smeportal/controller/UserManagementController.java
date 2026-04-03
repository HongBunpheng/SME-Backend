package com.wingbank.smeportal.controller;

import com.wingbank.smeportal.dto.UserDtos;
import com.wingbank.smeportal.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserManagementController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDtos.UserResponse create(@Valid @RequestBody UserDtos.CreateUserRequest request) {
        return userService.create(request);
    }

    @GetMapping("/business/{businessId}")
    public List<UserDtos.UserResponse> byBusiness(@PathVariable Long businessId) {
        return userService.findByBusiness(businessId);
    }

    @PatchMapping("/{userId}/status")
    public UserDtos.UserResponse updateStatus(@PathVariable Long userId,
                                              @Valid @RequestBody UserDtos.UpdateUserStatusRequest request) {
        return userService.updateStatus(userId, request);
    }

    @PatchMapping("/{userId}/roles")
    public UserDtos.UserResponse updateRoles(@PathVariable Long userId,
                                             @Valid @RequestBody UserDtos.UpdateUserRolesRequest request) {
        return userService.updateRoles(userId, request);
    }

    @PatchMapping("/{userId}")
    public UserDtos.UserResponse update(@PathVariable Long userId,
                                        @Valid @RequestBody UserDtos.UpdateUserRequest request) {
        return userService.update(userId, request);
    }
}
