package com.quiipi.controller;

import com.quiipi.dto.*;
import com.quiipi.security.CurrentUser;
import com.quiipi.security.UserPrincipal;
import com.quiipi.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Endpoints for user authentication and registration")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticates a user with email and password, returns JWT access and refresh tokens")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully authenticated",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = JwtAuthenticationResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid credentials or bad request", content = @Content),
        @ApiResponse(responseCode = "401", description = "Authentication failed", content = @Content)
    })
    public ResponseEntity<JwtAuthenticationResponse> login(
            @Valid @RequestBody @Parameter(description = "Login credentials", required = true) LoginRequest loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getEmail());
        return ResponseEntity.ok(authService.login(loginRequest));
    }
    
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Creates a new user account with the provided information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User successfully registered",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input or email already exists", content = @Content)
    })
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody @Parameter(description = "Registration details", required = true) RegisterRequest registerRequest) {
        log.info("Registration attempt for user: {}", registerRequest.getEmail());
        return ResponseEntity.ok(authService.register(registerRequest));
    }
    
    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh access token", description = "Generates a new access token using a valid refresh token")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token refreshed successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = TokenRefreshResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid refresh token", content = @Content),
        @ApiResponse(responseCode = "401", description = "Refresh token expired or invalid", content = @Content)
    })
    public ResponseEntity<TokenRefreshResponse> refreshToken(
            @Valid @RequestBody @Parameter(description = "Refresh token request", required = true) RefreshTokenRequest refreshTokenRequest) {
        log.info("Token refresh attempt");
        return ResponseEntity.ok(authService.refreshToken(refreshTokenRequest.getRefreshToken()));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logs out the current user by revoking all their refresh tokens")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully logged out",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = LogoutResponse.class)))
    })
    public ResponseEntity<LogoutResponse> logout(@CurrentUser UserPrincipal currentUser) {
        log.info("Logout attempt for user: {}", currentUser.getId());
        return ResponseEntity.ok(authService.logout(currentUser.getId()));
    }
    
    @PostMapping("/logout-all")
    @Operation(summary = "Logout from all devices", description = "Logs out the user from all devices by revoking all refresh tokens")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully logged out from all devices",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = LogoutResponse.class)))
    })
    public ResponseEntity<LogoutResponse> logoutAll(@CurrentUser UserPrincipal currentUser) {
        log.info("Logout from all devices attempt for user: {}", currentUser.getId());
        return ResponseEntity.ok(authService.logoutAll(currentUser.getId()));
    }
    
    @PostMapping("/change-password")
    @Operation(summary = "Change password", description = "Changes the current user's password")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Password changed successfully", content = @Content),
        @ApiResponse(responseCode = "400", description = "Invalid password or passwords do not match", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<Void> changePassword(
            @CurrentUser UserPrincipal currentUser,
            @Valid @RequestBody @Parameter(description = "Password change request", required = true) PasswordChangeRequest passwordChangeRequest) {
        log.info("Password change attempt for user: {}", currentUser.getId());
        authService.changePassword(currentUser.getId(), passwordChangeRequest);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the currently authenticated user's profile")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User profile retrieved successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    public ResponseEntity<UserResponse> getCurrentUser(@CurrentUser UserPrincipal currentUser) {
        log.info("Getting profile for user: {}", currentUser.getId());
        return ResponseEntity.ok(authService.getCurrentUser(currentUser.getId()));
    }
}