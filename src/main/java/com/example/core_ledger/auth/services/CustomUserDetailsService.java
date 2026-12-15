package com.example.core_ledger.auth.services;

import com.example.core_ledger.auth.entities.Users;
import com.example.core_ledger.auth.models.UserPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class CustomUserDetailsService implements UserDetailsService {

private  final AuthService authService;

    public CustomUserDetailsService(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Users> users= authService.loadUser(username);
        if(users.isEmpty()){
            throw new UsernameNotFoundException("Bad credentials");
        }

        return new UserPrincipal(users.get());
    }
}
