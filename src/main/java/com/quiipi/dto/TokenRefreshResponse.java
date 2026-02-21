package com.quiipi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Token refresh response")
public class TokenRefreshResponse {
    
    @JsonProperty("access_token")
    @Schema(description = "New JWT access token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;
    
    @JsonProperty("refresh_token")
    @Schema(description = "Existing refresh token", example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String refreshToken;
    
    @JsonProperty("token_type")
    @Schema(description = "Token type", example = "Bearer")
    private String tokenType;
    
    @JsonProperty("expires_in")
    @Schema(description = "Token expiration time in seconds", example = "86400")
    private long expiresIn;
}