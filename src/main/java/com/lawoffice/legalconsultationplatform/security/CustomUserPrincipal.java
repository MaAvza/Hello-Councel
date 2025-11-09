package com.lawoffice.legalconsultationplatform.security;

import com.lawoffice.legalconsultationplatform.entities.User;
import com.lawoffice.legalconsultationplatform.entities.enums.UserRole;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom UserDetails implementation using Java record.
 * This integrates our User entity with Spring Security authentication.
 */
public record CustomUserPrincipal(User user) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (user == null || user.getRole() == null) {
            // Return empty authorities if user or role is null
            return Collections.emptyList();
        }

        if (user.getRole() == UserRole.NONE) {
            return Collections.emptyList();
        }

        String role = "ROLE_" + user.getRole();
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // Use email as username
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
        return true;
    }

    // Getter to access the underlying User entity (provided by record automatically)
    public User getUser() {
        return user;
    }
}