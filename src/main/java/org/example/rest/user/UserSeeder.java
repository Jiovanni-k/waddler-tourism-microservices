package org.example.rest.user;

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

            if (!userRepository.existsByEmail("admin@bookngo.com")) {
                AppUser admin = new AppUser();
                admin.setEmail("admin@bookngo.com");
                admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
                admin.setFirstName("Admin");
                admin.setLastName("Runner");
                admin.setBirthDate(LocalDate.of(1990, 1, 1));
                admin.setGender(UserGender.MALE);
                admin.setRole(UserRole.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                userRepository.save(admin);
                log.info("Seeded ADMIN user");
            }

            if (!userRepository.existsByEmail("manager@bookngo.com")) {
                AppUser manager = new AppUser();
                manager.setEmail("manager@bookngo.com");
                manager.setPasswordHash(passwordEncoder.encode("Manager@123"));
                manager.setFirstName("Hotel");
                manager.setLastName("Manager");
                manager.setBirthDate(LocalDate.of(1985, 6, 15));
                manager.setGender(UserGender.FEMALE);
                manager.setRole(UserRole.HOTEL_MANAGER);
                manager.setStatus(UserStatus.ACTIVE);
                userRepository.save(manager);
                log.info("Seeded HOTEL_MANAGER user");
            }
        };
    }
}