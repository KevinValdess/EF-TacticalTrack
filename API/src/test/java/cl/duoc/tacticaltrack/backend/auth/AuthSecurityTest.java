package cl.duoc.tacticaltrack.backend.auth;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:authsecurity;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "users.bootstrap.enabled=false",
        "push.enabled=false"
})
class AuthSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private FilterChainProxy springSecurityFilterChain;

    @Autowired
    private UserService users;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private UserSessionRepository sessionRepository;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        sessionRepository.deleteAll();
        userRepository.deleteAll();

        users.create(new CreateUserRequest(
                "ad@duoc.cl",
                "Kevin",
                "Prueba",
                UserRole.SUPERVISOR,
                "SUP-001"
        ));

        users.create(new CreateUserRequest(
                "op@duoc.cl",
                "Victor",
                "Prueba",
                UserRole.OPERARIO,
                null
        ));

        users.create(new CreateUserRequest("admin@duoc.cl", "Admin", "Prueba", UserRole.ADMINISTRADOR, null));
        users.create(new CreateUserRequest("auditor@duoc.cl", "Auditor", "Prueba", UserRole.AUDITOR, null));
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    @Test
    void administratorCanListUsers() throws Exception {
        mvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized());

        String token = login("admin@duoc.cl");

        mvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void operatorCannotManageUsersAndLogoutInvalidatesSession()
            throws Exception {

        String token = login("op@duoc.cl");

        mvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Victor"));

        mvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "ad@duoc.cl",
                                  "password": "incorrecta"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void auditorCanReadVisitsButCannotModifyThemOrManageUsers() throws Exception {
        String auth = "Bearer " + login("auditor@duoc.cl");
        mvc.perform(get("/api/visits").header("Authorization", auth)).andExpect(status().isOk());
        mvc.perform(delete("/api/visits/1").header("Authorization", auth)).andExpect(status().isForbidden());
        mvc.perform(patch("/api/visits/1/status").header("Authorization", auth)).andExpect(status().isForbidden());
        mvc.perform(get("/api/users").header("Authorization", auth)).andExpect(status().isForbidden());
        mvc.perform(get("/api/visits")).andExpect(status().isUnauthorized());
    }

    @Test
    void registrationProfileAndOneTimeRecoveryWorkTogether() throws Exception {
        var response = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"nuevo@example.com\",\"name\":\"Nuevo\",\"password\":\"Prueba\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse();
        String code = JsonPath.read(response.getContentAsString(), "$.code");
        String authorization = "Bearer " + login("nuevo@example.com");
        mvc.perform(put("/api/auth/me").header("Authorization", authorization)
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Nombre actualizado\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Nombre actualizado"))
                .andExpect(jsonPath("$.role").value("OPERARIO"));
        String recovery = """
                {"email":"nuevo@example.com","password":"Nueva123","code":"%s"}
                """.formatted(code);
        mvc.perform(post("/api/auth/recover").contentType(MediaType.APPLICATION_JSON).content(recovery))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/me").header("Authorization", authorization)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/recover").contentType(MediaType.APPLICATION_JSON).content(recovery))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"nuevo@example.com\",\"password\":\"Nueva123\"}")).andExpect(status().isOk());
    }

    private String login(String email) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "password": "Prueba"
                }
                """.formatted(email);

        String response = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(response, "$.accessToken");
    }
}
