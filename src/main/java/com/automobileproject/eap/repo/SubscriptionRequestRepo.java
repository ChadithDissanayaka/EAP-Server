package com.automobileproject.eap.repo;

import com.automobileproject.eap.entity.SubscriptionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SubscriptionRequestRepo extends JpaRepository<SubscriptionRequest, UUID> {
    List<SubscriptionRequest> findByShopIdOrderByCreatedAtDesc(UUID shopId);
    List<SubscriptionRequest> findAllByOrderByCreatedAtDesc();

    @Query("SELECT r FROM SubscriptionRequest r WHERE (?1 IS NULL OR ?1 = '' OR LOWER(r.shop.name) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(r.requestedBy.firstName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(r.requestedBy.lastName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(r.message) LIKE LOWER(CONCAT('%', ?1, '%')))")
    Page<SubscriptionRequest> searchSubscriptionRequests(String searchText, Pageable pageable);

    @Query("SELECT COUNT(r) FROM SubscriptionRequest r WHERE (?1 IS NULL OR ?1 = '' OR LOWER(r.shop.name) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(r.requestedBy.firstName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(r.requestedBy.lastName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(r.message) LIKE LOWER(CONCAT('%', ?1, '%')))")
    long countSearchSubscriptionRequests(String searchText);
}
