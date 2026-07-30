package com.aijobhunter.notifications.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.notifications.domain.Notification;
import com.aijobhunter.notifications.repo.NotificationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

class NotificationServiceTest {

    private NotificationRepository repository;
    private NotificationService service;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        repository = mock(NotificationRepository.class);
        service = new NotificationService(
                repository, new ObjectMapper(), mock(JavaMailSender.class), false, "noreply@test");
        principal = new UserPrincipal(
                UUID.randomUUID(), UUID.randomUUID(), "u@t.com", "h", true, Set.of("MEMBER"));
        when(repository.saveAndFlush(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
        when(repository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void notifyUserPersists() {
        service.notifyUser(principal.getTenantId(), principal.getUserId(), "T", "Hello", Map.of("a", 1));
        verify(repository).saveAndFlush(any(Notification.class));
    }

    @Test
    void markReadSetsTimestamp() {
        Notification n = new Notification(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), "T", "Hi", "{}");
        when(repository.findByIdAndTenantIdAndUserId(n.getId(), principal.getTenantId(), principal.getUserId()))
                .thenReturn(Optional.of(n));
        var response = service.markRead(principal, n.getId());
        assertTrue(response.read());
    }

    @Test
    void markAllReadCountsUnreadOnly() {
        Notification unread = new Notification(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), "T", "A", "{}");
        Notification read = new Notification(
                UUID.randomUUID(), principal.getTenantId(), principal.getUserId(), "T", "B", "{}");
        read.markRead();
        when(repository.findByTenantIdAndUserIdOrderByCreatedAtDesc(principal.getTenantId(), principal.getUserId()))
                .thenReturn(List.of(unread, read));
        assertEquals(1, service.markAllRead(principal));
    }
}
