package com.rugid.account.service;

import com.rugid.account.domain.User;
import com.rugid.account.dto.UserDto;
import com.rugid.account.exception.UnauthorizedException;
import com.rugid.account.repository.UserRepository;
import com.rugid.account.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("User Service Tests")
class UserServiceTest {
    
    @Mock
    private UserRepository userRepository;
    
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository);
        SecurityContextHolder.clearContext();
    }
    
    @Test
    @DisplayName("Should return current user ID when authenticated")
    void shouldReturnCurrentUserIdWhenAuthenticated() {
        var userId = 123L;
        var userPrincipal = UserPrincipal.create(userId, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        var result = userService.getCurrentUserId();
        
        assertThat(result).isEqualTo(userId);
    }
    
    @Test
    @DisplayName("Should throw UnauthorizedException when not authenticated")
    void shouldThrowUnauthorizedExceptionWhenNotAuthenticated() {

        assertThatThrownBy(() -> userService.getCurrentUserId())
            .isInstanceOf(UnauthorizedException.class)
            .hasMessageContaining("User is not authenticated");
    }
    
    @Test
    @DisplayName("Should return current user info when authenticated")
    void shouldReturnCurrentUserInfoWhenAuthenticated() {
        var userPrincipal = UserPrincipal.create(1L, "johndoe", "password", "john@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        var userInfo = userService.getCurrentUserInfo();
        
        assertThat(userInfo.id()).isEqualTo(1L);
        assertThat(userInfo.username()).isEqualTo("johndoe");
        assertThat(userInfo.authorities()).contains("SCOPE_PROFILE:MODIFY_BASIC");
    }
    
    @Test
    @DisplayName("Should return true when user has required authority")
    void shouldReturnTrueWhenUserHasAuthority() {
        var authority = "SCOPE_PROFILE:MODIFY_BASIC";
        var userPrincipal = UserPrincipal.create(1L, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, List.of(new SimpleGrantedAuthority(authority)));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        var hasAuthority = userService.hasAuthority(authority);
        
        assertThat(hasAuthority).isTrue();
    }
    
    @Test
    @DisplayName("Should return false when user does not have authority")
    void shouldReturnFalseWhenUserDoesNotHaveAuthority() {
        var userPrincipal = UserPrincipal.create(1L, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, List.of(new SimpleGrantedAuthority("OTHER_AUTHORITY")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        var hasAuthority = userService.hasAuthority("SCOPE_PROFILE:MODIFY_BASIC");
        
        assertThat(hasAuthority).isFalse();
    }
    
    @Test
    @DisplayName("Should update user profile successfully")
    void shouldUpdateUserProfileSuccessfully() {
        var userId = 1L;
        var userPrincipal = UserPrincipal.create(userId, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, userPrincipal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var existingUser = new User("testuser", "password", "old@example.com", "Old", "Name");
        existingUser.setId(userId);

        var updatedUser = new User("testuser", "password", "new@example.com", "New", "Name");
        updatedUser.setId(userId);

        var profileRequest = new UserDto.ProfileRequest("New", "Name", "new@example.com");

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);

        var result = userService.updateProfile(profileRequest);

        assertThat(result.id()).isEqualTo(userId);
        assertThat(result.firstName()).isEqualTo("New");
        assertThat(result.lastName()).isEqualTo("Name");
        assertThat(result.email()).isEqualTo("new@example.com");

        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should return true when user has any of the required authorities")
    void shouldReturnTrueWhenUserHasAnyAuthority() {
        var userPrincipal = UserPrincipal.create(1L, "testuser", "password", "test@example.com");
        var authentication = new UsernamePasswordAuthenticationToken(
            userPrincipal, null, List.of(new SimpleGrantedAuthority("SCOPE_PROFILE:MODIFY_BASIC")));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        var hasAnyAuthority = userService.hasAnyAuthority("SCOPE_ADMIN", "SCOPE_PROFILE:MODIFY_BASIC");

        assertThat(hasAnyAuthority).isTrue();
    }

    @Test
    @DisplayName("Should return false when not authenticated for hasAuthority")
    void shouldReturnFalseWhenNotAuthenticatedForHasAuthority() {

        var hasAuthority = userService.hasAuthority("SCOPE_PROFILE:MODIFY_BASIC");

        assertThat(hasAuthority).isFalse();
    }
}