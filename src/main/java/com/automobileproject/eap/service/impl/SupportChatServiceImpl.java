package com.automobileproject.eap.service.impl;

import com.automobileproject.eap.dto.SendSupportMessageDTO;
import com.automobileproject.eap.dto.SupportChatMessageDTO;
import com.automobileproject.eap.dto.SupportConversationSummaryDTO;
import com.automobileproject.eap.entity.ROLE_TYPES;
import com.automobileproject.eap.entity.Shop;
import com.automobileproject.eap.entity.SupportChatMessage;
import com.automobileproject.eap.entity.User;
import com.automobileproject.eap.exception.EntryNotFoundException;

import com.automobileproject.eap.repo.ShopRepo;
import com.automobileproject.eap.repo.SupportChatMessageRepo;

import com.automobileproject.eap.service.SupportChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import java.util.List;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportChatServiceImpl implements SupportChatService {

    private final SupportChatMessageRepo chatMessageRepo;
    private final ShopRepo shopRepo;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public SupportChatMessageDTO sendMessage(User sender, SendSupportMessageDTO dto) {
        boolean isAdmin = sender.getRole() == ROLE_TYPES.SUPER_ADMIN;
        Shop targetShop;

        if (isAdmin) {
            if (dto.getShopId() == null) {
                throw new IllegalArgumentException("Super Admin must specify shopId");
            }
            targetShop = shopRepo.findById(dto.getShopId())
                    .orElseThrow(() -> new EntryNotFoundException("Shop not found with ID: " + dto.getShopId()));
        } else {
            targetShop = sender.getShop();
            if (targetShop == null) {
                throw new IllegalStateException("User has no associated shop");
            }
        }

        String displayName = isAdmin
                ? "AutoCare Support Team (" + sender.getFirstName() + ")"
                : targetShop.getName();

        SupportChatMessage message = SupportChatMessage.builder()
                .shop(targetShop)
                .sender(sender)
                .senderName(displayName)
                .senderRole(sender.getRole())
                .content(dto.getContent().trim())
                .isFromAdmin(isAdmin)
                .readStatus(false)
                .build();

        SupportChatMessage saved = chatMessageRepo.save(message);
        SupportChatMessageDTO dtoOut = mapToDTO(saved);

        // 1. Broadcast to specific chat thread (for shop owner & admin viewing this shop)
        messagingTemplate.convertAndSend("/topic/support-chat/" + targetShop.getId(), dtoOut);

        // 2. Broadcast to global admin chat stream (for super admin hub overview)
        messagingTemplate.convertAndSend("/topic/support-chat-admin", dtoOut);

        log.info("Support chat message sent by {} for shop {}", sender.getUsername(), targetShop.getName());
        return dtoOut;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportChatMessageDTO> getMessagesForShop(User requester, UUID shopId) {
        validateAccess(requester, shopId);
        return chatMessageRepo.findByShopIdOrderByCreatedAtAsc(shopId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupportConversationSummaryDTO> getAdminConversationsSummary() {
        List<Shop> shops = shopRepo.findAll();
        List<SupportConversationSummaryDTO> summaries = new ArrayList<>();

        for (Shop shop : shops) {
            SupportChatMessage latest = chatMessageRepo.findLatestMessageByShopId(shop.getId());
            long unread = chatMessageRepo.countByShopIdAndReadStatusFalseAndIsFromAdminFalse(shop.getId());

            summaries.add(SupportConversationSummaryDTO.builder()
                    .shopId(shop.getId())
                    .shopName(shop.getName())
                    .shopSlug(shop.getSlug())
                    .shopLogoUrl(shop.getLogoUrl())
                    .latestMessageContent(latest != null ? latest.getContent() : "No messages yet")
                    .latestMessageTime(latest != null ? latest.getCreatedAt() : shop.getCreatedAt())
                    .latestIsFromAdmin(latest != null && latest.isFromAdmin())
                    .unreadCount(unread)
                    .build());
        }

        summaries.sort((a, b) -> b.getLatestMessageTime().compareTo(a.getLatestMessageTime()));
        return summaries;
    }

    @Override
    @Transactional
    public void markAsRead(User requester, UUID shopId) {
        validateAccess(requester, shopId);
        boolean isAdmin = requester.getRole() == ROLE_TYPES.SUPER_ADMIN;
        // If requester is Admin -> mark messages sent by Shop Owner (isFromAdmin = false) as read
        // If requester is Shop Owner -> mark messages sent by Admin (isFromAdmin = true) as read
        chatMessageRepo.markMessagesAsRead(shopId, !isAdmin);
    }

    private void validateAccess(User user, UUID shopId) {
        if (user.getRole() == ROLE_TYPES.SUPER_ADMIN) {
            return;
        }
        if (user.getShop() == null || !user.getShop().getId().equals(shopId)) {
            throw new AccessDeniedException("You do not have permission to access support chat for this shop");
        }
    }

    private SupportChatMessageDTO mapToDTO(SupportChatMessage msg) {
        return SupportChatMessageDTO.builder()
                .id(msg.getId())
                .shopId(msg.getShop().getId())
                .shopName(msg.getShop().getName())
                .senderId(msg.getSender().getId())
                .senderName(msg.getSenderName())
                .senderRole(msg.getSenderRole().name())
                .content(msg.getContent())
                .isFromAdmin(msg.isFromAdmin())
                .readStatus(msg.isReadStatus())
                .createdAt(msg.getCreatedAt())
                .build();
    }
}
