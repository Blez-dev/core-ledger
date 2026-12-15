package com.example.core_ledger.common.otp.models;


import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class OtpResponseDto {
    private String verificationCode;
}
