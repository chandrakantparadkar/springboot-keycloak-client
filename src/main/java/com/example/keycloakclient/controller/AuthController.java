
package com.example.keycloakclient.controller;

import com.example.keycloakclient.dto.AuthRequest;
import com.example.keycloakclient.service.KeycloakAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.text.ParseException;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final KeycloakAuthService authService;

    public AuthController(KeycloakAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/{realm}")
    public ResponseEntity<Map<String, Object>> authenticate(@PathVariable String realm,
                                                            @Valid @RequestBody AuthRequest request) throws ParseException {
        Map<String, Object> claims = authService.authenticate(realm, request);
        return ResponseEntity.ok(claims);
    }
}
