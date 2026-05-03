package com.example.documentservice.dto;

import jakarta.validation.constraints.Size;

public record UpdateDocumentRequest(
        @Size(max = 255) String title,
        @Size(max = 500) String description) {
}
