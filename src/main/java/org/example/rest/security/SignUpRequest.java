package org.example.rest.security;

import jakarta.validation.constraints.*;
import org.example.rest.user.MaritalStatus;
import org.example.rest.user.UserGender;
import org.example.rest.user.UserRole;

import java.time.LocalDate;

public record SignUpRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull LocalDate birthDate,
        @NotNull UserGender gender,
        String phone,
        String passportId,
        String nationality,
        MaritalStatus maritalStatus,
        Integer familyMembersCount,
        Boolean hasKids,
        UserRole role    // ADMIN not allowed — enforced in AuthService
) {}
