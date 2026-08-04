package com.automobileproject.eap.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "support_chat_messages")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupportChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(nullable = false, length = 100)
    private String senderName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ROLE_TYPES senderRole;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @com.fasterxml.jackson.annotation.JsonProperty("isFromAdmin")
    @Column(nullable = false)
    private boolean isFromAdmin;

    @com.fasterxml.jackson.annotation.JsonProperty("readStatus")
    @Column(nullable = false)
    @Builder.Default
    private boolean readStatus = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
