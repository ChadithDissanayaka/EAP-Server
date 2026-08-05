package com.automobileproject.eap.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupportChatMessageDTO {
    private UUID id;
    private UUID shopId;
    private String shopName;
    private UUID senderId;
    private String senderName;
    private String senderRole;
    private String content;

    @JsonProperty("isFromAdmin")
    private boolean isFromAdmin;

    @JsonProperty("readStatus")
    private boolean readStatus;

    private LocalDateTime createdAt;
}
