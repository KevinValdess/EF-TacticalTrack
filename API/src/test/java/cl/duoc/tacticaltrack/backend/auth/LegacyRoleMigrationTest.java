package cl.duoc.tacticaltrack.backend.auth;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:legacy_roles",
    "spring.sql.init.mode=always",
    "spring.sql.init.schema-locations=classpath:legacy-users.sql",
    "spring.jpa.hibernate.ddl-auto=update",
    "users.bootstrap.enabled=false",
    "push.enabled=false"
})
class LegacyRoleMigrationTest {
    @Autowired AppUserRepository accounts;
    @Autowired UserService users;

    @Test void preservesExistingAccountAndAcceptsBothNewRoles() {
        var original = accounts.findByEmailIgnoreCase("anterior@example.com").orElseThrow();
        assertEquals("hash-anterior", original.getPasswordHash());
        assertEquals(UserRole.OPERARIO, original.getRole());
        for (UserRole role : java.util.List.of(UserRole.ADMINISTRADOR, UserRole.AUDITOR)) {
            var created = users.create(new CreateUserRequest(role.name()+"@example.com",role.name(),"Prueba123",role,null));
            assertEquals(role, users.get(created.id()).role());
        }
    }
}
