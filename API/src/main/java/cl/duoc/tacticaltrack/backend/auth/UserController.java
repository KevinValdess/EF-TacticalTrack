package cl.duoc.tacticaltrack.backend.auth;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<UserResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(
            @Valid @RequestBody CreateUserRequest request
    ) {
        UserResponse created = service.create(request);

        return ResponseEntity
                .created(URI.create("/api/users/" + created.id()))
                .body(created);
    }

    public record RoleChange(@jakarta.validation.constraints.NotNull UserRole role,
                             @jakarta.validation.constraints.Size(max=50) String supervisorId) {}

    @PatchMapping("/{id}/role")
    public UserResponse assign(@PathVariable Long id, @Valid @RequestBody RoleChange change,
            @org.springframework.security.core.annotation.AuthenticationPrincipal UserResponse current) {
        protectSelf(id, current);
        return service.assign(id, change.role(), change.supervisorId());
    }

    private void protectSelf(Long id, UserResponse current) {
        if (id.equals(current.id())) throw new org.springframework.web.server.ResponseStatusException(
            org.springframework.http.HttpStatus.CONFLICT, "Usa otra cuenta administradora para modificar tus permisos.");
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal UserResponse current
    ) {
        if (!request.enabled()) protectSelf(id, current);
        return service.update(id, request);
    }
}
