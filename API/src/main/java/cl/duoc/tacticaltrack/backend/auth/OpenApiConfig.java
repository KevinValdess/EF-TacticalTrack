package cl.duoc.tacticaltrack.backend.auth;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tacticalTrackOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("TacticalTrack API")
                        .version("1.0.0")
                        .description(
                                "Gestión de visitas, equipos y usuarios."
                        )
                )
                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .description(
                                                "Token obtenido en "
                                                + "POST /api/auth/login"
                                        )
                        )
                );
    }
}
