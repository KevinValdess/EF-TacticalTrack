package cl.duoc.tacticaltrack.backend.auth;

import jakarta.validation.constraints.*;

public record UpdateUserRequest(
        @NotBlank @Size(max = 100)
        String name,

        @NotNull
        Boolean enabled
) {}
