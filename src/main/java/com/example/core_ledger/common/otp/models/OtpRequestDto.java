package com.example.core_ledger.common.otp.models;


import lombok.Data;

@Data
public class OtpRequestDto {
    private String otpPurpose;
    private String email;
}
