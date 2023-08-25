package com.rugid.account.dto.input.jwt;

import com.rugid.account.core.entity.Account;
import com.rugid.account.core.entity.Status;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class AccountDetails implements UserDetails {

    private final Account account;
    private final Collection<? extends GrantedAuthority> authorities;

    public AccountDetails(Account account, Collection<? extends GrantedAuthority> authorities) {
        this.account = account;
        this.authorities = authorities;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        throw new RuntimeException("No password is available");
    }

    @Override
    public String getUsername() {
        return account.getPhoneNumber();
    }

    @Override
    public boolean isAccountNonExpired() {
        return account.getStatus().equals(Status.ENABLED);
    }

    @Override
    public boolean isAccountNonLocked() {
        return account.getStatus().equals(Status.ENABLED);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return account.getStatus().equals(Status.ENABLED);
    }

    public Long getId() {
        assert account.getId() != null;
        return account.getId();
    }

}
