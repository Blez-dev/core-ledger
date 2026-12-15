package com.example.core_ledger.transaction.entities;


import com.example.core_ledger.customers.entities.Customers;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.time.Instant;

@Entity
@Table(name = "transaction_credentials")
@Data
@NoArgsConstructor
public class TransactionCredentials {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "credential_id", nullable = false)
    private String credentialId;

    @Column(name = "payment_pin_hash", nullable = false)
    private String paymentPinHash;

    @Column(name = "set_at", nullable = false)
    private Instant setAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts = 0;

    @Column(name = "locked_until")
    private Instant lockedUntil;


    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "customer_id",
            nullable = false,
            unique = true
    )
    private Customers customer;
}
