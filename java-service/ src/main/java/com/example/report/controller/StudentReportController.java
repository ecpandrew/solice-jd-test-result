package com.example.report.controller;


import com.example.report.services.PdfReportService;
import com.example.report.services.StudentClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/students")
public class StudentReportController {

    private final StudentClient studentClient;
    private final PdfReportService pdfReportService;

    public StudentReportController(StudentClient studentClient, PdfReportService pdfReportService) {
        this.studentClient = studentClient;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping("/{id}/report")
    public ResponseEntity<byte[]> getStudentReport(
            @PathVariable("id") String id,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "x-csrf-token", required = false) String csrfToken,
            @RequestHeader(value = "Cookie", required = false) String cookie
    ) {
        JsonNode student = studentClient.fetchStudentById(id, authorization, csrfToken, cookie);
        byte[] pdf = pdfReportService.generateStudentReport(student);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"student-" + id + "-report.pdf\"")
                .body(pdf);
    }

    @ExceptionHandler(StudentClient.StudentNotFoundException.class)
    public ResponseEntity<?> handleNotFound(StudentClient.StudentNotFoundException e) {
        return ResponseEntity.status(404).body(new ApiError(false, e.getMessage()));
    }

    @ExceptionHandler(StudentClient.NodeApiException.class)
    public ResponseEntity<?> handleNodeError(StudentClient.NodeApiException e) {
        return ResponseEntity.status(502).body(new ApiError(false, e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception e) {
        return ResponseEntity.status(500).body(new ApiError(false, e.getMessage()));
    }

    record ApiError(boolean success, String message) {}
}

