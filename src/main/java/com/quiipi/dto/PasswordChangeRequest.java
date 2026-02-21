package com.quiipi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Password change request")
public class PasswordChangeRequest {
    
    @NotBlank(message = "Current password is required")
    @Schema(description = "Current password", example = "oldPassword123", required = true)
    private String currentPassword;
    
    @NotBlank(message = "New password is required")
    @Size(min = 8, message = "New password must be at least 8 characters")
    @Schema(description = "New password (min 8 characters)", example = "newPassword123", required = true)
    private String newPassword;
    
    @NotBlank(message = "Confirm password is required")
    @Schema(description = "Confirm new password", example = "newPassword123", required = true)
    private String confirmPassword;
}