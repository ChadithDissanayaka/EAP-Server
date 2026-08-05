package com.automobileproject.eap.service;

import com.automobileproject.eap.dto.SendSupportMessageDTO;
import com.automobileproject.eap.dto.SupportChatMessageDTO;
import com.automobileproject.eap.dto.SupportConversationSummaryDTO;
import com.automobileproject.eap.entity.User;

import java.util.List;
import java.util.UUID;

public interface SupportChatService {
    SupportChatMessageDTO sendMessage(User sender, SendSupportMessageDTO dto);
    List<SupportChatMessageDTO> getMessagesForShop(User requester, UUID shopId);
    List<SupportConversationSummaryDTO> getAdminConversationsSummary();
    void markAsRead(User requester, UUID shopId);
}
