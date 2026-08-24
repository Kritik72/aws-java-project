package com.techcircle.awsapp.controller;

import com.techcircle.awsapp.service.SnsService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Minimal endpoint proving the SNS wiring works end-to-end.
 * Replace/extend with your real functionality.
 */
@RestController
@RequestMapping("/api/notifications")
public class SnsController {

    private final SnsService snsService;

    public SnsController(SnsService snsService) {
        this.snsService = snsService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> publish(@RequestBody PublishRequestDto request) {
        String messageId = snsService.publish(request.message());
        return ResponseEntity.ok(Map.of("messageId", messageId));
    }

    public record PublishRequestDto(@NotBlank String message) {
    }
}
