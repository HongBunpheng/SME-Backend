package com.wingbank.smeportal.dto;

import com.wingbank.smeportal.model.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class UserDtos {

    public record CreateUserRequest(
            @NotBlank @Size(max = 100) String name,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @NotNull Long businessId,
            @NotNull @Size(min = 1) Set<String> roles
    ) {
    }

    public record UpdateUserStatusRequest(
            @NotNull UserStatus status
    ) {
    }

    public record UpdateUserRolesRequest(
            @NotNull @Size(min = 1) Set<String> roles
    ) {
    }

    public record UpdateUserRequest(
            @NotBlank @Size(max = 100) String name,
            @Email @NotBlank String email,
            @NotNull UserStatus status,
            @NotNull Long businessId,
            @NotNull @Size(min = 1) Set<String> roles
    ) {
    }

    public record UserResponse(
            Long id,
            String name,
            String email,
            UserStatus status,
            Long businessId,
            Set<String> roles
    ) {
    }
}
