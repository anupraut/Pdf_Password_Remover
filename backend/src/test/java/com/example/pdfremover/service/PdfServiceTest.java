package com.example.pdfremover.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.AccessPermission;
import org.apache.pdfbox.pdmodel.encryption.StandardProtectionPolicy;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class PdfServiceTest {

    @Test
    void removePassword_ShouldRemovePassword_WhenPasswordIsCorrect() throws IOException {
        // Create a password protected PDF in memory
        ByteArrayOutputStream pdfOutput = new ByteArrayOutputStream();
        try (PDDocument doc = new PDDocument()) {
            doc.addPage(new org.apache.pdfbox.pdmodel.PDPage());
            AccessPermission ap = new AccessPermission();
            StandardProtectionPolicy spp = new StandardProtectionPolicy("owner", "secret", ap);
            spp.setEncryptionKeyLength(128);
            doc.protect(spp);
            doc.save(pdfOutput);
        }

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.pdf",
                "application/pdf",
                pdfOutput.toByteArray()
        );

        PdfService pdfService = new PdfService();
        byte[] unlockedBytes = pdfService.removePassword(file, "secret");

        assertNotNull(unlockedBytes);
        assertTrue(unlockedBytes.length > 0);

        // Verify it opens without password
        try (PDDocument unlockedDoc = PDDocument.load(unlockedBytes)) {
            assertFalse(unlockedDoc.isEncrypted());
        }
    }
}
