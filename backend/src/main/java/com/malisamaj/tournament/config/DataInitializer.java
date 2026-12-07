package com.malisamaj.tournament.config;

import com.malisamaj.tournament.entity.Role;
import com.malisamaj.tournament.entity.User;
import com.malisamaj.tournament.repository.UserRepository;
import com.malisamaj.tournament.service.SettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * Runs once at startup:
 *  1. makes sure the settings row exists, and
 *  2. creates the FIRST admin from the ADMIN_USERNAME / ADMIN_PASSWORD environment variables.
 * There is no default admin password anywhere in the code.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    /** Must start with a letter, so an admin username can never clash with a player's 10-digit mobile number. */
    private static final Pattern ADMIN_USERNAME = Pattern.compile("^[A-Za-z][A-Za-z0-9._-]{2,29}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SettingsService settingsService;

    @Value("${app.admin.username:}")
    private String adminUsername;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        settingsService.getEntity();

        boolean credentialsGiven = !adminUsername.isBlank() && !adminPassword.isBlank();
        if (credentialsGiven) {
            String username = adminUsername.trim();
            if (userRepository.existsByUsername(username)) {
                log.info("Admin '{}' already exists. ADMIN_PASSWORD is ignored; you can remove it from your environment.", username);
                return;
            }
            if (!ADMIN_USERNAME.matcher(username).matches()) {
                throw new IllegalStateException(
                        "ADMIN_USERNAME must be 3-30 characters, start with a letter and use only letters, digits, '.', '_' or '-'.");
            }
            if (adminPassword.length() < 10) {
                throw new IllegalStateException("ADMIN_PASSWORD must be at least 10 characters long.");
            }
            User admin = new User();
            admin.setUsername(username);
            admin.setPasswordHash(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            log.info("Created admin account '{}'. Remove ADMIN_PASSWORD from your environment now.", username);
        } else if (userRepository.findAll().stream().noneMatch(u -> u.getRole() == Role.ADMIN)) {
            log.warn("No admin account exists yet. Set ADMIN_USERNAME and ADMIN_PASSWORD and restart to create one.");
        }
    }
}
