package com.rugid.account.service;

import com.rugid.account.dto.AuthenticationDto;
import com.rugid.account.exception.AuthenticationFailedException;
import com.rugid.account.security.JwtTokenProvider;
import com.rugid.account.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Authentication Service Tests")
class AuthenticationServiceTest {
    
    @Mock
    private AuthenticationManager authenticationManager;
    
    @Mock
    private JwtTokenProvider tokenProvider;

    private AuthenticationService authenticationService;
    
    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService(authenticationManager, tokenProvider);
    }
    
    @Test
    @DisplayName("Should authenticate user successfully")
    void shouldAuthenticateUserSuccessfully() {
        var loginRequest = new AuthenticationDto.LoginRequest("testuser", "password");
        var userPrincipal = UserPrincipal.create(1L, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        
        var now = Instant.now();
        var tokenInfo = new JwtTokenProvider.TokenInfo("jwt-token", now, now.plusSeconds(3600));
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(authentication);
        when(tokenProvider.generateToken(authentication)).thenReturn(tokenInfo);
        
        var response = authenticationService.authenticate(loginRequest);
        
        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.username()).isEqualTo("testuser");
        assertThat(response.authorities()).contains("SCOPE_PROFILE:MODIFY_BASIC");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(tokenProvider).generateToken(authentication);
    }
    
    @Test
    @DisplayName("Should throw AuthenticationFailedException for invalid credentials")
    void shouldThrowExceptionForInvalidCredentials() {
        var loginRequest = new AuthenticationDto.LoginRequest("testuser", "wrongpassword");
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));
        
        assertThatThrownBy(() -> authenticationService.authenticate(loginRequest))
            .isInstanceOf(AuthenticationFailedException.class)
            .hasMessageContaining("Invalid username or password");
    }
    
    @Test
    @DisplayName("Should validate token successfully")
    void shouldValidateTokenSuccessfully() {
        var tokenRequest = new AuthenticationDto.TokenValidationRequest("valid-token");
        var userId = 1L;
        var authorities = java.util.List.of("SCOPE_PROFILE:MODIFY_BASIC");
        var expiresAt = Instant.now().plusSeconds(3600);
        
        when(tokenProvider.validateToken("valid-token")).thenReturn(true);
        when(tokenProvider.getUserIdFromToken("valid-token")).thenReturn(userId);
        when(tokenProvider.getAuthoritiesFromToken("valid-token")).thenReturn(authorities);
        when(tokenProvider.getExpirationFromToken("valid-token")).thenReturn(expiresAt);
        
        var response = authenticationService.validateToken(tokenRequest);
        
        assertThat(response.valid()).isTrue();
        assertThat(response.userId()).isEqualTo(userId);
        assertThat(response.authorities()).isEqualTo(authorities);
        assertThat(response.expiresAt()).isEqualTo(expiresAt);
        assertThat(response.reason()).isNull();
    }
    
    @Test
    @DisplayName("Should return invalid response for invalid token")
    void shouldReturnInvalidResponseForInvalidToken() {
        var tokenRequest = new AuthenticationDto.TokenValidationRequest("invalid-token");
        
        when(tokenProvider.validateToken("invalid-token")).thenReturn(false);
        
        var response = authenticationService.validateToken(tokenRequest);
        
        assertThat(response.valid()).isFalse();
        assertThat(response.reason()).isEqualTo("Token is invalid or expired");
        assertThat(response.userId()).isNull();
        assertThat(response.authorities()).isNull();
    }
}