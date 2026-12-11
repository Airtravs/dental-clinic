package com.dentalclinic.config;

import com.dentalclinic.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * Сверяет полномочия с PostgreSQL перед авторизацией каждого запроса. Закрывает гонку входа со
 * сменой роли: даже поздно зарегистрированная старая сессия не получает доступ к следующему
 * защищённому запросу. Не регистрируется как servlet bean, поскольку включается только в цепочку
 * Spring Security.
 */
public class CurrentRoleFilter extends OncePerRequestFilter {
    private final UserRepository users;

    public CurrentRoleFilter(UserRepository users) {
        this.users = users;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null
                && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {
            var user = users.findByEmailIgnoreCase(auth.getName());
            boolean valid =
                    user.isPresent()
                            && auth.getAuthorities().size() == 1
                            && auth.getAuthorities().stream()
                                    .anyMatch(
                                            a ->
                                                    a.getAuthority()
                                                            .equals(
                                                                    "ROLE_"
                                                                            + user.get()
                                                                                    .getRole()
                                                                                    .name()));
            if (!valid) {
                var session = request.getSession(false);
                if (session != null) session.invalidate();
                SecurityContextHolder.clearContext();
                response.sendRedirect(request.getContextPath() + "/login?expired");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
