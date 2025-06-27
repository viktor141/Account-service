package com.rugid.account.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    
    private final JwtTokenProvider tokenProvider;
    
    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        extractTokenFromRequest(request)
            .filter(tokenProvider::validateToken)
            .ifPresent(token -> authenticateUser(token, request));
        
        filterChain.doFilter(request, response);
    }
    
    private Optional<String> extractTokenFromRequest(HttpServletRequest request) {
        var bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        
        return Optional.ofNullable(bearerToken)
            .filter(token -> StringUtils.hasText(token) && token.startsWith(BEARER_PREFIX))
            .map(token -> token.substring(BEARER_PREFIX.length()));
    }
    
    private void authenticateUser(String token, HttpServletRequest request) {
        try {
            var userId = tokenProvider.getUserIdFromToken(token);
            var username = tokenProvider.getUsernameFromToken(token);
            var authorities = tokenProvider.getAuthoritiesFromToken(token).stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();
            
            var userPrincipal = new UserPrincipal(userId, username, null, null, true, authorities);
            var authentication = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (Exception e) {
            logger.error("Cannot set user authentication", e);
        }
    }
}