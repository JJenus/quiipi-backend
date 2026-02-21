package com.quiipi.controller;

import com.quiipi.dto.SubscriptionCreateRequest;
import com.quiipi.dto.SubscriptionRenewalRequest;
import com.quiipi.dto.SubscriptionResponse;
import com.quiipi.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscription Management", description = "Endpoints for managing subscriptions (domains, hosting, etc.)")
public class SubscriptionController {
    
    private final SubscriptionService subscriptionService;
    
    @GetMapping
    @Operation(summary = "Get all subscriptions", description = "Returns a list of all subscriptions with optional filters")
    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions(type, status));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get subscription by ID", description = "Returns detailed information about a specific subscription")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable String id) {
        return ResponseEntity.ok(subscriptionService.getSubscription(id));
    }
    
    @PostMapping
    @Operation(summary = "Create new subscription", description = "Creates a new subscription (domain, hosting, etc.)")
    public ResponseEntity<SubscriptionResponse> createSubscription(
            @Valid @RequestBody SubscriptionCreateRequest request) {
        return new ResponseEntity<>(subscriptionService.createSubscription(request), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update subscription", description = "Updates an existing subscription")
    public ResponseEntity<SubscriptionResponse> updateSubscription(
            @PathVariable String id,
            @Valid @RequestBody SubscriptionCreateRequest request) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(id, request));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete subscription", description = "Deletes a subscription")
    public ResponseEntity<Void> deleteSubscription(@PathVariable String id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/renew")
    @Operation(summary = "Renew subscription", description = "Records a subscription renewal")
    public ResponseEntity<SubscriptionResponse> renewSubscription(
            @PathVariable String id,
            @Valid @RequestBody SubscriptionRenewalRequest request) {
        request.setSubscriptionId(id);
        return ResponseEntity.ok(subscriptionService.renewSubscription(request));
    }
    
    @GetMapping("/expiring")
    @Operation(summary = "Get expiring subscriptions", description = "Returns subscriptions expiring within the specified days")
    public ResponseEntity<List<SubscriptionResponse>> getExpiringSubscriptions(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(subscriptionService.getExpiringSubscriptions(days));
    }
    
    @GetMapping("/expired")
    @Operation(summary = "Get expired subscriptions", description = "Returns all expired subscriptions")
    public ResponseEntity<List<SubscriptionResponse>> getExpiredSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getExpiredSubscriptions());
    }
    
    @GetMapping("/domains")
    @Operation(summary = "Get domain subscriptions", description = "Returns all domain subscriptions")
    public ResponseEntity<List<SubscriptionResponse>> getDomainSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getDomainSubscriptions());
    }
    
    @PatchMapping("/{id}/notify")
    @Operation(summary = "Trigger expiry notification", description = "Manually triggers an expiry notification for a subscription")
    public ResponseEntity<Void> triggerExpiryNotification(@PathVariable String id) {
        subscriptionService.triggerExpiryNotification(id);
        return ResponseEntity.ok().build();
    }
}