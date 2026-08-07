package com.automobileproject.eap.api;

import com.automobileproject.eap.dto.request.ScheduleMeetingRequestDTO;
import com.automobileproject.eap.service.EmailService;
import com.automobileproject.eap.util.StandardResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicSupportController {

    private final EmailService emailService;

    @PostMapping("/schedule-meeting")
    public ResponseEntity<StandardResponseDTO> scheduleMeeting(@Valid @RequestBody ScheduleMeetingRequestDTO dto) {
        emailService.sendScheduleMeetingEmail(dto);
        return ResponseEntity.status(HttpStatus.OK).body(
            new StandardResponseDTO(200, "Meeting request submitted successfully. Our team will contact you shortly!", null)
        );
    }
}
