package com.automobileproject.eap.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UpdateShopProfileRequestDTO {

    @NotBlank(message = "Shop name cannot be blank")
    @Size(max = 100, message = "Shop name must not exceed 100 characters")
    private String name;

    private String description;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;

    @Size(max = 15, message = "Phone number must not exceed 15 characters")
    private String phoneNumber;

    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @Size(max = 1000, message = "Logo URL must not exceed 1000 characters")
    private String logoUrl;

    @Size(max = 1000, message = "Banner URL must not exceed 1000 characters")
    private String bannerUrl;

    @Size(max = 20, message = "Primary color must not exceed 20 characters")
    private String primaryColor;
}
