package cl.duoc.tacticaltrack.backend.auth;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionRepository
        extends JpaRepository<UserSession, String> {
    void deleteByUserId(Long id);
}
