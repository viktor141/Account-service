package com.rugid.account.security;

import com.rugid.account.exception.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

@DisplayName("JWT Token Provider Tests")
class JwtTokenProviderTest {
    
    private JwtTokenProvider tokenProvider;
    
    @BeforeEach
    void setUp() {
        tokenProvider = new JwtTokenProvider("testSecretKeyThatIsLongEnoughForHS256Algorithm", 3600000L);
    }
    
    @Test
    @DisplayName("Should generate valid token for authenticated user")
    void shouldGenerateValidToken() {
        var userPrincipal = UserPrincipal.create(1L, "testuser", "password", "test@example.com");
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        
        var tokenInfo = tokenProvider.generateToken(authentication);
        
        assertThat(tokenInfo).isNotNull();
        assertThat(tokenInfo.token()).isNotBlank();
        assertThat(tokenInfo.issuedAt()).isBefore(Instant.now().plusSeconds(1));
        assertThat(tokenInfo.expiresAt()).isAfter(Instant.now());
        assertThat(tokenProvider.validateToken(tokenInfo.token())).isTrue();
    }
    
    @Test
    @DisplayName("Should extract user ID from valid token")
    void shouldExtractUserIdFromToken() {
        var userPrincipal = UserPrincipal.create(42L, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        var tokenInfo = tokenProvider.generateToken(authentication);
        
        var userId = tokenProvider.getUserIdFromToken(tokenInfo.token());
        
        assertThat(userId).isEqualTo(42L);
    }
    
    @Test
    @DisplayName("Should extract username from valid token")
    void shouldExtractUsernameFromToken() {
        var userPrincipal = UserPrincipal.create(1L, "johndoe", "password", "john@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        var tokenInfo = tokenProvider.generateToken(authentication);
        
        var username = tokenProvider.getUsernameFromToken(tokenInfo.token());
        
        assertThat(username).isEqualTo("johndoe");
    }
    
    @Test
    @DisplayName("Should extract authorities from valid token")
    void shouldExtractAuthoritiesFromToken() {
        var userPrincipal = UserPrincipal.create(1L, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        var tokenInfo = tokenProvider.generateToken(authentication);
        
        var authorities = tokenProvider.getAuthoritiesFromToken(tokenInfo.token());
        
        assertThat(authorities)
            .hasSize(1)
            .contains("SCOPE_PROFILE:MODIFY_BASIC");
    }
    
    @Test
    @DisplayName("Should throw InvalidTokenException for malformed token")
    void shouldThrowExceptionForMalformedToken() {
        var malformedToken = "invalid.token.here";
        
        assertThatThrownBy(() -> tokenProvider.getUserIdFromToken(malformedToken))
            .isInstanceOf(InvalidTokenException.class)
            .hasMessageContaining("Token is malformed");
    }
    
    @Test
    @DisplayName("Should return false for invalid token validation")
    void shouldReturnFalseForInvalidToken() {
        // Given
        var invalidToken = "definitely.not.a.valid.jwt.token";
        
        // When
        var isValid = tokenProvider.validateToken(invalidToken);
        
        // Then
        assertThat(isValid).isFalse();
    }
    
    @Test
    @DisplayName("Should throw exception for invalid principal type")
    void shouldThrowExceptionForInvalidPrincipalType() {
        var authentication = new UsernamePasswordAuthenticationToken("stringPrincipal", null);
        
        assertThatThrownBy(() -> tokenProvider.generateToken(authentication))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid principal type");
    }
}