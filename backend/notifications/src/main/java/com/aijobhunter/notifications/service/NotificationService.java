package com.aijobhunter.notifications.service;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.notifications.domain.Notification;
import com.aijobhunter.notifications.repo.NotificationRepository;
import com.aijobhunter.notifications.web.dto.NotificationDtos.NotificationResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;
    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String mailFrom;

    public NotificationService(
            NotificationRepository notificationRepository,
            ObjectMapper objectMapper,
            JavaMailSender mailSender,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:noreply@aijobhunter.local}") String mailFrom) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void notifyUser(UUID tenantId, UUID userId, String type, String title, Map<String, Object> payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload == null ? Map.of() : payload);
        } catch (Exception ex) {
            json = "{}";
        }
        notificationRepository.saveAndFlush(new Notification(UUID.randomUUID(), tenantId, userId, type, title, json));
        log.info("notification tenant={} user={} type={} title={}", tenantId, userId, type, title);
    }

    @Transactional
    public void sendEmail(String to, String subject, String body) {
        if (!mailEnabled) {
            log.info("mail-disabled to={} subject={} body={}", to, subject, body);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> listMine(UserPrincipal principal) {
        return notificationRepository
                .findByTenantIdAndUserIdOrderByCreatedAtDesc(principal.getTenantId(), principal.getUserId())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional
    public NotificationResponse markRead(UserPrincipal principal, UUID id) {
        Notification notification = notificationRepository
                .findByIdAndTenantIdAndUserId(id, principal.getTenantId(), principal.getUserId())
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
        notification.markRead();
        return NotificationResponse.from(notification);
    }

    @Transactional
    public int markAllRead(UserPrincipal principal) {
        List<Notification> list = notificationRepository.findByTenantIdAndUserIdOrderByCreatedAtDesc(
                principal.getTenantId(), principal.getUserId());
        int count = 0;
        for (Notification notification : list) {
            if (!notification.isRead()) {
                notification.markRead();
                count++;
            }
        }
        return count;
    }

    @Transactional(readOnly = true)
    public long unreadCount(UserPrincipal principal) {
        return notificationRepository.countByTenantIdAndUserIdAndReadAtIsNull(
                principal.getTenantId(), principal.getUserId());
    }
}
