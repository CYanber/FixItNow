package com.fixitnow.config;

import com.fixitnow.model.Role;
import com.fixitnow.model.ServiceType;
import com.fixitnow.model.User;
import com.fixitnow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Creates the first admin (admins cannot self-register) and optional demo accounts.
 * Passwords are BCrypt-hashed before they are stored, same as normal registrations.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;
    private final boolean seedDemo;

    public DataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                      @Value("${app.seed.admin-email}") String adminEmail,
                      @Value("${app.seed.admin-password}") String adminPassword,
                      @Value("${app.seed.demo-accounts}") boolean seedDemo) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.seedDemo = seedDemo;
    }

    @Override
    public void run(String... args) {
        create("System Admin", adminEmail, adminPassword, Role.ADMIN, true);
        if (seedDemo) {
            create("Demo Customer", "customer@fixitnow.test", "Customer123", Role.CUSTOMER, true);
            create("Demo Provider", "provider@fixitnow.test", "Provider123", Role.PROVIDER, true);
            create("Unverified Provider", "pending@fixitnow.test", "Pending123", Role.PROVIDER, false);
        }
    }

    private void create(String name, String email, String rawPassword, Role role, boolean verified) {
        if (userRepository.existsByEmail(email)) return;
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setVerified(verified);
        if (role == Role.PROVIDER) {
            u.setServices(List.of(ServiceType.PLUMBING, ServiceType.ELECTRICAL));
        }
        userRepository.create(u);
    }
}
