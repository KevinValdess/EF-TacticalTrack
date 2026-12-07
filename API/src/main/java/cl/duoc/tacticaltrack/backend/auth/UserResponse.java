package cl.duoc.tacticaltrack.backend.auth;

public record UserResponse(
        Long id,
        String email,
        String name,
        UserRole role,
        boolean enabled,
        String supervisorId
) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.isEnabled(),
                user.getSupervisorId()
        );
    }
}
