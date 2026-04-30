package io.github.artsobol.tasktimetrackerapi.feature.user.entity;

import java.time.Instant;
import java.util.Objects;

public class User {

    private Long id;

    private String username;

    private String email;

    private String passwordHash;

    private Role role;

    private boolean isActive = true;

    private Instant createdAt;

    private Instant updatedAt;

    protected User() {}

    public static User create(String username, String email, String passwordHash) {
        User entity = new User();
        entity.changeUsername(username);
        entity.changeEmail(email);
        entity.changePasswordHash(passwordHash);
        entity.changeRole(Role.USER);

        return entity;
    }

    public void changeUsername(String username) {
        String normalizedUsername = Objects.requireNonNull(username, "username must not be null").strip();
        if (normalizedUsername.isEmpty()) {
            throw new IllegalArgumentException("username must not be blank");
        }
        this.username = normalizedUsername;
    }

    public void changeEmail(String email) {
        String normalizedEmail = Objects.requireNonNull(email, "email must not be null").strip().toLowerCase();
        if (normalizedEmail.isEmpty()) {
            throw new IllegalArgumentException("email must not be blank");
        }
        this.email = normalizedEmail;
    }

    public void changePasswordHash(String passwordHash) {
        String normalizedPasswordHash = Objects.requireNonNull(passwordHash, "password hash must not be null").strip();
        if (normalizedPasswordHash.isEmpty()) {
            throw new IllegalArgumentException("password hash must not be blank");
        }
        this.passwordHash = normalizedPasswordHash;
    }

    public void changeRole(Role role) {
        Objects.requireNonNull(role, "Role must not be null");
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    void setId(Long id) { this.id = id; }
    void setUsername(String username) { this.username = username; }
    void setEmail(String email) { this.email = email; }
    void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    void setRole(Role role) { this.role = role; }
    void setActive(boolean active) { isActive = active; }
    void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
