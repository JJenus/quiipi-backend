package com.quiipi.mapper;

import com.quiipi.dto.SubscriptionCreateRequest;
import com.quiipi.dto.SubscriptionResponse;
import com.quiipi.entity.Subscription;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ClientMapper.class, ProjectMapper.class})
public interface SubscriptionMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "userId", ignore = true)
    
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "notificationSent30d", ignore = true)
    @Mapping(target = "notificationSent15d", ignore = true)
    @Mapping(target = "notificationSent7d", ignore = true)
    @Mapping(target = "notificationSent1d", ignore = true)
    Subscription toEntity(SubscriptionCreateRequest request);
    
    @Mapping(target = "daysUntilExpiry", ignore = true)
    @Mapping(target = "expiringSoon", ignore = true)
    @Mapping(target = "expiryStatus", ignore = true)
    SubscriptionResponse toResponse(Subscription subscription);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "client", ignore = true)
    @Mapping(target = "userId", ignore = true)
    
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "notificationSent30d", ignore = true)
    @Mapping(target = "notificationSent15d", ignore = true)
    @Mapping(target = "notificationSent7d", ignore = true)
    @Mapping(target = "notificationSent1d", ignore = true)
    void updateEntity(SubscriptionCreateRequest request, @MappingTarget Subscription subscription);
}
