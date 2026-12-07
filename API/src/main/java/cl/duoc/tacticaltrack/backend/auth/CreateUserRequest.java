package cl.duoc.tacticaltrack.backend.auth;

import jakarta.validation.constraints.*;

public record CreateUserRequest(
        @NotBlank @Email @Size(max = 150)
        String email,

        @NotBlank @Size(max = 100)
        String name,

        @NotBlank @Size(min = 6, max = 72)
        String password,

        @NotNull
        UserRole role,

        @Size(max = 50)
        String supervisorId
) {}
