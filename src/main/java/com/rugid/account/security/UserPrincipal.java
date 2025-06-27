package com.rugid.account.security;

import com.rugid.account.domain.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public record UserPrincipal(
    Long id,
    String username,
    String password,
    String email,
    boolean enabled,
    Collection<? extends GrantedAuthority> authorities
) implements UserDetails {
    
    public static UserPrincipal from(User user) {
        var authorities = List.of(new SimpleGrantedAuthority("SCOPE_PROFILE:MODIFY_BASIC"));
        
        return new UserPrincipal(
            user.getId(),
            user.getUsername(),
            user.getPassword(),
            user.getEmail(),
            user.isEnabled(),
            authorities
        );
    }
    
    public static UserPrincipal create(Long id, String username, String password, String email) {
        var authorities = List.of(new SimpleGrantedAuthority("SCOPE_PROFILE:MODIFY_BASIC"));
        
        return new UserPrincipal(id, username, password, email, true, authorities);
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
    
    @Override
    public String getPassword() {
        return password;
    }
    
    @Override
    public String getUsername() {
        return username;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserPrincipal that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(username, that.username);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }
}