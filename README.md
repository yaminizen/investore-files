# Investor File Upload API

A simplified Spring Boot API for investors to upload files with S3 storage and MongoDB metadata management.

## Features

- **File Upload**: Simple file upload functionality
- **S3 Integration**: Secure file storage in Amazon S3  
- **MongoDB Metadata**: Minimal file metadata storage (s3Url, investorId, status)
- **Simple Security**: Basic security configuration for testing
- **Error Handling**: Client-friendly error responses
- **Monitoring**: Health checks via Spring Actuator

## API Endpoints

### File Operations

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/files/upload` | Upload a file |
| GET | `/api/v1/files/investor/{investorId}` | Get all files for an investor |
| GET | `/api/v1/files/{fileId}` | Get file details by ID |
| PUT | `/api/v1/files/{fileId}/status` | Update file status |

## Configuration

### Environment Variables

```bash
# AWS S3
AWS_S3_BUCKET=investor-documentsui
AWS_REGION=eu-north-1
AWS_ACCESS_KEY_ID=your_access_key
AWS_SECRET_ACCESS_KEY=your_secret_key

# MongoDB (uses default localhost:27017/investor_files)
```

### Application Properties

Key configuration options in `application.yml`:

```yaml
server:
  port: 8080
  servlet:
    multipart:
      max-file-size: 100MB
      max-request-size: 100MB

aws:
  s3:
    bucket-name: investor-documents
    region: us-east-1

file:
  upload:
    allowed-extensions: pdf,doc,docx,xls,xlsx,jpg,jpeg,png,gif
    max-size-mb: 100
```

## Prerequisites

- Java 17+
- Maven 3.6+
- MongoDB 4.4+
- AWS S3 Bucket
- AWS IAM User with S3 permissions

## Setup Instructions

### 1. Clone and Build

```bash
git clone <repository-url>
cd Java-API
mvn clean install
```

### 2. Configure AWS

Create an S3 bucket and IAM user with the following policy:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Effect": "Allow",
            "Action": [
                "s3:GetObject",
                "s3:PutObject",
                "s3:DeleteObject",
                "s3:ListBucket"
            ],
            "Resource": [
                "arn:aws:s3:::your-bucket-name",
                "arn:aws:s3:::your-bucket-name/*"
            ]
        }
    ]
}
```

### 3. Setup MongoDB

```bash
# Install MongoDB (Ubuntu/Debian)
sudo apt-get install mongodb-community

# Start MongoDB
sudo systemctl start mongod
sudo systemctl enable mongod
```

### 4. Run the Application

```bash
# Development
mvn spring-boot:run

# Production
java -jar target/file-upload-api-1.0.0.jar --spring.profiles.active=prod
```

## Usage Examples

### Upload a File

```bash
curl -X POST "http://localhost:8080/api/v1/files/upload" \
  -H "Authorization: Bearer valid-investor123" \
  -F "file=@document.pdf" \
  -F "investorId=investor123"
```

### Get Investor Files

```bash
curl -X GET "http://localhost:8080/api/v1/files/investor/investor123" \
  -H "Authorization: Bearer valid-investor123"
```

### Generate Download URL

```bash
curl -X GET "http://localhost:8080/api/v1/files/{fileId}/download-url?expirationHours=24" \
  -H "Authorization: Bearer valid-investor123"
```

## Authentication

The API uses JWT-based authentication. Include the Authorization header:

```
Authorization: Bearer your-jwt-token
```

For demonstration purposes, tokens starting with "valid-" are accepted.

## File Storage Structure

S3 files are organized as:
```
investors/{investorId}/{yyyy/MM/dd}/{uuid}_{filename}
```

## MongoDB Schema

File metadata is stored with the following structure:

```javascript
{
  "_id": "ObjectId",
  "investor_id": "string",
  "original_filename": "string",
  "s3_key": "string",
  "s3_url": "string",
  "content_type": "string",
  "file_size": "number",
  "upload_timestamp": "datetime",
  "file_hash": "string",
  "status": "enum",
  "metadata": "object"
}
```

## Monitoring

### Health Check
```bash
curl http://localhost:8080/api/v1/files/health
```

### Actuator Endpoints
- `/actuator/health` - Application health
- `/actuator/info` - Application info
- `/actuator/metrics` - Application metrics

## Error Handling

The API returns structured error responses:

```json
{
  "timestamp": "2023-12-07T10:15:30",
  "status": 400,
  "error": "Validation Error",
  "message": "File size exceeds maximum limit",
  "path": "/api/v1/files/upload"
}
```

## Security Considerations

- JWT token validation (implement proper JWT verification in production)
- File type validation
- File size limits
- S3 bucket policies
- Network security (HTTPS in production)
- Input sanitization
- CORS configuration

## Development

### Running Tests
```bash
mvn test
```

### Code Quality
```bash
mvn checkstyle:check
mvn spotbugs:check
```

### Docker Support
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/file-upload-api-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.