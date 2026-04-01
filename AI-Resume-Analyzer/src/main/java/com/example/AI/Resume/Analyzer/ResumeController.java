package com.example.AI.Resume.Analyzer;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/resume")
@CrossOrigin(origins="*")
public class ResumeController {

    @Autowired
    private GeminiService geminiService;

    @PostMapping("/analyze")
    public ResponseEntity<Map<String, Object>> analyzeResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "role", defaultValue = "Software Engineer") String role) {
        
        Map<String, Object> response = new HashMap<>();
        
        if (file.isEmpty()) {
            response.put("error", "Please upload a valid PDF file.");
            return ResponseEntity.badRequest().body(response);
        }

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String extractedText = pdfStripper.getText(document);
            
            // This perfectly passes BOTH the text and the target role to your GeminiService!
            Map<String, Object> aiAnalysis = geminiService.analyzeResume(extractedText, role);
            
            response.put("filename", file.getOriginalFilename());
            response.put("analysis", aiAnalysis);
            response.put("status", "success");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("error", "Failed to process request: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}