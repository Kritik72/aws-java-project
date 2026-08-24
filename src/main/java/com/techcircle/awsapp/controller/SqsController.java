package com.techcircle.awsapp.controller;

import com.techcircle.awsapp.service.SqsService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Minimal endpoints proving the SQS wiring works end-to-end.
 * Replace/extend with your real functionality.
 */
@RestController
@RequestMapping("/api/messages")
public class SqsController {

    private final SqsService sqsService;

    public SqsController(SqsService sqsService) {
        this.sqsService = sqsService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> send(@RequestBody SendMessageRequestDto request) {
        String messageId = sqsService.sendMessage(request.body());
        return ResponseEntity.ok(Map.of("messageId", messageId));
    }

    @GetMapping
    public ResponseEntity<Map<String, List<String>>> receive() {
        List<String> bodies = sqsService.receiveAndDeleteMessages();
        return ResponseEntity.ok(Map.of("messages", bodies));
    }

    public record SendMessageRequestDto(@NotBlank String body) {
    }
}
