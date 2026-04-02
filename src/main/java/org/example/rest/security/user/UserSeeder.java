package org.example.rest.security.user;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
@Slf4j
public class UserSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {

            // ── ADMIN ─────────────────────────────────────────────────────────
            if (!userRepository.existsByEmail("waddler.info@gmail.com")) {
                AppUser admin = new AppUser();
                admin.setEmail("waddler.info@gmail.com");
                admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
                admin.setFirstName("Admin");
                admin.setLastName("Waddler");
                admin.setBirthDate(LocalDate.of(1990, 1, 1));
                admin.setGender(UserGender.FEMALE);
                admin.setPassportId("ADMIN123");
                admin.setRole(UserRole.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                userRepository.save(admin);
                log.info("Seeded ADMIN: waddler.info@gmail.com / Admin@123");
            }

            // ── HOTEL MANAGER ─────────────────────────────────────────────────
            if (!userRepository.existsByEmail("salmamahmoudao@gmail.com")) {
                AppUser manager = new AppUser();
                manager.setEmail("salmamahmoudao@gmail.com");
                manager.setPasswordHash(passwordEncoder.encode("Manager@123"));
                manager.setFirstName("Ahmed");
                manager.setLastName("Hassan");
                manager.setBirthDate(LocalDate.of(1985, 6, 15));
                manager.setGender(UserGender.MALE);
                manager.setPassportId("MGR456");
                manager.setPhone("+970591234567");
                manager.setNationality("Palestinian");
                manager.setRole(UserRole.HOTEL_MANAGER);
                manager.setStatus(UserStatus.ACTIVE);
                userRepository.save(manager);
                log.info("Seeded HOTEL_MANAGER: salmamahmoudao@gmail.com / Manager@123");
            }

            // ── REGULAR USER ──────────────────────────────────────────────────
            if (!userRepository.existsByEmail("202302878@bethlehem.edu")) {
                AppUser user = new AppUser();
                user.setEmail("202302878@bethlehem.edu");
                user.setPasswordHash(passwordEncoder.encode("User@1234"));
                user.setFirstName("Sarah");
                user.setLastName("Johnson");
                user.setBirthDate(LocalDate.of(1995, 3, 22));
                user.setGender(UserGender.FEMALE);
                user.setPassportId("USR789");
                user.setPhone("+970599876543");
                user.setNationality("American");
                user.setMaritalStatus(MaritalStatus.SINGLE);
                user.setFamilyMembersCount(1);
                user.setHasKids(false);
                user.setRole(UserRole.USER);
                user.setStatus(UserStatus.ACTIVE);
                userRepository.save(user);
                log.info("Seeded USER: 202302878@bethlehem.edu / User@1234");
            }
        };
    }
}