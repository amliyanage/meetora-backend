package com.meetora.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterRequest {
    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Username name is required")
    private String username;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password name is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private String profileImageUrl;

    @NotNull(message = "Birthday is required")
    private LocalDate birthDay;

    @NotBlank(message = "Gender is required")
    private String gender;
}
