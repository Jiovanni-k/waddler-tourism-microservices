package org.example.rest.security;

import org.example.rest.user.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtTokenService jwtTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    public LoginResponse login(String email, String password) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new IllegalArgumentException("Account is suspended");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return jwtTokenService.issueToken(
                user.getEmail(),
                List.of(user.getRole().name()),
                user.getId()
        );
    }

    @Transactional
    public LoginResponse signUp(SignUpRequest req) {
        if (req.role() == UserRole.ADMIN) {
            throw new IllegalArgumentException("Cannot sign up with ADMIN role");
        }

        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already in use");
        }

        AppUser user = new AppUser();
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFirstName(req.firstName());
        user.setLastName(req.lastName());
        user.setBirthDate(req.birthDate());
        user.setGender(req.gender());
        user.setPhone(req.phone());
        user.setPassportId(req.passportId());
        user.setNationality(req.nationality());
        user.setMaritalStatus(req.maritalStatus());
        user.setFamilyMembersCount(req.familyMembersCount());
        user.setHasKids(req.hasKids());
        user.setRole(req.role() != null ? req.role() : UserRole.USER);
        user.setStatus(UserStatus.ACTIVE);

        AppUser saved = userRepository.save(user);

        return jwtTokenService.issueToken(
                saved.getEmail(),
                List.of(saved.getRole().name()),
                saved.getId()
        );
    }
}
