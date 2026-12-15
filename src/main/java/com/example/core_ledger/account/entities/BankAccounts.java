package com.example.core_ledger.account.entities;


import ch.qos.logback.core.status.InfoStatus;
import com.example.core_ledger.customers.entities.Customers;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "bank_accounts")
public class BankAccounts {
    @Id
    @Column(name = "account_id")
    private  String accountId;
    @ManyToOne
    private Customers customers;
    @Column(name = "account_number")
    private String accountNumber;
    private  Currency currency;
    private Status status;
    @Column(name = "created_at")
    private Instant createdAt;

    public enum AccountType{
       CURRENT,SAVINGS
    }
    public  enum Currency{
        USD,NGN
    }
    public enum Status{
        ACTIVE,FROZEN,CLOSED
    }
}
