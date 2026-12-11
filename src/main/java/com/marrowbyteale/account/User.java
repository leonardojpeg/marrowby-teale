package com.marrowbyteale.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * A login (design §4.3): one entity with a role instead of Player/Admin subclasses, because an admin can change a
 * user's role and JPA cannot change the class of a stored row. Game state lives in {@code PlayerProfile}.
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 20)
    private String username;

    @Column(name = "username_key", nullable = false, length = 20)
    private String usernameKey;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 16)
    private Role role;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @Column(name = "age_confirmed_at")
    private Instant ageConfirmedAt;

    @Column(name = "terms_accepted_at")
    private Instant termsAcceptedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    private User(String email, String username, String passwordHash, Role role, Instant now) {
        this.email = normaliseEmail(email);
        this.username = username;
        this.usernameKey = usernameKey(username);
        this.passwordHash = passwordHash;
        this.role = role;
        this.enabled = true;
        this.mustChangePassword = false;
        this.createdAt = now;
    }

    /** A self-registered player who confirmed age and terms (Requirement 2.17). */
    public static User registeredPlayer(String email, String username, String passwordHash, Instant now) {
        User user = new User(email, username, passwordHash, Role.PLAYER, now);
        user.ageConfirmedAt = now;
        user.termsAcceptedAt = now;
        return user;
    }

    /** An admin created by seeding or configuration, never by a public request (Requirement 2.10). */
    public static User admin(String email, String username, String passwordHash, Instant now) {
        return new User(email, username, passwordHash, Role.ADMIN, now);
    }

    public static String normaliseEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    public static String usernameKey(String username) {
        return username.toLowerCase(Locale.ROOT);
    }
}
