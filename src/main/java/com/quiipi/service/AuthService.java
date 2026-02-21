package com.quiipi.service;

import com.quiipi.dto.*;
import com.quiipi.entity.RefreshToken;
import com.quiipi.entity.User;
import com.quiipi.entity.enums.AccountStatus;
import com.quiipi.entity.enums.UserRole;
import com.quiipi.exception.BadRequestException;
import com.quiipi.exception.ResourceNotFoundException;
import com.quiipi.exception.UnauthorizedException;
import com.quiipi.repository.RefreshTokenRepository;
import com.quiipi.repository.UserRepository;
import com.quiipi.security.JwtTokenProvider;
import com.quiipi.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final HttpServletRequest request;
    
    private static final long REFRESH_TOKEN_VALIDITY_DAYS = 7;
    
    @Transactional
    public JwtAuthenticationResponse login(LoginRequest loginRequest) {
        log.info("Authenticating user: {}", loginRequest.getEmail());
        
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            User user = userRepository.findById(userPrincipal.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            
            user.setLastLoginAt(LocalDateTime.now());
            userRepository.save(user);
            
            String accessToken = tokenProvider.generateToken(authentication);
            RefreshToken refreshToken = createRefreshToken(user);
            
            log.info("User logged in successfully: {}", loginRequest.getEmail());
            
            return new JwtAuthenticationResponse(
                    accessToken,
                    refreshToken.getToken(),
                    "Bearer",
                    mapToUserResponse(user)
            );
            
        } catch (Exception e) {
            log.error("Authentication failed for user: {}", loginRequest.getEmail(), e);
            throw new UnauthorizedException("Invalid email or password");
        }
    }
    
    @Transactional
    public UserResponse register(RegisterRequest registerRequest) {
        log.info("Registering new user: {}", registerRequest.getEmail());
        
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Email already in use");
        }
        
        User user = new User();
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setCompanyName(registerRequest.getCompanyName());
        user.setPhone(registerRequest.getPhone());
        user.setRole(UserRole.ADMIN);
        user.setStatus(AccountStatus.ACTIVE);
        
        User savedUser = userRepository.save(user);
        
        log.info("User registered successfully: {}", registerRequest.getEmail());
        
        return mapToUserResponse(savedUser);
    }
    
    @Transactional
    public TokenRefreshResponse refreshToken(String refreshToken) {
        log.info("Refreshing access token");
        
        RefreshToken token = refreshTokenRepository.findByToken(refreshToken)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));
        
        if (token.isRevoked()) {
            throw new BadRequestException("Refresh token has been revoked");
        }
        
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("Refresh token has expired. Please login again.");
        }
        
        User user = token.getUser();
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userPrincipal, null, userPrincipal.getAuthorities());
        
        String newAccessToken = tokenProvider.generateToken(authentication);
        
        log.info("Access token refreshed for user: {}", user.getEmail());
        
        return new TokenRefreshResponse(
                newAccessToken,
                token.getToken(),
                "Bearer",
                86400
        );
    }
    
    @Transactional
    public LogoutResponse logout(String userId) {
        log.info("Logging out user: {}", userId);
        
        refreshTokenRepository.revokeAllUserTokens(userId);
        SecurityContextHolder.clearContext();
        
        log.info("User logged out successfully: {}", userId);
        
        return new LogoutResponse("Successfully logged out");
    }
    
    @Transactional
    public LogoutResponse logoutAll(String userId) {
        log.info("Logging out user from all devices: {}", userId);
        
        refreshTokenRepository.deleteByUserId(userId);
        SecurityContextHolder.clearContext();
        
        log.info("User logged out from all devices: {}", userId);
        
        return new LogoutResponse("Successfully logged out from all devices");
    }
    
    @Transactional 
    public void changePassword(String userId, PasswordChangeRequest passwordChangeRequest) {
        log.info("Changing password for user: {}", userId);
        
        if (!passwordChangeRequest.getNewPassword().equals(passwordChangeRequest.getConfirmPassword())) {
            throw new BadRequestException("New passwords do not match");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!passwordEncoder.matches(passwordChangeRequest.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        
        user.setPasswordHash(passwordEncoder.encode(passwordChangeRequest.getNewPassword()));
        userRepository.save(user);
        
        refreshTokenRepository.revokeAllUserTokens(userId);
        
        log.info("Password changed successfully for user: {}", userId);
    }
    
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        return mapToUserResponse(user);
    }
    
    private RefreshToken createRefreshToken(User user) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plus(REFRESH_TOKEN_VALIDITY_DAYS, ChronoUnit.DAYS));
        refreshToken.setRevoked(false);
        refreshToken.setDeviceInfo(request.getHeader("User-Agent"));
        refreshToken.setIpAddress(getClientIP());
        
        limitActiveSessions(user, 5);
        
        return refreshTokenRepository.save(refreshToken);
    }
    
    private void limitActiveSessions(User user, int maxSessions) {
        List<RefreshToken> activeTokens = refreshTokenRepository.findByUserAndRevokedFalseOrderByCreatedAtDesc(user);
        
        if (activeTokens.size() >= maxSessions) {
            activeTokens.stream()
                .sorted((t1, t2) -> t1.getCreatedAt().compareTo(t2.getCreatedAt()))
                .limit(activeTokens.size() - maxSessions + 1)
                .forEach(token -> {
                    token.setRevoked(true);
                    refreshTokenRepository.save(token);
                });
        }
    }
    
    private String getClientIP() {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }
    
    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setCompanyName(user.getCompanyName());
        response.setPhone(user.getPhone());
        response.setRole(user.getRole().name());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}