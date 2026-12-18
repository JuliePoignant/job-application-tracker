package fr.julie;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected AppUser() {
    }

    public AppUser(String username, String passwordHash, Role role) {
        this.username = Objects.requireNonNull(username, "Veuillez choisir un nom");
        this.passwordHash = Objects.requireNonNull(passwordHash, "Le mot de passe ne peut pas être vide");
        this.role = Objects.requireNonNull(role, "Veuillez choisir un role");
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }
}
