package com.plataforma.users.infrastructure.persistence;

import com.plataforma.users.domain.model.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private User.Role role;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public static UserEntity fromDomain(User user) {
        UserEntity entity = new UserEntity();
        entity.id = user.getId();
        entity.name = user.getName();
        entity.email = user.getEmail();
        entity.password = user.getPassword();
        entity.role = user.getRole();
        entity.createdAt = user.getCreatedAt();
        return entity;
    }

    public User toDomain() {
        return new User(id, name, email, password, role, createdAt);
    }

    // Getters & Setters
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public User.Role getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
