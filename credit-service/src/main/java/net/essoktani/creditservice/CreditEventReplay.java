package net.essoktani.creditservice;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

public class CreditEventReplay {

    public static void main(String[] args) throws Exception {
        String reference = UUID.fromString(args[0]).toString();
        String bootstrap = args[1];
        String topic = args[2];
        if (LoggerFactory.getILoggerFactory() instanceof LoggerContext logging) {
            logging.getLogger("org.apache.kafka").setLevel(Level.WARN);
        }
        ConsumerRecord<String, String> original = findDecision(bootstrap, topic, reference);
        var properties = Map.<String, Object>of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap,
                ProducerConfig.ACKS_CONFIG, "all",
                ProducerConfig.MAX_BLOCK_MS_CONFIG, 8000);
        try (var producer = new KafkaProducer<>(properties, new StringSerializer(), new StringSerializer())) {
            var replay = new ProducerRecord<>(topic, original.key(), original.value());
            producer.send(replay).get(10, TimeUnit.SECONDS);
        }
        String eventId = JsonMapper.builder().build().readTree(original.value()).path("eventId").asText();
        System.out.printf("Événement %s rejoué pour %s.%n", eventId, reference);
    }

    private static ConsumerRecord<String, String> findDecision(String bootstrap, String topic, String reference) {
        var properties = Map.<String, Object>of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap,
                ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false,
                ConsumerConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, 8000);
        var json = JsonMapper.builder().build();
        try (var consumer = new KafkaConsumer<>(properties, new StringDeserializer(), new StringDeserializer())) {
            var partitions = consumer.partitionsFor(topic).stream()
                    .map(info -> new TopicPartition(info.topic(), info.partition())).toList();
            consumer.assign(partitions);
            consumer.seekToBeginning(partitions);
            var offsets = consumer.endOffsets(partitions);
            Instant deadline = Instant.now().plusSeconds(20);
            while (Instant.now().isBefore(deadline)
                    && partitions.stream().anyMatch(partition -> consumer.position(partition) < offsets.get(partition))) {
                for (var record : consumer.poll(Duration.ofMillis(400))) {
                    if (reference.equals(record.key()) && "DECIDED".equals(json.readTree(record.value()).path("type").asText())) {
                        return record;
                    }
                }
            }
        }
        throw new IllegalArgumentException("Aucun événement de décision trouvé pour " + reference);
    }
}
