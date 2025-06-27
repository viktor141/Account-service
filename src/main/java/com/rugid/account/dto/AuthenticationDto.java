package com.rugid.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public sealed interface AuthenticationDto 
    permits AuthenticationDto.LoginRequest, AuthenticationDto.LoginResponse, 
            AuthenticationDto.TokenValidationRequest, AuthenticationDto.TokenValidationResponse {
    
    record LoginRequest(
        @NotBlank(message = "Username cannot be blank")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String username,
        
        @NotBlank(message = "Password cannot be blank")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password
    ) implements AuthenticationDto {
        public LoginRequest {
            username = username != null ? username.trim() : null;
        }
    }
    
    record LoginResponse(
        String accessToken,
        String tokenType,
        Long userId,
        String username,
        List<String> authorities,
        Instant issuedAt,
        Instant expiresAt
    ) implements AuthenticationDto {
        public LoginResponse {
            tokenType = tokenType != null ? tokenType : "Bearer";
        }
        
        public static LoginResponse of(String token, Long userId, String username, 
                                     List<String> authorities, Instant issuedAt, Instant expiresAt) {
            return new LoginResponse(token, "Bearer", userId, username, authorities, issuedAt, expiresAt);
        }
    }
    
    record TokenValidationRequest(
        @NotBlank(message = "Token cannot be blank")
        String token
    ) implements AuthenticationDto {}
    
    record TokenValidationResponse(
        boolean valid,
        Long userId,
        List<String> authorities,
        Instant expiresAt,
        String reason
    ) implements AuthenticationDto {
        public static TokenValidationResponse valid(Long userId, List<String> authorities, Instant expiresAt) {
            return new TokenValidationResponse(true, userId, authorities, expiresAt, null);
        }
        
        public static TokenValidationResponse invalid(String reason) {
            return new TokenValidationResponse(false, null, null, null, reason);
        }
    }
}