package com.example.resumeanalyser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        Optional<User> existingAdmin = userRepository.findByEmail("admin@ats.com");
        
        if (existingAdmin.isPresent()) {
            // If admin exists, force update the password to whatever you want!
            User admin = existingAdmin.get();
            admin.setPassword(passwordEncoder.encode("Smith@1234")); 
            userRepository.save(admin);
            System.out.println("✅ Admin password updated successfully!");
        } else {
            // If admin doesn't exist, create it
            User admin = new User(
                "System Administrator", 
                "admin@ats.com", 
                passwordEncoder.encode("Smith@1234"), 
                "ADMIN"
            );
            userRepository.save(admin);
            System.out.println("✅ Master ADMIN account created!");
        }
    }
}