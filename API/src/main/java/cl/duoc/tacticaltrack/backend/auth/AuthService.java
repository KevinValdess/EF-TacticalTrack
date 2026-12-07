package cl.duoc.tacticaltrack.backend.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final UserSessionRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();
    private final String dummyPasswordHash;

    public AuthService(
            AppUserRepository users,
            UserSessionRepository sessions,
            PasswordEncoder passwordEncoder
    ) {
        this.users = users;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;

        this.dummyPasswordHash = passwordEncoder.encode(
                "Cuenta-inexistente-de-referencia"
        );
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        AppUser user = users.findByEmailIgnoreCase(email)
                .orElse(null);

        String storedHash = user == null
                ? dummyPasswordHash
                : user.getPasswordHash();

        boolean correctPassword = false;

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length <= 72) {
            correctPassword = passwordEncoder.matches(
                    request.password(),
                    storedHash
            );
        }

        if (user == null || !correctPassword || !user.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Correo o contraseña incorrectos."
            );
        }

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        Instant expiresAt = Instant.now()
                .plus(Duration.ofHours(8));

        sessions.save(new UserSession(
                hashToken(token),
                user,
                expiresAt
        ));

        return new LoginResponse(
                token,
                "Bearer",
                expiresAt,
                UserResponse.from(user)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(String token) {
        if (token == null || token.isBlank() || token.length() > 200) {
            throw invalidSession();
        }

        UserSession session = sessions.findById(hashToken(token))
                .orElseThrow(this::invalidSession);

        if (!session.getExpiresAt().isAfter(Instant.now())
                || !session.getUser().isEnabled()) {
            throw invalidSession();
        }

        return UserResponse.from(session.getUser());
    }

    @Transactional
    public void logout(String token) {
        if (token == null || token.isBlank() || token.length() > 200) {
            throw invalidSession();
        }

        sessions.deleteById(hashToken(token));
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 no está disponible.",
                    exception
            );
        }
    }

    private ResponseStatusException invalidSession() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Sesión inválida o vencida."
        );
    }
}
