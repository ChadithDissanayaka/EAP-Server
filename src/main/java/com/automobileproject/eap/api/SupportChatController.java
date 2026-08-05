package com.automobileproject.eap.api;

import com.automobileproject.eap.dto.SendSupportMessageDTO;
import com.automobileproject.eap.dto.SupportChatMessageDTO;
import com.automobileproject.eap.dto.SupportConversationSummaryDTO;
import com.automobileproject.eap.entity.User;
import com.automobileproject.eap.exception.ValidationException;
import com.automobileproject.eap.repo.UserRepo;
import com.automobileproject.eap.service.SupportChatService;
import com.automobileproject.eap.util.StandardResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/support-chat")
@RequiredArgsConstructor
@Tag(name = "Support Chat", description = "Real-time 24/7 Support Chat endpoints")
public class SupportChatController {

    private final SupportChatService supportChatService;
    private final UserRepo userRepo;

    @Operation(summary = "Send a support chat message")
    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<StandardResponseDTO> sendMessage(
            @Valid @RequestBody SendSupportMessageDTO dto,
            Authentication auth) {
        User currentUser = extractUser(auth);
        SupportChatMessageDTO message = supportChatService.sendMessage(currentUser, dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(StandardResponseDTO.builder()
                        .code(201)
                        .message("Message sent successfully")
                        .data(message)
                        .build());
    }

    @Operation(summary = "Get support chat messages for a shop")
    @GetMapping("/messages/{shopId}")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<StandardResponseDTO> getMessages(
            @PathVariable UUID shopId,
            Authentication auth) {
        User currentUser = extractUser(auth);
        List<SupportChatMessageDTO> messages = supportChatService.getMessagesForShop(currentUser, shopId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Support chat history retrieved")
                        .data(messages)
                        .build());
    }

    @Operation(summary = "Get all support conversations summary (Super Admin only)")
    @GetMapping("/admin/conversations")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<StandardResponseDTO> getAdminConversations(Authentication auth) {
        List<SupportConversationSummaryDTO> summaries = supportChatService.getAdminConversationsSummary();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Admin conversations retrieved")
                        .data(summaries)
                        .build());
    }

    @Operation(summary = "Mark support messages as read for a shop")
    @PostMapping("/read/{shopId}")
    @PreAuthorize("hasAnyRole('SHOP_OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<StandardResponseDTO> markAsRead(
            @PathVariable UUID shopId,
            Authentication auth) {
        User currentUser = extractUser(auth);
        supportChatService.markAsRead(currentUser, shopId);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(StandardResponseDTO.builder()
                        .code(200)
                        .message("Messages marked as read")
                        .build());
    }

    private User extractUser(Authentication auth) {
        String email = auth.getName();
        return userRepo.findByEmail(email)
                .orElseThrow(() -> new ValidationException("Authenticated user not found"));
    }
}
