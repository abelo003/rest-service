package com.wizeline.core;

// 1. Dependencia (incluida en spring-boot-starter-web)
// spring-boot-starter-validation

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record CreateUserRequest (
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100) String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format") String email,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Min 8 characters")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d).+$",
                message = "Must contain uppercase and number") String password,

        @NotNull String role){
}

