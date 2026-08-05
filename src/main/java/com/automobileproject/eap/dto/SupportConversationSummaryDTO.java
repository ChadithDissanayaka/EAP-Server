package com.automobileproject.eap.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupportConversationSummaryDTO {
    private UUID shopId;
    private String shopName;
    private String shopSlug;
    private String shopLogoUrl;
    private String latestMessageContent;
    private LocalDateTime latestMessageTime;
    private boolean latestIsFromAdmin;
    private long unreadCount;
}
