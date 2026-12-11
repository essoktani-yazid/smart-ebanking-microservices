package net.essoktani.creditservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
class CreditOutbox {
    private final JdbcClient db;
    private final JsonMapper json;

    CreditOutbox(JdbcClient db, JsonMapper json) {
        this.db = db;
        this.json = json;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String type, String customerId, CreditRequest request) {
        Instant occurredAt = request.decidedAt() == null ? request.submittedAt() : request.decidedAt();
        var event = new CreditEvent(UUID.randomUUID(), 1, type, request.reference(), customerId, request.channel(),
                request.amount(), request.durationMonths(), request.status(), request.decisionReason(), occurredAt);
        db.sql("INSERT INTO credit_outbox (reference, payload) VALUES (:reference, :payload)")
                .param("reference", request.reference())
                .param("payload", json.writeValueAsString(event)).update();
    }

    record CreditEvent(UUID eventId, int schemaVersion, String type, UUID reference, String customerId,
                       CreditRequest.Channel channel, BigDecimal amount, int durationMonths,
                       CreditRequest.Status status, String reason, Instant occurredAt) {}
}
