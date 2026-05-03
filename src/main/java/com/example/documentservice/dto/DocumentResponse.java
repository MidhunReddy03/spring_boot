package com.example.documentservice.dto;

import com.example.documentservice.domain.DocumentStatus;
import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String fileName,
        String title,
        String description,
        String contentType,
        long sizeBytes,
        String s3Key,
        String checksum,
        DocumentStatus status,
        Instant createdAt,
        Instant updatedAt) {
}
