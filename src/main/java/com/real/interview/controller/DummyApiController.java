package com.real.interview.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Dummy API Controller for testing job execution
 * This endpoint can be used as the target API in job creation
 */
@RestController
@RequestMapping("/fam/dummy")
public class DummyApiController {

    private static final Logger logger = LoggerFactory.getLogger(DummyApiController.class);

    /**
     * Dummy POST endpoint to simulate an API call
     * Used for testing job execution flow
     */
    @PostMapping("/api3")
    public ResponseEntity<Map<String, Object>> dummyPost(@RequestBody(required = false) String requestBody,
            @RequestHeader(value = "Content-Type", required = false) String contentType) {
        logger.info("Dummy API called with body: {}", requestBody);
        logger.info("Content-Type: {}", contentType);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Dummy API executed successfully");
        response.put("received_body", requestBody);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/api4")
    public ResponseEntity<Map<String, Object>> dummyPost1(@RequestBody(required = false) String requestBody,
                                                         @RequestHeader(value = "Content-Type", required = false) String contentType) {
        logger.info("Dummy API called with body: {}", requestBody);
        logger.info("Content-Type: {}", contentType);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Dummy API1 executed successfully");
        response.put("received_body", requestBody);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    /**
     * Dummy GET endpoint
     */
    @GetMapping("/api")
    public ResponseEntity<Map<String, Object>> dummyGet(@RequestParam(required = false) String param) {
        logger.info("Dummy GET API called with param: {}", param);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Dummy GET API executed successfully");
        response.put("received_param", param);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api1")
    public ResponseEntity<Map<String, Object>> dummyGet1(@RequestParam(required = false) String param) {
        logger.info("Dummy GET API called with param: {}", param);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Dummy GET API1 executed successfully");
        response.put("received_param", param);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api2")
    public ResponseEntity<Map<String, Object>> dummyGet2(@RequestParam(required = false) String param) {
        logger.info("Dummy GET API called with param: {}", param);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Dummy GET API2 executed successfully");
        response.put("received_param", param);
        response.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.ok(response);
    }
}
