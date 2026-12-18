package com.example.bridge;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitOperations;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaToRabbitBridge {
    private static final Logger log = LoggerFactory.getLogger(KafkaToRabbitBridge.class);

    private final RabbitOperations rabbitTemplate;
    private final BridgeProperties properties;

    public KafkaToRabbitBridge(RabbitOperations rabbitTemplate, BridgeProperties properties) {
        this.rabbitTemplate = rabbitTemplate;
        this.properties = properties;
    }

    @KafkaListener(topics = "${bridge.kafka.topics}", groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory")
    public void bridge(ConsumerRecord<String, byte[]> record, Acknowledgment acknowledgment) {
        String sourceId = record.topic() + "-" + record.partition() + "-" + record.offset();
        CorrelationData correlationData = new CorrelationData(sourceId);

        MessageProperties messageProperties = new MessageProperties();
        messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        messageProperties.setContentType(MessageProperties.CONTENT_TYPE_BYTES);
        messageProperties.setCorrelationId(sourceId);
        messageProperties.setHeader("x-kafka-topic", record.topic());
        messageProperties.setHeader("x-kafka-partition", record.partition());
        messageProperties.setHeader("x-kafka-offset", record.offset());

        Message message = MessageBuilder
                .withBody(record.value())
                .andProperties(messageProperties)
                .build();

        rabbitTemplate.send(properties.exchange(), properties.routingKey(), message, correlationData);

        CorrelationData.Confirm confirm;
        try {
            confirm = correlationData.getFuture().get(properties.confirmTimeoutMs(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            throw new IllegalStateException("RabbitMQ publish confirmation timed out for " + sourceId, e);
        }

        if (!confirm.isAck()) {
            throw new IllegalStateException("RabbitMQ negatively confirmed " + sourceId + ": " + confirm.getReason());
        }
        if (correlationData.getReturned() != null) {
            throw new IllegalStateException("RabbitMQ returned unrouted message " + sourceId);
        }

        acknowledgment.acknowledge();
        log.debug("Forwarded and acknowledged {}", sourceId);
    }
}
