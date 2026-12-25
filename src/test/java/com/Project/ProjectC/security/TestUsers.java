package com.Project.ProjectC.security;

import com.Project.ProjectC.entity.Role;
import com.Project.ProjectC.entity.User;
import com.Project.ProjectC.security.service.CustomUserDetails;

public final class TestUsers {
    private TestUsers() {}

    public static CustomUserDetails user(long id, String roleName) {
        Role role = new Role();
        role.setName(roleName);
        User user = new User();
        user.setId(id);
        user.setEmail(roleName + id + "@example.com");
        user.setPassword("hash");
        user.setStatus("active");
        user.setRole(role);
        return new CustomUserDetails(user);
    }
}
