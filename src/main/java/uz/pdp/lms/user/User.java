package uz.pdp.lms.user;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String login;

    /** Faqat BCrypt hash. Ochiq parol hech qayerda saqlanmaydi. */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected User() {
        // JPA uchun
    }

    public User(String login, String passwordHash, String fullName, Role role) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getLogin() { return login; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    /** Parol hash'i toString/log orqali chiqib ketmasligi uchun faqat xavfsiz maydonlar. */
    @Override
    public String toString() {
        return "User{id=" + id + ", login='" + login + "', role=" + role + "}";
    }
}
