package com.plataforma.users.infrastructure.api;

import com.plataforma.users.application.usecase.UserUseCase;
import com.plataforma.users.domain.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserUseCase userUseCase;

    public UserController(UserUseCase userUseCase) {
        this.userUseCase = userUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        User user = userUseCase.register(request.name(), request.email(), request.password());
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id) {
        User user = userUseCase.findById(id);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping("/by-email")
    public ResponseEntity<UserResponse> getByEmail(@RequestParam String email) {
        User user = userUseCase.findByEmail(email);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    // DTOs as records
    public record RegisterRequest(String name, String email, String password) {}

    public record UserResponse(UUID id, String name, String email, String role) {
        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole().name());
        }
    }
}
