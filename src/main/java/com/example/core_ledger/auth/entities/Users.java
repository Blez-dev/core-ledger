package com.example.core_ledger.auth.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Users {
    @Column(name = "user_id",unique = true,nullable = false)
    @Id
    private String userId;
    @Column(name = "email",unique = true,nullable = false)
    private String email;
    @Column(name = "password_hash")
    private String passwordHash;
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Role role;
    @Column(name = "enabled")
    private boolean enabled;
    @Column(name = "created_at")
    private Instant createdAt;


    public  enum Role{
        USER,ADMIN
    }
}
