package cl.duoc.tacticaltrack.backend.auth;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

public class BearerTokenFilter extends OncePerRequestFilter {

    private final AuthService authService;

    public BearerTokenFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        return path.equals("/api/auth/login");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null) {
            UserResponse user;

            try {
                if (!header.regionMatches(true, 0, "Bearer ", 0, 7)) {
                    unauthorized(response);
                    return;
                }

                String token = header.substring(7).trim();
                user = authService.currentUser(token);

            } catch (ResponseStatusException exception) {
                if (exception.getStatusCode().value() != 401) {
                    throw exception;
                }

                unauthorized(response);
                return;
            }

            var authority = new SimpleGrantedAuthority(
                    "ROLE_" + user.role().name()
            );

            var authentication =
                    UsernamePasswordAuthenticationToken.authenticated(
                            user,
                            null,
                            List.of(authority)
                    );

            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
        }

        chain.doFilter(request, response);
    }

    private void unauthorized(HttpServletResponse response)
            throws IOException {
        SecurityContextHolder.clearContext();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
                "{\"message\":\"Sesión inválida o vencida.\"}"
        );
    }
}
