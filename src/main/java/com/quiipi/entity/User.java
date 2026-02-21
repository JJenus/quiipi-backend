package com.quiipi.entity;

import com.quiipi.entity.enums.AccountStatus;
import com.quiipi.entity.enums.UserRole;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "users")
@Data
public class User extends BaseTenantEntity {
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "first_name")
    private String firstName;
    
    @Column(name = "last_name")
    private String lastName;
    
    @Column(name = "company_name")
    private String companyName;
    
    private String phone;
    
    private String timezone;
    
    private String locale;
    
    @Enumerated(EnumType.STRING)
    private UserRole role;
    
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    
    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;
}