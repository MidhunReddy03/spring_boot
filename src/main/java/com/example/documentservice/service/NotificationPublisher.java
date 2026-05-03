package com.example.documentservice.service;

import com.example.documentservice.config.AwsAppProperties;
import com.example.documentservice.domain.DocumentMetadata;
import com.example.documentservice.dto.DocumentEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Component
public class NotificationPublisher {

    private final SnsClient snsClient;
    private final AwsAppProperties properties;
    private final ObjectMapper objectMapper;

    public NotificationPublisher(SnsClient snsClient, AwsAppProperties properties, ObjectMapper objectMapper) {
        this.snsClient = snsClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public void publish(DocumentMetadata metadata, String eventType) {
        DocumentEvent event = new DocumentEvent(
                eventType,
                metadata.getId(),
                metadata.getFileName(),
                metadata.getS3Key(),
                Instant.now());

        try {
            String payload = objectMapper.writeValueAsString(event);
            snsClient.publish(PublishRequest.builder()
                    .topicArn(properties.getSnsTopicArn())
                    .subject("document-" + eventType.toLowerCase())
                    .message(payload)
                    .build());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize SNS payload", exception);
        }
    }
}
