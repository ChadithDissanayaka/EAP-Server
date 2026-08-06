package com.automobileproject.eap.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopPortalResponseDTO {
    private ShopResponseDTO shop;
    private ShopPageResponseDTO page;
    private List<ServiceResponseDTO> services;
    private List<ServiceCategoryResponseDTO> categories;
}
