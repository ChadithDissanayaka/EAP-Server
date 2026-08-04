package com.automobileproject.eap.service;

import com.automobileproject.eap.entity.ROLE_TYPES;
import com.automobileproject.eap.entity.User;
import com.automobileproject.eap.event.AppointmentCreatedEvent;
import com.automobileproject.eap.event.WebSocketNotificationEvent;
import com.automobileproject.eap.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepo userRepo;
    private final com.automobileproject.eap.repo.AppointmentRepo appointmentRepo;

    // ── Event listener for new appointment creation ──────────────────────────

    @EventListener
    @Async("taskExecutor")
    public void handleAppointmentCreated(AppointmentCreatedEvent event) {
        log.info("New appointment created: {}. Notifying admins.", event.getAppointmentId());
        String msg = "New appointment booked by " + event.getCustomerEmail();
        java.util.UUID shopId = appointmentRepo.findById(event.getAppointmentId())
                .map(a -> a.getShop().getId())
                .orElse(null);
        if (shopId != null) {
            sendToAdmins(shopId, event.getNotificationType().name(), event.getAppointmentId().toString(), msg);
        } else {
            log.warn("Could not find shop for created appointment: {}", event.getAppointmentId());
        }
    }

    // ── Targeted notification methods ────────────────────────────────────────

    /**
     * Notify a specific employee by email.
     */
    public void sendToEmployee(String employeeEmail, String type, String appointmentId, String message) {
        log.info("Queuing notification for employee {}. Type: {}", employeeEmail, type);
        eventPublisher.publishEvent(new WebSocketNotificationEvent(
                List.of(employeeEmail), "employee", type, appointmentId, message));
    }

    /**
     * Notify multiple specific employees by email.
     */
    public void sendToEmployees(List<String> employeeEmails, String type, String appointmentId, String message) {
        if (employeeEmails == null || employeeEmails.isEmpty()) return;
        log.info("Queuing notification for employees {}. Type: {}", employeeEmails, type);
        eventPublisher.publishEvent(new WebSocketNotificationEvent(
                employeeEmails, "employee", type, appointmentId, message));
    }

    /**
     * Notify all admins (shop owners).
     */
    public void sendToAdmins(java.util.UUID shopId, String type, String appointmentId, String message) {
        List<String> adminEmails = userRepo.findByShopIdAndRole(shopId, ROLE_TYPES.SHOP_OWNER)
                .stream()
                .map(User::getEmail)
                .collect(Collectors.toList());
        if (adminEmails.isEmpty()) {
            log.warn("No shop owner users found to notify for shop: {}.", shopId);
            return;
        }
        log.info("Queuing notification for shop owners {}. Type: {}", adminEmails, type);
        eventPublisher.publishEvent(new WebSocketNotificationEvent(
                adminEmails, "admin", type, appointmentId, message));
    }

    /**
     * Broadcast a notification to all SaaS Super Admins via the global admin-notifications channel.
     */
    public void sendToSuperAdmins(String type, String referenceId, String message) {
        log.info("Broadcasting notification to all SUPER_ADMIN users. Type: {}, Ref: {}", type, referenceId);
        Map<String, Object> payload = Map.of(
                "id", java.util.UUID.randomUUID().toString(),
                "type", type,
                "appointmentId", referenceId,
                "message", message,
                "timestamp", System.currentTimeMillis()
        );
        messagingTemplate.convertAndSend("/topic/admin-notifications", payload);
    }

    /**
     * Notify a specific customer by email.
     */
    public void sendToCustomer(String customerEmail, String type, String appointmentId, String message) {
        log.info("Queuing notification for customer {}. Type: {}", customerEmail, type);
        eventPublisher.publishEvent(new WebSocketNotificationEvent(
                List.of(customerEmail), "customer", type, appointmentId, message));
    }

    // ── Transactional event handler — delivers STOMP messages after commit ───

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Async("taskExecutor")
    public void handleWebSocketNotificationEvent(WebSocketNotificationEvent event) {
        Map<String, Object> payload = Map.of(
                "id", java.util.UUID.randomUUID().toString(),
                "type", event.getType(),
                "appointmentId", event.getAppointmentId(),
                "message", event.getMessage(),
                "timestamp", System.currentTimeMillis()
        );

        String channel = event.getChannel();
        for (String email : event.getRecipientEmails()) {
            String destination = "/topic/notifications/" + channel + "/" + email;
            log.info("Sending STOMP notification to {}. Type: {}", destination, event.getType());
            messagingTemplate.convertAndSend(destination, payload);
        }
    }
}
