package com.example.core_ledger.customers.entities;


import com.example.core_ledger.auth.entities.Users;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
public class Customers {
    @OneToOne
    private  Users users;
    @Id
    @Column(name = "customer_id")
    private String customerId;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    @Column(name = "email")
    private String email;
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    @Column(name = "address")
    private String address;
    @Column(name = "created_at")
    private Instant createdAt;
}
