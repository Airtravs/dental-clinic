package com.dentalclinic.service;

import com.dentalclinic.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.*;

/** Вход по электронной почте без учёта регистра. */
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository users;

    public CustomUserDetailsService(UserRepository u) {
        users = u;
    }

    public UserDetails loadUserByUsername(String email) {
        var u =
                users.findByEmailIgnoreCase(email.trim())
                        .orElseThrow(
                                () -> new UsernameNotFoundException("Неверные учётные данные"));
        return User.withUsername(u.getEmail())
                .password(u.getPassword())
                .roles(u.getRole().name())
                .build();
    }
}
