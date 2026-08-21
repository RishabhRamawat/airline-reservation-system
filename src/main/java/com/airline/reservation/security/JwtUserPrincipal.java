package com.airline.reservation.security;

import com.airline.reservation.constant.SecurityConstants;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Represents the authenticated user identity extracted from a cryptographically verified JWT.
 * Holds only token identity attributes and authorities, without database entities or credentials.
 */
@Getter
@ToString
@EqualsAndHashCode
public class JwtUserPrincipal implements UserDetails {

    private final String authUserId;
    private final String email;
    private final String role;
    private final Collection<? extends GrantedAuthority> authorities;

    public JwtUserPrincipal(String authUserId, String email, String role) {
        this(authUserId, email, role, role != null
                ? Collections.singletonList(new SimpleGrantedAuthority(SecurityConstants.ROLE_PREFIX + role))
                : Collections.emptyList());
    }

    public JwtUserPrincipal(String authUserId, String email, String role, Collection<? extends GrantedAuthority> authorities) {
        this.authUserId = authUserId;
        this.email = email;
        this.role = role;
        this.authorities = authorities != null ? List.copyOf(authorities) : Collections.emptyList();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return email;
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
}
