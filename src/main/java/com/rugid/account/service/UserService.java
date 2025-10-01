package com.rugid.account.service;

import com.rugid.account.dto.UserDto;
import com.rugid.account.exception.ForbiddenException;
import com.rugid.account.exception.UnauthorizedException;
import com.rugid.account.repository.UserRepository;
import com.rugid.account.security.UserPrincipal;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Long getCurrentUserId() {
        var authentication = getAuthentication();
        var principal = authentication.getPrincipal();

        if (principal instanceof UserPrincipal userPrincipal)
            return userPrincipal.id();

        if (principal instanceof String stringPrincipal && "anonymousUser".equals(stringPrincipal))
            throw new UnauthorizedException("User is not authenticated");

        if (principal == null)
            throw new UnauthorizedException("User is not authenticated");

        throw new UnauthorizedException("Invalid authentication principal type: " +
                principal.getClass().getSimpleName());

    }

    public UserDto.UserInfo getCurrentUserInfo() {
        var authentication = getAuthentication();

        if (!(authentication.getPrincipal() instanceof UserPrincipal userPrincipal)) {
            throw new UnauthorizedException("Invalid authentication principal");
        }

        var authorities = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList();

        return new UserDto.UserInfo(userPrincipal.id(), userPrincipal.getUsername(), authorities);
    }

    @Transactional
    @CacheEvict(value = "users", key = "#userId", beforeInvocation = true)
    public UserDto.ProfileResponse updateProfile(UserDto.ProfileRequest request) {
        var userId = getCurrentUserId();
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        // Update user profile
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        if (request.email() != null && !request.email().equals(user.getEmail())) {
            validateEmailUniqueness(request.email(), userId);
            user.setEmail(request.email());
        }

        var updatedUser = userRepository.save(user);

        return new UserDto.ProfileResponse(
                updatedUser.getId(),
                updatedUser.getUsername(),
                updatedUser.getFirstName(),
                updatedUser.getLastName(),
                updatedUser.getEmail(),
                updatedUser.getUpdatedAt()
        );
    }

    public boolean hasAuthority(String authority) {
        try {
            var authentication = getAuthentication();
            return authentication.getAuthorities().stream()
                    .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(authority));
        } catch (UnauthorizedException e) {
            return false;
        }
    }

    public boolean hasAnyAuthority(String... authorities) {
        try {
            var authentication = getAuthentication();
            var userAuthorities = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            return Arrays.stream(authorities)
                    .anyMatch(userAuthorities::contains);
        } catch (UnauthorizedException e) {
            return false;
        }
    }

    public void requireAuthority(String authority) {
        if (!hasAuthority(authority)) {
            throw new ForbiddenException("Required authority not found: " + authority);
        }
    }

    private Authentication getAuthentication() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("User is not authenticated");
        }

        return authentication;
    }

    private void validateEmailUniqueness(String email, Long excludeUserId) {
        userRepository.findByEmail(email)
                .filter(user -> !user.getId().equals(excludeUserId))
                .ifPresent(user -> {
                    throw new IllegalArgumentException("Email already exists: " + email);
                });
    }
}