package com.dappunq.controller;

import com.dappunq.dto.AuthResult;
import com.dappunq.dto.LoginRequestDTO;
import com.dappunq.dto.RegistrationRequestDTO;
import com.dappunq.dto.UserResponseDTO;
import com.dappunq.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthControllerRest {
    private final AuthService authService;

    public AuthControllerRest(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResult result = authService.login(request.nombre(), request.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + result.token())
                .body(result.user());
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody RegistrationRequestDTO request) {
        return ResponseEntity.ok(authService.register(request.nombre(), request.email(), request.password()));
    }
}
