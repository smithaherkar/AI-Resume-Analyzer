package com.example.resumeanalyser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // --- 1. SIGN UP ENDPOINT ---
    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> signup(@RequestBody User newUser) {
        Map<String, String> response = new HashMap<>();

        // Prevent Duplicate Emails
        if (userRepository.existsByEmail(newUser.getEmail())) {
            response.put("error", "An account with this email already exists!");
            return ResponseEntity.badRequest().body(response);
        }

        // Encrypt password and force role to CANDIDATE (security measure)
        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        newUser.setRole("CANDIDATE");
        
        userRepository.save(newUser);
        
        response.put("message", "Account created successfully!");
        return ResponseEntity.ok(response);
    }

    // --- 2. LOG IN ENDPOINT ---
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String rawPassword = credentials.get("password");
        Map<String, String> response = new HashMap<>();

        Optional<User> optionalUser = userRepository.findByEmail(email);

        if (optionalUser.isPresent()) {
            User user = optionalUser.get();
            
            // Check if the typed password matches the encrypted database password
            if (passwordEncoder.matches(rawPassword, user.getPassword())) {
                response.put("message", "Login successful!");
                response.put("role", user.getRole()); // Tells frontend if they are ADMIN
                response.put("name", user.getFullName());
                response.put("email", user.getEmail());
                return ResponseEntity.ok(response);
            }
        }

        response.put("error", "Invalid email or password!");
        return ResponseEntity.status(401).body(response);
    }
}