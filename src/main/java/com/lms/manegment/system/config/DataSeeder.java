package com.lms.manegment.system.config;


import com.lms.manegment.system.entity.User;
import com.lms.manegment.system.entity.enums.Role;
import com.lms.manegment.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
    }

    private void seedAdmin() {
        String adminEmail = "bandarasineth5@gmail.com";

        // Admin already exists නම් create කරන්නේ නැහැ
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Admin user already exists — skipping seed.");
            return;
        }

        User admin = User.builder()
                .firstName("System")
                .lastName("Admin")
                .email(adminEmail)
                .password(passwordEncoder.encode("Admin@1234"))
                .role(Role.ADMIN)
                .enabled(true)
                .build();

        userRepository.save(admin);

        log.info("========================================");
        log.info("  Admin user created successfully!");
        log.info("  Email   : {}", adminEmail);
        log.info("  Password: Admin@1234");
        log.info("  (Please change password after first login)");
        log.info("========================================");
    }
}