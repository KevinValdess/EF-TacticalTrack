package cl.duoc.tacticaltrack.backend.auth;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@Transactional
public class AccountController {
    private final UserService users;
    private final AppUserRepository accounts;
    private final UserSessionRepository sessions;
    private final PasswordEncoder encoder;
    private final EntityManager entities;

    public AccountController(UserService users, AppUserRepository accounts, UserSessionRepository sessions,
                             PasswordEncoder encoder, EntityManager entities) {
        this.users = users;
        this.accounts = accounts;
        this.sessions = sessions;
        this.encoder = encoder;
        this.entities = entities;
    }

    public record Registration(@NotBlank @Email @Size(max=150) String email,
        @NotBlank @Size(max=100) String name, @NotBlank @Size(min=6,max=72) String password) {}
    public record Recovery(@NotBlank @Email String email, @NotBlank @Size(max=64) String code,
        @NotBlank @Size(min=6,max=72) String password) {}
    public record Profile(@NotBlank @Size(max=100) String name) {}
    public record RecoveryCode(String code) {}

    private RecoveryCode issue(AppUser user) {
        String code = UUID.randomUUID().toString();
        user.recoveryHash = encoder.encode(code);
        return new RecoveryCode(code);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RecoveryCode register(@Valid @RequestBody Registration request) {
        if (java.util.Set.of("op@duoc.cl", "ad@duoc.cl", "admin@duoc.cl", "auditor@duoc.cl")
                .contains(request.email().trim().toLowerCase(java.util.Locale.ROOT))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Correo reservado para una cuenta del equipo.");
        }
        UserResponse user = users.create(new CreateUserRequest(request.email(), request.name(),
            request.password(), UserRole.OPERARIO, null));
        return issue(entities.find(AppUser.class, user.id()));
    }

    @PostMapping("/me/recovery-code")
    public RecoveryCode rotate(@AuthenticationPrincipal UserResponse current) {
        return issue(entities.find(AppUser.class, current.id(), LockModeType.PESSIMISTIC_WRITE));
    }

    @PutMapping("/me")
    public UserResponse profile(@AuthenticationPrincipal UserResponse current, @Valid @RequestBody Profile request) {
        AppUser user = entities.find(AppUser.class, current.id(), LockModeType.PESSIMISTIC_WRITE);
        user.changeName(request.name());
        return UserResponse.from(user);
    }

    @PostMapping("/recover")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recover(@Valid @RequestBody Recovery request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña supera 72 bytes.");
        }
        var rejected = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos de recuperación inválidos.");
        AppUser user = accounts.findByEmailIgnoreCase(request.email().trim()).orElseThrow(() -> rejected);
        entities.refresh(user, LockModeType.PESSIMISTIC_WRITE);
        if (!user.isEnabled() || user.recoveryHash == null || !encoder.matches(request.code(), user.recoveryHash)) {
            throw rejected;
        }
        user.changePasswordHash(encoder.encode(request.password()));
        user.recoveryHash = null;
        sessions.deleteByUserId(user.getId());
    }
}
