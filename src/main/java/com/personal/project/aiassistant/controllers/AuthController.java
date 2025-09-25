package com.personal.project.aiassistant.controllers;

import com.personal.project.aiassistant.dto.requests.AuthenticationDTO;
import com.personal.project.aiassistant.dto.requests.UserDTO;
import com.personal.project.aiassistant.dto.responses.JwtResponse;
import com.personal.project.aiassistant.models.User;
import com.personal.project.aiassistant.security.jwt.JwtUtil;
import com.personal.project.aiassistant.services.ConverterService;
import com.personal.project.aiassistant.services.RegistrationService;
import com.personal.project.aiassistant.util.validators.UserValidator;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserValidator userValidator;
    private final RegistrationService registrationService;
    private final JwtUtil jwtUtil;
    private final ConverterService converterService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public AuthController(UserValidator userValidator, RegistrationService registrationService, JwtUtil jwtUtil, ConverterService converterService, AuthenticationManager authenticationManager) {
        this.userValidator = userValidator;
        this.registrationService = registrationService;
        this.jwtUtil = jwtUtil;
        this.converterService = converterService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Регистрация нового пользователя
     * POST /api/v1/auth/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<JwtResponse> performRegistration(@RequestBody @Valid UserDTO userDTO) {
        log.info("Registration attempt for username: {}", userDTO.getUsername());

        User user = converterService.mapToUser(userDTO);
        userValidator.validateAndThrow(user);
        registrationService.register(user);

        String token = jwtUtil.generateToken(user.getUsername());
        long expiresIn = jwtUtil.getExpirationTime();

        log.info("User registered successfully: {}", user.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new JwtResponse(token, expiresIn, user.getUsername()));
    }

    /**
     * Вход в существующий аккаунт
     * POST /api/v1/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> performLogin(@RequestBody @Valid AuthenticationDTO authenticationDTO) {
        log.info("Login attempt for username: {}", authenticationDTO.getUsername());

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                authenticationDTO.getUsername(),
                authenticationDTO.getPassword()));

        String token = jwtUtil.generateToken(authenticationDTO.getUsername());
        long expiresIn = jwtUtil.getExpirationTime();

        log.info("User logged in successfully: {}", authenticationDTO.getUsername());
        return ResponseEntity.ok(new JwtResponse(token, expiresIn, authenticationDTO.getUsername()));
    }
    /**
     * Проверка работоспособности сервиса
     * GET /api/v1/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Auth service is running");
    }
}
