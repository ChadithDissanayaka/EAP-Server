package com.automobileproject.eap.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SuperAdminStatsResponseDTO {
    private long totalShops;
    private long pendingShops;
    private long activeShops;
    private long suspendedShops;
    private long deactivatedShops;
}
