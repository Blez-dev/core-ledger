package com.example.core_ledger.auth.models;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RegistrationResponseDto {
    private String userId;
    private String customerId;
    private String email;
    private boolean isVerified;
}
