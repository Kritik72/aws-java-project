package com.techcircle.awsapp.controller;

import com.techcircle.awsapp.model.Item;
import com.techcircle.awsapp.service.DynamoDbService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Minimal endpoints proving the DynamoDB wiring works end-to-end: write an
 * item, read it back by id, list recent items, and check the table's
 * connectivity/status. Replace/extend with real business logic as you build
 * out functionality.
 */
@RestController
@RequestMapping("/api/table")
public class DynamoDbController {

    private final DynamoDbService dynamoDbService;

    public DynamoDbController(DynamoDbService dynamoDbService) {
        this.dynamoDbService = dynamoDbService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, String>> status() {
        var tableStatus = dynamoDbService.checkConnectivityAndGetStatus();
        return ResponseEntity.ok(Map.of("tableStatus", tableStatus.toString()));
    }

    @PostMapping("/items")
    public ResponseEntity<Item> putItem(@RequestBody PutItemRequestDto request) {
        Item item = dynamoDbService.putItem(request.id(), request.data());
        return ResponseEntity.ok(item);
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<Item> getItem(@PathVariable String id) {
        return dynamoDbService.getItem(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/items")
    public ResponseEntity<List<Item>> listItems() {
        return ResponseEntity.ok(dynamoDbService.listItems());
    }

    public record PutItemRequestDto(@NotBlank String id, @NotBlank String data) {
    }
}
