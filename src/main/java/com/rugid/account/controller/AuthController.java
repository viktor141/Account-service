package com.rugid.account.controller;

import com.rugid.account.dto.ApiResponse;
import com.rugid.account.dto.AuthenticationDto;
import com.rugid.account.service.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    private final AuthenticationService authenticationService;
    
    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthenticationDto.LoginResponse>> login(
            @Valid @RequestBody AuthenticationDto.LoginRequest request) {
        
        var response = authenticationService.authenticate(request);
        return ResponseEntity.ok(ApiResponse.success("Authentication successful", response));
    }
    
    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<AuthenticationDto.TokenValidationResponse>> validateToken(
            @Valid @RequestBody AuthenticationDto.TokenValidationRequest request) {
        
        var response = authenticationService.validateToken(request);
        var message = response.valid() ? "Token is valid" : "Token validation failed";
        
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<String>> refreshToken(@RequestParam String refreshToken) {
        // Placeholder for refresh token functionality
        return ResponseEntity.ok(ApiResponse.success("Refresh token functionality not implemented yet", null));
    }
}