package com.example.core_ledger.auth.repositories;


import com.example.core_ledger.auth.entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<Users,String> {


    Optional<Users> findByUserId(String userId);

    Optional<Users> findByEmail(String email);
}
