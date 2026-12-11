package com.dentalclinic.config;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.session.*;
import org.springframework.security.web.session.HttpSessionEventPublisher;

/** Сессионная аутентификация, CSRF и серверные границы ролей. */
@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SessionRegistry sessionRegistry() {
        return new SessionRegistryImpl();
    }

    @Bean
    public HttpSessionEventPublisher sessionEvents() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            SessionRegistry registry,
            com.dentalclinic.repository.UserRepository users)
            throws Exception {
        http.addFilterAfter(
                new CurrentRoleFilter(users),
                org.springframework.security.web.authentication.AnonymousAuthenticationFilter
                        .class);
        http.authorizeHttpRequests(
                        a ->
                                a.requestMatchers(
                                                "/login",
                                                "/register",
                                                "/css/**",
                                                "/js/**",
                                                "/error")
                                        .permitAll()
                                        .requestMatchers("/admin/**")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/reception/**")
                                        .hasRole("RECEPTIONIST")
                                        .requestMatchers("/doctor/**")
                                        .hasRole("DOCTOR")
                                        .requestMatchers("/patient/**")
                                        .hasRole("PATIENT")
                                        .requestMatchers("/history")
                                        .hasAnyRole("PATIENT", "DOCTOR")
                                        .requestMatchers("/appointments/**", "/schedule/**")
                                        .hasAnyRole("PATIENT", "DOCTOR", "RECEPTIONIST")
                                        .anyRequest()
                                        .authenticated())
                .formLogin(
                        f ->
                                f.loginPage("/login")
                                        .usernameParameter("email")
                                        .defaultSuccessUrl("/", true)
                                        .failureUrl("/login?error"))
                .logout(
                        l ->
                                l.logoutSuccessUrl("/login?logout")
                                        .invalidateHttpSession(true)
                                        .deleteCookies("JSESSIONID"))
                .exceptionHandling(e -> e.accessDeniedPage("/error/403"))
                .sessionManagement(
                        s ->
                                s.maximumSessions(-1)
                                        .sessionRegistry(registry)
                                        .expiredUrl("/login?expired"));
        return http.build();
    }
}
