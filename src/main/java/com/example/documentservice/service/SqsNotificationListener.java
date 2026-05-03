package com.example.documentservice.service;

import com.example.documentservice.dto.DocumentEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SqsNotificationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqsNotificationListener.class);

    private final ObjectMapper objectMapper;
    private final DocumentService documentService;

    public SqsNotificationListener(ObjectMapper objectMapper, DocumentService documentService) {
        this.objectMapper = objectMapper;
        this.documentService = documentService;
    }

    @SqsListener("${app.aws.sqs-queue-name}")
    public void receive(String payload) {
        try {
            String message = extractMessage(payload);
            DocumentEvent event = objectMapper.readValue(message, DocumentEvent.class);
            LOGGER.info("Received SQS event: {} for document {}", event.eventType(), event.documentId());
            documentService.markNotified(event.documentId());
        } catch (Exception exception) {
            LOGGER.error("Failed to process SQS event payload: {}", payload, exception);
            throw new IllegalStateException("Unable to process queue event", exception);
        }
    }

    private String extractMessage(String payload) throws IOException {
        JsonNode root = objectMapper.readTree(payload);
        JsonNode messageNode = root.get("Message");
        if (messageNode != null && messageNode.isTextual()) {
            return messageNode.asText();
        }
        return payload;
    }
}
