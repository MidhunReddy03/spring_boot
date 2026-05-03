CREATE TABLE IF NOT EXISTS document_metadata (
    id UUID PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    title VARCHAR(255),
    description VARCHAR(500),
    content_type VARCHAR(255) NOT NULL,
    size_bytes BIGINT NOT NULL,
    s3_key VARCHAR(1024) NOT NULL UNIQUE,
    checksum VARCHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);
