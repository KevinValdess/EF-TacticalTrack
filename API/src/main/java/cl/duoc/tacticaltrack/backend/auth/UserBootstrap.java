package cl.duoc.tacticaltrack.backend.auth;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "users.bootstrap.enabled",
        havingValue = "true"
)
public class UserBootstrap implements ApplicationRunner {

    private final AppUserRepository repository;
    private final UserService service;
    private final String password;

    public UserBootstrap(
            AppUserRepository repository,
            UserService service,
            @Value("${users.bootstrap.password:}") String password
    ) {
        this.repository = repository;
        this.service = service;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (password.isBlank()
                || password.length() < 6
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "Configura una contraseña inicial de al menos "
                    + "6 caracteres y como máximo 72 bytes."
            );
        }

        createIfMissing(
                "ad@duoc.cl",
                "Kevin",
                UserRole.SUPERVISOR,
                "SUP-001"
        );

        createIfMissing("admin@duoc.cl", "Administración", UserRole.ADMINISTRADOR, null);
        createIfMissing("auditor@duoc.cl", "Auditoría", UserRole.AUDITOR, null);

        createIfMissing(
                "op@duoc.cl",
                "Victor",
                UserRole.OPERARIO,
                null
        );
    }

    private void createIfMissing(
            String email,
            String name,
            UserRole role,
            String supervisorId
    ) {
        if (!repository.existsByEmailIgnoreCase(email)) {
            service.create(new CreateUserRequest(
                    email,
                    name,
                    password,
                    role,
                    supervisorId
            ));
        }
    }
}
