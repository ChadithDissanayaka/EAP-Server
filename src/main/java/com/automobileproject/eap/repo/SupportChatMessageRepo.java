package com.automobileproject.eap.repo;

import com.automobileproject.eap.entity.SupportChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SupportChatMessageRepo extends JpaRepository<SupportChatMessage, UUID> {

    List<SupportChatMessage> findByShopIdOrderByCreatedAtAsc(UUID shopId);

    long countByShopIdAndReadStatusFalseAndIsFromAdminTrue(UUID shopId);

    long countByShopIdAndReadStatusFalseAndIsFromAdminFalse(UUID shopId);

    @Query("SELECT m FROM SupportChatMessage m WHERE m.shop.id = :shopId ORDER BY m.createdAt DESC LIMIT 1")
    SupportChatMessage findLatestMessageByShopId(@Param("shopId") UUID shopId);

    @Modifying
    @Query("UPDATE SupportChatMessage m SET m.readStatus = true WHERE m.shop.id = :shopId AND m.isFromAdmin = :isFromAdmin AND m.readStatus = false")
    void markMessagesAsRead(@Param("shopId") UUID shopId, @Param("isFromAdmin") boolean isFromAdmin);
}
