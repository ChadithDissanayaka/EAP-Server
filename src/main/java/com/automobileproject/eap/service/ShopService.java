package com.automobileproject.eap.service;

import com.automobileproject.eap.dto.request.LoginRequestDTO;
import com.automobileproject.eap.dto.request.ShopRegistrationRequestDTO;
import com.automobileproject.eap.dto.request.UpdateShopProfileRequestDTO;
import com.automobileproject.eap.dto.request.UserRequestDTO;
import com.automobileproject.eap.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface ShopService {

    ShopResponseDTO registerShop(ShopRegistrationRequestDTO dto);

    ShopResponseDTO getShopById(UUID shopId);

    ShopResponseDTO getShopBySlug(String slug);

    List<ShopResponseDTO> getAllShops();

    PagedResponseDTO<ShopResponseDTO> searchShops(String searchText, String status, int page, int size);

    List<ShopResponseDTO> getShopsByStatus(String status);

    ShopResponseDTO approveShop(UUID shopId);

    ShopResponseDTO activateShop(UUID shopId);

    ShopResponseDTO deactivateShop(UUID shopId);

    ShopResponseDTO suspendShop(UUID shopId);

    ShopResponseDTO upgradePlan(UUID shopId, String plan);

    long countByStatus(String status);

    long countAll();

    ShopResponseDTO updateSlug(UUID shopId, String slug);

    ShopResponseDTO updateShopProfile(UUID shopId, UpdateShopProfileRequestDTO dto);

    ShopPortalResponseDTO getShopPortalData(String slug);

    UserResponseDTO registerCustomerForShop(String slug, UserRequestDTO dto);

    LoginResponseDTO loginCustomerForShop(String slug, LoginRequestDTO dto);

    SuperAdminStatsResponseDTO getDashboardStats();
}
