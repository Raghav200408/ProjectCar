package com.Project.ProjectC.model;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {
    @NotBlank
    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 320)
    private String email;

    @Pattern(regexp = "^[0-9]{10}$", message = "Enter a 10-digit phone number without country code")
    private String phone;

    @Size(min = 8, max = 72)
    private String password;

    @Pattern(
            regexp = "active|inactive|suspended",
            message = "Status must be active, inactive, or suspended")
    private String status;

    @AssertTrue(message = "Password must not exceed 72 UTF-8 bytes")
    public boolean isPasswordWithinByteLimit() {
        return password == null
                || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72;
    }
}
