package com.example.pdfremover.controller;

import com.example.pdfremover.service.PdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow requests from React frontend
public class PdfController {

    @Autowired
    private PdfService pdfService;

    @PostMapping("/unlock")
    public ResponseEntity<byte[]> unlockPdf(@RequestParam("file") MultipartFile file,
                                            @RequestParam("password") String password) {
        try {
            byte[] unlockedPdf = pdfService.removePassword(file, password);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = file.getOriginalFilename();
            if (filename != null && filename.endsWith(".pdf")) {
                filename = filename.substring(0, filename.length() - 4) + "_unlocked.pdf";
            } else {
                filename = "unlocked.pdf";
            }
            headers.setContentDispositionFormData("attachment", filename);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(unlockedPdf);
        } catch (IOException e) {
            return ResponseEntity.badRequest().build(); // Or improved error handling
        } catch (Exception e) {
             return ResponseEntity.status(500).build();
        }
    }
}
