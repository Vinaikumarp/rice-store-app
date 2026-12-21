package com.example.ricestore.service;

import com.example.ricestore.model.User;
import com.example.ricestore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    /** @return the new user, or empty if the email is already registered */
    public Optional<User> signup(String name, String email, String rawPassword) {
        User u = new User();
        u.setEmail(email.trim().toLowerCase());
        u.setName(name.trim());
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setCreatedAt(Instant.now().toString());
        return users.createIfAbsent(u) ? Optional.of(u) : Optional.empty();
    }

    public Optional<User> login(String email, String rawPassword) {
        return users.findByEmail(email.trim().toLowerCase())
                .filter(u -> encoder.matches(rawPassword, u.getPasswordHash()));
    }
}
