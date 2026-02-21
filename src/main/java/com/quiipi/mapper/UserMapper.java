package com.quiipi.mapper;

import com.quiipi.dto.UserResponse;
import com.quiipi.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    
    UserResponse toResponse(User user);
}
