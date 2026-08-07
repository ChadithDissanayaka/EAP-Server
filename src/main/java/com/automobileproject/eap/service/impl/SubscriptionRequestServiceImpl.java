package com.automobileproject.eap.service.impl;

import com.automobileproject.eap.dto.request.SubscriptionRequestCreateDTO;
import com.automobileproject.eap.dto.request.SubscriptionRequestReviewDTO;
import com.automobileproject.eap.dto.response.PagedResponseDTO;
import com.automobileproject.eap.dto.response.SubscriptionRequestResponseDTO;
import com.automobileproject.eap.entity.Shop;
import com.automobileproject.eap.entity.SubscriptionRequest;
import com.automobileproject.eap.entity.User;
import com.automobileproject.eap.exception.EntryNotFoundException;
import com.automobileproject.eap.exception.ValidationException;
import com.automobileproject.eap.repo.ShopRepo;
import com.automobileproject.eap.repo.SubscriptionRequestRepo;
import com.automobileproject.eap.repo.UserRepo;
import com.automobileproject.eap.service.NotificationService;
import com.automobileproject.eap.service.SubscriptionRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionRequestServiceImpl implements SubscriptionRequestService {

    private final SubscriptionRequestRepo requestRepo;
    private final ShopRepo shopRepo;
    private final UserRepo userRepo;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public SubscriptionRequestResponseDTO createRequest(UUID shopId, UUID userId, SubscriptionRequestCreateDTO dto) {
        Shop shop = shopRepo.findById(shopId)
                .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + shopId));
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new EntryNotFoundException("User not found with ID: " + userId));

        if (shop.getSubscriptionPlan() == dto.getRequestedPlan()) {
            throw new ValidationException("Shop is already on the " + dto.getRequestedPlan() + " plan.");
        }

        SubscriptionRequest request = SubscriptionRequest.builder()
                .shop(shop)
                .requestedBy(user)
                .currentPlan(shop.getSubscriptionPlan())
                .requestedPlan(dto.getRequestedPlan())
                .status("PENDING")
                .message(dto.getMessage())
                .build();

        SubscriptionRequest saved = requestRepo.save(request);
        log.info("Created subscription plan request for shop {} to move to {}", shop.getName(), dto.getRequestedPlan());

        // Notify SaaS Admin of incoming subscription upgrade request
        notificationService.sendToSuperAdmins("NEW_SUBSCRIPTION_REQUEST", saved.getId().toString(),
                "New subscription upgrade request from '" + shop.getName() + "' to " + dto.getRequestedPlan() + " plan. Review pending.");

        return mapToDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionRequestResponseDTO> getRequestsByShop(UUID shopId) {
        return requestRepo.findByShopIdOrderByCreatedAtDesc(shopId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionRequestResponseDTO> getAllRequests() {
        return requestRepo.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponseDTO<SubscriptionRequestResponseDTO> searchSubscriptionRequests(String searchText, int page, int size) {
        String text = (searchText != null && !searchText.isBlank()) ? searchText.trim() : "";
        org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by("createdAt").descending());
        org.springframework.data.domain.Page<SubscriptionRequest> reqPage = requestRepo.searchSubscriptionRequests(text, pageable);
        long count = requestRepo.countSearchSubscriptionRequests(text);

        List<SubscriptionRequestResponseDTO> dtoList = reqPage.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return PagedResponseDTO.<SubscriptionRequestResponseDTO>builder()
                .dataList(dtoList)
                .dataCount(count)
                .build();
    }

    @Override
    @Transactional
    public SubscriptionRequestResponseDTO reviewRequest(UUID requestId, SubscriptionRequestReviewDTO dto) {
        SubscriptionRequest request = requestRepo.findById(requestId)
                .orElseThrow(() -> new EntryNotFoundException("Subscription request not found with ID: " + requestId));

        String newStatus = dto.getStatus().toUpperCase();
        if (!"APPROVED".equals(newStatus) && !"REJECTED".equals(newStatus)) {
            throw new ValidationException("Status must be APPROVED or REJECTED");
        }

        request.setStatus(newStatus);
        request.setAdminNote(dto.getAdminNote());

        if ("APPROVED".equals(newStatus)) {
            Shop shop = request.getShop();
            shop.setSubscriptionPlan(request.getRequestedPlan());
            shop.setApprovedAt(java.time.LocalDateTime.now());
            shop.setStatus(com.automobileproject.eap.entity.SHOP_STATUS_TYPES.ACTIVE);
            shopRepo.save(shop);
            log.info("Approved subscription change for shop {}. New plan: {}", shop.getName(), shop.getSubscriptionPlan());

            notificationService.sendToAdmins(shop.getId(), "SUBSCRIPTION_APPROVED", requestId.toString(),
                    "Your subscription change request to " + request.getRequestedPlan() + " has been APPROVED! Your plan has been upgraded.");
        } else {
            log.info("Rejected subscription change for shop {}", request.getShop().getName());

            notificationService.sendToAdmins(request.getShop().getId(), "SUBSCRIPTION_REJECTED", requestId.toString(),
                    "Your subscription change request to " + request.getRequestedPlan() + " has been REJECTED by SaaS Administration.");
        }

        SubscriptionRequest updated = requestRepo.save(request);
        return mapToDTO(updated);
    }

    private SubscriptionRequestResponseDTO mapToDTO(SubscriptionRequest req) {
        return SubscriptionRequestResponseDTO.builder()
                .id(req.getId())
                .shopId(req.getShop().getId())
                .shopName(req.getShop().getName())
                .requestedById(req.getRequestedBy().getId())
                .requestedByName(req.getRequestedBy().getFirstName() + " " + req.getRequestedBy().getLastName())
                .requestedByEmail(req.getRequestedBy().getEmail())
                .currentPlan(req.getCurrentPlan().name())
                .requestedPlan(req.getRequestedPlan().name())
                .status(req.getStatus())
                .message(req.getMessage())
                .adminNote(req.getAdminNote())
                .createdAt(req.getCreatedAt())
                .updatedAt(req.getUpdatedAt())
                .build();
    }
}
