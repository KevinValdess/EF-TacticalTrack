package cl.duoc.tacticaltrack.backend.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain usersSecurity(
            HttpSecurity http,
            AuthService authService
    ) throws Exception {

        http
                .securityMatcher(
                        "/api/**"
                )
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login", "/api/auth/register", "/api/auth/recover"
                        ).permitAll()
                        .requestMatchers(
                                "/api/users",
                                "/api/users/**"
                        ).hasRole("ADMINISTRADOR")
                        .requestMatchers("/api/auth/**").authenticated()
                        .requestMatchers("/api/devices/**").hasRole("SUPERVISOR")
                        .requestMatchers(HttpMethod.GET, "/api/visits", "/api/visits/**", "/api/points", "/api/assets", "/api/notifications/**").hasAnyRole("AUDITOR", "OPERARIO", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/visits/*/status").hasRole("SUPERVISOR")
                        .requestMatchers(HttpMethod.POST, "/api/visits").hasAnyRole("OPERARIO", "SUPERVISOR")
                        .requestMatchers(HttpMethod.PUT, "/api/visits/*").hasAnyRole("OPERARIO", "SUPERVISOR")
                        .requestMatchers(HttpMethod.DELETE, "/api/visits/*").hasAnyRole("OPERARIO", "SUPERVISOR")
                        .anyRequest().denyAll()
                )
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, ex) -> {
                            response.setStatus(401);
                            response.setContentType(
                                    "application/json;charset=UTF-8"
                            );
                            response.getWriter().write(
                                    "{\"message\":\"Debes iniciar sesión.\"}"
                            );
                        })
                        .accessDeniedHandler((request, response, ex) -> {
                            response.setStatus(403);
                            response.setContentType(
                                    "application/json;charset=UTF-8"
                            );
                            response.getWriter().write(
                                    "{\"message\":\"No tienes permisos "
                                    + "para esta operación.\"}"
                            );
                        })
                )
                .addFilterBefore(
                        new BearerTokenFilter(authService),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain existingApiAndTools(
            HttpSecurity http
    ) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                )
                .authorizeHttpRequests(authorize -> authorize
                        .anyRequest().permitAll()
                );

        return http.build();
    }
}
