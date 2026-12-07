package org.example.ticketreservator.auth;

import jakarta.validation.Validator;
import org.example.ticketreservator.user.User;
import org.example.ticketreservator.user.UserRepository;
import org.example.ticketreservator.user.UserRole;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class AdminSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final Validator validator;
    private final String email;
    private final String password;

    AdminSeeder(UserRepository users, PasswordEncoder passwordEncoder, Validator validator,
                @Value("${app.admin.email}") String email,
                @Value("${app.admin.password}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.validator = validator;
        this.email = AuthService.normalizeEmail(email);
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (email.isEmpty() && password.isEmpty()) {
            return;
        }
        if (!validator.validate(new RegisterRequest(email, password)).isEmpty()) {
            throw new IllegalStateException("Admin seeding requires a valid ADMIN_EMAIL and an ADMIN_PASSWORD of at least 8 characters.");
        }

        var existing = users.findByEmail(email);
        if (existing.isPresent()) {
            requireAdmin(existing.get());
            return;
        }
        try {
            users.saveAndFlush(new User(email, passwordEncoder.encode(password), UserRole.ADMIN));
        } catch (DataIntegrityViolationException ex) {
            // Another instance may have created the account since the lookup.
            requireAdmin(users.findByEmail(email).orElseThrow(() -> ex));
        }
    }

    private void requireAdmin(User user) {
        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("ADMIN_EMAIL belongs to an existing non-admin account.");
        }
    }
}
