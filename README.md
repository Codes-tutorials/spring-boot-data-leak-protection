# Spring Boot Data Leak Protection System

A production-ready Spring Boot application that detects sensitive information in documents using Apache Tika. This system can scan multiple file formats (PDF, DOC, DOCX, XLS, XLSX, TXT, PPT, images, etc.) and identify patterns like ID cards, credit cards, phone numbers, emails, API keys, and passwords.

## Features

- **Multi-Format Support**: Scan PDF, Word, Excel, PowerPoint, images, and text files
- **Sensitive Information Detection**: Identifies 10+ types of sensitive data patterns
- **Pattern Masking**: Automatically masks detected sensitive values for security
- **Batch Processing**: Upload and scan multiple files simultaneously
- **Scan History**: Track all scanned files and results
- **Statistics Dashboard**: View scan metrics and trends
- **RESTful API**: Easy integration with other systems
- **Web UI**: User-friendly interface for file uploads and result visualization
- **Performance Metrics**: Track scan duration and efficiency

## Supported Sensitive Information Types

| Type | Pattern | Example |
|------|---------|---------|
| ID Card | 18-digit Chinese ID | 110101199003071234 |
| Credit Card | 16-digit card number | 1234-5678-9012-3456 |
| Phone Number | Chinese mobile format | 13912345678 |
| Email | Standard email format | user@example.com |
| Bank Account | 10-20 digit account | 1234567890123456 |
| SSN | Social Security Number | 123-45-6789 |
| Passport | Passport number | AB123456 |
| API Key | API key patterns | sk_live_abcdef... |
| Password | Password assignments | password=secret123 |
| IP Address | IPv4 addresses | 192.168.1.1 |

## Project Structure

```
spring-boot-data-leak-protection/
├── pom.xml
├── README.md
├── QUICK_START.md
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/example/dataleakprotection/
    │   │   ├── Application.java
    │   │   ├── controller/
    │   │   │   └── FileController.java
    │   │   ├── service/
    │   │   │   └── SensitiveInfoService.java
    │   │   └── model/
    │   │       ├── ScanResult.java
    │   │       └── SensitiveMatch.java
    │   └── resources/
    │       ├── application.yml
    │       └── static/
    │           └── index.html
    └── test/
        └── java/com/example/dataleakprotection/
            └── controller/
                └── FileControllerTest.java
```

## Technology Stack

- **Framework**: Spring Boot 3.1.5
- **Language**: Java 17
- **Build Tool**: Maven
- **Document Processing**: Apache Tika 2.9.1
- **Testing**: JUnit 5, Spring Test
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla)

## API Endpoints

### Single File Scan
```
POST /api/scan/file
Content-Type: multipart/form-data

Request:
- file: MultipartFile

Response:
{
  "fileName": "document.pdf",
  "hasSensitiveInfo": true,
  "status": "SENSITIVE_INFO_DETECTED",
  "scanDurationMs": 245,
  "matches": [
    {
      "type": "EMAIL",
      "pattern": "\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b",
      "matchedValue": "u****@example.com",
      "lineNumber": 5,
      "context": "Contact: user@example.com"
    }
  ],
  "extractedText": "..."
}
```

### Batch File Scan
```
POST /api/scan/files
Content-Type: multipart/form-data

Request:
- files: MultipartFile[] (multiple files)

Response:
[
  { ScanResult },
  { ScanResult },
  ...
]
```

### Get Scan History
```
GET /api/scan/history

Response:
[
  { ScanResult },
  { ScanResult },
  ...
]
```

### Get Statistics
```
GET /api/scan/statistics

Response:
{
  "totalScans": 42,
  "safeFiles": 35,
  "riskyFiles": 7,
  "avgScanTime": 156
}
```

### Clear History
```
DELETE /api/scan/history

Response: 200 OK
```

### Health Check
```
GET /api/scan/health

Response:
{
  "status": "UP",
  "service": "Data Leak Protection System",
  "version": "1.0.0"
}
```

## Configuration

### application.yml

```yaml
spring:
  application:
    name: data-leak-protection
  servlet:
    multipart:
      max-file-size: 50MB
      max-request-size: 50MB

server:
  port: 8080
  servlet:
    context-path: /

logging:
  level:
    root: INFO
    com.example.dataleakprotection: DEBUG
```

### Customizing Sensitive Patterns

Edit `SensitiveInfoService.initializeSensitivePatterns()` to add or modify detection patterns:

```java
patterns.put("CUSTOM_PATTERN", Pattern.compile("your-regex-here"));
```

## Building and Running

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build
```bash
mvn clean package
```

### Run
```bash
mvn spring-boot:run
```

Or using the JAR:
```bash
java -jar target/spring-boot-data-leak-protection-1.0.0.jar
```

### Access the Application
- Web UI: http://localhost:8080
- API: http://localhost:8080/api/scan

## Testing

Run all tests:
```bash
mvn test
```

Run specific test class:
```bash
mvn test -Dtest=FileControllerTest
```

### Test Coverage

The project includes 15+ comprehensive test cases covering:
- Single file scanning
- Batch file processing
- All sensitive information types
- Pattern masking
- History management
- Statistics calculation
- Error handling

## Usage Examples

### Using cURL

**Scan a single file:**
```bash
curl -X POST -F "file=@document.pdf" http://localhost:8080/api/scan/file
```

**Scan multiple files:**
```bash
curl -X POST -F "files=@file1.pdf" -F "files=@file2.docx" http://localhost:8080/api/scan/files
```

**Get statistics:**
```bash
curl http://localhost:8080/api/scan/statistics
```

### Using JavaScript/Fetch

```javascript
const formData = new FormData();
formData.append('file', fileInput.files[0]);

fetch('/api/scan/file', {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => console.log(data));
```

## Security Considerations

1. **File Upload Limits**: Set appropriate `max-file-size` in configuration
2. **Sensitive Value Masking**: All detected sensitive values are masked in responses
3. **Logging**: Sensitive information is not logged in plain text
4. **CORS**: Configure CORS policy based on your deployment environment
5. **Authentication**: Consider adding authentication for production use
6. **File Validation**: Validate file types and sizes before processing

## Performance Optimization

- **Batch Processing**: Process multiple files concurrently for better throughput
- **Caching**: Consider caching pattern compilation for repeated scans
- **Async Processing**: For large files, consider implementing async scanning
- **Memory Management**: Monitor memory usage with large file uploads

## Troubleshooting

### Issue: Out of Memory Error
**Solution**: Increase heap size
```bash
java -Xmx2g -jar target/spring-boot-data-leak-protection-1.0.0.jar
```

### Issue: File Upload Fails
**Solution**: Check `max-file-size` configuration and ensure sufficient disk space

### Issue: Patterns Not Detecting
**Solution**: Verify regex patterns in `SensitiveInfoService` and test with sample data

## Future Enhancements

- [ ] Machine learning-based pattern detection
- [ ] Custom pattern configuration via UI
- [ ] Database integration for persistent storage
- [ ] Advanced reporting and analytics
- [ ] Scheduled scanning of directories
- [ ] Integration with DLP systems
- [ ] Multi-language support
- [ ] OCR enhancement for image documents

## Contributing

Contributions are welcome! Please follow these guidelines:
1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see LICENSE file for details.

## Support

For issues, questions, or suggestions, please open an issue on GitHub or contact the development team.

## References

- [Apache Tika Documentation](https://tika.apache.org/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Java Regular Expressions](https://docs.oracle.com/javase/tutorial/i18n/resbundle/propfile.html)
