package com.example.bridge;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitOperations;
import org.springframework.kafka.support.Acknowledgment;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class KafkaToRabbitBridgeTest {

    private final BridgeProperties properties = new BridgeProperties(
            new BridgeProperties.Kafka("source-topic"),
            new BridgeProperties.Rabbitmq("destination.exchange", "destination", 1000));

    @Test
    void acknowledgesKafkaOnlyAfterPositiveRabbitConfirm() {
        RabbitOperations rabbitTemplate = mock(RabbitOperations.class);
        doAnswer(invocation -> {
            CorrelationData correlationData = invocation.getArgument(3);
            correlationData.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(rabbitTemplate).send(anyString(), anyString(), any(), any(CorrelationData.class));

        KafkaToRabbitBridge bridge = new KafkaToRabbitBridge(rabbitTemplate, properties);
        Acknowledgment acknowledgment = mock(Acknowledgment.class);
        bridge.bridge(new ConsumerRecord<>("source-topic", 0, 42L, "key", "payload".getBytes()), acknowledgment);

        verify(acknowledgment).acknowledge();
    }

    @Test
    void doesNotAcknowledgeKafkaAfterNegativeRabbitConfirm() {
        RabbitOperations rabbitTemplate = mock(RabbitOperations.class);
        doAnswer(invocation -> {
            CorrelationData correlationData = invocation.getArgument(3);
            correlationData.getFuture().complete(new CorrelationData.Confirm(false, "broker rejected"));
            return null;
        }).when(rabbitTemplate).send(anyString(), anyString(), any(), any(CorrelationData.class));

        KafkaToRabbitBridge bridge = new KafkaToRabbitBridge(rabbitTemplate, properties);
        Acknowledgment acknowledgment = mock(Acknowledgment.class);

        assertThrows(IllegalStateException.class,
                () -> bridge.bridge(new ConsumerRecord<>("source-topic", 0, 42L, "key", "payload".getBytes()),
                        acknowledgment));
        verify(acknowledgment, never()).acknowledge();
    }
}
