package org.example.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AuthSecurityServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthSecurityServiceApplication.class, args);
    }
}
