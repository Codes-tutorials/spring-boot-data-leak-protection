# Quick Start Guide - Data Leak Protection System

Get up and running with the Data Leak Protection System in 5 minutes.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Git

## Installation & Setup

### 1. Clone or Download the Project

```bash
# If cloning from repository
git clone <repository-url>
cd spring-boot-data-leak-protection
```

### 2. Build the Project

```bash
mvn clean package
```

This will:
- Download all dependencies
- Compile the source code
- Run all tests
- Create the executable JAR file

### 3. Run the Application

```bash
mvn spring-boot:run
```

Or using the JAR directly:

```bash
java -jar target/spring-boot-data-leak-protection-1.0.0.jar
```

### 4. Access the Application

Open your browser and navigate to:
```
http://localhost:8080
```

You should see the Data Leak Protection System web interface.

## First Scan

### Using the Web UI

1. **Single File Scan**:
   - Click "Choose File" in the Single File Scan section
   - Select a document (PDF, Word, Excel, etc.)
   - The system will automatically scan and display results

2. **Batch Upload**:
   - Click "Choose Files" in the Batch Upload section
   - Select multiple files
   - All files will be scanned simultaneously

3. **View Results**:
   - Safe files show a green indicator
   - Risky files show a red indicator with detected sensitive information
   - Each match shows the type, masked value, and context

### Using the API

**Scan a file with cURL:**

```bash
curl -X POST -F "file=@sample.pdf" http://localhost:8080/api/scan/file
```

**Response Example:**

```json
{
  "fileName": "sample.pdf",
  "hasSensitiveInfo": true,
  "status": "SENSITIVE_INFO_DETECTED",
  "scanDurationMs": 245,
  "matches": [
    {
      "type": "EMAIL",
      "matchedValue": "u****@example.com",
      "lineNumber": 5,
      "context": "Contact: user@example.com"
    }
  ]
}
```

## Common Tasks

### Check System Health

```bash
curl http://localhost:8080/api/scan/health
```

### View Scan Statistics

```bash
curl http://localhost:8080/api/scan/statistics
```

### Get Scan History

```bash
curl http://localhost:8080/api/scan/history
```

### Clear All History

```bash
curl -X DELETE http://localhost:8080/api/scan/history
```

## Configuration

### Change Port

Edit `src/main/resources/application.yml`:

```yaml
server:
  port: 9090  # Change to desired port
```

Then rebuild and run.

### Increase File Upload Size

Edit `src/main/resources/application.yml`:

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 100MB  # Increase from 50MB
      max-request-size: 100MB
```

### Adjust Logging Level

Edit `src/main/resources/application.yml`:

```yaml
logging:
  level:
    com.example.dataleakprotection: DEBUG  # More verbose logging
```

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test

```bash
mvn test -Dtest=FileControllerTest
```

### Test with Sample Data

Create a test file with sensitive information:

```bash
echo "ID: 110101199003071234
Phone: 13912345678
Email: test@example.com" > test_sensitive.txt
```

Then scan it:

```bash
curl -X POST -F "file=@test_sensitive.txt" http://localhost:8080/api/scan/file
```

## Troubleshooting

### Application Won't Start

**Error**: `Port 8080 already in use`

**Solution**: Change the port in `application.yml` or kill the process using port 8080

```bash
# On Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# On macOS/Linux
lsof -i :8080
kill -9 <PID>
```

### Out of Memory

**Error**: `java.lang.OutOfMemoryError`

**Solution**: Increase heap size

```bash
java -Xmx2g -jar target/spring-boot-data-leak-protection-1.0.0.jar
```

### File Upload Fails

**Error**: `413 Payload Too Large`

**Solution**: Increase file size limits in `application.yml`

### Tests Fail

**Error**: Test failures during build

**Solution**: Run tests with more verbose output

```bash
mvn test -X
```

## Next Steps

1. **Customize Patterns**: Add your own sensitive information patterns in `SensitiveInfoService.java`
2. **Integrate with Your System**: Use the REST API to integrate with your application
3. **Deploy to Production**: Follow deployment guidelines for your environment
4. **Monitor Performance**: Track scan metrics and optimize as needed

## API Quick Reference

| Endpoint | Method | Purpose |
|----------|--------|---------|
| `/api/scan/file` | POST | Scan single file |
| `/api/scan/files` | POST | Scan multiple files |
| `/api/scan/history` | GET | Get scan history |
| `/api/scan/statistics` | GET | Get statistics |
| `/api/scan/history` | DELETE | Clear history |
| `/api/scan/health` | GET | Health check |

## Performance Tips

1. **Batch Processing**: Upload multiple files at once for better throughput
2. **File Size**: Smaller files scan faster; consider splitting large documents
3. **Pattern Optimization**: Disable unused patterns for faster scanning
4. **Memory**: Monitor memory usage and adjust heap size accordingly

## Support

For detailed documentation, see [README.md](README.md)

For issues or questions, please refer to the troubleshooting section or contact support.

## What's Next?

- Explore the [README.md](README.md) for comprehensive documentation
- Check out the API endpoints for integration
- Customize sensitive information patterns for your use case
- Deploy to your production environment
