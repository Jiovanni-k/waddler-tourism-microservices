package org.example.rest.security;

import org.example.rest.security.user.AppUser;
import org.example.rest.security.user.UserRepository;
import org.example.rest.notification.EmailService;
import org.example.rest.security.user.UserRole;
import org.example.rest.security.user.UserStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailService emailService;
    private final long refreshTokenDays;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            RefreshTokenRepository refreshTokenRepository,
            EmailService emailService,
            @Value("${security.jwt.refresh-token-days:7}") long refreshTokenDays
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailService = emailService;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Transactional
    public LoginResponse login(String email, String password) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("Invalid credentials"));

        if (user.getStatus() == UserStatus.SUSPENDED)
            throw new AuthException("Account is suspended");

        if (user.getStatus() == UserStatus.PENDING_APPROVAL)
            throw new AuthException(
                    "Your Hotel Manager account is pending admin approval. " +
                            "You will receive an email once your account is reviewed.");

        if (!passwordEncoder.matches(password, user.getPasswordHash()))
            throw new AuthException("Invalid credentials");

        String accessToken = jwtTokenService.generateAccessToken(
                user.getEmail(), user.getRole(), user.getId());
        String refreshToken = createRefreshToken(user);

        return new LoginResponse(accessToken, refreshToken, "Bearer",
                jwtTokenService.getAccessTokenExpiresInSeconds());
    }

    @Transactional
    public LoginResponse signUp(SignUpRequest req) {
        // ADMIN role cannot be self-registered
        if (req.role() == UserRole.ADMIN)
            throw new AuthException("Cannot sign up with ADMIN role");

        if (userRepository.existsByEmail(req.email()))
            throw new AuthException("Email already in use");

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
        UserRole assignedRole = req.role() != null ? req.role() : UserRole.USER;
        user.setRole(assignedRole);

        if (assignedRole == UserRole.HOTEL_MANAGER) {
            user.setStatus(UserStatus.PENDING_APPROVAL);
        } else {
            user.setStatus(UserStatus.ACTIVE);
        }

        AppUser saved = userRepository.save(user);

        if (assignedRole == UserRole.HOTEL_MANAGER) {
            try {
                emailService.sendHotelManagerRegistrationUnderReview(
                        saved.getEmail(), saved.getFirstName());
            } catch (Exception e) {
            }
            userRepository.findAllByRole(UserRole.ADMIN).forEach(admin -> {
                try {
                    emailService.sendContactNotificationToAdmin(
                            admin.getEmail(), admin.getFirstName(),
                            buildPendingManagerContact(saved));
                } catch (Exception e) {
                }
            });
            return new LoginResponse(null, null, null, 0);
        }

        String accessToken = jwtTokenService.generateAccessToken(
                saved.getEmail(), saved.getRole(), saved.getId());
        String refreshToken = createRefreshToken(saved);

        return new LoginResponse(accessToken, refreshToken, "Bearer",
                jwtTokenService.getAccessTokenExpiresInSeconds());
    }

    @Transactional
    public LoginResponse refreshToken(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new AuthException("Invalid refresh token"));

        if (refreshToken.isRevoked())
            throw new AuthException("Refresh token has been revoked");

        if (refreshToken.isExpired()) {
            refreshTokenRepository.delete(refreshToken);
            throw new AuthException("Refresh token has expired, please log in again");
        }

        AppUser user = refreshToken.getUser();

        if (user.getStatus() == UserStatus.SUSPENDED)
            throw new AuthException("Account is suspended");

        if (user.getStatus() == UserStatus.PENDING_APPROVAL)
            throw new AuthException(
                    "Your Hotel Manager account is pending admin approval. " +
                            "You will receive an email once your account is reviewed.");

        String newAccessToken = jwtTokenService.generateAccessToken(
                user.getEmail(), user.getRole(), user.getId());
        String newRefreshToken = rotateRefreshToken(refreshToken);

        return new LoginResponse(newAccessToken, newRefreshToken, "Bearer",
                jwtTokenService.getAccessTokenExpiresInSeconds());
    }

    @Transactional
    public void revokeRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new AuthException("Refresh token not found"));
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
    }

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        if (!req.newPassword().equals(req.confirmPassword()))
            throw new AuthException("New password and confirmation do not match");

        Long userId = SecurityUtil.getCurrentUserId();
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found"));

        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash()))
            throw new AuthException("Current password is incorrect");

        if (passwordEncoder.matches(req.newPassword(), user.getPasswordHash()))
            throw new AuthException("New password must be different from your current password");

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);

        refreshTokenRepository.deleteByUser(user); // invalidate all sessions
    }

    @Transactional
    public void forgotPassword(ForgotPasswordRequest req) {
        var userOpt = userRepository.findByEmail(req.email());
        if (userOpt.isEmpty()) {
            return;
        }
        AppUser user = userOpt.get();

        if (user.getPassportId() == null || !user.getPassportId().equalsIgnoreCase(req.passportId()))
            throw new AuthException("The information provided does not match our records");

        if (user.getStatus() == UserStatus.SUSPENDED)
            throw new AuthException("Account is suspended");

        String newPassword = generateRandomPassword();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        refreshTokenRepository.deleteByUser(user);

        try {
            emailService.sendNewPassword(user.getEmail(), user.getFirstName(), newPassword);
        } catch (Exception e) {
            throw new AuthException("Password was reset but email could not be sent. Please contact support.");
        }
    }


    private String createRefreshToken(AppUser user) {
        refreshTokenRepository.deleteExpiredByUser(user);

        String token = UUID.randomUUID().toString();
        Instant expiry = Instant.now().plusSeconds(refreshTokenDays * 24 * 60 * 60);
        refreshTokenRepository.save(new RefreshToken(token, user, expiry));
        return token;
    }

    private String rotateRefreshToken(RefreshToken old) {
        refreshTokenRepository.delete(old);
        return createRefreshToken(old.getUser());
    }

    public java.util.List<java.util.Map<String, Object>> getPendingManagers() {
        return userRepository
                .findAllByRoleAndStatus(UserRole.HOTEL_MANAGER, UserStatus.PENDING_APPROVAL)
                .stream()
                .map(u -> java.util.Map.<String, Object>of(
                        "id", u.getId(),
                        "email", u.getEmail(),
                        "firstName", u.getFirstName(),
                        "lastName", u.getLastName(),
                        "status", u.getStatus().getDisplayName()
                ))
                .toList();
    }


    @Transactional
    public void approveManager(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found with id: " + userId));

        if (user.getRole() != UserRole.HOTEL_MANAGER)
            throw new AuthException("User id=" + userId + " is not a Hotel Manager");

        if (user.getStatus() != UserStatus.PENDING_APPROVAL)
            throw new AuthException("User id=" + userId + " is not pending approval");

        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);

        try {
            emailService.sendHotelManagerApproved(user.getEmail(), user.getFirstName());
        } catch (Exception e) {
        }
    }

    @Transactional
    public void rejectManager(Long userId, String reason) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found with id: " + userId));

        if (user.getRole() != UserRole.HOTEL_MANAGER)
            throw new AuthException("User id=" + userId + " is not a Hotel Manager");

        if (user.getStatus() != UserStatus.PENDING_APPROVAL)
            throw new AuthException("User id=" + userId + " is not pending approval");

        try {
            emailService.sendHotelManagerRejected(user.getEmail(), user.getFirstName(), reason);
        } catch (Exception e) {
        }

        userRepository.delete(user);
    }

    private org.example.rest.contact.Contact buildPendingManagerContact(AppUser manager) {
        org.example.rest.contact.Contact c = new org.example.rest.contact.Contact();
        c.setSenderName(manager.getFirstName() + " " + manager.getLastName());
        c.setSenderEmail(manager.getEmail());
        c.setSubject("New Hotel Manager Registration — Pending Approval");
        c.setMessage("A new Hotel Manager has registered and is awaiting approval. " +
                "User ID: " + manager.getId() + " | Email: " + manager.getEmail() +
                " | Name: " + manager.getFirstName() + " " + manager.getLastName());
        c.setCategory(org.example.rest.contact.ContactCategory.GENERAL_INQUIRY);
        c.setStatus(org.example.rest.contact.ContactStatus.NEW);
        c.setPriority(org.example.rest.contact.ContactPriority.HIGH);
        return c;
    }

    private String generateRandomPassword() {
        String upper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lower = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "@#$!";
        String all = upper + lower + digits + special;

        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();

        sb.append(upper.charAt(random.nextInt(upper.length())));
        sb.append(lower.charAt(random.nextInt(lower.length())));
        sb.append(digits.charAt(random.nextInt(digits.length())));
        sb.append(special.charAt(random.nextInt(special.length())));

        for (int i = 0; i < 6; i++) {
            sb.append(all.charAt(random.nextInt(all.length())));
        }

        char[] chars = sb.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = chars[i]; chars[i] = chars[j]; chars[j] = tmp;
        }
        return new String(chars);
    }
}