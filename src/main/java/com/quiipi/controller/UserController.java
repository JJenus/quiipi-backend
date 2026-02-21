package com.quiipi.controller;

import com.quiipi.dto.UserResponse;
import com.quiipi.security.CurrentUser;
import com.quiipi.security.UserPrincipal;
import com.quiipi.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "Endpoints for user profile management")
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Returns the current user's profile")
    public ResponseEntity<UserResponse> getProfile(@CurrentUser UserPrincipal currentUser) {
        log.info("Getting profile for user: {}", currentUser.getId());
        return ResponseEntity.ok(userService.getUserProfile(currentUser.getId()));
    }
}