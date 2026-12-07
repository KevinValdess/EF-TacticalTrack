package cl.duoc.tacticaltrack.backend.auth;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UserSessionRepository sessions;

    public UserService(
            AppUserRepository repository,
            PasswordEncoder passwordEncoder, UserSessionRepository sessions
    ) {
        this.repository = repository;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return repository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un usuario con ese correo."
            );
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña supera el máximo de 72 bytes."
            );
        }

        String supervisorId = request.supervisorId() == null
                ? null
                : request.supervisorId().trim();

        if (request.role() == UserRole.SUPERVISOR) {
            if (supervisorId == null || supervisorId.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "El supervisor necesita un supervisorId."
                );
            }
        } else {
            if (supervisorId != null && !supervisorId.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Un operario no debe tener supervisorId."
                );
            }
            supervisorId = null;
        }

        AppUser user = new AppUser(
                email,
                request.name(),
                passwordEncoder.encode(request.password()),
                request.role(),
                supervisorId
        );

        try {
            return UserResponse.from(repository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se pudo crear el usuario por un conflicto de datos."
            );
        }
    }

    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        AppUser user = findUser(id);
        user.changeName(request.name());
        user.setEnabled(request.enabled());
        if (!request.enabled()) sessions.deleteByUserId(id);

        return UserResponse.from(repository.save(user));
    }

    @Transactional
    public UserResponse assign(Long id, UserRole role, String supervisorId) {
        String code = supervisorId == null ? "" : supervisorId.trim();
        if ((role == UserRole.SUPERVISOR) != !code.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código de supervisor corresponde solo a supervisores.");
        }
        AppUser user = findUser(id);
        user.assignRole(role, code.isEmpty() ? null : code);
        sessions.deleteByUserId(id);
        return UserResponse.from(user);
    }

    private AppUser findUser(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado."
                ));
    }
}
