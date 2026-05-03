package com.example.documentservice.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class DocumentProcessor {

    public ProcessedDocument process(MultipartFile file) {
        try {
            byte[] original = file.getBytes();
            byte[] processed = original;

            if (file.getContentType() != null && file.getContentType().startsWith("text/")) {
                String payload = new String(original, StandardCharsets.UTF_8)
                        + System.lineSeparator()
                        + System.lineSeparator()
                        + "Processed by Document Service at " + Instant.now();
                processed = payload.getBytes(StandardCharsets.UTF_8);
            }

            String checksum = sha256Hex(processed);
            return new ProcessedDocument(processed, checksum);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to process document", exception);
        }
    }

    private String sha256Hex(byte[] bytes) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(bytes));
    }

    public record ProcessedDocument(byte[] bytes, String checksum) {
    }
}
