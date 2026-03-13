package com.frauddetection.userservice.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserDTOs {

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "Full name is required")
        private String fullName;

        @Email(message = "Valid email is required")
        @NotBlank(message = "Email is required")
        private String email;

        @Size(min = 6, message = "Password must be at least 6 characters")
        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        private String email;

        @NotBlank(message = "Password is required")
        private String password;
    }

    @Data
    public static class AuthResponse {
        private String token;
        private String email;
        private String fullName;
        private String accountNumber;
        private Double balance;

        public AuthResponse(String token, String email, String fullName, String accountNumber, Double balance) {
            this.token = token;
            this.email = email;
            this.fullName = fullName;
            this.accountNumber = accountNumber;
            this.balance = balance;
        }
    }

    @Data
    public static class UserResponse {
        private Long id;
        private String email;
        private String fullName;
        private String accountNumber;
        private Double balance;
        private String status;
    }
}
