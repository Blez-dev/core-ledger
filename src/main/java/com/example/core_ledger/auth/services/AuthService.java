package com.example.core_ledger.auth.services;


import com.example.core_ledger.auth.entities.Users;
import com.example.core_ledger.auth.repositories.AuthRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    public AuthService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    private final AuthRepository authRepository;

    public Optional<Users> loadUser(String userId){
        return  authRepository.findByUserId(userId);
    }
}
