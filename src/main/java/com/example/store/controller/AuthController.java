package com.example.store.controller;

import com.example.store.dto.*;
import com.example.store.model.Session;
import com.example.store.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        Session s = authService.login(req.email(), req.password());
        return ResponseEntity.ok(new LoginResponse(s.getId(), s.getExpiresAt().toString()));
    }
}
