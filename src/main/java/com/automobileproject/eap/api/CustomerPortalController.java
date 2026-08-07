package com.automobileproject.eap.api;

import com.automobileproject.eap.dto.request.LoginRequestDTO;
import com.automobileproject.eap.dto.request.UserRequestDTO;
import com.automobileproject.eap.dto.response.LoginResponseDTO;
import com.automobileproject.eap.dto.response.ShopPortalResponseDTO;
import com.automobileproject.eap.dto.response.UserResponseDTO;
import com.automobileproject.eap.service.ShopService;
import com.automobileproject.eap.util.StandardResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/portal")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Customer Portal", description = "Public customer-facing endpoints per shop (slug-based)")
public class CustomerPortalController {

    private final ShopService shopService;

    @Operation(summary = "Get shop public page data")
    @GetMapping("/{slug}")
    public ResponseEntity<StandardResponseDTO> getShopPortal(@PathVariable String slug) {
        ShopPortalResponseDTO portal = shopService.getShopPortalData(slug);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Shop portal retrieved successfully")
                        .data(portal)
                        .build());
    }

    @Operation(summary = "Register as a customer for a specific shop")
    @PostMapping("/{slug}/register")
    public ResponseEntity<StandardResponseDTO> registerCustomer(
            @PathVariable String slug, @Valid @RequestBody UserRequestDTO dto) {
        UserResponseDTO response = shopService.registerCustomerForShop(slug, dto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(StandardResponseDTO.builder()
                        .code(201)
                        .message("Registration successful. Please verify your email.")
                        .data(response)
                        .build());
    }

    @Operation(summary = "Login as a customer for a specific shop")
    @PostMapping("/{slug}/login")
    public ResponseEntity<StandardResponseDTO> loginCustomer(
            @PathVariable String slug, @Valid @RequestBody LoginRequestDTO dto) {
        LoginResponseDTO loginResponse = shopService.loginCustomerForShop(slug, dto);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Login successful")
                        .data(loginResponse)
                        .build());
    }
}
