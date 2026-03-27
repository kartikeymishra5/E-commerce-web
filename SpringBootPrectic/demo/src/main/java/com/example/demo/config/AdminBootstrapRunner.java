package com.example.demo.config;

import com.example.demo.entity.AppUser;
import com.example.demo.entity.Role;
import com.example.demo.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapProperties bootstrapProperties;

    @Override
    public void run(String... args) {
        if (bootstrapProperties.adminEmail() == null || bootstrapProperties.adminEmail().isBlank()) {
            return;
        }

        if (userRepository.existsByEmail(bootstrapProperties.adminEmail())) {
            return;
        }

        AppUser admin = AppUser.builder()
                .name(bootstrapProperties.adminName() == null || bootstrapProperties.adminName().isBlank()
                        ? "System Admin"
                        : bootstrapProperties.adminName())
                .email(bootstrapProperties.adminEmail())
                .password(passwordEncoder.encode(bootstrapProperties.adminPassword()))
                .role(Role.ADMIN)
                .build();

        userRepository.save(admin);
        log.info("Bootstrapped default admin user: {}", bootstrapProperties.adminEmail());
    }
}
