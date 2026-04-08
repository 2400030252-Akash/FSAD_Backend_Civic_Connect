package com.civicconnect.controller;

import com.civicconnect.model.Message;
import com.civicconnect.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discussions")
public class DiscussionController {

    @Autowired
    private MessageRepository messageRepository;

    @GetMapping("/{issueId}")
    public ResponseEntity<?> getMessages(@PathVariable String issueId) {
        try {
            List<Message> messages = messageRepository.findByIssueIdOrderByCreatedAtAsc(issueId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to fetch messages");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @PostMapping
    public ResponseEntity<?> createMessage(@RequestBody Message message) {
        try {
            System.out.println("💬 New message attempt: " + message);
            if (message.getIssueId() == null || message.getUserId() == null ||
                message.getUserName() == null || message.getUserRole() == null ||
                message.getContent() == null) {
                System.out.println("⚠️ Missing fields in message");
                Map<String, String> error = new HashMap<>();
                error.put("message", "All fields are required");
                return ResponseEntity.badRequest().body(error);
            }

            Message savedMessage = messageRepository.save(message);
            System.out.println("✅ Message saved to DB");
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMessage);
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("❌ Failed to save message");
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to send message");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
