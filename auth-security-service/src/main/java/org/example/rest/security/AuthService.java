package org.example.rest.security;

import lombok.RequiredArgsConstructor;
import org.example.rest.security.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    @Value("${security.jwt.refresh-token-days:7}") private long refreshTokenDays;

    @Transactional
    public LoginResponse signUp(SignUpRequest req) {
        if (req.role() == UserRole.ADMIN) throw new AuthException("Cannot sign up with ADMIN role");
        if (req.role() != null && req.role() != UserRole.USER && req.role() != UserRole.HOTEL_MANAGER) throw new AuthException("Invalid role for self-registration");
        if (userRepository.existsByEmail(req.email())) throw new AuthException("Email already in use");
        AppUser user = new AppUser();
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setFirstName(req.firstName());
        user.setLastName(req.lastName());
        user.setBirthDate(req.birthDate());
        user.setGender(req.gender());
        user.setRole(req.role() != null ? req.role() : UserRole.USER);
        user.setStatus(UserStatus.ACTIVE);
        AppUser saved = userRepository.save(user);
        return issueTokens(saved);
    }

    @Transactional
    public LoginResponse login(String email, String password) {
        AppUser user = userRepository.findByEmail(email).orElseThrow(() -> new AuthException("Invalid credentials"));
        if (user.getStatus() == UserStatus.SUSPENDED) throw new AuthException("Account is suspended");
        if (user.getPasswordHash() == null || !passwordEncoder.matches(password, user.getPasswordHash())) throw new AuthException("Invalid credentials");
        return issueTokens(user);
    }

    @Transactional
    public LoginResponse refreshToken(String value) {
        RefreshToken token = refreshTokenRepository.findByToken(value).orElseThrow(() -> new AuthException("Invalid refresh token"));
        if (token.isRevoked() || token.isExpired()) throw new AuthException("Refresh token is not active");
        refreshTokenRepository.delete(token);
        return issueTokens(token.getUser());
    }

    @Transactional(readOnly = true)
    public UserProfileDto.Response getProfile(Long userId) {
        AppUser user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        return UserProfileDto.Response.builder().id(user.getId()).email(user.getEmail()).firstName(user.getFirstName()).lastName(user.getLastName()).birthDate(user.getBirthDate()).gender(user.getGender()).role(user.getRole()).status(user.getStatus()).createdAt(user.getCreatedAt()).updatedAt(user.getUpdatedAt()).build();
    }

    private LoginResponse issueTokens(AppUser user) {
        String accessToken = jwtTokenService.generateAccessToken(user.getEmail(), user.getRole(), user.getId());
        String refreshToken = UUID.randomUUID().toString();
        refreshTokenRepository.save(new RefreshToken(refreshToken, user, Instant.now().plusSeconds(refreshTokenDays * 24 * 60 * 60)));
        return new LoginResponse(accessToken, refreshToken, "Bearer", jwtTokenService.getAccessTokenExpiresInSeconds());
    }
}
