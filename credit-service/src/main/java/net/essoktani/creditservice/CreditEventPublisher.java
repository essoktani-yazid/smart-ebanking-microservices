package net.essoktani.creditservice;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
class CreditEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(CreditEventPublisher.class);

    private final JdbcClient db;
    private final KafkaTemplate<String, String> kafka;
    private final TransactionTemplate transaction;
    private final String topic;

    CreditEventPublisher(JdbcClient db, KafkaTemplate<String, String> kafka, TransactionTemplate transaction,
                         @Value("${ebank.credit.events-topic}") String topic) {
        this.db = db;
        this.kafka = kafka;
        this.transaction = transaction;
        this.topic = topic;
    }

    @Bean
    org.apache.kafka.clients.admin.NewTopic creditEvents(@Value("${ebank.credit.events-replicas}") int replicas) {
        return TopicBuilder.name(topic).partitions(3).replicas(replicas).build();
    }

    @Scheduled(fixedDelay = 1000)
    void relay() {
        try {
            for (int published = 0; published < 50; published++) {
                if (!Boolean.TRUE.equals(transaction.execute(status -> publishNext()))) {
                    return;
                }
            }
        } catch (RuntimeException unavailable) {
            log.warn("Publication Kafka différée. Les événements restent enregistrés en base.", unavailable);
        }
    }

    private boolean publishNext() {
        var next = db.sql("""
                SELECT sequence_id, reference, payload FROM credit_outbox
                ORDER BY sequence_id FETCH FIRST 1 ROW ONLY FOR UPDATE
                """)
                .query((rs, row) -> new PendingEvent(rs.getLong("sequence_id"),
                        rs.getString("reference"), rs.getString("payload"))).optional();
        if (next.isEmpty()) {
            return false;
        }
        PendingEvent event = next.get();
        try {
            kafka.send(topic, event.reference(), event.payload()).get(15, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(interrupted);
        } catch (ExecutionException | TimeoutException failed) {
            throw new IllegalStateException(failed);
        }
        db.sql("DELETE FROM credit_outbox WHERE sequence_id = :id").param("id", event.sequenceId()).update();
        return true;
    }

    private record PendingEvent(long sequenceId, String reference, String payload) {}
}
