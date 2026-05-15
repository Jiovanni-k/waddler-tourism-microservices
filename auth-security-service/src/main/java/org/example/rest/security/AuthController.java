package org.example.rest.security;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.security.user.UserProfileDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody @Valid LoginRequest req) { return ResponseEntity.ok(authService.login(req.email(), req.password())); }
    @PostMapping("/signup")
    public ResponseEntity<LoginResponse> signUp(@RequestBody @Valid SignUpRequest req) { return ResponseEntity.status(HttpStatus.CREATED).body(authService.signUp(req)); }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestBody @Valid RefreshTokenRequest req) { return ResponseEntity.ok(authService.refreshToken(req.refreshToken())); }
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfileDto.Response> me() { return ResponseEntity.ok(authService.getProfile(SecurityUtil.getCurrentUserId())); }
}
