package org.example.rest.security;

import org.example.rest.security.user.AppUser;
import org.example.rest.security.user.UserGender;
import org.example.rest.security.user.UserRepository;
import org.example.rest.security.user.UserRole;
import org.example.rest.security.user.UserStatus;
import org.example.rest.security.user.UserProfileDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.ActiveProfiles;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.hamcrest.Matchers;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthIntegrationTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private AppUser testUser;
    private String testEmail = "test@example.com";
    private String testPassword = "TestPassword@123";

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        testUser = new AppUser();
        testUser.setEmail(testEmail);
        testUser.setPasswordHash(passwordEncoder.encode(testPassword));
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setBirthDate(LocalDate.of(2000, 1, 1));
        testUser.setGender(UserGender.MALE);
        testUser.setRole(UserRole.USER);
        testUser.setStatus(UserStatus.ACTIVE);
        userRepository.save(testUser);
    }

    // ========== LOGIN TESTS ==========

    @Test
    void testLogin_WithValidCredentials_ReturnsAccessToken() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);

        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresInSeconds").exists())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        LoginResponse loginResponse = objectMapper.readValue(response, LoginResponse.class);

        assertNotNull(loginResponse.accessToken());
        assertNotNull(loginResponse.refreshToken());
        assertTrue(loginResponse.expiresInSeconds() > 0);
    }

    @Test
    void testLogin_WithInvalidPassword_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, "WrongPassword@123");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void testLogin_WithNonExistentEmail_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest("nonexistent@example.com", testPassword);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void testLogin_WithSuspendedUser_ReturnsBadRequest() throws Exception {
        testUser.setStatus(UserStatus.SUSPENDED);
        userRepository.save(testUser);

        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Account is suspended"));
    }

    @Test
    void testLogin_WithPendingApprovalUser_ReturnsBadRequest() throws Exception {
        testUser.setRole(UserRole.HOTEL_MANAGER);
        testUser.setStatus(UserStatus.PENDING_APPROVAL);
        userRepository.save(testUser);

        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);

        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains("pending admin approval"));
    }

    @Test
    void testLogin_WithEmptyEmail_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest("", testPassword);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_WithEmptyPassword_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, "");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== SIGNUP TESTS ==========

    @Test
    void testSignUp_WithValidData_CreatesUserAndReturnsToken() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest(
                "newuser@example.com",
                "SecurePass@123",
                "John",
                "Doe",
                LocalDate.of(2000, 5, 15),
                UserGender.MALE,
                "+970599123456",
                "PASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.USER
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists());

        assertTrue(userRepository.existsByEmail("newuser@example.com"));
    }

    @Test
    void testSignUp_WithDuplicateEmail_ReturnsBadRequest() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest(
                testEmail,
                "SecurePass@123",
                "Jane",
                "Doe",
                LocalDate.of(2000, 5, 15),
                UserGender.FEMALE,
                "+970599123456",
                "PASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.USER
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email already in use"));
    }

    @Test
    void testSignUp_WithAdminRole_ReturnsBadRequest() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest(
                "admin@example.com",
                "SecurePass@123",
                "Admin",
                "User",
                LocalDate.of(2000, 5, 15),
                UserGender.MALE,
                "+970599123456",
                "PASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.ADMIN
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot sign up with ADMIN role"));
    }

    @Test
    void testSignUp_WithHotelManagerRole_ReturnsLoginResponseWithNullTokens() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest(
                "manager@example.com",
                "SecurePass@123",
                "Manager",
                "User",
                LocalDate.of(2000, 5, 15),
                UserGender.MALE,
                "+970599123456",
                "PASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.HOTEL_MANAGER
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").doesNotExist())
                .andExpect(jsonPath("$.refreshToken").doesNotExist());

        AppUser createdManager = userRepository.findByEmail("manager@example.com").orElse(null);
        assertNotNull(createdManager);
        assertEquals(UserStatus.PENDING_APPROVAL, createdManager.getStatus());
        assertEquals(UserRole.HOTEL_MANAGER, createdManager.getRole());
    }

    @Test
    void testSignUp_WithInvalidEmail_ReturnsBadRequest() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest(
                "invalid-email",
                "SecurePass@123",
                "John",
                "Doe",
                LocalDate.of(2000, 5, 15),
                UserGender.MALE,
                "+970599123456",
                "PASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.USER
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSignUp_WithShortPassword_ReturnsBadRequest() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest(
                "newuser@example.com",
                "Short1",
                "John",
                "Doe",
                LocalDate.of(2000, 5, 15),
                UserGender.MALE,
                "+970599123456",
                "PASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.USER
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSignUp_WithInvalidBirthDate_ReturnsBadRequest() throws Exception {
        SignUpRequest invalidRequest = new SignUpRequest(
                "test@example.com",
                "Password@123",
                "John",
                "Doe",
                LocalDate.of(2030, 1, 1), // Future date
                UserGender.MALE,
                null, null, null, null, null, null, UserRole.USER
        );

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== REFRESH TOKEN TESTS ==========

    @Test
    void testRefreshToken_WithValidToken_ReturnsNewAccessToken() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(loginResponse.refreshToken());

        MvcResult refreshResult = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();

        LoginResponse newLoginResponse = objectMapper.readValue(
                refreshResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        assertNotNull(newLoginResponse.accessToken());
        assertNotNull(newLoginResponse.refreshToken());
        assertNotEquals(loginResponse.refreshToken(), newLoginResponse.refreshToken());
    }

    @Test
    void testRefreshToken_WithInvalidToken_ReturnsBadRequest() throws Exception {
        RefreshTokenRequest refreshRequest = new RefreshTokenRequest("invalid-token");

        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void testRefreshToken_WithRevokedToken_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String refreshToken = loginResponse.refreshToken();
        String accessToken = loginResponse.accessToken();

        RefreshTokenRequest revokeRequest = new RefreshTokenRequest(refreshToken);
        mockMvc.perform(post("/auth/revoke")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revokeRequest))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(refreshToken);
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Refresh token has been revoked"));
    }

    @Test
    void testRefreshToken_RotatesTokenCorrectly() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String oldRefreshToken = loginResponse.refreshToken();

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(oldRefreshToken);
        MvcResult refreshResult = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse refreshResponse = objectMapper.readValue(
                refreshResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String newRefreshToken = refreshResponse.refreshToken();

        RefreshTokenRequest oldTokenRequest = new RefreshTokenRequest(oldRefreshToken);
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(oldTokenRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== REVOKE TOKEN TESTS ==========

    @Test
    void testRevokeToken_WithValidToken_ReturnsNoContent() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String refreshToken = loginResponse.refreshToken();
        String accessToken = loginResponse.accessToken();

        RefreshTokenRequest revokeRequest = new RefreshTokenRequest(refreshToken);
        mockMvc.perform(post("/auth/revoke")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revokeRequest))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(refreshToken);
        mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Refresh token has been revoked"));
    }

    // ========== CHANGE PASSWORD TESTS ==========

    @Test
    void testChangePassword_WithCorrectCurrentPassword_ReturnsNoContent() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String accessToken = loginResponse.accessToken();
        String newPassword = "NewPassword@789";

        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
                testPassword,
                newPassword,
                newPassword
        );

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        LoginRequest oldPasswordLogin = new LoginRequest(testEmail, testPassword);
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(oldPasswordLogin)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid credentials"));

        LoginRequest newPasswordLogin = new LoginRequest(testEmail, newPassword);
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newPasswordLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }

    @Test
    void testChangePassword_WithIncorrectCurrentPassword_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String accessToken = loginResponse.accessToken();

        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
                "WrongPassword@123",
                "NewPassword@456",
                "NewPassword@456"
        );

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Current password is incorrect"));

        LoginRequest verifyLogin = new LoginRequest(testEmail, testPassword);
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(verifyLogin)))
                .andExpect(status().isOk());
    }

    @Test
    void testChangePassword_WithMismatchedPasswords_ReturnsBadRequest() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        ChangePasswordRequest changeRequest = new ChangePasswordRequest(
                testPassword,
                "NewPassword@123",
                "DifferentPassword@123"
        );

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changeRequest))
                        .header("Authorization", "Bearer " + loginResponse.accessToken()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("confirmation do not match")));
    }

    // ========== GET PROFILE TESTS ==========

    @Test
    void testGetProfile_WithAuthentication_ReturnsUserProfile() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String accessToken = loginResponse.accessToken();

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value(testEmail))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("User"))
                .andExpect(jsonPath("$.gender").value("MALE"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void testGetProfile_WithoutAuthentication_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetProfile_WithInvalidToken_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    // ========== UPDATE PROFILE TESTS ==========

    @Test
    void testUpdateProfile_WithValidData_ReturnsUpdatedProfile() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String accessToken = loginResponse.accessToken();

        UserProfileDto.UpdateRequest updateRequest = new UserProfileDto.UpdateRequest();
        updateRequest.setFirstName("Updated");
        updateRequest.setLastName("Name");
        updateRequest.setPhone("+970599999999");
        updateRequest.setNationality("Palestinian");

        mockMvc.perform(put("/auth/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.lastName").value("Name"))
                .andExpect(jsonPath("$.phone").value("+970599999999"));
    }

    @Test
    void testUpdateProfile_WithPartialData_UpdatesOnlyProvidedFields() throws Exception {
        LoginRequest loginRequest = new LoginRequest(testEmail, testPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        String accessToken = loginResponse.accessToken();

        UserProfileDto.UpdateRequest updateRequest = new UserProfileDto.UpdateRequest();
        updateRequest.setPhone("+970588888888");

        mockMvc.perform(put("/auth/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest))
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("+970588888888"))
                .andExpect(jsonPath("$.firstName").value("Test"))
                .andExpect(jsonPath("$.lastName").value("User"));
    }

    // ========== FORGOT PASSWORD TESTS ==========

    @Test
    void testForgotPassword_WithNonExistentEmail_ReturnsGenericMessage() throws Exception {
        ForgotPasswordRequest forgotRequest = new ForgotPasswordRequest(
                "nonexistent@example.com",
                "ANYPASSPORT"
        );

        mockMvc.perform(post("/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(forgotRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(containsString("email is registered")));
    }

    // ========== ADMIN MANAGER APPROVAL TESTS ==========

    @Test
    void testApprovePendingManager_WithValidManagerId_ReturnsNoContent() throws Exception {
        AppUser pendingManager = new AppUser();
        pendingManager.setEmail("pending@example.com");
        pendingManager.setPasswordHash(passwordEncoder.encode("Test@1234"));
        pendingManager.setFirstName("Pending");
        pendingManager.setLastName("Manager");
        pendingManager.setBirthDate(LocalDate.of(2000, 1, 1));
        pendingManager.setGender(UserGender.MALE);
        pendingManager.setRole(UserRole.HOTEL_MANAGER);
        pendingManager.setStatus(UserStatus.PENDING_APPROVAL);
        AppUser savedManager = userRepository.save(pendingManager);

        LoginRequest adminLogin = new LoginRequest("waddler.info@gmail.com", "Admin@123");
        MvcResult adminResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse adminResponse = objectMapper.readValue(
                adminResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        mockMvc.perform(patch("/auth/managers/{userId}/approve", savedManager.getId())
                        .header("Authorization", "Bearer " + adminResponse.accessToken()))
                .andExpect(status().isNoContent());

        AppUser updatedManager = userRepository.findById(savedManager.getId()).orElse(null);
        assertNotNull(updatedManager);
        assertEquals(UserStatus.ACTIVE, updatedManager.getStatus());
    }

    @Test
    void testRejectPendingManager_WithValidManagerId_ReturnsNoContent() throws Exception {
        AppUser pendingManager = new AppUser();
        pendingManager.setEmail("reject@example.com");
        pendingManager.setPasswordHash(passwordEncoder.encode("Test@1234"));
        pendingManager.setFirstName("Reject");
        pendingManager.setLastName("Manager");
        pendingManager.setBirthDate(LocalDate.of(2000, 1, 1));
        pendingManager.setGender(UserGender.MALE);
        pendingManager.setRole(UserRole.HOTEL_MANAGER);
        pendingManager.setStatus(UserStatus.PENDING_APPROVAL);
        AppUser savedManager = userRepository.save(pendingManager);

        LoginRequest adminLogin = new LoginRequest("waddler.info@gmail.com", "Admin@123");
        MvcResult adminResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse adminResponse = objectMapper.readValue(
                adminResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        mockMvc.perform(patch("/auth/managers/{userId}/reject", savedManager.getId())
                        .header("Authorization", "Bearer " + adminResponse.accessToken())
                        .param("reason", "Insufficient information provided"))
                .andExpect(status().isNoContent());

        AppUser updatedManager = userRepository.findById(savedManager.getId()).orElse(null);
        assertNotNull(updatedManager);
        assertEquals(UserStatus.SUSPENDED, updatedManager.getStatus());
    }

    @Test
    void testGetPendingManagers_WithAdminRole_ReturnsListOfPendingManagers() throws Exception {
        LoginRequest adminLogin = new LoginRequest("waddler.info@gmail.com", "Admin@123");
        MvcResult adminResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse adminResponse = objectMapper.readValue(
                adminResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        mockMvc.perform(get("/auth/pending-managers")
                        .header("Authorization", "Bearer " + adminResponse.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testApprovePendingManager_WithoutAdminRole_ReturnsForbidden() throws Exception {
        AppUser pendingManager = new AppUser();
        pendingManager.setEmail("pendingforbid@example.com");
        pendingManager.setPasswordHash(passwordEncoder.encode("Test@1234"));
        pendingManager.setFirstName("Pending");
        pendingManager.setLastName("Manager");
        pendingManager.setBirthDate(LocalDate.of(2000, 1, 1));
        pendingManager.setGender(UserGender.MALE);
        pendingManager.setRole(UserRole.HOTEL_MANAGER);
        pendingManager.setStatus(UserStatus.PENDING_APPROVAL);
        AppUser savedManager = userRepository.save(pendingManager);

        LoginRequest userLogin = new LoginRequest(testEmail, testPassword);
        MvcResult userResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userLogin)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponse userResponse = objectMapper.readValue(
                userResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        mockMvc.perform(patch("/auth/managers/{userId}/approve", savedManager.getId())
                        .header("Authorization", "Bearer " + userResponse.accessToken()))
                .andExpect(status().isForbidden());
    }

    // ========== FULL FLOW TEST ==========

    @Test
    void testFullAuthFlow_SignUpLoginRefresh() throws Exception {
        String newEmail = "fullflow@example.com";
        String signUpPassword = "SignUpPassword@123";

        SignUpRequest signUpRequest = new SignUpRequest(
                newEmail,
                signUpPassword,
                "Flow",
                "Test",
                LocalDate.of(2000, 1, 1),
                UserGender.MALE,
                "+970599123456",
                "FLOWPASS123",
                "Palestinian",
                null,
                null,
                null,
                UserRole.USER
        );

        MvcResult signUpResult = mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();

        LoginResponse signUpResponse = objectMapper.readValue(
                signUpResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        assertNotNull(signUpResponse.accessToken());
        assertNotNull(signUpResponse.refreshToken());

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + signUpResponse.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(newEmail));

        LoginRequest loginRequest = new LoginRequest(newEmail, signUpPassword);
        MvcResult loginResult = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();

        LoginResponse loginResponse = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        assertNotNull(loginResponse.accessToken());
        assertNotNull(loginResponse.refreshToken());

        String oldRefreshToken = loginResponse.refreshToken();

        RefreshTokenRequest refreshRequest = new RefreshTokenRequest(loginResponse.refreshToken());
        MvcResult refreshResult = mockMvc.perform(post("/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();

        LoginResponse refreshResponse = objectMapper.readValue(
                refreshResult.getResponse().getContentAsString(),
                LoginResponse.class
        );

        assertNotNull(refreshResponse.accessToken());
        assertNotNull(refreshResponse.refreshToken());
        assertNotEquals(oldRefreshToken, refreshResponse.refreshToken());

        mockMvc.perform(get("/auth/me")
                        .header("Authorization", "Bearer " + refreshResponse.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(newEmail));

        String newPassword = "ChangedPassword@456";
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest(
                signUpPassword,
                newPassword,
                newPassword
        );

        mockMvc.perform(put("/auth/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(changePasswordRequest))
                        .header("Authorization", "Bearer " + refreshResponse.accessToken()))
                .andExpect(status().isNoContent());

        LoginRequest newPasswordLogin = new LoginRequest(newEmail, newPassword);
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newPasswordLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }
}