package com.automobileproject.eap.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SendSupportMessageDTO {
    private UUID shopId;

    @NotBlank(message = "Message content cannot be blank")
    private String content;
}
