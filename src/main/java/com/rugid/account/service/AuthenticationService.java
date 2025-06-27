package com.rugid.account.service;

import com.rugid.account.dto.AuthenticationDto;
import com.rugid.account.exception.AuthenticationFailedException;
import com.rugid.account.security.JwtTokenProvider;
import com.rugid.account.security.UserPrincipal;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthenticationService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    
    public AuthenticationService(AuthenticationManager authenticationManager,
                               JwtTokenProvider tokenProvider) {
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    public AuthenticationDto.LoginResponse authenticate(AuthenticationDto.LoginRequest request) {
        try {
            var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );

            return createLoginResponse(authentication);

        } catch (BadCredentialsException e) {
            throw new AuthenticationFailedException("Invalid username or password", e);
        }
    }

    public AuthenticationDto.TokenValidationResponse validateToken(AuthenticationDto.TokenValidationRequest request) {
        try {
            if (!tokenProvider.validateToken(request.token())) {
                return AuthenticationDto.TokenValidationResponse.invalid("Token is invalid or expired");
            }

            var userId = tokenProvider.getUserIdFromToken(request.token());
            var authorities = tokenProvider.getAuthoritiesFromToken(request.token());
            var expiresAt = tokenProvider.getExpirationFromToken(request.token());

            return AuthenticationDto.TokenValidationResponse.valid(userId, authorities, expiresAt);

        } catch (Exception e) {
            return AuthenticationDto.TokenValidationResponse.invalid("Token validation failed: " + e.getMessage());
        }
    }

    private AuthenticationDto.LoginResponse createLoginResponse(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof UserPrincipal userPrincipal)) {
            throw new IllegalStateException("Invalid authentication principal");
        }

        var tokenInfo = tokenProvider.generateToken(authentication);
        var authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return AuthenticationDto.LoginResponse.of(
            tokenInfo.token(),
            userPrincipal.id(),
            userPrincipal.getUsername(),
            authorities,
            tokenInfo.issuedAt(),
            tokenInfo.expiresAt()
        );
    }
}