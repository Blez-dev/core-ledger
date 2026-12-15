package com.example.core_ledger.common.otp.entities;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "otp_tokens")
@Data
@NoArgsConstructor
public class OtpTokens {
    @Id
    private String otpId;
    @Column(name = "created_at")
    private Instant createdAt;
    private String email;
    private boolean isValid;
    private Instant expiration;
    private boolean verified;
    @Column(name = "otp_hash")
    private String otpHash;
    private  int attempts;
    @Enumerated(EnumType.STRING)
    @Column(name = "otp_purpose")
    private OtpPurpose otpPurpose;
    public enum OtpPurpose{
        REGISTRATION,
        PASSWORD_RESET,
        PIN_RESET
    }
}
