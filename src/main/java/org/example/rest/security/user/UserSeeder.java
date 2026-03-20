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
            if (!userRepository.existsByEmail("waddler.info@gmail.com")) {
                AppUser admin = new AppUser();
                admin.setEmail("waddler.info@gmail.com");
                admin.setPasswordHash(passwordEncoder.encode("Admin@123"));
                admin.setFirstName("Admin");
                admin.setLastName("Waddler");
                admin.setBirthDate(LocalDate.of(2005, 8, 15));
                admin.setGender(UserGender.FEMALE);
                admin.setPassportId("ADMIN123");
                admin.setRole(UserRole.ADMIN);
                admin.setStatus(UserStatus.ACTIVE);
                userRepository.save(admin);
                log.info("Seeded ADMIN user");
            }
        };
    }
}