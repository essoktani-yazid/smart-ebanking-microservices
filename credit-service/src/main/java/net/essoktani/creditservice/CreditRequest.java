package net.essoktani.creditservice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

record CreditRequest(UUID reference, String customerLabel, BigDecimal amount, int durationMonths,
                     Channel channel, Status status, Instant submittedAt, Instant decidedAt,
                     String decisionReason) {
    enum Channel { ANGULAR, TELEGRAM }

    enum Status { PENDING, ACCEPTED, REFUSED }

    record Submission(UUID submissionId, BigDecimal amount, Integer durationMonths) {}

    record Decision(Status status, String reason) {}
}
