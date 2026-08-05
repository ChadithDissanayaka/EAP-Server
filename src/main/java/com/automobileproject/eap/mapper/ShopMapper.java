package com.automobileproject.eap.mapper;

import com.automobileproject.eap.dto.response.ShopResponseDTO;
import com.automobileproject.eap.entity.SUBSCRIPTION_PLAN_TYPES;
import com.automobileproject.eap.entity.Shop;
import com.automobileproject.eap.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Component
public class ShopMapper {

    public ShopResponseDTO toResponseDTO(Shop shop) {
        if (shop == null) {
            throw new ValidationException("Shop entity must not be null");
        }

        LocalDateTime startDate = shop.getCreatedAt() != null ? shop.getCreatedAt() : (shop.getApprovedAt() != null ? shop.getApprovedAt() : LocalDateTime.now());

        // 14-Day Free Trial is ALWAYS stacked and never reduced!
        // Free Trial: 14 Days
        // Monthly Plan: 14 + 30 = 44 Days
        // Annual Plan: 14 + 365 = 379 Days
        LocalDateTime endDate;
        if (shop.getSubscriptionPlan() == SUBSCRIPTION_PLAN_TYPES.WORKSHOP) {
            endDate = startDate.plusDays(14 + 365);
        } else if (shop.getSubscriptionPlan() == SUBSCRIPTION_PLAN_TYPES.NETWORK) {
            endDate = startDate.plusDays(14 + 30);
        } else {
            endDate = startDate.plusDays(14);
        }

        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), endDate);
        if (daysRemaining < 0) {
            daysRemaining = 0;
        }

        return ShopResponseDTO.builder()
                .id(shop.getId())
                .name(shop.getName())
                .slug(shop.getSlug())
                .description(shop.getDescription())
                .address(shop.getAddress())
                .phoneNumber(shop.getPhoneNumber())
                .email(shop.getEmail())
                .logoUrl(shop.getLogoUrl())
                .bannerUrl(shop.getBannerUrl())
                .primaryColor(shop.getPrimaryColor() != null && !shop.getPrimaryColor().isBlank() ? shop.getPrimaryColor() : "#7c3aed")
                .subscriptionPlan(shop.getSubscriptionPlan().name())
                .status(shop.getStatus().name())
                .ownerName(shop.getOwner().getFirstName() + " " + shop.getOwner().getLastName())
                .ownerEmail(shop.getOwner().getEmail())
                .createdAt(shop.getCreatedAt())
                .approvedAt(shop.getApprovedAt())
                .subscriptionStartDate(startDate)
                .subscriptionEndDate(endDate)
                .daysRemaining(daysRemaining)
                .build();
    }
}
