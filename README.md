# Document Service (Spring Boot)

This project provides:
- Document upload API with **processing** before storage.
- Metadata persistence in **PostgreSQL** with full CRUD.
- File storage in **Amazon S3**.
- Event publishing to **SNS** for every create/update/delete action.
- **Lambda** trigger support (subscribe Lambda to SNS topic).
- **SQS listener** in the Spring Boot app (subscribe SQS to SNS topic).

## API

- `POST /api/documents` (multipart: `file`, optional `title`, `description`)
- `GET /api/documents`
- `GET /api/documents/{id}`
- `PUT /api/documents/{id}` (JSON body: `{ "title": "...", "description": "..." }`)
- `DELETE /api/documents/{id}`

## Processing behavior

- For `text/*` files, the service appends a processing footer with timestamp.
- For all files, SHA-256 checksum is generated and stored in metadata.

## Required environment variables

```bash
DB_URL=jdbc:postgresql://localhost:5432/docdb
DB_USERNAME=postgres
DB_PASSWORD=postgres
AWS_REGION=ap-south-1
AWS_S3_BUCKET=document-bucket
AWS_SNS_TOPIC_ARN=arn:aws:sns:ap-south-1:123456789012:document-events
AWS_SQS_QUEUE_NAME=document-events-queue
AWS_ACCESS_KEY_ID=...
AWS_SECRET_ACCESS_KEY=...
```

Optional for LocalStack:
```bash
AWS_ENDPOINT_OVERRIDE=http://localhost:4566
```

## Event flow

1. App uploads processed document to S3.
2. App writes metadata in PostgreSQL.
3. App publishes event to SNS topic (`CREATED`, `UPDATED`, `DELETED`).
4. SNS fan-out:
   - Lambda subscription receives event.
   - SQS subscription receives event.
5. Spring Boot `@SqsListener` consumes queue message and marks metadata as `NOTIFIED`.

## Lambda trigger example

Sample handler is available at:

`lambda/document_notification_lambda.py`

Subscribe this Lambda to the same SNS topic to get document events.

## Run

```bash
mvn spring-boot:run
```
