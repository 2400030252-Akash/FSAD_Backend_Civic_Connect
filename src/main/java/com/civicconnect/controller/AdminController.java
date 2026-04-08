package com.civicconnect.controller;

import com.civicconnect.model.User;
import com.civicconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        try {
            List<User> users = userRepository.findAllByOrderByCreatedAtDesc();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to fetch users");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/warn")
    public ResponseEntity<?> warnUser(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            Optional<User> userOpt = userRepository.findFirstByEmailOrderByCreatedAtDesc(email);
            if (!userOpt.isPresent()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            User user = userOpt.get();
            user.setWarningsCount(user.getWarningsCount() + 1);
            if (user.getWarningsCount() >= 3) {
                user.setBlocked(true);
            }
            User savedUser = userRepository.save(user);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Warning issued");
            response.put("user", savedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to issue warning");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping("/toggle-block")
    public ResponseEntity<?> toggleBlock(@RequestBody Map<String, Object> body) {
        try {
            String email = (String) body.get("email");
            Boolean status = (Boolean) body.get("status");
            Optional<User> userOpt = userRepository.findFirstByEmailOrderByCreatedAtDesc(email);
            if (!userOpt.isPresent()) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            User user = userOpt.get();
            if (status != null) {
                user.setBlocked(status);
                if (!status) {
                    user.setWarningsCount(0);
                }
            }
            User savedUser = userRepository.save(user);

            Map<String, Object> response = new HashMap<>();
            response.put("message", (status != null && status) ? "User blocked" : "User unblocked");
            response.put("user", savedUser);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to toggle block status");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
