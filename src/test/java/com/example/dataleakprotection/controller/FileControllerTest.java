package com.example.dataleakprotection.controller;

import com.example.dataleakprotection.model.ScanResult;
import com.example.dataleakprotection.model.SensitiveMatch;
import com.example.dataleakprotection.service.SensitiveInfoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SensitiveInfoService sensitiveInfoService;

    @BeforeEach
    void setUp() {
        // Clear history before each test
        try {
            mockMvc.perform(delete("/api/scan/history"));
        } catch (Exception e) {
            // Ignore
        }
    }

    @Test
    void testScanFileWithSensitiveInfo() throws Exception {
        String content = "User ID: 123456789012345X\nPhone: 13800138000\nEmail: user@example.com";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("test.txt"))
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.status").value("SENSITIVE_INFO_DETECTED"))
                .andExpect(jsonPath("$.matches", hasSize(greaterThan(0))));
    }

    @Test
    void testScanSafeFile() throws Exception {
        String content = "This is a safe document with no sensitive information.\nJust regular text.";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "safe.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("safe.txt"))
                .andExpect(jsonPath("$.hasSensitiveInfo").value(false))
                .andExpect(jsonPath("$.status").value("SAFE"))
                .andExpect(jsonPath("$.matches", hasSize(0)));
    }

    @Test
    void testScanMultipleFiles() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
                "files",
                "test1.txt",
                "text/plain",
                "Email: test@example.com".getBytes()
        );

        MockMultipartFile file2 = new MockMultipartFile(
                "files",
                "test2.txt",
                "text/plain",
                "Safe content".getBytes()
        );

        mockMvc.perform(multipart("/api/scan/files")
                .file(file1)
                .file(file2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].fileName").value("test1.txt"))
                .andExpect(jsonPath("$[1].fileName").value("test2.txt"));
    }

    @Test
    void testDetectIdCard() throws Exception {
        String content = "ID Card: 110101199003071234";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "id_test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches[0].type").value("ID_CARD"));
    }

    @Test
    void testDetectCreditCard() throws Exception {
        String content = "Credit Card: 1234-5678-9012-3456";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "cc_test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches[0].type").value("CREDIT_CARD"));
    }

    @Test
    void testDetectPhoneNumber() throws Exception {
        String content = "Contact: 13912345678";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "phone_test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches[0].type").value("PHONE_NUMBER"));
    }

    @Test
    void testDetectEmail() throws Exception {
        String content = "Contact email: john.doe@company.com";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "email_test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches[0].type").value("EMAIL"));
    }

    @Test
    void testDetectApiKey() throws Exception {
        String content = "API_KEY=sk_live_abcdef1234567890abcdef";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "api_test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches[0].type").value("API_KEY"));
    }

    @Test
    void testDetectPassword() throws Exception {
        String content = "password=MySecurePassword123";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "pwd_test.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches[0].type").value("PASSWORD"));
    }

    @Test
    void testGetScanHistory() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Email: test@example.com".getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/scan/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fileName").value("test.txt"));
    }

    @Test
    void testGetStatistics() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
                "file",
                "test1.txt",
                "text/plain",
                "Email: test@example.com".getBytes()
        );

        MockMultipartFile file2 = new MockMultipartFile(
                "file",
                "test2.txt",
                "text/plain",
                "Safe content".getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file1))
                .andExpect(status().isOk());

        mockMvc.perform(multipart("/api/scan/file").file(file2))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/scan/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalScans").value(2))
                .andExpect(jsonPath("$.safeFiles").value(1))
                .andExpect(jsonPath("$.riskyFiles").value(1));
    }

    @Test
    void testClearHistory() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Email: test@example.com".getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/scan/history"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/scan/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testHealthEndpoint() throws Exception {
        mockMvc.perform(get("/api/scan/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("Data Leak Protection System"));
    }

    @Test
    void testEmptyFileUpload() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "empty.txt",
                "text/plain",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk());
    }

    @Test
    void testMultipleSensitiveInfoInOneFile() throws Exception {
        String content = "ID: 110101199003071234\nPhone: 13912345678\nEmail: test@example.com\nCard: 1234-5678-9012-3456";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "multi_sensitive.txt",
                "text/plain",
                content.getBytes()
        );

        mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSensitiveInfo").value(true))
                .andExpect(jsonPath("$.matches", hasSize(greaterThanOrEqualTo(3))));
    }

    @Test
    void testSensitiveValueMasking() throws Exception {
        String content = "Phone: 13912345678";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "mask_test.txt",
                "text/plain",
                content.getBytes()
        );

        MvcResult result = mockMvc.perform(multipart("/api/scan/file").file(file))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        // Verify that the actual phone number is not in the response
        assert !response.contains("13912345678");
        // Verify that masked value is present
        assert response.contains("139****");
    }
}
