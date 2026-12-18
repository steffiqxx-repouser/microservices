package com.example.bridge;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "bridge")
public record BridgeProperties(
        Kafka kafka,
        Rabbitmq rabbitmq) {

    public record Kafka(String topics) {}

    public record Rabbitmq(String exchange, String routingKey, long confirmTimeoutMs) {}

    public String exchange() {
        return rabbitmq.exchange();
    }

    public String routingKey() {
        return rabbitmq.routingKey();
    }

    public long confirmTimeoutMs() {
        return rabbitmq.confirmTimeoutMs();
    }
}
