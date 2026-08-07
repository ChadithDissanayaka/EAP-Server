package com.automobileproject.eap.service;

import com.automobileproject.eap.dto.request.ScheduleMeetingRequestDTO;

public interface EmailService {

    void sendVerificationEmail(String toEmail, String verificationToken);

    void sendPasswordResetEmail(String toEmail, String resetToken);

    void sendScheduleMeetingEmail(ScheduleMeetingRequestDTO dto);
}
