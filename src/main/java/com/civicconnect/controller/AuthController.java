package com.civicconnect.controller;

import com.civicconnect.model.User;
import com.civicconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> loginOrRegister(@RequestBody Map<String, String> requestBody) {
        try {
            String email    = requestBody.get("email");
            String password = requestBody.get("password");
            String action   = requestBody.get("action");
            String role     = requestBody.get("role");

            System.out.println("📥 Auth Event: " + action + " - " + email);

            if (email == null || password == null || action == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "email, password and action are required");
                return ResponseEntity.badRequest().body(error);
            }

            // 1. Check if user is blocked
            Optional<User> existingUserOpt = userRepository.findFirstByEmailOrderByCreatedAtDesc(email);
            if (existingUserOpt.isPresent() && existingUserOpt.get().isBlocked()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Your account has been terminated/blocked by Administrative Authority.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
            }

            // 2. Master Admin Bypass Check
            String normalizedEmail = email.toLowerCase();
            if ("akashrao4887@gmail.com".equals(normalizedEmail) && "123".equals(password)) {
                // Upsert master user record
                User masterUser = existingUserOpt.orElse(new User());
                masterUser.setEmail(normalizedEmail);
                masterUser.setPassword(password);
                masterUser.setRole(role != null ? role : "admin");
                masterUser.setName("Master User (Akash Rao)");
                userRepository.save(masterUser);

                Map<String, Object> response = new HashMap<>();
                response.put("message", "Master Account logged in");
                Map<String, Object> userBody = new HashMap<>();
                userBody.put("id", "master-account");
                userBody.put("name", "Master User (Akash Rao)");
                userBody.put("email", normalizedEmail);
                userBody.put("role", masterUser.getRole());
                response.put("user", userBody);
                return ResponseEntity.ok(response);
            }

            if ("login".equals(action)) {
                if (!existingUserOpt.isPresent()) {
                    Map<String, String> error = new HashMap<>();
                    error.put("message", "Invalid Gmail or password");
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
                }

                User userFound = existingUserOpt.get();
                if (!userFound.getPassword().equals(password)) {
                    Map<String, String> error = new HashMap<>();
                    error.put("message", "Invalid Gmail or password");
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
                }

                Map<String, Object> response = new HashMap<>();
                response.put("message", "Login successful");

                Map<String, Object> userResp = new HashMap<>();
                userResp.put("id", userFound.getId());
                userResp.put("name", userFound.getName() != null ? userFound.getName() : "User");
                userResp.put("email", userFound.getEmail());
                userResp.put("role", userFound.getRole());
                userResp.put("district", userFound.getDistrict());
                userResp.put("location", userFound.getLocation());

                response.put("user", userResp);
                return ResponseEntity.ok(response);

            } else {
                // REGISTER FLOW — build entity from request fields
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setPassword(password);
                newUser.setRole(role != null ? role : "citizen");
                newUser.setName(requestBody.get("name"));
                newUser.setNumber(requestBody.get("number"));
                newUser.setLocation(requestBody.get("location"));
                newUser.setPincode(requestBody.get("pincode"));
                newUser.setDistrict(requestBody.get("district"));
                newUser.setServiceSector(requestBody.get("serviceSector"));
                newUser.setOtherServiceSector(requestBody.get("otherServiceSector"));
                newUser.setOfficialEmail(requestBody.get("officialEmail"));
                newUser.setPosition(requestBody.get("position"));

                User savedUser = userRepository.save(newUser);

                Map<String, Object> response = new HashMap<>();
                response.put("message", "Registration successful");

                Map<String, Object> userResp = new HashMap<>();
                userResp.put("id", savedUser.getId());
                userResp.put("name", savedUser.getName());
                userResp.put("email", savedUser.getEmail());
                userResp.put("role", savedUser.getRole());

                response.put("user", userResp);
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Map<String, String> error = new HashMap<>();
            error.put("message", "Server error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
