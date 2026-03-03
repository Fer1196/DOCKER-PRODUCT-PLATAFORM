package com.plataforma.users.infrastructure.api;

import com.plataforma.users.application.usecase.UserUseCase;
import com.plataforma.users.domain.model.User;
import com.plataforma.users.infrastructure.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserUseCase userUseCase;

    public AuthController(AuthenticationManager authManager, JwtService jwtService, UserUseCase userUseCase) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.userUseCase = userUseCase;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        User user = userUseCase.findByEmail(request.email());
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return ResponseEntity.ok(new TokenResponse(token));
    }

    public record LoginRequest(String email, String password) {}
    public record TokenResponse(String token) {}
}
