package com.aijobhunter.applications.adapter.in.event;

import com.aijobhunter.applications.domain.event.ApplicationCreatedEvent;
import com.aijobhunter.applications.domain.event.ApplicationStageChangedEvent;
import com.aijobhunter.common.port.NotificationPort;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Secondary reaction to application domain events (hexagonal event adapter).
 * Runs after successful commit so notifications never fire on rolled-back work.
 * REQUIRES_NEW ensures the notification write commits independently of the completed command TX.
 */
@Component
public class ApplicationDomainEventListener {

    private final NotificationPort notificationPort;

    public ApplicationDomainEventListener(NotificationPort notificationPort) {
        this.notificationPort = notificationPort;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onCreated(ApplicationCreatedEvent event) {
        notificationPort.notifyUser(
                event.tenantId(),
                event.userId(),
                "APPLICATION_CREATED",
                "Application saved for " + event.jobTitle() + " at " + event.company(),
                Map.of(
                        "applicationId", event.applicationId().toString(),
                        "jobId", event.jobId().toString()));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onStageChanged(ApplicationStageChangedEvent event) {
        notificationPort.notifyUser(
                event.tenantId(),
                event.userId(),
                "APPLICATION_STAGE_CHANGED",
                "Application for " + event.jobTitle() + " moved to " + event.toStage(),
                Map.of(
                        "applicationId", event.applicationId().toString(),
                        "from", event.fromStage().name(),
                        "to", event.toStage().name()));
    }
}
