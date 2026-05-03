package com.example.documentservice.dto;

import java.time.Instant;
import java.util.UUID;

public record DocumentEvent(
        String eventType,
        UUID documentId,
        String fileName,
        String s3Key,
        Instant timestamp) {
}
