package com.automobileproject.eap.repo;

import com.automobileproject.eap.entity.SHOP_STATUS_TYPES;
import com.automobileproject.eap.entity.Shop;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShopRepo extends JpaRepository<Shop, UUID> {

    Optional<Shop> findBySlug(String slug);

    Optional<Shop> findByOwnerId(UUID ownerId);

    List<Shop> findByStatus(SHOP_STATUS_TYPES status);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);

    @Query("SELECT s FROM Shop s WHERE (?1 IS NULL OR ?1 = '' OR LOWER(s.name) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.slug) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.owner.firstName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.owner.lastName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.owner.email) LIKE LOWER(CONCAT('%', ?1, '%'))) AND (?2 IS NULL OR ?2 = '' OR s.status = ?3)")
    Page<Shop> searchShops(String searchText, String statusStr, SHOP_STATUS_TYPES status, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Shop s WHERE (?1 IS NULL OR ?1 = '' OR LOWER(s.name) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.slug) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.owner.firstName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.owner.lastName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(s.owner.email) LIKE LOWER(CONCAT('%', ?1, '%'))) AND (?2 IS NULL OR ?2 = '' OR s.status = ?3)")
    long countSearchShops(String searchText, String statusStr, SHOP_STATUS_TYPES status);
}
