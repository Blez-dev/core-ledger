package com.example.core_ledger.auth.services;


import com.example.core_ledger.auth.entities.Users;
import com.example.core_ledger.auth.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private final UserRepository userRepository;




    public Optional<Users> findByEmail(String email) {
        return  userRepository.findByEmail(email);
    }

    public void saveUser(Users users) {
        userRepository.save(users);
    }
}
