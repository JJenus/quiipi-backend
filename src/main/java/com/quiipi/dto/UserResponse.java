package com.quiipi.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String companyName;
    private String phone;
    private String role;
    private LocalDateTime createdAt;
}
