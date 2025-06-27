package com.rugid.account.security;

import com.rugid.account.exception.InvalidTokenException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Component
public class JwtTokenProvider {
    
    private final SecretKey signingKey;
    @Getter
    private final long tokenValidityInMilliseconds;
    
    public JwtTokenProvider(
            @Value("${jwt.secret}") String jwtSecret,
            @Value("${jwt.expiration}") long jwtExpirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
        this.tokenValidityInMilliseconds = jwtExpirationMs;
    }
    
    public record TokenInfo(String token, Instant issuedAt, Instant expiresAt) {}
    
    public TokenInfo generateToken(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof UserPrincipal userPrincipal)) {
            throw new IllegalArgumentException("Invalid principal type: " +
                authentication.getPrincipal().getClass().getSimpleName());
        }
        
        var now = Instant.now();
        var expiryDate = now.plusMillis(tokenValidityInMilliseconds);
        
        var authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        
        var token = Jwts.builder()
                .subject(userPrincipal.id().toString())
                .claim("username", userPrincipal.getUsername())
                .claim("authorities", authorities)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiryDate))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        
        return new TokenInfo(token, now, expiryDate);
    }
    
    public Long getUserIdFromToken(String token) {
        var claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }
    
    public String getUsernameFromToken(String token) {
        var claims = parseToken(token);
        return claims.get("username", String.class);
    }


    public List<String> getAuthoritiesFromToken(String token) {
        var claims = parseToken(token);
        return (List<String>) claims.get("authorities");
    }
    
    public Instant getExpirationFromToken(String token) {
        var claims = parseToken(token);
        return claims.getExpiration().toInstant();
    }
    
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (InvalidTokenException | JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    private Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new InvalidTokenException("Token has expired", e);
        } catch (UnsupportedJwtException e) {
            throw new InvalidTokenException("Token is unsupported", e);
        } catch (MalformedJwtException e) {
            throw new InvalidTokenException("Token is malformed", e);
        } catch (IllegalArgumentException e) {
            throw new InvalidTokenException("Token is invalid", e);
        }
    }

}