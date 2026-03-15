package org.example.rest.security.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class UserSeeder {

    private static final Logger log = LoggerFactory.getLogger(UserSeeder.class);

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {

            // ── ADMIN ─────────────────────────────────────────────────────────
            if (!userRepository.existsByEmail("admin@waddler.com")) {
                AppUser admin = new AppUser();
                admin.setEmail("admin@waddler.com");
                admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
                admin.setFirstName("Admin");
                admin.setLastName("Runner");
                admin.setBirthDate(LocalDate.of(1990, 1, 1));
                admin.setGender(UserGender.MALE);
                admin.setPassportId("ADMIN123");
                admin.setRole(UserRole.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                userRepository.save(admin);
                log.info("Seeded ADMIN  →  admin@waddler.com / Admin@123");
            }

            // ── HOTEL MANAGER ─────────────────────────────────────────────────
            if (!userRepository.existsByEmail("manager@waddler.com")) {
                AppUser manager = new AppUser();
                manager.setEmail("manager@waddler.com");
                manager.setPasswordHash(passwordEncoder.encode("Manager@123"));
                manager.setFirstName("Hotel");
                manager.setLastName("Manager");
                manager.setBirthDate(LocalDate.of(1985, 6, 15));
                manager.setGender(UserGender.FEMALE);
                manager.setPassportId("MANAGER123");
                manager.setRole(UserRole.HOTEL_MANAGER);
                manager.setStatus(UserStatus.ACTIVE);
                userRepository.save(manager);
                log.info("Seeded HOTEL_MANAGER  →  manager@waddler.com / Manager@123");
            }

            // ── USER ──────────────────────────────────────────────────────────
            if (!userRepository.existsByEmail("waddler.info@gmail.com")) {
                AppUser user = new AppUser();
                user.setEmail("waddler.info@gmail.com");
                user.setPasswordHash(passwordEncoder.encode("User@123"));
                user.setFirstName("John");
                user.setLastName("Doe");
                user.setBirthDate(LocalDate.of(1995, 3, 20));
                user.setGender(UserGender.MALE);
                user.setPassportId("USER123");
                user.setNationality("Palestinian");
                user.setPhone("+970591234567");
                user.setMaritalStatus(MaritalStatus.SINGLE);
                user.setFamilyMembersCount(1);
                user.setHasKids(false);
                user.setRole(UserRole.USER);
                user.setStatus(UserStatus.ACTIVE);
                userRepository.save(user);
                log.info("Seeded USER  →  waddler.info@gmail.com / User@123");
            }

            // ── HOTEL MANAGER ─────────────────────────────────────────────────
            if (!userRepository.existsByEmail("salmamahmoudao@gmail.com")) {
                AppUser manager = new AppUser();
                manager.setEmail("salmamahmoudao@gmail.com");
                manager.setPasswordHash(passwordEncoder.encode("Manager@123"));
                manager.setFirstName("Hotel");
                manager.setLastName("Manager");
                manager.setBirthDate(LocalDate.of(1985, 6, 15));
                manager.setGender(UserGender.FEMALE);
                manager.setPassportId("MANAGER123");
                manager.setRole(UserRole.HOTEL_MANAGER);
                manager.setStatus(UserStatus.ACTIVE);
                userRepository.save(manager);
                log.info("Seeded HOTEL_MANAGER  →  manager@waddler.com / Manager@123");
            }

        };
    }
}