package com.example.documentservice.repository;

import com.example.documentservice.domain.DocumentMetadata;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, UUID> {
}
