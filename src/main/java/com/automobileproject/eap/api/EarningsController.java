package com.automobileproject.eap.api;

import com.automobileproject.eap.dto.response.EarningsPeriodDTO;
import com.automobileproject.eap.dto.response.EarningsSummaryDTO;
import com.automobileproject.eap.dto.response.TechHoursDTO;
import com.automobileproject.eap.service.EarningsService;
import com.automobileproject.eap.service.UserService;
import com.automobileproject.eap.util.StandardResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/shop-owner/earnings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SHOP_OWNER')")
@Tag(name = "Earnings", description = "Shop earnings & revenue analytics for shop owners")
public class EarningsController {

    private final EarningsService earningsService;
    private final UserService userService;

    @Operation(summary = "Get earnings summary (week, month, year totals)")
    @GetMapping("/summary")
    public ResponseEntity<StandardResponseDTO> getSummary(Authentication auth) {
        UUID shopId = userService.getShopIdByEmail(auth.getName());
        EarningsSummaryDTO summary = earningsService.getSummary(shopId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Earnings summary retrieved")
                        .data(summary)
                        .build());
    }

    @Operation(summary = "Get daily earnings breakdown for the current week")
    @GetMapping("/weekly")
    public ResponseEntity<StandardResponseDTO> getWeekly(Authentication auth) {
        UUID shopId = userService.getShopIdByEmail(auth.getName());
        List<EarningsPeriodDTO> data = earningsService.getWeeklyBreakdown(shopId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Weekly breakdown retrieved")
                        .data(data)
                        .build());
    }

    @Operation(summary = "Get weekly earnings breakdown for the current month")
    @GetMapping("/monthly")
    public ResponseEntity<StandardResponseDTO> getMonthly(Authentication auth) {
        UUID shopId = userService.getShopIdByEmail(auth.getName());
        List<EarningsPeriodDTO> data = earningsService.getMonthlyBreakdown(shopId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Monthly breakdown retrieved")
                        .data(data)
                        .build());
    }

    @Operation(summary = "Get monthly earnings breakdown for the current year")
    @GetMapping("/yearly")
    public ResponseEntity<StandardResponseDTO> getYearly(Authentication auth) {
        UUID shopId = userService.getShopIdByEmail(auth.getName());
        List<EarningsPeriodDTO> data = earningsService.getYearlyBreakdown(shopId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Yearly breakdown retrieved")
                        .data(data)
                        .build());
    }

    @Operation(summary = "Get technician work hours for this week and this month")
    @GetMapping("/tech-hours")
    public ResponseEntity<StandardResponseDTO> getTechHours(Authentication auth) {
        UUID shopId = userService.getShopIdByEmail(auth.getName());
        List<TechHoursDTO> data = earningsService.getTechHours(shopId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Technician hours retrieved")
                        .data(data)
                        .build());
    }
}
