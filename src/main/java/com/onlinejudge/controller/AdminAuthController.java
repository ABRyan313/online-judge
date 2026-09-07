package com.onlinejudge.controller;

import com.onlinejudge.dto.auth.AuthResponse;
import com.onlinejudge.dto.auth.LoginRequest;
import com.onlinejudge.service.AdminAuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller responsible for administrator authentication.
 *
 * <p>Provides endpoints for administrators to authenticate using their
 * credentials and obtain a JWT authentication token.</p>
 */
@Tag(name = "Admin Authentication", description = "Authentication APIs for administrators")
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    @Operation(summary = "Admin login") 
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(adminAuthService.login(request));
    }
}
