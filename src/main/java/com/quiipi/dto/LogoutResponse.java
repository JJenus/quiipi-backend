package com.quiipi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Logout response")
public class LogoutResponse {
    
    @Schema(description = "Logout message", example = "Successfully logged out")
    private String message;
}