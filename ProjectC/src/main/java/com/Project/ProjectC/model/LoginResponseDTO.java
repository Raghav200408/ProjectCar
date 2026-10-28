package com.Project.ProjectC.model;

import com.Project.ProjectC.entity.User;

import lombok.Getter;

@Getter
public class LoginResponseDTO {
    private final String token;
    private final String tokenType = "Bearer";
    private final Long userId;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String role;
    private final String status;

    public LoginResponseDTO(User user, String token) {
        this.token = token;
        userId = user.getId();
        firstName = user.getFirstName();
        lastName = user.getLastName();
        email = user.getEmail();
        phone = user.getPhone();
        role = user.getRole().getName();
        status = user.getStatus();
    }
}
