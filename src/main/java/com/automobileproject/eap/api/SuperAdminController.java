package com.automobileproject.eap.api;

import com.automobileproject.eap.dto.request.SubscriptionRequestReviewDTO;
import com.automobileproject.eap.dto.response.PagedResponseDTO;
import com.automobileproject.eap.dto.response.ShopResponseDTO;
import com.automobileproject.eap.dto.response.SubscriptionRequestResponseDTO;
import com.automobileproject.eap.dto.response.SuperAdminStatsResponseDTO;
import com.automobileproject.eap.service.ShopService;
import com.automobileproject.eap.service.SubscriptionRequestService;
import com.automobileproject.eap.util.StandardResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/super-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
@Tag(name = "Super Admin", description = "Platform-level shop management (Super Admin only)")
public class SuperAdminController {

    private final ShopService shopService;
    private final SubscriptionRequestService subscriptionRequestService;

    @Operation(summary = "Get all shops with pagination and search")
    @GetMapping("/shops")
    public ResponseEntity<StandardResponseDTO> getAllShops(
            @RequestParam(defaultValue = "") String searchText,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {
        PagedResponseDTO<ShopResponseDTO> shops = shopService.searchShops(searchText, status, page, size);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shops retrieved successfully")
                        .data(shops)
                        .build());
    }

    @Operation(summary = "Get shop by ID")
    @GetMapping("/shops/{id}")
    public ResponseEntity<StandardResponseDTO> getShopById(@PathVariable UUID id) {
        ShopResponseDTO shop = shopService.getShopById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop retrieved successfully")
                        .data(shop)
                        .build());
    }

    @Operation(summary = "Approve a pending shop")
    @PutMapping("/shops/{id}/approve")
    public ResponseEntity<StandardResponseDTO> approveShop(@PathVariable UUID id) {
        ShopResponseDTO shop = shopService.approveShop(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop approved and activated successfully")
                        .data(shop)
                        .build());
    }

    @Operation(summary = "Activate a shop")
    @PutMapping("/shops/{id}/activate")
    public ResponseEntity<StandardResponseDTO> activateShop(@PathVariable UUID id) {
        ShopResponseDTO shop = shopService.activateShop(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop activated successfully")
                        .data(shop)
                        .build());
    }

    @Operation(summary = "Deactivate a shop")
    @PutMapping("/shops/{id}/deactivate")
    public ResponseEntity<StandardResponseDTO> deactivateShop(@PathVariable UUID id) {
        ShopResponseDTO shop = shopService.deactivateShop(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop deactivated successfully")
                        .data(shop)
                        .build());
    }

    @Operation(summary = "Suspend a shop")
    @PutMapping("/shops/{id}/suspend")
    public ResponseEntity<StandardResponseDTO> suspendShop(@PathVariable UUID id) {
        ShopResponseDTO shop = shopService.suspendShop(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop suspended successfully")
                        .data(shop)
                        .build());
    }

    @Operation(summary = "Upgrade shop subscription plan")
    @PutMapping("/shops/{id}/upgrade-plan")
    public ResponseEntity<StandardResponseDTO> upgradePlan(
            @PathVariable UUID id, @RequestParam String plan) {
        ShopResponseDTO shop = shopService.upgradePlan(id, plan);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop plan upgraded successfully")
                        .data(shop)
                        .build());
    }

    @Operation(summary = "Get dashboard statistics")
    @GetMapping("/stats")
    public ResponseEntity<StandardResponseDTO> getStats() {
        SuperAdminStatsResponseDTO stats = shopService.getDashboardStats();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Stats retrieved successfully")
                        .data(stats)
                        .build());
    }

    // ── Subscription Change Requests Management ──────────────────────────────

    @Operation(summary = "Get all shop subscription change requests with pagination and search")
    @GetMapping("/subscription-requests")
    public ResponseEntity<StandardResponseDTO> getAllSubscriptionRequests(
            @RequestParam(defaultValue = "") String searchText,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size) {
        PagedResponseDTO<SubscriptionRequestResponseDTO> requests = subscriptionRequestService.searchSubscriptionRequests(searchText, page, size);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Subscription requests retrieved successfully")
                        .data(requests)
                        .build());
    }

    @Operation(summary = "Review (approve/reject) a subscription change request")
    @PutMapping("/subscription-requests/{id}/review")
    public ResponseEntity<StandardResponseDTO> reviewSubscriptionRequest(
            @PathVariable UUID id, @Valid @RequestBody SubscriptionRequestReviewDTO dto) {
        SubscriptionRequestResponseDTO response = subscriptionRequestService.reviewRequest(id, dto);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Subscription request reviewed successfully")
                        .data(response)
                        .build());
    }
}
