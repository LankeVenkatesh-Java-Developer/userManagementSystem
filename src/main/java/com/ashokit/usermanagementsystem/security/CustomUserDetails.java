package com.ashokit.usermanagementsystem.security;

import com.ashokit.usermanagementsystem.entity.Counsellor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Counsellor counsellor;

    public CustomUserDetails(Counsellor counsellor) {
        this.counsellor = counsellor;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String role = counsellor.getRole() != null && !counsellor.getRole().isBlank()
                ? counsellor.getRole() : "COUNSELLOR";
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));
    }

    @Override
    public String getPassword() {
        return counsellor.getPassword();
    }

    @Override
    public String getUsername() {
        return counsellor.getEmail();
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
        return counsellor.isActive();
    }
}
