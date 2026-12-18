package com.example.core_ledger.auth.models;


import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@NoArgsConstructor
public class RegistrationRequestDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotNull(message = "OTP code is required")
    @Size(min = 6,max = 6,message = "otp code must be 6 digits")
    private Integer otpCode;

    @NotBlank(message = "Password is required")
    @Size(min = 12, max = 128,
            message = "Password must be between 12 and 128 characters")
    private String password;

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50,
            message = "First name must be between 2 and 50 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50,
            message = "Last name must be between 2 and 50 characters")
    private String lastName;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Address is required")
    @Size(min=2,max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @NotBlank(message = "Verification token is required")
    private String verificationToken;
}
