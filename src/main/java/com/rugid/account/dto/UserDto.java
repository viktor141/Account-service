package com.rugid.account.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public sealed interface UserDto 
    permits UserDto.ProfileRequest, UserDto.ProfileResponse, UserDto.UserInfo {
    
    record ProfileRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        String firstName,
        
        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        String lastName,
        
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email
    ) implements UserDto {
        public ProfileRequest {
            firstName = firstName != null ? firstName.trim() : null;
            lastName = lastName != null ? lastName.trim() : null;
            email = email != null ? email.trim().toLowerCase() : null;
        }
    }
    
    record ProfileResponse(
        Long id,
        String username,
        String firstName,
        String lastName,
        String email,
        Instant updatedAt
    ) implements UserDto {}
    
    record UserInfo(
        Long id,
        String username,
        java.util.List<String> authorities
    ) implements UserDto {}
}