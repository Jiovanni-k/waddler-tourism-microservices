package org.example.rest.security;

import org.example.rest.security.user.AppUser;
import org.example.rest.security.user.UserGender;
import org.example.rest.security.user.UserRepository;
import org.example.rest.security.user.UserRole;
import org.example.rest.security.user.UserStatus;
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

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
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

        MvcResult result = mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();

        assertTrue(userRepository.existsByEmail("newuser@example.com"));
    }

    @Test
    void testSignUp_WithDuplicateEmail_ReturnsConflict() throws Exception {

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
                .andExpect(status().isBadRequest());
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

    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        if (!req.newPassword().equals(req.confirmPassword()))
            throw new AuthException("New password and confirmation do not match");

        Long userId = SecurityUtil.getCurrentUserId();
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException("User not found"));

        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash()))
            throw new AuthException("Current password is incorrect");

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);

        refreshTokenRepository.deleteByUser(user);
    }
}