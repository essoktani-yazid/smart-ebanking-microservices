package net.essoktani.creditservice;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class CreditService {
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999999.99");
    private static final RowMapper<CreditRequest> CREDIT = (rs, row) -> {
        OffsetDateTime decision = rs.getObject("decided_at", OffsetDateTime.class);
        return new CreditRequest(rs.getObject("reference", UUID.class), rs.getString("customer_label"),
                rs.getBigDecimal("amount"), rs.getInt("duration_months"),
                CreditRequest.Channel.valueOf(rs.getString("channel")),
                CreditRequest.Status.valueOf(rs.getString("status")),
                rs.getObject("submitted_at", OffsetDateTime.class).toInstant(),
                decision == null ? null : decision.toInstant(), rs.getString("decision_reason"));
    };

    private final JdbcClient db;

    private final CreditOutbox outbox;

    private final TelegramLinks links;

    CreditService(JdbcClient db, CreditOutbox outbox, TelegramLinks links) {
        this.db = db;
        this.outbox = outbox;
        this.links = links;
    }

    @Transactional
    public CreditRequest submitFromTelegram(long telegramId, UUID linkId, UUID submissionId,
                                            BigDecimal amount, int durationMonths) {
        TelegramLinks.Link identity = links.lockIdentity(telegramId);
        if (!identity.linkId().equals(linkId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "L’association a changé. Envoyez /credit pour recommencer.");
        }
        return submit(identity.customerId(), identity.customerLabel(), CreditRequest.Channel.TELEGRAM,
                new CreditRequest.Submission(submissionId, amount, durationMonths));
    }

    @Transactional
    public CreditRequest submit(String customerId, String customerLabel, CreditRequest.Channel channel,
                                CreditRequest.Submission input) {
        validate(input);
        UUID reference = UUID.randomUUID();
        try {
            db.sql("""
                    INSERT INTO credit_request
                    (reference, submission_id, customer_id, customer_label, amount, duration_months, channel, status, submitted_at)
                    VALUES (:reference, :submission, :customer, :label, :amount, :months, :channel, 'PENDING', :submitted)
                    """)
                    .param("reference", reference).param("submission", input.submissionId())
                    .param("customer", customerId).param("label", customerLabel)
                    .param("amount", input.amount()).param("months", input.durationMonths())
                    .param("channel", channel.name()).param("submitted", OffsetDateTime.now(ZoneOffset.UTC))
                    .update();
        } catch (DuplicateKeyException duplicate) {
            CreditRequest existing = db.sql("""
                    SELECT * FROM credit_request WHERE customer_id = :customer AND submission_id = :submission
                    """)
                    .param("customer", customerId).param("submission", input.submissionId())
                    .query(CREDIT).optional().orElseThrow(() -> duplicate);
            if (existing.channel() != channel || existing.amount().compareTo(input.amount()) != 0
                    || existing.durationMonths() != input.durationMonths()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette confirmation a déjà été utilisée.");
            }
            return existing;
        }
        CreditRequest request = findOwn(customerId, reference);
        outbox.record("CREATED", customerId, request);
        return request;
    }

    List<CreditRequest> findOwn(String customerId) {
        return db.sql("SELECT * FROM credit_request WHERE customer_id = :customer ORDER BY submitted_at DESC, reference")
                .param("customer", customerId).query(CREDIT).list();
    }

    CreditRequest findOwn(String customerId, UUID reference) {
        return db.sql("SELECT * FROM credit_request WHERE customer_id = :customer AND reference = :reference")
                .param("customer", customerId).param("reference", reference)
                .query(CREDIT).optional().orElseThrow(CreditService::notFound);
    }

    Dashboard dashboard(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de début doit précéder la date de fin.");
        }
        var start = from == null ? null : from.atStartOfDay().atOffset(ZoneOffset.UTC);
        var end = to == null ? null : to.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        var requests = db.sql("""
                SELECT * FROM credit_request
                WHERE (CAST(:start AS TIMESTAMP WITH TIME ZONE) IS NULL OR submitted_at >= :start)
                  AND (CAST(:end AS TIMESTAMP WITH TIME ZONE) IS NULL OR submitted_at < :end)
                ORDER BY submitted_at DESC, reference
                """)
                .param("start", start).param("end", end).query(CREDIT).list();
        var average = requests.stream().filter(request -> request.decidedAt() != null)
                .mapToLong(request -> Duration.between(request.submittedAt(), request.decidedAt()).toMillis())
                .average();
        return new Dashboard(count(requests, CreditRequest.Status.PENDING),
                count(requests, CreditRequest.Status.ACCEPTED), count(requests, CreditRequest.Status.REFUSED),
                average.isPresent() ? average.getAsDouble() / 1000 : null, requests);
    }

    @Transactional
    public CreditRequest decide(UUID reference, String advisorId, CreditRequest.Decision input) {
        if (input.status() != CreditRequest.Status.ACCEPTED && input.status() != CreditRequest.Status.REFUSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choisissez Accepter ou Refuser.");
        }
        String reason = Objects.toString(input.reason(), "").strip();
        if (reason.isEmpty() || reason.length() > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le motif doit contenir entre 1 et 500 caractères.");
        }
        int updated = db.sql("""
                UPDATE credit_request SET status = :status, decision_reason = :reason,
                    decided_by = :advisor, decided_at = :decided
                WHERE reference = :reference AND status = 'PENDING'
                """)
                .param("status", input.status().name()).param("reason", reason).param("advisor", advisorId)
                .param("decided", OffsetDateTime.ofInstant(Instant.now(), ZoneOffset.UTC))
                .param("reference", reference).update();
        String customerId = db.sql("SELECT customer_id FROM credit_request WHERE reference = :reference")
                .param("reference", reference).query(String.class).optional().orElseThrow(CreditService::notFound);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande a déjà fait l’objet d’une décision.");
        }
        CreditRequest request = findOwn(customerId, reference);
        outbox.record("DECIDED", customerId, request);
        return request;
    }

    private static void validate(CreditRequest.Submission input) {
        BigDecimal amount = input.amount();
        Integer duration = input.durationMonths();
        if (input.submissionId() == null || amount == null || amount.signum() <= 0
                || amount.compareTo(MAX_AMOUNT) > 0 || amount.stripTrailingZeros().scale() > 2
                || duration == null || duration < 1 || duration > 360) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Renseignez un montant positif (deux décimales maximum) et une durée de 1 à 360 mois.");
        }
    }

    private static long count(List<CreditRequest> requests, CreditRequest.Status status) {
        return requests.stream().filter(request -> request.status() == status).count();
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable.");
    }

    record Dashboard(long pending, long accepted, long refused, Double averageDecisionSeconds,
                     List<CreditRequest> requests) {}
}
