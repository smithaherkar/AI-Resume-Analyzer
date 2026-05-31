package com.example.resumeanalyser;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // This allows us to search MySQL to see if an email already exists
    Optional<User> findByEmail(String email);
    
    // Checks if the email is already taken before signing up
    boolean existsByEmail(String email);
}