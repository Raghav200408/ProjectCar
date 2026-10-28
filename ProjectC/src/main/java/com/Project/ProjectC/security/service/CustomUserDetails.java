package com.Project.ProjectC.security.service;

import com.Project.ProjectC.entity.User;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Locale;

public class CustomUserDetails extends org.springframework.security.core.userdetails.User {
    private final Long userId;

    public CustomUserDetails(User user) {
        super(
                user.getEmail(),
                user.getPassword(),
                "active".equals(user.getStatus()) && user.getDeletedAt() == null,
                true,
                true,
                true,
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + user.getRole().getName().toUpperCase(Locale.ROOT))));
        this.userId = user.getId();
    }

    public Long getUserId() {
        return userId;
    }
}
