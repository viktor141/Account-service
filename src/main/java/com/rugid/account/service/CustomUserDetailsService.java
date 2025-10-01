package com.rugid.account.service;

import com.rugid.account.domain.User;
import com.rugid.account.repository.UserRepository;
import com.rugid.account.security.UserPrincipal;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @Override
    @Cacheable(value = "users", key = "#username", unless = "#result == null")
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findActiveUserByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        return UserPrincipal.from(user);
    }
    
    @Cacheable(value = "users", key = "#id", unless = "#result == null")
    public UserDetails loadUserById(Long id) {
        var user = userRepository.findById(id)
                .filter(User::isEnabled)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));
        
        return UserPrincipal.from(user);
    }
}