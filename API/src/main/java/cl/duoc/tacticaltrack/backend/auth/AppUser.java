package cl.duoc.tacticaltrack.backend.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(
    name = "app_users",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_app_users_email",
        columnNames = "email"
    )
)

public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "recovery_hash")
    String recoveryHash;

    @Enumerated(EnumType.STRING)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "supervisor_id", length = 50)
    private String supervisorId;

    protected AppUser() {
        // Constructor requerido por JPA.
    }

    public AppUser(
            String email,
            String name,
            String passwordHash,
            UserRole role,
            String supervisorId
    ) {
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.name = name.trim();
        this.passwordHash = passwordHash;
        this.role = role;
        this.supervisorId = supervisorId;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    @JsonIgnore
    public String getPasswordHash() {
        return passwordHash;
    }

    void assignRole(UserRole role, String supervisorId) {
        this.role = role;
        this.supervisorId = supervisorId;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public void changeName(String name) {
        this.name = name.trim();
    }

    public void changePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
