package com.rugid.account.controller;

import com.rugid.account.dto.ApiResponse;
import com.rugid.account.dto.UserDto;
import com.rugid.account.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    
    private final UserService userService;
    
    public ProfileController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/current-user-id")
    public ResponseEntity<ApiResponse<Long>> getCurrentUserId() {
        var userId = userService.getCurrentUserId();
        return ResponseEntity.ok(ApiResponse.success("Current user ID retrieved", userId));
    }
    
    @GetMapping("/current-user-info")
    public ResponseEntity<ApiResponse<UserDto.UserInfo>> getCurrentUserInfo() {
        var userInfo = userService.getCurrentUserInfo();
        return ResponseEntity.ok(ApiResponse.success("Current user info retrieved", userInfo));
    }
    
    @PutMapping("/modify-basic")
    @PreAuthorize("hasAuthority('SCOPE_PROFILE:MODIFY_BASIC')")
    public ResponseEntity<ApiResponse<UserDto.ProfileResponse>> modifyBasicProfile(
            @Valid @RequestBody UserDto.ProfileRequest request) {
        
        var response = userService.updateProfile(request);
        
        var message = """
            Profile updated successfully:
            - Name: %s %s
            - Email: %s
            """.formatted(
                request.firstName(),
                request.lastName(),
                request.email() != null ? request.email() : "unchanged"
            );
        
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }
    
    @GetMapping("/check-authority")
    public ResponseEntity<ApiResponse<Boolean>> checkAuthority(@RequestParam String authority) {
        var hasAuthority = userService.hasAuthority(authority);
        var message = hasAuthority ? 
            "User has authority: " + authority : 
            "User does not have authority: " + authority;
        
        return ResponseEntity.ok(ApiResponse.success(message, hasAuthority));
    }
    
    @PostMapping("/require-authority")
    public ResponseEntity<ApiResponse<String>> requireAuthority(@RequestParam String authority) {
        userService.requireAuthority(authority);
        return ResponseEntity.ok(ApiResponse.success("Authority check passed", "User has required authority: " + authority));
    }
}