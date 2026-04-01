package com.example.AI.Resume.Analyzer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Allows your frontend to connect without CORS errors
public class AuthController { // <--- ADDED OPENING BRACE HERE

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> loginUser(@RequestBody User loginRequest) {
        Map<String, String> response = new HashMap<>();
        String phone = loginRequest.getPhone();
        String name = loginRequest.getName(); // Grab the name sent from the frontend

        if (phone != null && !phone.trim().isEmpty()) {
            Optional<User> existingUser = userRepository.findByPhone(phone);
            
            if (existingUser.isEmpty()) {
                User newUser = new User();
                newUser.setPhone(phone);
                newUser.setName(name); // Save their name to the database!
                newUser.setLoginMethod("PHONE"); 
                
                userRepository.save(newUser);
            }
            
            // This is the only message the frontend will ever see now:
            response.put("message", "Logged in successfully!");
            return ResponseEntity.ok(response);
        }

        response.put("error", "Please provide a valid phone number.");
        return ResponseEntity.badRequest().body(response);
    }
} 