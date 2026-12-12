package net.essoktani.notificationservice;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

@RestController
class CreditNotifications {
    private static final Logger log = LoggerFactory.getLogger(CreditNotifications.class);

    private final JdbcClient db;
    private final JsonMapper json;

    CreditNotifications(JdbcClient db, JsonMapper json) {
        this.db = db;
        this.json = json;
    }

    @Bean
    DefaultErrorHandler notificationRetry() {
        return new DefaultErrorHandler(new FixedBackOff(2000L, FixedBackOff.UNLIMITED_ATTEMPTS));
    }

    @KafkaListener(topics = "${ebank.credit.events-topic}")
    void receive(String payload) {
        CreditEvent event = json.readValue(payload, CreditEvent.class);
        if (event.schemaVersion() != 1) {
            throw new IllegalArgumentException("Version d’événement de crédit inconnue.");
        }
        if (!"DECIDED".equals(event.type())) {
            return;
        }
        try {
            db.sql("""
                    INSERT INTO credit_notification (event_id, reference, customer_id, status, reason, decided_at)
                    VALUES (:id, :reference, :customer, :status, :reason, :decided)
                    """)
                    .param("id", event.eventId()).param("reference", event.reference())
                    .param("customer", event.customerId()).param("status", event.status())
                    .param("reason", event.reason()).param("decided", event.occurredAt().atOffset(ZoneOffset.UTC))
                    .update();
        } catch (DuplicateKeyException duplicate) {
            log.info("Événement de décision déjà traité : {}", event.eventId());
        }
    }

    @GetMapping("/api/notifications")
    List<Notification> own(@AuthenticationPrincipal Jwt user) {
        return db.sql("""
                SELECT event_id, reference, status, reason, decided_at FROM credit_notification
                WHERE customer_id = :customer ORDER BY decided_at DESC, event_id
                """)
                .param("customer", user.getSubject())
                .query((rs, row) -> new Notification(rs.getObject("event_id", UUID.class),
                        rs.getObject("reference", UUID.class), rs.getString("status"), rs.getString("reason"),
                        rs.getObject("decided_at", OffsetDateTime.class).toInstant()))
                .list();
    }

    record CreditEvent(UUID eventId, int schemaVersion, String type, UUID reference, String customerId,
                       String status, String reason, Instant occurredAt) {}

    record Notification(UUID eventId, UUID reference, String status, String reason, Instant decidedAt) {}
}
