package com.example.documentservice.service;

import com.example.documentservice.config.AwsAppProperties;
import com.example.documentservice.domain.DocumentMetadata;
import com.example.documentservice.domain.DocumentStatus;
import com.example.documentservice.dto.DocumentResponse;
import com.example.documentservice.dto.UpdateDocumentRequest;
import com.example.documentservice.exception.ResourceNotFoundException;
import com.example.documentservice.repository.DocumentMetadataRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class DocumentService {

    private final DocumentMetadataRepository repository;
    private final DocumentProcessor documentProcessor;
    private final NotificationPublisher notificationPublisher;
    private final S3Client s3Client;
    private final AwsAppProperties properties;

    public DocumentService(
            DocumentMetadataRepository repository,
            DocumentProcessor documentProcessor,
            NotificationPublisher notificationPublisher,
            S3Client s3Client,
            AwsAppProperties properties) {
        this.repository = repository;
        this.documentProcessor = documentProcessor;
        this.notificationPublisher = notificationPublisher;
        this.s3Client = s3Client;
        this.properties = properties;
    }

    @Transactional
    public DocumentResponse create(MultipartFile file, String title, String description) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        DocumentProcessor.ProcessedDocument processed = documentProcessor.process(file);
        String key = buildS3Key(file.getOriginalFilename());

        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(properties.getBucketName())
                        .key(key)
                        .contentType(file.getContentType())
                        .build(),
                RequestBody.fromBytes(processed.bytes()));

        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setFileName(file.getOriginalFilename() == null ? "uploaded-file" : file.getOriginalFilename());
        metadata.setTitle(title);
        metadata.setDescription(description);
        metadata.setContentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType());
        metadata.setSizeBytes(processed.bytes().length);
        metadata.setS3Key(key);
        metadata.setChecksum(processed.checksum());
        metadata.setStatus(DocumentStatus.STORED);

        DocumentMetadata saved = repository.save(metadata);
        notificationPublisher.publish(saved, "CREATED");
        return map(saved);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> findAll() {
        return repository.findAll().stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public DocumentResponse findById(UUID id) {
        return map(getEntity(id));
    }

    @Transactional
    public DocumentResponse update(UUID id, UpdateDocumentRequest request) {
        DocumentMetadata metadata = getEntity(id);
        metadata.setTitle(request.title());
        metadata.setDescription(request.description());
        DocumentMetadata saved = repository.save(metadata);
        notificationPublisher.publish(saved, "UPDATED");
        return map(saved);
    }

    @Transactional
    public void delete(UUID id) {
        DocumentMetadata metadata = getEntity(id);
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(properties.getBucketName())
                .key(metadata.getS3Key())
                .build());
        repository.delete(metadata);
        notificationPublisher.publish(metadata, "DELETED");
    }

    @Transactional
    public void markNotified(UUID id) {
        repository.findById(id).ifPresent(metadata -> {
            metadata.setStatus(DocumentStatus.NOTIFIED);
            repository.save(metadata);
        });
    }

    private DocumentMetadata getEntity(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found for id: " + id));
    }

    private String buildS3Key(String originalFilename) {
        String sanitized = StringUtils.hasText(originalFilename)
                ? originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_")
                : "uploaded-file";
        return "documents/" + UUID.randomUUID() + "-" + sanitized;
    }

    private DocumentResponse map(DocumentMetadata metadata) {
        return new DocumentResponse(
                metadata.getId(),
                metadata.getFileName(),
                metadata.getTitle(),
                metadata.getDescription(),
                metadata.getContentType(),
                metadata.getSizeBytes(),
                metadata.getS3Key(),
                metadata.getChecksum(),
                metadata.getStatus(),
                metadata.getCreatedAt(),
                metadata.getUpdatedAt());
    }
}
