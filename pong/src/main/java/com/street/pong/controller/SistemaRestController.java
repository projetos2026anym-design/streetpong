package com.street.pong.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SistemaRestController {

    @Value("${app.version:1.0.0}")
    private String version;

    @GetMapping("/version")
    public ResponseEntity<String> version() {
        return ResponseEntity.ok(version);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("UP");
    }

    @GetMapping("/error")
    public ResponseEntity<String> error() {
        return ResponseEntity.ok("error");
    }
}
