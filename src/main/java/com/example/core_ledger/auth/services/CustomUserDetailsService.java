package com.example.core_ledger.auth.services;

import com.example.core_ledger.auth.entities.Users;
import com.example.core_ledger.auth.models.UserPrincipal;
import com.example.core_ledger.auth.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class CustomUserDetailsService implements UserDetailsService {

private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Users> users= userRepository.findByUserId(username);
        if(users.isEmpty()){
            throw new UsernameNotFoundException("Bad credentials");
        }

        return new UserPrincipal(users.get());
    }
}
